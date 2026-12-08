package cn.oyzh.common.network;

import cn.oyzh.common.util.StringUtil;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.net.Proxy;
import java.net.ProxySelector;
import java.net.Socket;
import java.net.SocketAddress;
import java.net.URI;
import java.nio.channels.SocketChannel;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Base64;
import java.util.List;

/**
 * 代理工具类，提供 SOCKS5 协议握手及 HTTP/SOCKS 代理选择器创建能力
 *
 * @author oyzh
 * @since 2025-09-05
 */
public class ProxyUtil {
    /**
     * 私有构造，禁止实例化
     */
    private ProxyUtil() {
    }

    /**
     * 实现SOCKS5协议握手（包括认证）
     *
     * @param proxySocket   代理连接
     * @param targetHost    目标主机
     * @param targetPort    目标端口
     * @param proxyUser     代理用户
     * @param proxyPassword 代理密码
     * @throws IOException IO异常
     */
    public static void socks5Handshake(Socket proxySocket,
                                       String targetHost,
                                       int targetPort,
                                       String proxyUser,
                                       String proxyPassword
    ) throws IOException {
        // if (StringUtil.isAnyBlank(targetHost, proxyUser, proxyPassword)) {
        //     return;
        // }
        if (proxyUser == null) {
            proxyUser = "";
        }
        if (proxyPassword == null) {
            proxyPassword = "";
        }
        byte[] buffer = new byte[1024];
        int len;

        // 步骤1：发送认证方法协商
        // 格式：[版本(0x05)][方法数][方法列表(0x00=无认证, 0x02=密码认证)]
        buffer[0] = 0x05;
        buffer[1] = 0x02; // 支持2种方法
        buffer[2] = 0x00; // 无认证
        buffer[3] = 0x02; // 密码认证
        proxySocket.getOutputStream().write(buffer, 0, 4);

        // 步骤2：接收代理选择的认证方法
        len = proxySocket.getInputStream().read(buffer);
        if (len < 2 || buffer[0] != 0x05) {
            throw new IOException("SOCKS5 handshake failed: unexpected protocol version");
        }

        // 步骤3：如果需要密码认证，发送用户名密码
        if (buffer[1] == 0x02) {
            // 认证格式：[版本(0x01)][用户名长度][用户名][密码长度][密码]
            byte[] userBytes = proxyUser.getBytes(StandardCharsets.UTF_8);
            byte[] passBytes = proxyPassword.getBytes(StandardCharsets.UTF_8);
            int authLen = 1 + 1 + userBytes.length + 1 + passBytes.length;
            buffer[0] = 0x01;
            buffer[1] = (byte) userBytes.length;
            System.arraycopy(userBytes, 0, buffer, 2, userBytes.length);
            buffer[2 + userBytes.length] = (byte) passBytes.length;
            System.arraycopy(passBytes, 0, buffer, 3 + userBytes.length, passBytes.length);
            proxySocket.getOutputStream().write(buffer, 0, authLen);

            // 验证认证结果
            len = proxySocket.getInputStream().read(buffer);
            if (len < 2 || buffer[0] != 0x01 || buffer[1] != 0x00) {
                throw new IOException("SOCKS5 proxy authentication failed");
            }
        } else if (buffer[1] != 0x00) {
            // 不支持的认证方法
            throw new IOException("SOCKS5 proxy selected an unsupported authentication method: "
                    + (buffer[1] & 0xFF));
        }

        // 步骤4：发送连接请求（目标主机和端口）
        // 格式：[版本(0x05)][命令(0x01=CONNECT)][保留位(0x00)][地址类型][地址][端口]
        byte[] hostBytes = targetHost.getBytes(StandardCharsets.UTF_8);
        int reqLen = 4 + 1 + hostBytes.length + 2; // 固定头(4) + 域名长度(1) + 域名 + 端口(2)
        buffer[0] = 0x05;
        buffer[1] = 0x01; // CONNECT命令
        buffer[2] = 0x00; // 保留位
        buffer[3] = 0x03; // 地址类型：域名
        buffer[4] = (byte) hostBytes.length; // 域名长度
        System.arraycopy(hostBytes, 0, buffer, 5, hostBytes.length);
        // 端口（大端序）
        buffer[5 + hostBytes.length] = (byte) (targetPort >> 8);
        buffer[6 + hostBytes.length] = (byte) (targetPort & 0xFF);
        proxySocket.getOutputStream().write(buffer, 0, reqLen);

        // 步骤5：验证连接响应
        len = proxySocket.getInputStream().read(buffer);
        if (len < 3 || buffer[1] != 0x00) {
            int replyCode = len < 2 ? -1 : (buffer[1] & 0xFF);
            throw new IOException("SOCKS5 proxy failed to connect the target server, reply code: " + replyCode);
        }
    }

    /**
     * 执行SOCKS5协议握手（包括认证）
     *
     * @param sock          连接通道
     * @param addr          目标地址
     * @param proxyUser     代理用户
     * @param proxyPassword 代理密码
     * @throws IOException 异常
     */
    public static void socks5Handshake(SocketChannel sock,
                                       InetSocketAddress addr,
                                       String proxyUser,
                                       String proxyPassword) throws IOException {
        SocksPerformHandler socksPerformHandler = new SocksPerformHandler();
        socksPerformHandler.setProxyUsername(proxyUser);
        socksPerformHandler.setProxyPassword(proxyPassword);
        socksPerformHandler.performSocksHandshake(sock, addr);
    }

    /**
     * 建立到目标地址的连接，需要代理时先完成代理握手。
     * <p>
     * 这是「给第三方库注入自建 Socket」场景的通用入口（例如 MongoDB 老驱动的
     * {@code StreamFactoryFactory}）：由调用方在需要接管建连时调用，协议细节不外泄。
     *
     * @param proxyHost     代理主机，为空表示直连
     * @param proxyPort     代理端口
     * @param proxyProtocol 代理协议：http / socks / socks4 / socks5
     * @param proxyUser     代理用户，无认证传 null
     * @param proxyPassword 代理密码，无认证传 null
     * @param targetHost    目标主机
     * @param targetPort    目标端口
     * @param timeout       连接超时（毫秒）
     * @return 已建连（并完成代理握手）的 socket
     * @throws IOException 异常
     */
    public static Socket createSocket(String proxyHost, int proxyPort, String proxyProtocol,
                                      String proxyUser, String proxyPassword,
                                      String targetHost, int targetPort, int timeout) throws IOException {
        Socket socket = new Socket();
        try {
            socket.setKeepAlive(true);
            socket.setTcpNoDelay(true);
            boolean useProxy = StringUtil.isNotBlank(proxyHost) && proxyPort > 0
                    && StringUtil.isNotBlank(proxyProtocol) && !"none".equalsIgnoreCase(proxyProtocol);
            if (!useProxy) {
                socket.connect(new InetSocketAddress(targetHost, targetPort), timeout);
                return socket;
            }
            socket.connect(new InetSocketAddress(proxyHost, proxyPort), timeout);
            if ("http".equalsIgnoreCase(proxyProtocol)) {
                httpConnect(socket, proxyUser, proxyPassword, targetHost, targetPort);
            } else if (StringUtil.equalsAnyIgnoreCase(proxyProtocol, "socks", "socks4", "socks5")) {
                socks5Handshake(socket, targetHost, targetPort, proxyUser, proxyPassword);
            } else {
                throw new IOException("Unsupported proxy protocol: " + proxyProtocol);
            }
            return socket;
        } catch (IOException | RuntimeException ex) {
            try {
                socket.close();
            } catch (IOException ignored) {
            }
            throw ex;
        }
    }

    /**
     * 执行 HTTP CONNECT 隧道建立
     *
     * @param socket        已连接到代理的 socket
     * @param proxyUser     代理用户
     * @param proxyPassword 代理密码
     * @param targetHost    目标主机
     * @param targetPort    目标端口
     * @throws IOException 异常
     */
    private static void httpConnect(Socket socket, String proxyUser, String proxyPassword,
                                    String targetHost, int targetPort) throws IOException {
        InputStream input = socket.getInputStream();
        OutputStream output = socket.getOutputStream();
        String authority = formatAuthority(targetHost, targetPort);
        StringBuilder request = new StringBuilder()
                .append("CONNECT ").append(authority).append(" HTTP/1.1\r\n")
                .append("Host: ").append(authority).append("\r\n")
                .append("Proxy-Connection: keep-alive\r\n");
        if (StringUtil.isNotBlank(proxyUser)) {
            String user = proxyUser;
            String password = proxyPassword == null ? "" : proxyPassword;
            String credential = Base64.getEncoder().encodeToString((user + ":" + password).getBytes(StandardCharsets.UTF_8));
            request.append("Proxy-Authorization: Basic ").append(credential).append("\r\n");
        }
        request.append("\r\n");
        output.write(request.toString().getBytes(StandardCharsets.US_ASCII));
        output.flush();

        String statusLine = readAsciiLine(input);
        if (statusLine == null) {
            throw new IOException("HTTP proxy closed before CONNECT response");
        }
        String[] statusParts = statusLine.split("\\s+", 3);
        if (statusParts.length < 2 || !statusParts[0].startsWith("HTTP/")) {
            throw new IOException("Invalid HTTP proxy response: " + statusLine);
        }
        int status;
        try {
            status = Integer.parseInt(statusParts[1]);
        } catch (NumberFormatException ex) {
            throw new IOException("Invalid HTTP proxy status: " + statusLine, ex);
        }
        String header;
        while ((header = readAsciiLine(input)) != null && !header.isEmpty()) {
        }
        if (header == null) {
            throw new IOException("HTTP proxy closed before CONNECT headers ended");
        }
        if (status < 200 || status >= 300) {
            throw new IOException("HTTP proxy CONNECT failed: " + statusLine);
        }
    }

    /**
     * 读取一行 ASCII（以 CRLF 结束）
     *
     * @param input 输入流
     * @return 行内容，流结束且没有内容时返回 null
     * @throws IOException 异常
     */
    private static String readAsciiLine(InputStream input) throws IOException {
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        int previous = -1;
        while (true) {
            int current = input.read();
            if (current < 0) {
                if (output.size() == 0) {
                    return null;
                }
                break;
            }
            if (previous == '\r' && current == '\n') {
                byte[] bytes = output.toByteArray();
                return new String(bytes, 0, bytes.length - 1, StandardCharsets.US_ASCII);
            }
            output.write(current);
            previous = current;
            if (output.size() > 16 * 1024) {
                throw new IOException("HTTP proxy response line is too long");
            }
        }
        return output.toString(StandardCharsets.US_ASCII);
    }

    /**
     * 格式化 CONNECT 的 authority（IPv6 需要加方括号）
     *
     * @param host 主机
     * @param port 端口
     * @return 结果
     */
    private static String formatAuthority(String host, int port) {
        if (host.indexOf(':') >= 0 && !host.startsWith("[")) {
            return "[" + host + "]:" + port;
        }
        return host + ":" + port;
    }

    /**
     * 是否需要代理
     *
     * @param proxy 代理对象
     * @return 结果
     */
    public static boolean isNeedProxy(Proxy proxy) {
        return proxy != null && proxy.type() != Proxy.Type.DIRECT;
    }

    /**
     * 创建HTTP代理的ProxySelector
     *
     * @param host 地址
     * @param port 端口
     * @return ProxySelector
     */
    public static ProxySelector createHttpProxySelector(String host, int port) {
        return new ProxySelector() {
            private final List<Proxy> proxies = new ArrayList<>();

            {
                proxies.add(new Proxy(Proxy.Type.HTTP, new InetSocketAddress(host, port)));
            }

            @Override
            public List<Proxy> select(URI uri) {
                return proxies;
            }

            @Override
            public void connectFailed(URI uri, SocketAddress sa, IOException ioe) {
                System.err.println("HTTP proxy connection failed: " + sa + ", URI: " + uri);
                throw new RuntimeException("HTTP proxy connection failed: " + sa + ", URI: " + uri);
            }
        };
    }

    /**
     * 创建SOCKS代理的ProxySelector
     *
     * @param host 地址
     * @param port 端口
     * @return ProxySelector
     */
    public static ProxySelector createSocksProxySelector(String host, int port) {
        return new ProxySelector() {
            private final List<Proxy> proxies = new ArrayList<>();

            {
                proxies.add(new Proxy(Proxy.Type.SOCKS, new InetSocketAddress(host, port)));
            }

            @Override
            public List<Proxy> select(URI uri) {
                return proxies;
            }

            @Override
            public void connectFailed(URI uri, SocketAddress sa, IOException ioe) {
                System.err.println("SOCKS proxy connection failed: " + sa + ", URI: " + uri);
                throw new RuntimeException("SOCKS proxy connection failed: " + sa + ", URI: " + uri);
            }
        };
    }
}
