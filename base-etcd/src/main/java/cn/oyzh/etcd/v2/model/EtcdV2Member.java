package cn.oyzh.etcd.v2.model;

import java.util.ArrayList;
import java.util.List;

/**
 * etcd v2 集群成员
 *
 * @author oyzh
 * @since 2026-12-28
 */
public class EtcdV2Member {

    /**
     * 成员id
     */
    private String id;

    /**
     * 成员名称
     */
    private String name;

    /**
     * peer地址列表
     */
    private List<String> peerURLs = new ArrayList<>();

    /**
     * 客户端地址列表
     */
    private List<String> clientURLs = new ArrayList<>();

    /**
     * 获取成员id
     *
     * @return 成员id
     */
    public String getId() {
        return id;
    }

    /**
     * 设置成员id
     *
     * @param id 成员id
     */
    public void setId(String id) {
        this.id = id;
    }

    /**
     * 获取成员名称
     *
     * @return 成员名称
     */
    public String getName() {
        return name;
    }

    /**
     * 设置成员名称
     *
     * @param name 成员名称
     */
    public void setName(String name) {
        this.name = name;
    }

    /**
     * 获取peer地址列表
     *
     * @return peer地址列表
     */
    public List<String> getPeerURLs() {
        return peerURLs;
    }

    /**
     * 设置peer地址列表
     *
     * @param peerURLs peer地址列表
     */
    public void setPeerURLs(List<String> peerURLs) {
        this.peerURLs = peerURLs == null ? new ArrayList<>() : peerURLs;
    }

    /**
     * 获取客户端地址列表
     *
     * @return 客户端地址列表
     */
    public List<String> getClientURLs() {
        return clientURLs;
    }

    /**
     * 设置客户端地址列表
     *
     * @param clientURLs 客户端地址列表
     */
    public void setClientURLs(List<String> clientURLs) {
        this.clientURLs = clientURLs == null ? new ArrayList<>() : clientURLs;
    }
}