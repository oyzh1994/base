package cn.oyzh.mongodb.proxy;

import com.mongodb.MongoClientSettings;
import com.mongodb.connection.SocketSettings;

/**
 * MongoDB 代理接入的门面。
 * <p>
 * <b>为什么需要运行时分派</b>：MongoDB 的 Java 驱动在不同版本线上给了两套互斥的代理入口，
 * 而服务端兼容性又逼着应用同时保留老驱动（MongoDB 2.6~3.4 只有 4.7.2 能连）：
 * <ul>
 *     <li>4.11.0 起有官方 {@code ProxySettings}，只能在 {@code SocketSettings.Builder} 上注入
 *     （{@link MongoNativeProxy}）；</li>
 *     <li>4.11.0 之前没有 {@code ProxySettings}，只能在 {@code MongoClientSettings} 上挂自定义
 *     {@code StreamFactoryFactory}（{@link MongoLegacyProxy} + {@link MongoProxySocketFactory}）；</li>
 *     <li>5.x 删掉了 {@code streamFactoryFactory}，所以老路径在 5.x 上不仅无效、连源码都不能写死。</li>
 * </ul>
 * 判定依据是「运行期是否真的存在 {@code ProxySettings}」而不是版本号，这样装了补丁版驱动
 * 或自定义分支驱动的场景也能自动识别。
 * <p>
 * 用法（典型）：
 * <pre>{@code
 * boolean native = MongoProxySupport.hasNativeProxy();
 * builder.applyToSocketSettings(b -> {
 *     if (native) {
 *         MongoProxySupport.applyNative(b, proxyConfig);
 *     }
 * });
 * if (!native && proxyConfig != null) {
 *     MongoProxySupport.applyLegacy(builder, proxyConfig, host, port, timeout);
 * }
 * }</pre>
 *
 * @author oyzh
 * @since 2026-12-08
 */
public class MongoProxySupport {

    /**
     * 驱动是否自带官方代理能力（探测一次后缓存）
     */
    private static volatile Boolean nativeProxy;

    /**
     * 私有构造，禁止实例化
     */
    private MongoProxySupport() {
    }

    /**
     * 运行期驱动是否有官方代理能力（{@code ProxySettings} 存在与否）
     *
     * @return 结果
     */
    public static boolean hasNativeProxy() {
        Boolean value = nativeProxy;
        if (value == null) {
            try {
                Class.forName("com.mongodb.connection.ProxySettings", false, SocketSettings.class.getClassLoader());
                value = Boolean.TRUE;
            } catch (ClassNotFoundException ex) {
                value = Boolean.FALSE;
            }
            nativeProxy = value;
        }
        return value;
    }

    /**
     * 通过官方 {@code ProxySettings} 注入代理（4.11 及以上驱动）
     *
     * @param socketSettingsBuilder {@code SocketSettings.Builder} 实例
     * @param proxyConfig           代理配置
     */
    public static void applyNative(Object socketSettingsBuilder, MongoProxyConfig proxyConfig) {
        if (proxyConfig != null && proxyConfig.isEnabled()) {
            MongoNativeProxy.apply(socketSettingsBuilder, proxyConfig);
        }
    }

    /**
     * 通过自定义 {@code StreamFactoryFactory} 注入代理（4.11 之前驱动）
     *
     * @param builder     客户端设置
     * @param proxyConfig 代理配置
     * @param host        目标主机
     * @param port        目标端口
     * @param timeoutMs   连接超时
     */
    public static void applyLegacy(MongoClientSettings.Builder builder, MongoProxyConfig proxyConfig,
                                   String host, int port, int timeoutMs) {
        if (proxyConfig != null && proxyConfig.isEnabled()) {
            MongoLegacyProxy.apply(builder, proxyConfig, host, port, timeoutMs);
        }
    }

    /**
     * 按驱动能力自动选择注入方式（官方入口无需额外步骤的场景用这个）
     *
     * @param builder     客户端设置
     * @param proxyConfig 代理配置
     * @param host        目标主机
     * @param port        目标端口
     * @param timeoutMs   连接超时
     */
    public static void apply(MongoClientSettings.Builder builder, MongoProxyConfig proxyConfig,
                             String host, int port, int timeoutMs) {
        if (proxyConfig == null || !proxyConfig.isEnabled()) {
            return;
        }
        if (hasNativeProxy()) {
            builder.applyToSocketSettings(b -> applyNative(b, proxyConfig));
        } else {
            applyLegacy(builder, proxyConfig, host, port, timeoutMs);
        }
    }
}
