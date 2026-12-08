package cn.oyzh.mongodb.proxy;

import org.junit.Test;

import java.io.IOException;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.net.ServerSocket;
import java.net.Socket;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;

/**
 * 老驱动代理路径（自定义 SocketFactory）的回归测试。
 * <p>
 * 用本地假 SOCKS5 代理断言两件事：建连真的经代理（代理侧记录到目标地址与凭据），
 * 以及返回的 socket 能吞掉驱动的二次 connect。
 *
 * @author oyzh
 * @since 2026-12-08
 */
public class MongoProxySocketFactoryTest {

    /**
     * 无认证 socks5：建连后代理侧应记录到目标地址
     */
    @Test
    public void routesThroughSocks5WithoutAuth() throws Exception {
        try (FakeSocks5Server proxy = new FakeSocks5Server(null, null)) {
            MongoProxyConfig config = MongoProxyConfig.of("127.0.0.1", proxy.port(), MongoProxyConfig.PROTOCOL_SOCKS5);
            MongoProxySocketFactory factory = new MongoProxySocketFactory(config, "127.0.0.1", 27017, 3000);
            Socket socket = factory.createSocket();
            try {
                assertTrue("socket 应处于已连接状态", socket.isConnected());
                assertEquals("127.0.0.1:27017", proxy.target());
                assertNull("未启用认证时不该下发凭据", proxy.credential());
            } finally {
                socket.close();
            }
        }
    }

    /**
     * 密码认证：代理侧应收到完整凭据
     */
    @Test
    public void sendsCredentialsWhenPasswordAuth() throws Exception {
        try (FakeSocks5Server proxy = new FakeSocks5Server("user", "pass")) {
            MongoProxyConfig config = MongoProxyConfig.of("127.0.0.1", proxy.port(), MongoProxyConfig.PROTOCOL_SOCKS5);
            config.setAuthType(MongoProxyConfig.AUTH_PASSWORD);
            config.setUser("user");
            config.setPassword("pass");
            MongoProxySocketFactory factory = new MongoProxySocketFactory(config, "10.0.0.8", 27018, 3000);
            Socket socket = factory.createSocket();
            try {
                assertEquals("user:pass", proxy.credential());
                assertEquals("10.0.0.8:27018", proxy.target());
            } finally {
                socket.close();
            }
        }
    }

    /**
     * 凭据错误必须建连失败，否则说明流量没走代理（退化成直连）
     */
    @Test
    public void failsWhenProxyRejectsCredentials() throws Exception {
        try (FakeSocks5Server proxy = new FakeSocks5Server("user", "pass")) {
            MongoProxyConfig config = MongoProxyConfig.of("127.0.0.1", proxy.port(), MongoProxyConfig.PROTOCOL_SOCKS5);
            config.setAuthType(MongoProxyConfig.AUTH_PASSWORD);
            config.setUser("user");
            config.setPassword("wrong");
            MongoProxySocketFactory factory = new MongoProxySocketFactory(config, "127.0.0.1", 27017, 3000);
            assertThrows(IOException.class, factory::createSocket);
        }
    }

    /**
     * 代理未启用时直连目标
     */
    @Test
    public void connectsDirectlyWhenProxyDisabled() throws Exception {
        try (ServerSocket target = new ServerSocket(0, 1, InetAddress.getLoopbackAddress())) {
            MongoProxySocketFactory factory = new MongoProxySocketFactory(null,
                    InetAddress.getLoopbackAddress().getHostAddress(), target.getLocalPort(), 3000);
            try (Socket socket = factory.createSocket()) {
                assertTrue(socket.isConnected());
                assertNotNull(socket.getRemoteSocketAddress());
                assertEquals(target.getLocalPort(), socket.getPort());
            }
        }
    }

    /**
     * 已建连的 socket 必须吞掉驱动的二次 connect，否则会抛 Already connected
     */
    @Test
    public void ignoresSecondConnect() throws Exception {
        try (FakeSocks5Server proxy = new FakeSocks5Server(null, null)) {
            MongoProxyConfig config = MongoProxyConfig.of("127.0.0.1", proxy.port(), MongoProxyConfig.PROTOCOL_SOCKS5);
            MongoProxySocketFactory factory = new MongoProxySocketFactory(config, "127.0.0.1", 27017, 3000);
            try (Socket socket = factory.createSocket()) {
                // 驱动会在拿到 socket 后再 connect 一次，这里不能抛异常
                socket.connect(new InetSocketAddress("127.0.0.1", 1), 100);
                assertTrue(socket.isConnected());
            }
        }
    }
}
