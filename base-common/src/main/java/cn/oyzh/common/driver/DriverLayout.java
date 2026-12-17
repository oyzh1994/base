package cn.oyzh.common.driver;

import cn.oyzh.common.util.StringUtil;

import java.io.IOException;
import java.nio.file.Path;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * 驱动目录布局与版本号规整。
 *
 * <p>已安装版本位于 {@code 驱动标识-来源-版本号[-jdk版本]} 目录，
 * 目录内使用统一的 {@value #METADATA_FILE} 描述驱动身份。
 * 目录名规则同时被 JDBC 与其他协议共用，避免两套布局互相踩踏。</p>
 *
 * @author oyzh
 * @since 2026-12-07
 */
public final class DriverLayout {

    /**
     * 驱动版本元数据文件名。
     */
    public static final String METADATA_FILE = "meta.json";

    /**
     * 从任意版本文本中提取可落目录的版本号。
     *
     * <p>点号段为 0 到 5 个：既接受 {@code 7.1.0} 这类带点版本，也接受
     * {@code 435} 这类纯数字大版本（Trino、部分国产库采用）。旧实现要求
     * 至少一个点号段，会把纯数字版本判为 unknown。</p>
     */
    private static final Pattern VERSION_VALUE =
            Pattern.compile("(\\d+(?:\\.\\d+){0,5}(?:[._-][A-Za-z0-9]+)*)");

    /**
     * 构造DriverLayout实例
     */
    private DriverLayout() {
    }

    /**
     * 版本目录名：{@code 驱动标识-来源-版本号}。
     *
     * @param identifier 驱动标识
     * @param source     来源
     * @param version    版本
     * @return 目录名
     */
    public static String versionDirName(String identifier, String source, String version) {
        return versionDirName(identifier, source, version, null);
    }

    /**
     * 版本目录名，存在固定 JDK 目标版本时追加 {@code -jdk版本}。
     *
     * @param identifier 驱动标识
     * @param source     来源
     * @param version    驱动版本
     * @param jdkTarget  JDK 目标版本，可为空
     * @return 目录名
     */
    public static String versionDirName(String identifier, String source,
                                        String version, String jdkTarget) {
        String identifierValue = StringUtil.isBlank(identifier) ? "CUSTOM" : identifier.trim();
        String origin = DriverVersionEntry.SOURCE_LOCAL.equals(source)
                ? DriverVersionEntry.SOURCE_LOCAL : DriverVersionEntry.SOURCE_REMOTE;
        String value = normalizeVersion(version);
        if (StringUtil.isBlank(value)) {
            value = DriverVersionEntry.UNKNOWN_VERSION;
        }
        String name = safeSegment(identifierValue) + "-" + origin + "-" + safeSegment(value);
        if (StringUtil.isNotBlank(jdkTarget)) {
            name += "-jdk" + safeSegment(jdkTarget.trim());
        }
        return name;
    }

    /**
     * 版本目录，始终限制在驱动根目录内。
     *
     * @param driversDir 驱动根目录
     * @param identifier 驱动标识
     * @param source     来源
     * @param version    版本
     * @param jdkTarget  JDK 目标版本，可为空
     * @return 版本目录
     */
    public static Path versionDir(Path driversDir, String identifier, String source,
                                  String version, String jdkTarget) {
        Path dir = driversDir.resolve(
                versionDirName(identifier, source, version, jdkTarget)).normalize();
        try {
            return DriverFiles.ensureUnder(driversDir, dir);
        } catch (IOException ex) {
            throw new IllegalArgumentException("invalid driver version directory", ex);
        }
    }

    /**
     * 解析目录名称。
     *
     * @param dirName 目录名称
     * @return 目录身份，不符合规则返回 null
     */
    public static DirName parse(String dirName) {
        if (StringUtil.isBlank(dirName)) {
            return null;
        }
        int local = dirName.lastIndexOf("-" + DriverVersionEntry.SOURCE_LOCAL + "-");
        int remote = dirName.lastIndexOf("-" + DriverVersionEntry.SOURCE_REMOTE + "-");
        int marker = Math.max(local, remote);
        if (marker <= 0) {
            return null;
        }
        String identifier = dirName.substring(0, marker);
        String source = local > remote
                ? DriverVersionEntry.SOURCE_LOCAL : DriverVersionEntry.SOURCE_REMOTE;
        String version = dirName.substring(marker + source.length() + 2);
        if (StringUtil.isBlank(identifier) || StringUtil.isBlank(version)) {
            return null;
        }
        return new DirName(identifier, source, version);
    }

    /**
     * 规范化版本号。
     *
     * @param version 版本
     * @return 可落目录的版本号，无法识别返回空串
     */
    public static String normalizeVersion(String version) {
        if (StringUtil.isBlank(version)) {
            return "";
        }
        Matcher matcher = VERSION_VALUE.matcher(version.trim());
        return matcher.find() ? matcher.group(1) : "";
    }

    /**
     * 替换目录名中的非法字符。
     *
     * @param value 值
     * @return 安全片段
     */
    public static String safeSegment(String value) {
        return value == null ? "" : value.replaceAll("[^A-Za-z0-9._-]", "_");
    }

    /**
     * 目录名解析结果。
     *
     * @param identifier 驱动标识
     * @param source     来源
     * @param version    版本，可能带 {@code -jdkX}
     */
    public record DirName(String identifier, String source, String version) {
    }
}
