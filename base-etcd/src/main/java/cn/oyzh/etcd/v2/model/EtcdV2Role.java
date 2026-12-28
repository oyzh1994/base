package cn.oyzh.etcd.v2.model;

import java.util.ArrayList;
import java.util.List;

/**
 * etcd v2 角色
 *
 * @author oyzh
 * @since 2026-12-28
 */
public class EtcdV2Role {

    /**
     * 角色名
     */
    private String name;

    /**
     * 只读权限模式列表
     */
    private List<String> readPatterns = new ArrayList<>();

    /**
     * 只写权限模式列表
     */
    private List<String> writePatterns = new ArrayList<>();

    /**
     * 获取角色名
     *
     * @return 角色名
     */
    public String getName() {
        return name;
    }

    /**
     * 设置角色名
     *
     * @param name 角色名
     */
    public void setName(String name) {
        this.name = name;
    }

    /**
     * 获取只读权限模式列表
     *
     * @return 权限模式列表
     */
    public List<String> getReadPatterns() {
        return readPatterns;
    }

    /**
     * 设置只读权限模式列表
     *
     * @param readPatterns 权限模式列表
     */
    public void setReadPatterns(List<String> readPatterns) {
        this.readPatterns = readPatterns == null ? new ArrayList<>() : readPatterns;
    }

    /**
     * 获取只写权限模式列表
     *
     * @return 权限模式列表
     */
    public List<String> getWritePatterns() {
        return writePatterns;
    }

    /**
     * 设置只写权限模式列表
     *
     * @param writePatterns 权限模式列表
     */
    public void setWritePatterns(List<String> writePatterns) {
        this.writePatterns = writePatterns == null ? new ArrayList<>() : writePatterns;
    }
}