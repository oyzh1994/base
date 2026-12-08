package org.apache.zookeeper;

import cn.oyzh.common.log.JulLog;
import org.apache.zookeeper.cli.DelQuotaCommand;
import org.apache.zookeeper.cli.SetQuotaCommand;
import org.apache.zookeeper.client.ZooKeeperSaslClient;
import org.apache.zookeeper.server.quorum.QuorumPeerConfig;
import org.apache.zookeeper.server.quorum.flexible.QuorumVerifier;

import java.io.ByteArrayInputStream;
import java.util.Properties;

/**
 * ZooKeeper 客户端兼容补丁层。
 *
 * <p>base-zookeeper 是 3.9.2 源码副本并带若干私有补丁（quota 助手、4 参动态配置解析、
 * SASL shutdown），这些方法在官方 3.4.x / 3.10.x 包里签名不同或不存在。业务层（easyshell）
 * 只需依赖本类，不必感知官方包与补丁包的差异。这里把原来散落在业务层的兼容调用收敛到一处，
 * 保留 base-zookeeper 作为补丁模块的存在意义（与 base-mongodb 同构）。</p>
 *
 * @author oyzh
 * @since 2026-12-08
 */
public final class ZkCompatSupport {

    private ZkCompatSupport() {
    }

    /**
     * 创建配额，使用 base-zookeeper 的助手签名。
     *
     * @param zk    客户端
     * @param path  路径
     * @param bytes 字节配额
     * @param num   节点数配额
     * @return 是否成功
     * @throws Exception 异常
     */
    public static boolean createQuota(ZooKeeper zk, String path, long bytes, int num) throws Exception {
        return SetQuotaCommand.createQuota(zk, path, bytes, num);
    }

    /**
     * 删除配额，使用 base-zookeeper 的助手签名。
     *
     * @param zk     客户端
     * @param path   路径
     * @param bytes  删除字节配额
     * @param count  删除节点数配额
     * @return 是否成功
     * @throws Exception 异常
     */
    public static boolean delQuota(ZooKeeper zk, String path, boolean bytes, boolean count) throws Exception {
        return DelQuotaCommand.delQuota(zk, path, bytes, count);
    }

    /**
     * 解析动态配置，使用 base-zookeeper 的 4 参补丁重载。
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
            return QuorumPeerConfig.parseDynamicConfig(properties, 0, false, true);
        } catch (Exception ex) {
            JulLog.debug("parse zk dynamic config failed: " + ex.getMessage());
            return null;
        }
    }

    /**
     * 关闭 SASL 登录，使用 base-zookeeper 公开的 shutdown 补丁。
     *
     * @param zk 客户端
     */
    public static void shutdownSasl(ZooKeeper zk) {
        if (zk == null) {
            return;
        }
        try {
            ZooKeeperSaslClient saslClient = zk.getSaslClient();
            if (saslClient != null) {
                saslClient.shutdown();
            }
        } catch (Exception ex) {
            JulLog.debug("shutdown zk sasl failed: " + ex.getMessage());
        }
    }
}
