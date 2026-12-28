package cn.oyzh.etcd.v2.model;

import java.util.ArrayList;
import java.util.List;

/**
 * etcd v2 节点
 *
 * @author oyzh
 * @since 2026-12-28
 */
public class EtcdV2Node {

    /**
     * 键
     */
    private String key;

    /**
     * 值
     */
    private String value;

    /**
     * 是否为目录
     */
    private boolean dir;

    /**
     * 子节点
     */
    private List<EtcdV2Node> nodes = new ArrayList<>();

    /**
     * 修改索引
     */
    private long modifiedIndex;

    /**
     * 创建索引
     */
    private long createdIndex;

    /**
     * 过期时间
     */
    private String expiration;

    /**
     * 剩余存活时间（秒）
     */
    private Long ttl;

    /**
     * 获取键
     *
     * @return 键
     */
    public String getKey() {
        return key;
    }

    /**
     * 设置键
     *
     * @param key 键
     */
    public void setKey(String key) {
        this.key = key;
    }

    /**
     * 获取值
     *
     * @return 值
     */
    public String getValue() {
        return value;
    }

    /**
     * 设置值
     *
     * @param value 值
     */
    public void setValue(String value) {
        this.value = value;
    }

    /**
     * 是否为目录
     *
     * @return 结果
     */
    public boolean isDir() {
        return dir;
    }

    /**
     * 设置是否为目录
     *
     * @param dir 是否目录
     */
    public void setDir(boolean dir) {
        this.dir = dir;
    }

    /**
     * 获取子节点
     *
     * @return 子节点
     */
    public List<EtcdV2Node> getNodes() {
        return nodes;
    }

    /**
     * 设置子节点
     *
     * @param nodes 子节点
     */
    public void setNodes(List<EtcdV2Node> nodes) {
        this.nodes = nodes == null ? new ArrayList<>() : nodes;
    }

    /**
     * 获取修改索引
     *
     * @return 修改索引
     */
    public long getModifiedIndex() {
        return modifiedIndex;
    }

    /**
     * 设置修改索引
     *
     * @param modifiedIndex 修改索引
     */
    public void setModifiedIndex(long modifiedIndex) {
        this.modifiedIndex = modifiedIndex;
    }

    /**
     * 获取创建索引
     *
     * @return 创建索引
     */
    public long getCreatedIndex() {
        return createdIndex;
    }

    /**
     * 设置创建索引
     *
     * @param createdIndex 创建索引
     */
    public void setCreatedIndex(long createdIndex) {
        this.createdIndex = createdIndex;
    }

    /**
     * 获取过期时间
     *
     * @return 过期时间
     */
    public String getExpiration() {
        return expiration;
    }

    /**
     * 设置过期时间
     *
     * @param expiration 过期时间
     */
    public void setExpiration(String expiration) {
        this.expiration = expiration;
    }

    /**
     * 获取剩余存活时间
     *
     * @return 剩余存活时间（秒）
     */
    public Long getTtl() {
        return ttl;
    }

    /**
     * 设置剩余存活时间
     *
     * @param ttl 剩余存活时间（秒）
     */
    public void setTtl(Long ttl) {
        this.ttl = ttl;
    }
}