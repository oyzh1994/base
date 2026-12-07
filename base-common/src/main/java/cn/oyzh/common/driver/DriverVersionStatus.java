package cn.oyzh.common.driver;

/**
 * 驱动版本一致性结论。
 *
 * @author oyzh
 * @since 2026-12-07
 */
public enum DriverVersionStatus {

    /**
     * 已安装版本满足策略。
     */
    MATCH,

    /**
     * 已安装版本低于期望版本，需要升级驱动。
     */
    OUTDATED,

    /**
     * 已安装版本高于期望版本：应用比驱动旧，通常升级应用后才会出现。
     */
    NEWER,

    /**
     * 该协议驱动尚未安装。
     *
     * <p>非 JDBC 的协议驱动都不随应用发布，应用只在编译期引用 provider，
     * 打包时移除，因此「未安装」就是默认状态，需要用户从驱动页安装。</p>
     */
    MISSING,

    /**
     * 已安装但无法识别版本号。
     */
    UNKNOWN_VERSION,

    /**
     * 策略为 NONE，该协议不做版本校验。
     */
    UNCHECKED;

    /**
     * 是否需要用户处理（升级或安装驱动）。
     *
     * @return 需要处理返回 true
     */
    public boolean needsAttention() {
        return this == OUTDATED || this == MISSING || this == UNKNOWN_VERSION || this == NEWER;
    }
}
