package org.apache.zookeeper;

import org.junit.Test;

import java.lang.reflect.Method;
import java.nio.channels.SocketChannel;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

/**
 * base-zookeeper 兼容层测试：base 只保留官方包缺失的补丁类，不遮蔽官方同名类。
 */
public class ZkCompatLayerTest {

    /**
     * 代理 socket 继承官方 NIO 实现，且保留两版构造与两个可覆写方法。
     */
    @Test
    public void proxySocketExtendsOfficialNio() throws Exception {
        Class<?> patch = ShellZKClientCnxnSocketNIO.class;
        assertEquals(ClientCnxnSocketNIO.class, patch.getSuperclass());
        assertNotNull(patch.getDeclaredConstructor());
        assertNotNull(patch.getDeclaredConstructor(org.apache.zookeeper.client.ZKClientConfig.class));
        assertEquals("createSock", patch.getDeclaredMethod("createSock").getName());
        assertNotNull(patch.getDeclaredMethod(
                "registerAndConnect", SocketChannel.class, java.net.InetSocketAddress.class));
    }

    /**
     * 官方核心类与 3.4 兼容类均可加载；其余官方类由驱动包提供。
     */
    @Test
    public void compatLayerDoesNotShadowOfficialClasses() throws Exception {
        for (String name : new String[]{
                "org.apache.zookeeper.ZooKeeper",
                "org.apache.zookeeper.ClientCnxnSocketNIO",
                "org.apache.zookeeper.cli.CliCommand",
                "org.apache.zookeeper.client.ZKClientConfig"}) {
            Method unused = Class.forName(name).getMethods()[0];
            assertNotNull(unused);
        }
    }
}
