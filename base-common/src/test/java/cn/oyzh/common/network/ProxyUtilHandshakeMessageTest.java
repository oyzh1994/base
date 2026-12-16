package cn.oyzh.common.network;

import org.junit.Assert;
import org.junit.Test;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.ServerSocket;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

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
     * IP 字面量必须按 IPv4 地址类型发送（ATYP=0x01），不能当域名让代理做 DNS 解析。
     * 同时验证连接响应（含绑定地址与端口）被完整消费，不会吞掉后续应用数据。
     *
     * @throws Exception 异常
     */
    @Test
    public void encodesIpv4LiteralAsIpv4AddressType() throws Exception {
        List<byte[]> requests = Collections.synchronizedList(new ArrayList<>());
        try (ServerSocket server = new ServerSocket(0)) {
            Thread responder = new Thread(() -> {
                try (Socket client = server.accept()) {
                    InputStream in = client.getInputStream();
                    OutputStream out = client.getOutputStream();
                    readN(in, 4); // 认证方法协商
                    out.write(new byte[]{0x05, 0x00});
                    out.flush();
                    byte[] header = readN(in, 4);
                    byte[] rest;
                    if (header[3] == 0x01) {
                        rest = readN(in, 4 + 2);
                    } else if (header[3] == 0x03) {
                        int len = in.read();
                        rest = readN(in, len + 2);
                    } else {
                        rest = readN(in, 16 + 2);
                    }
                    byte[] all = new byte[4 + rest.length];
                    System.arraycopy(header, 0, all, 0, 4);
                    System.arraycopy(rest, 0, all, 4, rest.length);
                    requests.add(all);
                    out.write(new byte[]{0x05, 0x00, 0x00, 0x01, 127, 0, 0, 1, 0, 80});
                    out.flush();
                    // 握手响应之后紧跟应用数据，验证响应地址/端口已读干净
                    out.write('Z');
                    out.flush();
                } catch (IOException ignored) {
                }
            });
            responder.setDaemon(true);
            responder.start();
            try (Socket socket = new Socket("127.0.0.1", server.getLocalPort())) {
                socket.setSoTimeout(3000);
                ProxyUtil.socks5Handshake(socket, "10.20.30.40", 3306, null, null);
                responder.join(2000);
                Assert.assertEquals("应收到一次 CONNECT 请求", 1, requests.size());
                byte[] request = requests.get(0);
                Assert.assertEquals("IP 字面量应使用 IPv4 地址类型", (byte) 0x01, request[3]);
                Assert.assertArrayEquals("地址字节应为 10.20.30.40",
                        new byte[]{10, 20, 30, 40},
                        new byte[]{request[4], request[5], request[6], request[7]});
                Assert.assertEquals("端口高字节", (byte) 0x0C, request[8]);
                Assert.assertEquals("端口低字节", (byte) 0xEA, request[9]);
                Assert.assertEquals("握手响应后的首个应用字节不应被吞掉", (byte) 'Z',
                        (byte) socket.getInputStream().read());
            }
        }
    }

    /**
     * 握手响应被 TCP 分包时必须完整读取（旧实现单次 read 会误判并残留响应字节）。
     *
     * @throws Exception 异常
     */
    @Test
    public void handlesFragmentedRepliesAndDomainTarget() throws Exception {
        try (ServerSocket server = new ServerSocket(0)) {
            Thread responder = new Thread(() -> {
                try (Socket client = server.accept()) {
                    InputStream in = client.getInputStream();
                    OutputStream out = client.getOutputStream();
                    readN(in, 4);
                    // 响应分包：先 1 字节，再 1 字节
                    out.write(0x05);
                    out.flush();
                    sleepQuietly(30);
                    out.write(0x00);
                    out.flush();
                    byte[] header = readN(in, 4);
                    Assert.assertEquals("域名目标应使用 ATYP=0x03", (byte) 0x03, header[3]);
                    int len = in.read();
                    byte[] domain = readN(in, len);
                    Assert.assertEquals("target.example",
                            new String(domain, StandardCharsets.UTF_8));
                    readN(in, 2); // port
                    // 连接响应也分包：头、类型、域名长度、域名、端口分别写入
                    out.write(0x05);
                    out.flush();
                    sleepQuietly(20);
                    out.write(new byte[]{0x00, 0x00});
                    out.flush();
                    sleepQuietly(20);
                    out.write(0x03);
                    out.flush();
                    byte[] bindDomain = "bind.example".getBytes(StandardCharsets.UTF_8);
                    out.write(bindDomain.length);
                    out.flush();
                    sleepQuietly(20);
                    out.write(bindDomain);
                    out.flush();
                    sleepQuietly(20);
                    out.write(new byte[]{0x00, 0x50});
                    out.flush();
                    out.write('Y');
                    out.flush();
                } catch (Exception ignored) {
                }
            });
            responder.setDaemon(true);
            responder.start();
            try (Socket socket = new Socket("127.0.0.1", server.getLocalPort())) {
                socket.setSoTimeout(3000);
                ProxyUtil.socks5Handshake(socket, "target.example", 27017, null, null);
                Assert.assertEquals("分包握手响应后应用字节应完整可读", (byte) 'Y',
                        (byte) socket.getInputStream().read());
            }
        }
    }

    private static byte[] readN(InputStream input, int length) throws IOException {
        byte[] buffer = new byte[length];
        int readTotal = 0;
        while (readTotal < length) {
            int read = input.read(buffer, readTotal, length - readTotal);
            if (read < 0) {
                throw new IOException("EOF after " + readTotal + " bytes");
            }
            readTotal += read;
        }
        return buffer;
    }

    private static void sleepQuietly(long millis) {
        try {
            Thread.sleep(millis);
        } catch (InterruptedException ex) {
            Thread.currentThread().interrupt();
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
