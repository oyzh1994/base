package cn.oyzh.etcd.v2.model;

/**
 * etcd v2 版本信息
 *
 * @author oyzh
 * @since 2026-12-28
 */
public class EtcdV2Version {

    /**
     * 服务端版本
     */
    private String serverVersion;

    /**
     * 集群版本
     */
    private String clusterVersion;

    /**
     * 获取服务端版本
     *
     * @return 服务端版本
     */
    public String getServerVersion() {
        return serverVersion;
    }

    /**
     * 设置服务端版本
     *
     * @param serverVersion 服务端版本
     */
    public void setServerVersion(String serverVersion) {
        this.serverVersion = serverVersion;
    }

    /**
     * 获取集群版本
     *
     * @return 集群版本
     */
    public String getClusterVersion() {
        return clusterVersion;
    }

    /**
     * 设置集群版本
     *
     * @param clusterVersion 集群版本
     */
    public void setClusterVersion(String clusterVersion) {
        this.clusterVersion = clusterVersion;
    }
}