package cn.oyzh.mongodb.proxy;

import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;

/**
 * 4.11 及以上驱动的代理接入（官方 {@code ProxySettings}）。
 * <p>
 * 模块的编译目标是 4.7.2（为了兼容 MongoDB 2.6~3.4 这类老服务端），那里没有
 * {@code ProxySettings} 与 {@code SocketSettings.Builder#applyToProxySettings}，
 * 所以这里全部走反射：驱动目录里装的是 4.11.5/5.16.0 时这些类型才存在，
 * 调用点由 {@link MongoProxySupport#hasNativeProxy()} 把关。
 *
 * @author oyzh
 * @since 2026-12-08
 */
public class MongoNativeProxy {

    /**
     * 私有构造，禁止实例化
     */
    private MongoNativeProxy() {
    }

    /**
     * 在 SocketSettings.Builder 上设置代理
     *
     * @param socketSettingsBuilder SocketSettings.Builder 实例
     * @param proxyConfig           代理配置
     */
    public static void apply(Object socketSettingsBuilder, MongoProxyConfig proxyConfig) {
        try {
            ClassLoader loader = socketSettingsBuilder.getClass().getClassLoader();
            Class<?> blockType = Class.forName("com.mongodb.Block", false, loader);
            Class<?> proxyBuilderType = Class.forName("com.mongodb.connection.ProxySettings$Builder", false, loader);
            Method method = socketSettingsBuilder.getClass().getMethod("applyToProxySettings", blockType);
            Object block = Proxy.newProxyInstance(loader, new Class<?>[]{blockType},
                    new ProxyBlock(proxyConfig));
            method.invoke(socketSettingsBuilder, block);
        } catch (ReflectiveOperationException ex) {
            throw new IllegalStateException("MongoDB proxy settings init failed: " + ex, ex);
        }
    }

    /**
     * 代理设置回调
     */
    private record ProxyBlock(MongoProxyConfig proxyConfig) implements InvocationHandler {

        @Override
        public Object invoke(Object proxy, Method method, Object[] args) throws Throwable {
            switch (method.getName()) {
                case "apply" -> {
                    if (args != null && args.length == 1) {
                        this.fill(args[0]);
                    }
                    return null;
                }
                case "equals" -> {
                    return proxy == args[0];
                }
                case "hashCode" -> {
                    return System.identityHashCode(proxy);
                }
                case "toString" -> {
                    return "MongoProxySettingsBlock";
                }
                default -> {
                    return null;
                }
            }
        }

        /**
         * 把代理配置写进驱动的 ProxySettings.Builder
         *
         * @param builder ProxySettings.Builder 实例
         */
        private void fill(Object builder) throws ReflectiveOperationException {
            this.set(builder, "host", String.class, this.proxyConfig.getHost());
            this.set(builder, "port", int.class, this.proxyConfig.getPort());
            String user = this.proxyConfig.authUser();
            if (user != null) {
                this.set(builder, "username", String.class, user);
            }
            String password = this.proxyConfig.authPassword();
            if (password != null) {
                this.set(builder, "password", String.class, password);
            }
        }

        private void set(Object builder, String name, Class<?> type, Object value) throws ReflectiveOperationException {
            Method setter = builder.getClass().getMethod(name, type);
            setter.invoke(builder, value);
        }
    }
}
