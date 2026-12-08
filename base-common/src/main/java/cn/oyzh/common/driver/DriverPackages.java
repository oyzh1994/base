package cn.oyzh.common.driver;

import cn.oyzh.common.log.JulLog;

import java.net.URL;
import java.nio.file.Path;
import java.security.CodeSource;
import java.util.ArrayList;
import java.util.List;

/**
 * 协议驱动包的版本探测与一致性判定。
 *
 * <p>协议驱动不随应用发布：应用只在编译期引用 provider，打包时移除，运行期由
 * 驱动目录提供类库。因此「已安装版本」只认驱动目录里的元数据，没有外部驱动就是
 * 未安装（{@link DriverVersionStatus#MISSING}）。</p>
 *
 * <p>{@link #classpathVersion(String)} 仅用于诊断：它能看出运行期真正链接的
 * jar 版本，帮助排查「驱动目录里的 jar 与清单不一致」这类问题，不参与一致性判定。</p>
 *
 * @author oyzh
 * @since 2026-12-07
 */
public final class DriverPackages {

    /**
     * 构造DriverPackages实例
     */
    private DriverPackages() {
    }

    /**
     * 读取锚点类所在 jar 的版本。
     *
     * @param anchorClass 锚点类全限定名
     * @return 版本号；类不存在、来自 classes 目录或无法识别时返回空串
     */
    public static String classpathVersion(String anchorClass) {
        if (anchorClass == null || anchorClass.isBlank()) {
            return "";
        }
        Class<?> type;
        try {
            type = Class.forName(anchorClass, false, DriverPackages.class.getClassLoader());
        } catch (Throwable ex) {
            JulLog.debug("driver anchor class not found: " + anchorClass, ex);
            return "";
        }
        CodeSource source = type.getProtectionDomain() == null
                ? null : type.getProtectionDomain().getCodeSource();
        URL location = source == null ? null : source.getLocation();
        if (location == null) {
            return "";
        }
        String text = location.toString();
        // 开发态直接指向 classes 目录，没有版本可读
        if (!text.toLowerCase().endsWith(".jar")) {
            return "";
        }
        try {
            Path jar = Path.of(location.toURI());
            return DriverJars.readVersion(jar);
        } catch (Exception ex) {
            JulLog.debug("read driver jar version failed: " + location, ex);
            return "";
        }
    }

    /**
     * 从多个已安装版本里挑出用于一致性判定与展示的那个版本。
     *
     * <p>同一驱动可以并存多个版本，判定只看一个代表版本：先找满足策略的
     * （也就是与应用期望一致的），没有就取最高的——这样「装了 9.0.2 与 9.0.3、
     * 应用要求 9.0.3」不会因为装了两个版本反而被判成需升级。</p>
     *
     * @param expected  期望版本
     * @param policy    版本策略
     * @param installed 已安装版本列表
     * @return 代表版本，未安装返回 null
     */
    public static String chooseInstalled(String expected, DriverVersionPolicy policy,
                                        List<String> installed) {
        if (installed == null || installed.isEmpty()) {
            return null;
        }
        List<String> values = new ArrayList<>();
        for (String item : installed) {
            if (item != null && !item.isBlank()) {
                values.add(item.trim());
            }
        }
        if (values.isEmpty()) {
            return null;
        }
        DriverVersionPolicy actual = policy == null ? DriverVersionPolicy.EXACT : policy;
        if (actual != DriverVersionPolicy.NONE && expected != null && !expected.isBlank()) {
            for (String value : values) {
                if (actual.accepts(expected.trim(), value)) {
                    return value;
                }
            }
        }
        String best = null;
        for (String value : values) {
            if (best == null || DriverVersions.compare(value, best) > 0) {
                best = value;
            }
        }
        return best;
    }

    /**
     * 判定协议驱动与已装版本的一致性。
     *
     * @param driverPackage 协议驱动
     * @param installed     已安装版本，为空表示未安装
     * @return 版本一致性结论
     */
    public static DriverVersionCheck check(DriverPackage driverPackage, String installed) {
        if (driverPackage == null) {
            throw new IllegalArgumentException("driver package is required");
        }
        DriverVersionCheck check = DriverVersionCheck.of(driverPackage.getId(),
                driverPackage.displayName(),
                driverPackage.getProtocols(),
                driverPackage.getVersion(),
                installed,
                driverPackage.versionPolicy(),
                driverPackage.isStrict());
        // 清单声明了多个版本时，这些版本之间没有「谁更新」之分（ZooKeeper 3.4 与 3.5+、
        // MongoDB 2.6+/3.6+/4.2+ 都是并列的可选线），装上其中任何一个都算装好；
        // 只有装了清单外的版本才需要提示。
        if (check.status() != DriverVersionStatus.MATCH
                && check.status() != DriverVersionStatus.MISSING
                && check.status() != DriverVersionStatus.UNCHECKED
                && driverPackage.supportsVersion(installed)) {
            return new DriverVersionCheck(check.driverId(), check.name(), check.protocols(),
                    check.expected(), check.installed(), check.policy(), check.strict(),
                    DriverVersionStatus.MATCH);
        }
        return check;
    }

    /**
     * 按协议查找协议驱动。
     *
     * @param packages 协议驱动清单
     * @param protocol 协议标识
     * @return 驱动包，未找到返回 null
     */
    public static DriverPackage findByProtocol(List<DriverPackage> packages, String protocol) {
        if (packages == null || protocol == null) {
            return null;
        }
        for (DriverPackage driverPackage : packages) {
            if (driverPackage != null && driverPackage.binds(protocol)) {
                return driverPackage;
            }
        }
        return null;
    }
}
