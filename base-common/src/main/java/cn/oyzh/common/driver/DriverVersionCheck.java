package cn.oyzh.common.driver;

import java.util.List;

/**
 * 单个驱动包与其绑定协议的版本一致性结论。
 *
 * <p>结论只描述事实，不决定是否阻断连接：{@link #isBlocking()} 由协议驱动的
 * {@code strict} 开关决定，便于同一套清单里对部分协议强制升级、对部分协议仅提示。</p>
 *
 * @param driverId    驱动包标识
 * @param name        驱动包显示名称
 * @param protocols   绑定的协议标识
 * @param expected    应用期望的版本
 * @param installed   实际安装的版本，未安装为 null
 * @param policy      版本策略
 * @param strict      不一致时是否阻断使用
 * @param status      结论
 * @author oyzh
 * @since 2026-12-07
 */
public record DriverVersionCheck(String driverId, String name, List<String> protocols,
                                 String expected, String installed,
                                 DriverVersionPolicy policy, boolean strict,
                                 DriverVersionStatus status) {

    /**
     * 构造结论的紧凑形式。
     *
     * @param driverId  驱动包标识
     * @param name      显示名称
     * @param protocols 绑定协议
     * @param expected  期望版本
     * @param installed 已安装版本，可为 null
     * @param policy    版本策略
     * @param strict    是否强制
     * @return 版本一致性结论
     */
    public static DriverVersionCheck of(String driverId, String name, List<String> protocols,
                                        String expected, String installed,
                                        DriverVersionPolicy policy, boolean strict) {
        DriverVersionPolicy actualPolicy = policy == null ? DriverVersionPolicy.EXACT : policy;
        return new DriverVersionCheck(driverId, name,
                protocols == null ? List.of() : List.copyOf(protocols),
                expected, installed, actualPolicy, strict,
                status(expected, installed, actualPolicy));
    }

    /**
     * 判定版本一致性结论。
     *
     * @param expected  期望版本
     * @param installed 已安装版本
     * @param policy    版本策略
     * @return 结论
     */
    public static DriverVersionStatus status(String expected, String installed,
                                             DriverVersionPolicy policy) {
        if (policy == null || policy == DriverVersionPolicy.NONE) {
            return DriverVersionStatus.UNCHECKED;
        }
        if (installed == null || installed.isBlank()) {
            return DriverVersionStatus.MISSING;
        }
        if ("unknown".equalsIgnoreCase(installed.trim())) {
            return DriverVersionStatus.UNKNOWN_VERSION;
        }
        if (policy.accepts(expected, installed)) {
            return DriverVersionStatus.MATCH;
        }
        if (expected == null || expected.isBlank()) {
            return DriverVersionStatus.UNCHECKED;
        }
        return DriverVersions.compare(installed, expected) < 0
                ? DriverVersionStatus.OUTDATED : DriverVersionStatus.NEWER;
    }

    /**
     * 是否需要安装或升级驱动。
     *
     * @return 需要处理返回 true
     */
    public boolean needsUpgrade() {
        return this.status == DriverVersionStatus.MISSING
                || this.status == DriverVersionStatus.OUTDATED
                || this.status == DriverVersionStatus.UNKNOWN_VERSION;
    }

    /**
     * 是否阻断该协议的使用。
     *
     * <p>版本偏低、缺失、无法识别、以及高于期望（说明应用该升级了）都属于
     * 版本不一致，严格模式下都阻断，避免用错版本的类库连出难以解释的错误。</p>
     *
     * @return 严格模式且版本不一致时返回 true
     */
    public boolean isBlocking() {
        return this.strict && this.status.needsAttention();
    }

    /**
     * 是否绑定指定协议。
     *
     * @param protocol 协议标识
     * @return 绑定返回 true
     */
    public boolean binds(String protocol) {
        if (protocol == null) {
            return false;
        }
        for (String item : this.protocols) {
            if (protocol.equalsIgnoreCase(item)) {
                return true;
            }
        }
        return false;
    }

    /**
     * 结论说明，用于日志与诊断。
     *
     * @return 英文说明
     */
    public String describe() {
        return switch (this.status) {
            case MATCH -> "driver " + this.driverId + " version " + this.installed + " matches required " + this.expected;
            case OUTDATED -> "driver " + this.driverId + " version " + this.installed
                    + " is older than required " + this.expected + ", upgrade the driver";
            case NEWER -> "driver " + this.driverId + " version " + this.installed
                    + " is newer than required " + this.expected + ", upgrade the application or reinstall the driver";
            case MISSING -> "driver " + this.driverId + " is not installed, required version " + this.expected;
            case UNKNOWN_VERSION -> "driver " + this.driverId + " version cannot be recognized, required " + this.expected;
            case UNCHECKED -> "driver " + this.driverId + " version check is disabled";
        };
    }
}
