package cn.oyzh.etcd.v2.model;

/**
 * etcd v2 响应
 *
 * @author oyzh
 * @since 2026-12-28
 */
public class EtcdV2Response {

    /**
     * 动作
     */
    private String action;

    /**
     * 节点
     */
    private EtcdV2Node node;

    /**
     * 前一个节点
     */
    private EtcdV2Node prevNode;

    /**
     * 获取动作
     *
     * @return 动作
     */
    public String getAction() {
        return action;
    }

    /**
     * 设置动作
     *
     * @param action 动作
     */
    public void setAction(String action) {
        this.action = action;
    }

    /**
     * 获取节点
     *
     * @return 节点
     */
    public EtcdV2Node getNode() {
        return node;
    }

    /**
     * 设置节点
     *
     * @param node 节点
     */
    public void setNode(EtcdV2Node node) {
        this.node = node;
    }

    /**
     * 获取前一个节点
     *
     * @return 前一个节点
     */
    public EtcdV2Node getPrevNode() {
        return prevNode;
    }

    /**
     * 设置前一个节点
     *
     * @param prevNode 前一个节点
     */
    public void setPrevNode(EtcdV2Node prevNode) {
        this.prevNode = prevNode;
    }
}