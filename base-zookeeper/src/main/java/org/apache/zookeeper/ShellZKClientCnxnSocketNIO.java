package org.apache.zookeeper;

import cn.oyzh.common.log.JulLog;
import cn.oyzh.common.network.ProxyUtil;
import cn.oyzh.common.thread.ThreadUtil;
import org.apache.zookeeper.client.ZKClientConfig;

import java.io.IOException;
import java.lang.reflect.Field;
import java.net.InetSocketAddress;
import java.net.SocketAddress;
import java.nio.channels.SelectionKey;
import java.nio.channels.Selector;
import java.nio.channels.SocketChannel;

/**
 * ZooKeeper 客户端 NIO socket 的 SOCKS5 代理补丁。
 *
 * <p>官方 {@link ClientCnxnSocketNIO} 只支持直连，这里继承官方实现、仅覆写
 * {@link #createSock()} 与 {@link #registerAndConnect(SocketChannel, InetSocketAddress)}，
 * 从 {@link ZKClientConfig} 读取 easyshell 写入的代理配置并在连接阶段完成 SOCKS5 握手。
 * 其余传输逻辑（read/write/doTransport/close 等）全部复用官方类，因此与官方 3.4.x / 3.10.x
 * 的包结构兼容；官方类的私有字段通过反射访问，避免不同版本字段可见性差异。</p>
 *
 * <p>本类不遮蔽官方 {@code ClientCnxnSocketNIO}，由 easyshell 通过
 * {@code ZKClientConfig.ZOOKEEPER_CLIENT_CNXN_SOCKET} 显式指定。</p>
 *
 * @author oyzh
 * @since 2026-12-08
 */
public class ShellZKClientCnxnSocketNIO extends ClientCnxnSocketNIO {

    /** 代理配置键：地址。由 easyshell 连接层写入 ZKClientConfig，socket 层直接读取。 */
    public static final String PROXY_HOST = "proxyHost";
    /** 代理配置键：端口 */
    public static final String PROXY_PORT = "proxyPort";
    /** 代理配置键：用户 */
    public static final String PROXY_USER = "proxyUser";
    /** 代理配置键：密码 */
    public static final String PROXY_PASSWORD = "proxyPassword";
    /** 代理配置键：协议 */
    public static final String PROXY_PROTOCOL = "proxyProtocol";

    /** 官方 3.4 无参构造，3.5+ 为 ZKClientConfig 构造；两个都提供，由反射按版本挑选。 */
    public ShellZKClientCnxnSocketNIO() throws IOException {
        super(new ZKClientConfig());
    }

    public ShellZKClientCnxnSocketNIO(ZKClientConfig clientConfig) throws IOException {
        super(clientConfig);
    }

    private ZKClientConfig proxyConfig() {
        try {
            Field field = ClientCnxnSocket.class.getDeclaredField("clientConfig");
            field.setAccessible(true);
            return (ZKClientConfig) field.get(this);
        } catch (Exception ex) {
            JulLog.debug("read zk client config failed: " + ex.getMessage());
            return null;
        }
    }

    private String proxyHost(ZKClientConfig config) {
        if (config == null) {
            return null;
        }
        String host = config.getProperty(PROXY_HOST);
        return host == null || host.isEmpty() ? null : host;
    }

    @Override
    SocketChannel createSock() throws IOException {
        ZKClientConfig config = proxyConfig();
        String proxyHost = proxyHost(config);
        if (proxyHost == null) {
            return super.createSock();
        }
        int proxyPort = Integer.parseInt(config.getProperty(PROXY_PORT, "1080"));
        SocketAddress proxyAddress = new InetSocketAddress(proxyHost, proxyPort);
        SocketChannel sock = SocketChannel.open();
        sock.configureBlocking(false);
        boolean connectedImmediately = sock.connect(proxyAddress);
        while (!connectedImmediately && !sock.finishConnect()) {
            ThreadUtil.sleep(10);
        }
        sock.socket().setSoLinger(false, -1);
        sock.socket().setTcpNoDelay(true);
        return sock;
    }

    @Override
    void registerAndConnect(SocketChannel sock, InetSocketAddress addr) throws IOException {
        ZKClientConfig config = proxyConfig();
        String proxyHost = proxyHost(config);
        if (proxyHost == null) {
            super.registerAndConnect(sock, addr);
            return;
        }
        String proxyUser = config.getProperty(PROXY_USER);
        String proxyPassword = config.getProperty(PROXY_PASSWORD);
        ProxyUtil.socks5Handshake(sock, addr, proxyUser, proxyPassword);
        SelectionKey key = sock.register(selector(), SelectionKey.OP_READ | SelectionKey.OP_WRITE);
        setField("sockKey", key);
        primeConnection();
    }

    /** 官方 NIO 的 selector 是私有字段，反射读取以兼容不同版本。 */
    private Selector selector() throws IOException {
        try {
            Field field = ClientCnxnSocketNIO.class.getDeclaredField("selector");
            field.setAccessible(true);
            return (Selector) field.get(this);
        } catch (Exception ex) {
            throw new IOException("read zk selector failed", ex);
        }
    }

    private void setField(String name, Object value) throws IOException {
        try {
            Field field = ClientCnxnSocketNIO.class.getDeclaredField(name);
            field.setAccessible(true);
            field.set(this, value);
        } catch (Exception ex) {
            throw new IOException("set zk socket field failed: " + name, ex);
        }
    }

    /** SendThread#primeConnection 在 3.4/3.10 均为包私有，反射调用避免签名差异。 */
    private void primeConnection() throws IOException {
        try {
            Field field = ClientCnxnSocket.class.getDeclaredField("sendThread");
            field.setAccessible(true);
            Object sendThread = field.get(this);
            java.lang.reflect.Method method = sendThread.getClass().getDeclaredMethod("primeConnection");
            method.setAccessible(true);
            method.invoke(sendThread);
        } catch (Exception ex) {
            throw new IOException("prime zk connection failed", ex);
        }
    }
}
