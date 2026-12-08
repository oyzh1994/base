package cn.oyzh.mongodb.proxy;

import cn.oyzh.common.network.ProxyUtil;

import javax.net.SocketFactory;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.InetAddress;
import java.net.Socket;
import java.net.SocketAddress;
import java.net.SocketException;

/**
 * 走代理的 SocketFactory，供 4.11 之前的驱动使用。
 * <p>
 * 这些老驱动没有 {@code ProxySettings}，只能用 {@code streamFactoryFactory} 注入自定义
 * {@link SocketFactory} 来接管建连。驱动的 {@code SocketStream#initializeSocket()} 会调用无参
 * {@code createSocket()} 拿到 socket，随后用 {@code SocketStreamHelper.initialize} 设置参数并
 * {@code connect(address, timeout)}——这里返回的是<b>已经完成代理握手</b>的 socket，所以
 * {@link PreConnectedSocket} 把 {@code connect} 做成空操作，避免 "Already connected"。
 * <p>
 * 协议细节（SOCKS5 握手、HTTP CONNECT）统一由 {@link ProxyUtil#createSocket} 负责，本类只做
 * 「SocketFactory 形状」的适配。
 *
 * @author oyzh
 * @since 2026-12-08
 */
public class MongoProxySocketFactory extends SocketFactory {

    /**
     * 代理配置
     */
    private final MongoProxyConfig proxyConfig;

    /**
     * 目标主机
     */
    private final String targetHost;

    /**
     * 目标端口
     */
    private final int targetPort;

    /**
     * 连接超时
     */
    private final int timeoutMs;

    public MongoProxySocketFactory(MongoProxyConfig proxyConfig, String targetHost, int targetPort, int timeoutMs) {
        this.proxyConfig = proxyConfig;
        this.targetHost = targetHost;
        this.targetPort = targetPort;
        this.timeoutMs = timeoutMs;
    }

    @Override
    public Socket createSocket() throws IOException {
        // 代理握手在这一步完成，后续驱动的 connect 会被 PreConnectedSocket 忽略
        return new PreConnectedSocket(this.connect());
    }

    @Override
    public Socket createSocket(String host, int port) throws IOException {
        return this.createSocket();
    }

    @Override
    public Socket createSocket(String host, int port, InetAddress localHost, int localPort) throws IOException {
        return this.createSocket();
    }

    @Override
    public Socket createSocket(InetAddress host, int port) throws IOException {
        return this.createSocket();
    }

    @Override
    public Socket createSocket(InetAddress address, int port, InetAddress localAddress, int localPort) throws IOException {
        return this.createSocket();
    }

    /**
     * 建立到目标的连接（代理参与时先握手）
     *
     * @return socket
     * @throws IOException 异常
     */
    private Socket connect() throws IOException {
        MongoProxyConfig config = this.proxyConfig;
        if (config == null || !config.isEnabled()) {
            return ProxyUtil.createSocket(null, 0, null, null, null,
                    this.targetHost, this.targetPort, this.timeoutMs);
        }
        return ProxyUtil.createSocket(config.getHost(), config.getPort(), config.getProtocol(),
                config.authUser(), config.authPassword(),
                this.targetHost, this.targetPort, this.timeoutMs);
    }

    /**
     * 已经建连的 socket 包装：把驱动后续的 connect 变成空操作，其余全部转发给真实 socket。
     *
     * @author oyzh
     * @since 2026-12-08
     */
    static class PreConnectedSocket extends Socket {

        /**
         * 真实 socket
         */
        private final Socket delegate;

        PreConnectedSocket(Socket delegate) {
            this.delegate = delegate;
        }

        @Override
        public void connect(SocketAddress endpoint) {
            // 已在代理握手时建连，忽略驱动的二次 connect
        }

        @Override
        public void connect(SocketAddress endpoint, int timeout) {
            // 同上
        }

        @Override
        public InputStream getInputStream() throws IOException {
            return this.delegate.getInputStream();
        }

        @Override
        public OutputStream getOutputStream() throws IOException {
            return this.delegate.getOutputStream();
        }

        @Override
        public void close() throws IOException {
            this.delegate.close();
        }

        @Override
        public boolean isClosed() {
            return this.delegate.isClosed();
        }

        @Override
        public boolean isConnected() {
            return this.delegate.isConnected();
        }

        @Override
        public boolean isBound() {
            return this.delegate.isBound();
        }

        @Override
        public boolean isInputShutdown() {
            return this.delegate.isInputShutdown();
        }

        @Override
        public boolean isOutputShutdown() {
            return this.delegate.isOutputShutdown();
        }

        @Override
        public InetAddress getInetAddress() {
            return this.delegate.getInetAddress();
        }

        @Override
        public InetAddress getLocalAddress() {
            return this.delegate.getLocalAddress();
        }

        @Override
        public int getPort() {
            return this.delegate.getPort();
        }

        @Override
        public int getLocalPort() {
            return this.delegate.getLocalPort();
        }

        @Override
        public SocketAddress getRemoteSocketAddress() {
            return this.delegate.getRemoteSocketAddress();
        }

        @Override
        public SocketAddress getLocalSocketAddress() {
            return this.delegate.getLocalSocketAddress();
        }

        @Override
        public void setTcpNoDelay(boolean on) throws SocketException {
            this.delegate.setTcpNoDelay(on);
        }

        @Override
        public boolean getTcpNoDelay() throws SocketException {
            return this.delegate.getTcpNoDelay();
        }

        @Override
        public void setSoTimeout(int timeout) throws SocketException {
            this.delegate.setSoTimeout(timeout);
        }

        @Override
        public int getSoTimeout() throws SocketException {
            return this.delegate.getSoTimeout();
        }

        @Override
        public void setKeepAlive(boolean on) throws SocketException {
            this.delegate.setKeepAlive(on);
        }

        @Override
        public boolean getKeepAlive() throws SocketException {
            return this.delegate.getKeepAlive();
        }

        @Override
        public void setReceiveBufferSize(int size) throws SocketException {
            this.delegate.setReceiveBufferSize(size);
        }

        @Override
        public int getReceiveBufferSize() throws SocketException {
            return this.delegate.getReceiveBufferSize();
        }

        @Override
        public void setSendBufferSize(int size) throws SocketException {
            this.delegate.setSendBufferSize(size);
        }

        @Override
        public int getSendBufferSize() throws SocketException {
            return this.delegate.getSendBufferSize();
        }

        @Override
        public void setSoLinger(boolean on, int linger) throws SocketException {
            this.delegate.setSoLinger(on, linger);
        }

        @Override
        public int getSoLinger() throws SocketException {
            return this.delegate.getSoLinger();
        }

        @Override
        public void shutdownInput() throws IOException {
            this.delegate.shutdownInput();
        }

        @Override
        public void shutdownOutput() throws IOException {
            this.delegate.shutdownOutput();
        }

        @Override
        public String toString() {
            return "PreConnectedSocket[" + this.delegate + "]";
        }
    }
}
