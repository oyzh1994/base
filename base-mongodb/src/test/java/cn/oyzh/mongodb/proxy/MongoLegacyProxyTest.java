package cn.oyzh.mongodb.proxy;

import com.mongodb.MongoClientSettings;
import com.mongodb.connection.SocketSettings;
import com.mongodb.connection.SslSettings;
import com.mongodb.connection.StreamFactoryFactory;
import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;

/**
 * 老驱动（无 {@code ProxySettings}）的代理注入回归测试。
 * <p>
 * 编译目标是 4.7.2，测试运行时用的也是它，所以这里可以断言「运行期没有官方代理能力」，
 * 并真实走一遍 {@code streamFactoryFactory} 的反射链路。
 *
 * @author oyzh
 * @since 2026-12-08
 */
public class MongoLegacyProxyTest {

    /**
     * 4.7.2 没有 ProxySettings，能力探测必须是 false
     */
    @Test
    public void detectsMissingNativeProxy() {
        // 探测结果与「运行期驱动里有没有 ProxySettings 类」一致
        boolean exists;
        try {
            Class.forName("com.mongodb.connection.ProxySettings", false, SocketSettings.class.getClassLoader());
            exists = true;
        } catch (ClassNotFoundException ex) {
            exists = false;
        }
        assertEquals(exists, MongoProxySupport.hasNativeProxy());
    }

    /**
     * 未启用 TLS 时应产出驱动的 SocketStreamFactory
     */
    @Test
    public void createsStreamFactoryForPlainConnections() {
        MongoClientSettings.Builder builder = MongoClientSettings.builder();
        MongoProxyConfig config = MongoProxyConfig.of("127.0.0.1", 11080, MongoProxyConfig.PROTOCOL_SOCKS5);
        MongoLegacyProxy.apply(builder, config, "127.0.0.1", 27017, 3000);
        StreamFactoryFactory factory = builder.build().getStreamFactoryFactory();
        assertNotNull("未挂上自定义 StreamFactoryFactory", factory);
        Object streamFactory = factory.create(SocketSettings.builder().build(), SslSettings.builder().build());
        assertEquals("com.mongodb.connection.SocketStreamFactory", streamFactory.getClass().getName());
    }

    /**
     * TLS + 代理在 4.11 之前不可能实现，必须明确抛出可识别的异常
     */
    @Test
    public void rejectsProxyOnTlsConnections() {
        MongoClientSettings.Builder builder = MongoClientSettings.builder();
        MongoProxyConfig config = MongoProxyConfig.of("127.0.0.1", 11080, MongoProxyConfig.PROTOCOL_SOCKS5);
        MongoLegacyProxy.apply(builder, config, "127.0.0.1", 27017, 3000);
        StreamFactoryFactory factory = builder.build().getStreamFactoryFactory();
        assertNotNull(factory);
        SslSettings sslSettings = SslSettings.builder().enabled(true).build();
        MongoProxyTlsUnsupportedException ex = assertThrows(MongoProxyTlsUnsupportedException.class,
                () -> factory.create(SocketSettings.builder().build(), sslSettings));
        assertTrue(ex.getMessage(), ex.getMessage().contains(MongoProxyTlsUnsupportedException.MIN_NATIVE_VERSION));
    }

    /**
     * 门面在没有官方能力时自动走老路径，代理为空时什么都不做
     */
    @Test
    public void facadeFallsBackToLegacyPath() {
        MongoProxyConfig config = MongoProxyConfig.of("127.0.0.1", 11080, MongoProxyConfig.PROTOCOL_SOCKS5);
        MongoClientSettings.Builder withProxy = MongoClientSettings.builder();
        MongoProxySupport.apply(withProxy, config, "127.0.0.1", 27017, 3000);
        if (!MongoProxySupport.hasNativeProxy()) {
            assertNotNull("应回落到 streamFactoryFactory", withProxy.build().getStreamFactoryFactory());
        }

        MongoClientSettings.Builder withoutProxy = MongoClientSettings.builder();
        MongoProxySupport.apply(withoutProxy, null, "127.0.0.1", 27017, 3000);
        assertNull("无代理时不该注入任何东西", withoutProxy.build().getStreamFactoryFactory());

        MongoClientSettings.Builder disabled = MongoClientSettings.builder();
        MongoProxyConfig blank = MongoProxyConfig.of("", 0, null);
        assertFalse(blank.isEnabled());
        MongoProxySupport.apply(disabled, blank, "127.0.0.1", 27017, 3000);
        assertNull(disabled.build().getStreamFactoryFactory());
    }
}
