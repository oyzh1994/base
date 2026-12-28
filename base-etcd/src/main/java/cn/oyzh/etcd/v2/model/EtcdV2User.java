package cn.oyzh.etcd.v2.model;

import java.util.ArrayList;
import java.util.List;

/**
 * etcd v2 用户
 *
 * @author oyzh
 * @since 2026-12-28
 */
public class EtcdV2User {

    /**
     * 用户名
     */
    private String name;

    /**
     * 角色名列表
     */
    private List<String> roles = new ArrayList<>();

    /**
     * 获取用户名
     *
     * @return 用户名
     */
    public String getName() {
        return name;
    }

    /**
     * 设置用户名
     *
     * @param name 用户名
     */
    public void setName(String name) {
        this.name = name;
    }

    /**
     * 获取角色名列表
     *
     * @return 角色名列表
     */
    public List<String> getRoles() {
        return roles;
    }

    /**
     * 设置角色名列表
     *
     * @param roles 角色名列表
     */
    public void setRoles(List<String> roles) {
        this.roles = roles == null ? new ArrayList<>() : roles;
    }
}