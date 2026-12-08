package cn.oyzh.mongodb.proxy;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.InetAddress;
import java.net.ServerSocket;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.atomic.AtomicReference;

/**
 * 测试用的最小 SOCKS5 代理。
 * <p>
 * 只实现代理侧需要的那部分协议：方法协商、可选的用户名密码认证、CONNECT（域名/IPv4/IPv6）。
 * 记录收到的认证信息与目标地址，供测试断言「流量确实经过了代理」。
 *
 * @author oyzh
 * @since 2026-12-08
 */
final class FakeSocks5Server implements AutoCloseable {

    private final ServerSocket server;

    private final String user;

    private final String password;

    private final AtomicReference<String> target = new AtomicReference<>();

    private final AtomicReference<String> credential = new AtomicReference<>();

    FakeSocks5Server(String user, String password) throws IOException {
        this.user = user;
        this.password = password;
        this.server = new ServerSocket(0, 4, InetAddress.getLoopbackAddress());
        Thread thread = new Thread(this::serve, "fake-socks5");
        thread.setDaemon(true);
        thread.start();
    }

    int port() {
        return this.server.getLocalPort();
    }

    /**
     * 收到的 CONNECT 目标（host:port）
     *
     * @return 目标，未收到时为 null
     */
    String target() {
        return this.target.get();
    }

    /**
     * 收到的认证信息（user:password）
     *
     * @return 认证信息，未收到时为 null
     */
    String credential() {
        return this.credential.get();
    }

    private void serve() {
        while (!this.server.isClosed()) {
            try (Socket socket = this.server.accept()) {
                this.handle(socket);
            } catch (IOException ignored) {
                // 关闭时 accept 会抛异常，忽略
            }
        }
    }

    private void handle(Socket socket) throws IOException {
        InputStream input = socket.getInputStream();
        OutputStream output = socket.getOutputStream();
        int version = input.read();
        int methodCount = input.read();
        if (version != 5 || methodCount <= 0) {
            return;
        }
        byte[] methods = input.readNBytes(methodCount);
        boolean needAuth = this.user != null;
        boolean supported = false;
        for (byte method : methods) {
            if (method == (needAuth ? 0x02 : 0x00)) {
                supported = true;
                break;
            }
        }
        if (!supported) {
            output.write(new byte[]{0x05, (byte) 0xFF});
            output.flush();
            return;
        }
        output.write(new byte[]{0x05, (byte) (needAuth ? 0x02 : 0x00)});
        output.flush();
        if (needAuth && !this.authenticate(input, output)) {
            return;
        }
        String host = this.readTarget(input);
        if (host == null) {
            return;
        }
        int port = (input.read() << 8) | input.read();
        this.target.set(host + ":" + port);
        output.write(new byte[]{0x05, 0x00, 0x00, 0x01, 0, 0, 0, 0, 0, 0});
        output.flush();
        // 保持连接，模拟隧道已建立
        socket.setSoTimeout(2000);
        try {
            while (input.read() >= 0) {
                // 丢弃客户端数据
            }
        } catch (IOException ignored) {
            // 超时或客户端关闭
        }
    }

    private boolean authenticate(InputStream input, OutputStream output) throws IOException {
        int version = input.read();
        int userLength = input.read();
        String username = new String(input.readNBytes(userLength), StandardCharsets.UTF_8);
        int passLength = input.read();
        String password = new String(input.readNBytes(passLength), StandardCharsets.UTF_8);
        this.credential.set(username + ":" + password);
        boolean ok = version == 0x01 && this.user.equals(username) && this.password.equals(password);
        output.write(new byte[]{0x01, (byte) (ok ? 0x00 : 0x01)});
        output.flush();
        return ok;
    }

    private String readTarget(InputStream input) throws IOException {
        int version = input.read();
        int command = input.read();
        int reserve = input.read();
        int addressType = input.read();
        if (version != 5 || command != 0x01 || addressType == -1) {
            return null;
        }
        return switch (addressType) {
            case 0x01 -> InetAddress.getByAddress(input.readNBytes(4)).getHostAddress();
            case 0x03 -> new String(input.readNBytes(input.read()), StandardCharsets.UTF_8);
            case 0x04 -> InetAddress.getByAddress(input.readNBytes(16)).getHostAddress();
            default -> null;
        };
    }

    @Override
    public void close() throws IOException {
        this.server.close();
    }
}
