package cn.oyzh.etcd.v2.model;

/**
 * etcd v2 自身统计信息
 *
 * @author oyzh
 * @since 2026-12-28
 */
public class EtcdV2SelfStats {

    /**
     * 成员id
     */
    private String id;

    /**
     * 成员名称
     */
    private String name;

    /**
     * leader成员id
     */
    private String leader;

    /**
     * 状态
     */
    private String state;

    /**
     * 启动时间
     */
    private String startTime;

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
     * 获取leader成员id
     *
     * @return leader成员id
     */
    public String getLeader() {
        return leader;
    }

    /**
     * 设置leader成员id
     *
     * @param leader leader成员id
     */
    public void setLeader(String leader) {
        this.leader = leader;
    }

    /**
     * 获取状态
     *
     * @return 状态
     */
    public String getState() {
        return state;
    }

    /**
     * 设置状态
     *
     * @param state 状态
     */
    public void setState(String state) {
        this.state = state;
    }

    /**
     * 获取启动时间
     *
     * @return 启动时间
     */
    public String getStartTime() {
        return startTime;
    }

    /**
     * 设置启动时间
     *
     * @param startTime 启动时间
     */
    public void setStartTime(String startTime) {
        this.startTime = startTime;
    }
}