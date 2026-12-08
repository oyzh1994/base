package cn.oyzh.common.network;

import org.junit.Assert;
import org.junit.Test;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;

/**
 * SOCKS5 握手失败消息的语言约束。
 *
 * <p>base-common 没有 i18n 资源，异常消息会被上层直接抛到界面上（例如 MongoDB 老驱动
 * 的自定义 socket、各协议的代理连接），所以消息必须是英文；中文只能出现在注释里。
 * 这里用一个本地假代理触发两条失败分支，断言消息全 ASCII 且能认出失败类型。</p>
 *
 * @author oyzh
 * @since 2026-12-08
 */
public class ProxyUtilHandshakeMessageTest {

    /**
     * 代理回不认识的协议版本：消息应点明是 SOCKS5 握手失败
     *
     * @throws Exception 异常
     */
    @Test
    public void reportsUnsupportedVersionInEnglish() throws Exception {
        IOException ex = this.handshakeFails(new byte[]{0x04, 0x00});
        this.assertEnglish(ex.getMessage());
        Assert.assertTrue(ex.getMessage(), ex.getMessage().startsWith("SOCKS5"));
    }

    /**
     * 代理要求用户名密码认证但我们发错了：消息应点明认证失败
     *
     * @throws Exception 异常
     */
    @Test
    public void reportsAuthenticationFailureInEnglish() throws Exception {
        IOException ex = this.handshakeFails(new byte[]{0x05, 0x02}, new byte[]{0x01, 0x01});
        this.assertEnglish(ex.getMessage());
        Assert.assertTrue(ex.getMessage(), ex.getMessage().contains("authentication failed"));
    }

    /**
     * 起一个只会按脚本回包的假代理，触发握手失败。
     *
     * <p>交互节奏固定为「读一次请求、写一次回复」，与真实握手一致：先认证方法协商，
     * 需要认证时再走一次用户名密码子协商。</p>
     *
     * @param replies 依次回给客户端的字节
     * @return 客户端抛出的异常
     * @throws Exception 异常
     */
    private IOException handshakeFails(byte[]... replies) throws Exception {
        try (ServerSocket server = new ServerSocket(0)) {
            Thread responder = new Thread(() -> {
                try (Socket client = server.accept()) {
                    for (byte[] reply : replies) {
                        client.getInputStream().read(new byte[1024]);
                        client.getOutputStream().write(reply);
                        client.getOutputStream().flush();
                    }
                } catch (IOException ignored) {
                }
            });
            responder.setDaemon(true);
            responder.start();

            Socket socket = new Socket("127.0.0.1", server.getLocalPort());
            try {
                ProxyUtil.socks5Handshake(socket, "target", 27017, "user", "pass");
                throw new AssertionError("握手应当失败");
            } catch (IOException ex) {
                return ex;
            } finally {
                socket.close();
                responder.interrupt();
            }
        }
    }

    /**
     * 断言消息是可读的 ASCII：不含中文，也没有控制字符
     *
     * @param message 消息
     */
    private void assertEnglish(String message) {
        Assert.assertNotNull("异常应当带消息", message);
        for (char c : message.toCharArray()) {
            Assert.assertTrue("异常消息不应含非 ASCII 字符: " + message,
                    c >= 0x20 && c < 0x7F);
        }
    }
}
