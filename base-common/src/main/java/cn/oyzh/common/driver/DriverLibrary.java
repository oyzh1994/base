package cn.oyzh.common.driver;

import cn.oyzh.common.log.JulLog;
import cn.oyzh.common.util.StringUtil;
import com.alibaba.fastjson2.JSONArray;
import com.alibaba.fastjson2.JSONObject;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;

/**
 * 驱动共享类库池。
 *
 * <p>所有协议驱动需要的 jar 统一落在驱动根目录下的 {@value #LIB_DIR} 里，
 * 按 Maven 仓库的目录习惯组织：</p>
 *
 * <pre>
 * drivers/lib/io.minio/minio/9.0.3/minio-9.0.3.jar
 * drivers/lib/com.squareup.okhttp3/okhttp-jvm/5.3.2/okhttp-jvm-5.3.2.jar
 * </pre>
 *
 * <p>同一坐标同一版本在池中只有一份，多个驱动包引用同一个 jar 时不会重复下载，
 * 也不会重复占盘。驱动包目录本身只保留 {@code meta.json}，用它声明需要哪些
 * 类库（{@code files} 列表），类加载器按这份声明组装，而不是把目录里有什么
 * 就加载什么。</p>
 *
 * <p>池里的文件按坐标定位、只增不覆盖，所以两个驱动包可以同时引用同一
 * artifact 的不同版本，互不影响。</p>
 *
 * @author oyzh
 * @since 2026-12-08
 */
public final class DriverLibrary {

    /**
     * 共享类库目录名。
     */
    public static final String LIB_DIR = "lib";

    /**
     * 下载中的临时后缀。
     */
    public static final String TEMP_SUFFIX = ".tmp";

    /**
     * 构造DriverLibrary实例
     */
    private DriverLibrary() {
    }

    /**
     * 共享池根目录。
     *
     * @param driversDir 驱动根目录
     * @return 池根目录
     */
    public static Path root(Path driversDir) {
        return driversDir == null ? null : driversDir.resolve(LIB_DIR);
    }

    /**
     * 坐标对应的池内文件路径，始终限制在驱动根目录内。
     *
     * @param driversDir 驱动根目录
     * @param coordinate Maven 坐标
     * @return 文件路径，坐标非法时返回 null
     */
    public static Path path(Path driversDir, String coordinate) {
        DriverCoordinate.Parsed parsed = DriverCoordinate.parse(coordinate);
        if (parsed == null || driversDir == null) {
            return null;
        }
        Path file = root(driversDir)
                .resolve(parsed.groupId())
                .resolve(parsed.artifactId())
                .resolve(parsed.version())
                .resolve(parsed.jarFileName())
                .normalize();
        try {
            return DriverFiles.ensureUnder(driversDir, file);
        } catch (IOException ex) {
            JulLog.debug("refuse driver library path outside root: " + file, ex);
            return null;
        }
    }

    /**
     * 把绝对路径转换为相对驱动根目录的 POSIX 路径，用于写元数据。
     *
     * @param driversDir 驱动根目录
     * @param file       文件
     * @return 相对路径，无法转换时返回 null
     */
    public static String relative(Path driversDir, Path file) {
        if (driversDir == null || file == null) {
            return null;
        }
        try {
            return driversDir.toAbsolutePath().normalize()
                    .relativize(file.toAbsolutePath().normalize())
                    .toString().replace('\\', '/');
        } catch (Exception ex) {
            return null;
        }
    }

    /**
     * 由元数据里的相对路径还原为真实文件，越出驱动根目录时返回 null。
     *
     * @param driversDir 驱动根目录
     * @param relative   相对路径
     * @return 文件路径，非法时返回 null
     */
    public static Path resolve(Path driversDir, String relative) {
        if (driversDir == null || StringUtil.isBlank(relative)) {
            return null;
        }
        Path file = driversDir.resolve(relative.replace('/', java.io.File.separatorChar))
                .normalize();
        try {
            return DriverFiles.ensureUnder(driversDir, file);
        } catch (IOException ex) {
            JulLog.debug("refuse driver relative path outside root: " + relative, ex);
            return null;
        }
    }

    /**
     * 判断池内文件是否可用。
     *
     * <p>历史上只看文件是否存在，半下载的 jar 也会被当成可用；这里补上大小校验，
     * 元数据里记录了 size 时按 size 比对。</p>
     *
     * @param file 文件
     * @param size 期望大小，小于等于 0 表示不校验
     * @return 可用返回 true
     */
    public static boolean ready(Path file, long size) {
        if (file == null || !Files.isRegularFile(file)) {
            return false;
        }
        try {
            long actual = Files.size(file);
            if (actual <= 0) {
                return false;
            }
            return size <= 0 || actual == size;
        } catch (IOException ex) {
            return false;
        }
    }

    /**
     * 判断坐标对应的类库是否已就绪。
     *
     * @param driversDir 驱动根目录
     * @param coordinate Maven 坐标
     * @return 就绪返回 true
     */
    public static boolean ready(Path driversDir, String coordinate) {
        return ready(path(driversDir, coordinate), 0);
    }

    /**
     * 清理下载残留的临时文件。
     *
     * @param target 目标文件
     */
    public static void cleanTemp(Path target) {
        if (target == null) {
            return;
        }
        try {
            Files.deleteIfExists(Path.of(target + TEMP_SUFFIX));
        } catch (IOException ex) {
            JulLog.debug("clean driver temp file failed: " + target, ex);
        }
    }

    /**
     * 一个已安装版本目录所引用的全部 jar。
     *
     * <p>jar 在共享池里，版本目录只有 {@code meta.json}，所以按元数据里的
     * {@code files} 引用清单组装，而不是把目录里有什么就加载什么。老版本
     * 安装的目录把 jar 直接放在版本目录里（没有 {@code files}），这里会回落成
     * 「目录里的 jar 全要」，保证升级后老驱动仍能加载。</p>
     *
     * @param driversDir 驱动根目录
     * @param versionDir 版本目录
     * @return jar 文件列表，未安装或全部缺失时返回空列表
     */
    public static List<Path> installedJars(Path driversDir, Path versionDir) {
        if (driversDir == null || versionDir == null) {
            return List.of();
        }
        List<Path> jars = new ArrayList<>();
        JSONObject metadata = DriverPackageInstaller.readMetadata(versionDir);
        JSONArray files = metadata == null ? null : metadata.getJSONArray("files");
        if (files != null) {
            for (int i = 0; i < files.size(); i++) {
                JSONObject entry = files.getJSONObject(i);
                Path file = resolve(driversDir, entry == null ? null : entry.getString("path"));
                if (file != null && Files.isRegularFile(file)) {
                    jars.add(file);
                }
            }
        }
        if (jars.isEmpty()) {
            jars.addAll(jarsIn(versionDir));
        }
        return jars;
    }

    /**
     * 目录下直接存放的 jar（老格式驱动目录）。
     *
     * @param dir 目录
     * @return jar 列表
     */
    private static List<Path> jarsIn(Path dir) {
        if (!Files.isDirectory(dir)) {
            return List.of();
        }
        try (Stream<Path> stream = Files.list(dir)) {
            return stream.filter(Files::isRegularFile)
                    .filter(path -> path.getFileName().toString().toLowerCase(java.util.Locale.ROOT)
                            .endsWith(".jar"))
                    .toList();
        } catch (IOException ex) {
            JulLog.debug("scan driver version jars failed: " + dir, ex);
            return List.of();
        }
    }
}
