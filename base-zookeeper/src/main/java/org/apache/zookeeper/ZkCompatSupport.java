package org.apache.zookeeper;

import cn.oyzh.common.log.JulLog;
import org.apache.zookeeper.client.ZooKeeperSaslClient;
import org.apache.zookeeper.server.quorum.QuorumPeerConfig;
import org.apache.zookeeper.server.quorum.flexible.QuorumVerifier;

import java.io.ByteArrayInputStream;
import java.lang.reflect.Method;
import java.util.Properties;

/**
 * ZooKeeper 客户端兼容补丁层。
 *
 * <p>base-zookeeper 已改为「依赖官方 zk 包 + 仅保留私有兼容层」：官方 3.4.x / 3.10.x
 * 在 quota 助手签名、动态配置解析、SASL 关闭等方法上存在差异，业务层（easyshell）
 * 只依赖本类，不必感知这些差异。实现只调用官方 API 或反射探测，不复制官方源码。</p>
 *
 * @author oyzh
 * @since 2026-12-08
 */
public final class ZkCompatSupport {

    private ZkCompatSupport() {
    }

    /**
     * 创建配额。走 base 保留的 3.4 兼容 CLI 助手（4 参签名）。
     *
     * @param zk    客户端
     * @param path  路径
     * @param bytes 字节配额
     * @param num   节点数配额
     * @return 是否成功
     * @throws Exception 异常
     */
    public static boolean createQuota(ZooKeeper zk, String path, long bytes, int num) throws Exception {
        return org.apache.zookeeper.cli.SetQuotaCommand.createQuota(zk, path, bytes, num);
    }

    /**
     * 删除配额。走 base 保留的 3.4 兼容 CLI 助手（4 参签名）。
     *
     * @param zk     客户端
     * @param path   路径
     * @param bytes  删除字节配额
     * @param count  删除节点数配额
     * @return 是否成功
     * @throws Exception 异常
     */
    public static boolean delQuota(ZooKeeper zk, String path, boolean bytes, boolean count) throws Exception {
        return org.apache.zookeeper.cli.DelQuotaCommand.delQuota(zk, path, bytes, count);
    }

    /**
     * 解析动态配置，兼容官方不同版本的 {@code parseDynamicConfig} 重载。
     *
     * @param data 动态配置字节
     * @return 集群配置，无数据或解析失败返回 null
     */
    public static QuorumVerifier parseDynamicConfig(byte[] data) {
        if (data == null || data.length == 0) {
            return null;
        }
        try {
            Properties properties = new Properties();
            properties.load(new ByteArrayInputStream(data));
            for (Method method : QuorumPeerConfig.class.getMethods()) {
                if (!method.getName().equals("parseDynamicConfig")
                        || !QuorumVerifier.class.isAssignableFrom(method.getReturnType())) {
                    continue;
                }
                Class<?>[] types = method.getParameterTypes();
                if (types.length == 4 && types[0] == Properties.class) {
                    return (QuorumVerifier) method.invoke(null, properties, 0, false, true);
                }
                if (types.length == 5 && types[0] == Properties.class) {
                    return (QuorumVerifier) method.invoke(null, properties, 0, false, true, null);
                }
            }
        } catch (Exception ex) {
            JulLog.debug("parse zk dynamic config failed: " + ex.getMessage());
        }
        return null;
    }

    /**
     * 关闭 SASL 登录。官方 3.10 的 ZooKeeperSaslClient 没有 shutdown()，用反射探测。
     *
     * @param zk 客户端
     */
    public static void shutdownSasl(ZooKeeper zk) {
        if (zk == null) {
            return;
        }
        try {
            ZooKeeperSaslClient saslClient = zk.getSaslClient();
            if (saslClient == null) {
                return;
            }
            try {
                Method shutdown = saslClient.getClass().getMethod("shutdown");
                shutdown.invoke(saslClient);
            } catch (NoSuchMethodException ignored) {
                JulLog.debug("official zk sasl client has no shutdown(), skip");
            }
        } catch (Exception ex) {
            JulLog.debug("shutdown zk sasl failed: " + ex.getMessage());
        }
    }
}
