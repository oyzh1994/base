package cn.oyzh.common.driver;

/**
 * 版本一致性策略：已安装驱动版本与应用编译时绑定的版本如何比对。
 *
 * <p>JDBC 驱动可以自由升级，使用 {@link #NONE}；其余协议依赖的类库与接入代码
 * 强绑定，默认 {@link #EXACT}。若某次升级实际兼容若干补丁版本，可放宽为
 * {@link #PREFIX} 或 {@link #MIN}，无需改代码。</p>
 *
 * @author oyzh
 * @since 2026-12-07
 */
public enum DriverVersionPolicy {

    /**
     * 完全一致：版本号必须相同，其他情况都提示升级或降级。
     */
    EXACT("exact"),

    /**
     * 同一版本线：例如期望 {@code 7.1.0} 时 {@code 7.1.9} 可接受。
     */
    PREFIX("prefix"),

    /**
     * 不低于期望版本：允许向前升级，不允许回退。
     */
    MIN("min"),

    /**
     * 不校验：内置实现或允许自由升级的协议。
     */
    NONE("none");

    /**
     * 配置值。
     */
    private final String value;

    /**
     * 构造DriverVersionPolicy实例
     *
     * @param value 配置值
     */
    DriverVersionPolicy(String value) {
        this.value = value;
    }

    /**
     * 获取配置值
     *
     * @return 获取到的配置值
     */
    public String value() {
        return this.value;
    }

    /**
     * 按配置值解析，无法识别时返回 {@link #EXACT}。
     *
     * @param value 配置值
     * @return 版本策略
     */
    public static DriverVersionPolicy of(String value) {
        if (value != null && !value.isBlank()) {
            String text = value.trim();
            for (DriverVersionPolicy policy : values()) {
                if (policy.value.equalsIgnoreCase(text) || policy.name().equalsIgnoreCase(text)) {
                    return policy;
                }
            }
        }
        return EXACT;
    }

    /**
     * 判断已安装版本是否满足策略。
     *
     * @param expected  期望版本
     * @param installed 已安装版本
     * @return 满足返回 true
     */
    public boolean accepts(String expected, String installed) {
        if (this == NONE) {
            return true;
        }
        if (expected == null || expected.isBlank()
                || installed == null || installed.isBlank()) {
            return false;
        }
        return switch (this) {
            case EXACT -> expected.trim().equals(installed.trim());
            case PREFIX -> DriverVersions.sameLine(expected, installed);
            case MIN -> DriverVersions.compare(installed, expected) >= 0;
            case NONE -> true;
        };
    }

    @Override
    public String toString() {
        return this.value;
    }
}
