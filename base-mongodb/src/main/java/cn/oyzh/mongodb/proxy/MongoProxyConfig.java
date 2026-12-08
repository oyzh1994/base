package cn.oyzh.mongodb.proxy;

import cn.oyzh.common.util.StringUtil;

import java.io.Serializable;

/**
 * MongoDB 连接使用的代理配置。
 * <p>
 * 刻意保持中立：不继承任何 SSH/UI 模块的配置类，这样 base-mongodb 既能被桌面端复用，
 * 也能被纯服务端场景复用。调用方（如 easyshell 的 {@code ShellProxyConfig}）自行映射过来。
 *
 * @author oyzh
 * @since 2026-12-08
 */
public class MongoProxyConfig implements Serializable {

    /**
     * 代理协议：HTTP（CONNECT 隧道）
     */
    public static final String PROTOCOL_HTTP = "http";

    /**
     * 代理协议：SOCKS（按 SOCKS5 处理）
     */
    public static final String PROTOCOL_SOCKS = "socks";

    /**
     * 代理协议：SOCKS4
     */
    public static final String PROTOCOL_SOCKS4 = "socks4";

    /**
     * 代理协议：SOCKS5
     */
    public static final String PROTOCOL_SOCKS5 = "socks5";

    /**
     * 认证方式：用户名密码
     */
    public static final String AUTH_PASSWORD = "password";

    /**
     * 代理主机
     */
    private String host;

    /**
     * 代理端口
     */
    private int port;

    /**
     * 代理协议
     */
    private String protocol;

    /**
     * 认证方式
     */
    private String authType;

    /**
     * 代理用户
     */
    private String user;

    /**
     * 代理密码
     */
    private String password;

    /**
     * 构造代理配置
     *
     * @param host     代理主机
     * @param port     代理端口
     * @param protocol 代理协议
     * @return 配置
     */
    public static MongoProxyConfig of(String host, int port, String protocol) {
        MongoProxyConfig config = new MongoProxyConfig();
        config.setHost(host);
        config.setPort(port);
        config.setProtocol(protocol);
        return config;
    }

    /**
     * 是否http代理
     *
     * @return 结果
     */
    public boolean isHttpProxy() {
        return PROTOCOL_HTTP.equalsIgnoreCase(this.protocol);
    }

    /**
     * 是否socks代理，包含socks、socks4、socks5
     *
     * @return 结果
     */
    public boolean isSocksProxy() {
        return StringUtil.equalsAnyIgnoreCase(this.protocol, PROTOCOL_SOCKS, PROTOCOL_SOCKS4, PROTOCOL_SOCKS5);
    }

    /**
     * 是否密码认证
     *
     * @return 结果
     */
    public boolean isPasswordAuth() {
        return AUTH_PASSWORD.equalsIgnoreCase(this.authType);
    }

    /**
     * 是否可用的代理（主机与协议都齐全）
     *
     * @return 结果
     */
    public boolean isEnabled() {
        return StringUtil.isNotBlank(this.host) && this.port > 0
                && (this.isHttpProxy() || this.isSocksProxy());
    }

    /**
     * 需要下发给代理的用户名（未启用密码认证时为 null）
     *
     * @return 结果
     */
    public String authUser() {
        if (this.isPasswordAuth() && StringUtil.isNotBlank(this.user)) {
            return this.user;
        }
        return null;
    }

    /**
     * 需要下发给代理的密码（未启用密码认证时为 null）
     *
     * @return 结果
     */
    public String authPassword() {
        if (this.isPasswordAuth() && StringUtil.isNotBlank(this.password)) {
            return this.password;
        }
        return null;
    }

    public String getHost() {
        return host;
    }

    public void setHost(String host) {
        this.host = host;
    }

    public int getPort() {
        return port;
    }

    public void setPort(int port) {
        this.port = port;
    }

    public String getProtocol() {
        return protocol;
    }

    public void setProtocol(String protocol) {
        this.protocol = protocol;
    }

    public String getAuthType() {
        return authType;
    }

    public void setAuthType(String authType) {
        this.authType = authType;
    }

    public String getUser() {
        return user;
    }

    public void setUser(String user) {
        this.user = user;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }
}
