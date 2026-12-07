package cn.oyzh.common.driver;

import cn.oyzh.common.util.StringUtil;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.jar.Attributes;
import java.util.jar.JarFile;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Stream;

/**
 * 驱动 jar 的通用读取工具。
 *
 * <p>与协议无关：JDBC 用它读主制品版本，其他协议用它读本地导入的类库版本，
 * 以便目录名与 {@code meta.json} 里的版本号保持一致。</p>
 *
 * @author oyzh
 * @since 2026-12-07
 */
public final class DriverJars {

    /**
     * 从 jar 文件名中提取版本号的模式。
     */
    private static final Pattern VERSION_PATTERN =
            Pattern.compile("(\\d+(?:\\.\\d+){1,5}(?:[._-][A-Za-z0-9]+)*)\\.jar$");

    /**
     * 构造DriverJars实例
     */
    private DriverJars() {
    }

    /**
     * 从 jar 清单或文件名读取版本。
     *
     * <p>优先 {@code Implementation-Version}，其次 {@code Bundle-Version}，
     * 最后从文件名推断；全部失败返回空串（调用方按 {@code unknown} 处理）。</p>
     *
     * @param jar jar 路径
     * @return 版本号，无法识别返回空串
     */
    public static String readVersion(Path jar) {
        if (jar == null || !Files.isRegularFile(jar)) {
            return "";
        }
        try (JarFile jarFile = new JarFile(jar.toFile())) {
            Attributes attributes = jarFile.getManifest() == null
                    ? null : jarFile.getManifest().getMainAttributes();
            if (attributes != null) {
                String version = firstNotBlank(
                        attributes.getValue("Implementation-Version"),
                        attributes.getValue("Bundle-Version"));
                if (version != null) {
                    return version.trim();
                }
            }
        } catch (IOException ignored) {
            // 清单不可读时继续从文件名推断
        }
        return versionOfFileName(jar.getFileName().toString());
    }

    /**
     * 从文件名推断版本。
     *
     * @param fileName 文件名
     * @return 版本号，无法识别返回空串
     */
    public static String versionOfFileName(String fileName) {
        if (StringUtil.isBlank(fileName)) {
            return "";
        }
        Matcher matcher = VERSION_PATTERN.matcher(fileName);
        return matcher.find() ? matcher.group(1) : "";
    }

    /**
     * 列出目录下的全部 jar，按文件名排序。
     *
     * @param dir 目录
     * @return jar 路径列表，目录不存在返回空列表
     */
    public static List<Path> listJars(Path dir) {
        if (dir == null || !Files.isDirectory(dir)) {
            return List.of();
        }
        try (Stream<Path> stream = Files.list(dir)) {
            List<Path> jars = new ArrayList<>();
            stream.filter(Files::isRegularFile)
                    .filter(path -> path.getFileName().toString().toLowerCase().endsWith(".jar"))
                    .sorted()
                    .forEach(jars::add);
            return jars;
        } catch (IOException ignored) {
            return List.of();
        }
    }

    /**
     * 判断目录是否直接包含 jar（用于区分「版本目录」与「未安装」）。
     *
     * @param dir 目录
     * @return 含 jar 返回 true
     */
    public static boolean containsJar(Path dir) {
        return !listJars(dir).isEmpty();
    }

    /**
     * 取第一个非空白文本。
     *
     * @param values 值列表
     * @return 结果字符串，全部为空返回 null
     */
    private static String firstNotBlank(String... values) {
        for (String value : values) {
            if (StringUtil.isNotBlank(value)) {
                return value;
            }
        }
        return null;
    }
}
