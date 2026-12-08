package com.mongodb.internal.connection;

import com.mongodb.connection.ProxySettings;
import org.junit.Test;

import java.io.DataInputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.Locale;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

/**
 * base-mongodb 内联源码确定性 bug 回归测试
 */
public class MongoCoreRegressionTest {

    /**
     * IPv6 目标的 SOCKS5 CONNECT 报文 ATYP 必须为 0x04，不能写成 DOMAIN_NAME(0x03)。
     * 用一个本地假 SOCKS 代理接收握手并读取 CONNECT 请求字节来断言。
     */
    @Test
    public void socksConnectUsesIpv6AddressType() throws Exception {
        final AtomicReference<byte[]> connectRequest = new AtomicReference<>();
        final AtomicReference<Throwable> serverError = new AtomicReference<>();

        try (ServerSocket proxy = new ServerSocket(0)) {
            Thread server = new Thread(() -> {
                try (Socket socket = proxy.accept()) {
                    InputStream in = socket.getInputStream();
                    OutputStream out = socket.getOutputStream();
                    // 读取握手：VER, NMETHODS, METHODS...
                    int ver = in.read();
                    int nMethods = in.read();
                    byte[] methods = new byte[nMethods];
                    readFully(in, methods);
                    assertEquals(0x05, ver);
                    // 回复：VER=5, METHOD=0(NO AUTH)
                    out.write(new byte[]{0x05, 0x00});
                    out.flush();
                    // 读取 CONNECT 请求头：VER CMD RSV ATYP
                    byte[] header = new byte[4];
                    readFully(in, header);
                    assertEquals(0x05, header[0]); // VER
                    assertEquals(0x01, header[1]); // CONNECT
                    connectRequest.set(header);
                    // 回复成功(后续报文不再被读取)，让客户端 sendConnect 完成
                    out.write(new byte[]{0x05, 0x00, 0x00, 0x01, 0, 0, 0, 0, 0, 0});
                    out.flush();
                } catch (Throwable e) {
                    serverError.set(e);
                }
            });
            server.setDaemon(true);
            server.start();

            ProxySettings proxySettings = ProxySettings.builder()
                    .host("127.0.0.1")
                    .port(proxy.getLocalPort())
                    .build();
            SocksSocket socksSocket = new SocksSocket(proxySettings);
            try {
                socksSocket.connect(InetSocketAddress.createUnresolved("2001:db8::1", 27017), 3000);
            } catch (Exception ignored) {
                // 代理仅模拟到 CONNECT 头，后续读 reply 的可能失败与本断言无关
            } finally {
                socksSocket.close();
            }
            server.join(3000);

            if (serverError.get() != null) {
                throw new AssertionError("fake proxy failed", serverError.get());
            }
            byte[] request = connectRequest.get();
            assertTrue("CONNECT 请求未到达代理", request != null);
            assertEquals("IPv6 目标 ATYP 应为 0x04(IP_V6)", 0x04, request[3] & 0xFF);
        }
    }

    @Test
    public void connectionStringParsingIsLocaleIndependent() {
        Locale original = Locale.getDefault();
        try {
            Locale.setDefault(new Locale("tr", "TR"));
            // 土耳其语下 I 会变成无点 ı，未用 Locale.ROOT 时选项键解析会错乱
            assertEquals(Integer.valueOf(3000), new com.mongodb.ConnectionString("mongodb://host:27017/?connectTimeoutMS=3000")
                    .getConnectTimeout());
        } finally {
            Locale.setDefault(original);
        }
    }

    private static void readFully(InputStream in, byte[] target) throws Exception {
        DataInputStream data = new DataInputStream(in);
        data.readFully(target);
    }
}
