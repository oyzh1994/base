package cn.oyzh.mongodb.proxy;

/**
 * 老驱动无法在 TLS 连接上叠加代理时抛出。
 * <p>
 * 4.11 之前的驱动只有在 {@code StreamFactoryFactory} 这一层才能接管建连，但驱动走到 SSL 分支时
 * 会用 {@code SslSettings} 里的 SocketFactory 顶掉外部传入的工厂，代理因此失效。这里明确抛异常，
 * 由调用方翻译成用户可读的提示（推荐换 4.11 及以上驱动）。
 *
 * @author oyzh
 * @since 2026-12-08
 */
public class MongoProxyTlsUnsupportedException extends IllegalStateException {

    /**
     * 官方 {@code ProxySettings} 出现的最低驱动版本
     */
    public static final String MIN_NATIVE_VERSION = "4.11.0";

    public MongoProxyTlsUnsupportedException() {
        super("MongoDB driver " + MIN_NATIVE_VERSION + " or later is required to combine a proxy with TLS");
    }

    /**
     * 支持「TLS + 代理」的最低驱动版本
     *
     * @return 版本号
     */
    public String minDriverVersion() {
        return MIN_NATIVE_VERSION;
    }
}
