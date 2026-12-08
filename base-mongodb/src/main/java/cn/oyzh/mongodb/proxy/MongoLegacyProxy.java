package cn.oyzh.mongodb.proxy;

import com.mongodb.MongoClientSettings;

import javax.net.SocketFactory;
import java.lang.reflect.Constructor;
import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;

/**
 * 4.11 之前驱动的代理接入。
 * <p>
 * 这些驱动没有 {@code ProxySettings}，只能在 {@code MongoClientSettings} 上挂一个自定义
 * {@code StreamFactoryFactory}，用自建的（走代理的）{@link SocketFactory} 生成 socket。
 * <p>
 * <b>为什么整段反射</b>：{@code streamFactoryFactory} 与 {@code SocketStreamFactory} 在 5.x 里被删掉了，
 * 若直接写编译期调用，模块就没法在 5.x 目标下编译（哪怕运行期根本走不到这条分支）。
 * 所以类名与方法全部用字符串取，只有在「驱动确实没有 {@code ProxySettings}」时才会真的执行。
 * <p>
 * <b>适用边界</b>：仅支持未启用 TLS 的连接。驱动在 SSL 场景会用
 * {@code SslSettings#getSslContext()} 里的 SocketFactory 顶掉这里传入的工厂，代理会被绕过；
 * 此时抛 {@link MongoProxyTlsUnsupportedException}，由调用方提示换 4.11 及以上驱动。
 *
 * @author oyzh
 * @since 2026-12-08
 */
public class MongoLegacyProxy {

    /**
     * 私有构造，禁止实例化
     */
    private MongoLegacyProxy() {
    }

    /**
     * 挂上代理
     *
     * @param builder     客户端设置
     * @param proxyConfig 代理配置
     * @param host        目标主机
     * @param port        目标端口
     * @param timeoutMs   连接超时
     */
    public static void apply(MongoClientSettings.Builder builder, MongoProxyConfig proxyConfig,
                             String host, int port, int timeoutMs) {
        try {
            ClassLoader loader = builder.getClass().getClassLoader();
            Class<?> factoryFactoryType = Class.forName("com.mongodb.connection.StreamFactoryFactory", false, loader);
            Class<?> sslSettingsType = Class.forName("com.mongodb.connection.SslSettings", false, loader);
            SocketFactory socketFactory = new MongoProxySocketFactory(proxyConfig, host, port, timeoutMs);
            Object factoryFactory = Proxy.newProxyInstance(loader, new Class<?>[]{factoryFactoryType},
                    new StreamFactoryHandler(loader, sslSettingsType, socketFactory));
            Method method = builder.getClass().getMethod("streamFactoryFactory", factoryFactoryType);
            method.invoke(builder, factoryFactory);
        } catch (ReflectiveOperationException ex) {
            throw new IllegalStateException("MongoDB proxy stream factory init failed: " + ex, ex);
        }
    }

    /**
     * 生成 StreamFactory 的处理器：等价于
     * {@code (socketSettings, sslSettings) -> new SocketStreamFactory(socketSettings, sslSettings, socketFactory)}
     */
    private record StreamFactoryHandler(ClassLoader loader, Class<?> sslSettingsType,
                                        SocketFactory socketFactory) implements InvocationHandler {

        @Override
        public Object invoke(Object proxy, Method method, Object[] args) throws Throwable {
            switch (method.getName()) {
                case "create" -> {
                    Object socketSettings = args[0];
                    Object sslSettings = args[1];
                    boolean sslEnabled = (boolean) this.sslSettingsType.getMethod("isEnabled").invoke(sslSettings);
                    if (sslEnabled) {
                        // 驱动的 SSL 分支会用 sslContext 的 SocketFactory 顶掉这里传入的工厂，代理拿不到
                        throw new MongoProxyTlsUnsupportedException();
                    }
                    Class<?> socketSettingsType = Class.forName("com.mongodb.connection.SocketSettings",
                            false, this.loader);
                    Class<?> socketStreamFactoryType = Class.forName("com.mongodb.connection.SocketStreamFactory",
                            false, this.loader);
                    Constructor<?> constructor = socketStreamFactoryType.getConstructor(
                            socketSettingsType, this.sslSettingsType, SocketFactory.class);
                    return constructor.newInstance(socketSettings, sslSettings, this.socketFactory);
                }
                case "equals" -> {
                    return proxy == args[0];
                }
                case "hashCode" -> {
                    return System.identityHashCode(proxy);
                }
                case "toString" -> {
                    return "MongoProxyStreamFactoryFactory";
                }
                default -> {
                    return null;
                }
            }
        }
    }
}
