package cn.oyzh.pkg.woa;

import cn.oyzh.common.file.FileNameUtil;
import cn.oyzh.common.file.FileUtil;
import cn.oyzh.common.log.JulLog;
import cn.oyzh.common.system.OSUtil;
import cn.oyzh.common.system.SystemUtil;
import cn.oyzh.common.util.CollectionUtil;
import cn.oyzh.common.util.IOUtil;
import cn.oyzh.common.util.ResourceUtil;
import cn.oyzh.pkg.util.JModUtil;

import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

/**
 * windows on arm 工具类
 *
 * @author oyzh
 * @since 2026-09-19
 */
public class WoaUtil {

    /**
     * 私有构造，禁止实例化
     */
    private WoaUtil() {
    }

    /**
     * 获取jfx的lib路径
     *
     * <p>与 javafx.graphics 一致：优先使用 JDK jmod 中的 native 库；WinARM 下 JDK jmod
     * 没有 native 库时，回退到 base-pkg 内置资源。</p>
     *
     * @param mod     模块
     * @param jdkPath jdk路径
     * @return 结果
     * @throws Exception 异常
     */
    public static Path getJfxLibPath(String mod, String jdkPath) throws Exception {
        String name = mod.replace(".", "-");
        // 解压jmod
        String modDir = JModUtil.extract(mod + ".jmod", jdkPath);
        Path lib = modDir == null ? null : Path.of(modDir, "lib");
        // 不存在模块路径，或者没有 native 库，则从资源目录获取
        if (isWoa() && (lib == null || !Files.isDirectory(lib) || !hasNativeLibs(lib))) {
            JulLog.warn("mod:{} lib is null, find resources lib....", mod);
            String libDir = "/jfx/libs/windows_arm64/" + name;
            List<String> list = ResourceUtil.listFiles(libDir);
            if (CollectionUtil.isEmpty(list)) {
                return lib;
            }
            lib = Path.of(SystemUtil.tmpdir(), "_jfx_libs", name);
            if (Files.exists(lib)) {
                FileUtil.del(lib.toFile());
            }
            Files.createDirectories(lib);
            // 复制文件
            for (String s : list) {
                InputStream stream = ResourceUtil.getResourceAsStream(libDir + "/" + s);
                if (stream == null) {
                    continue;
                }
                try {
                    IOUtil.saveToFile(stream, FileNameUtil.concat(lib.toString(), s));
                } finally {
                    IOUtil.close(stream);
                }
            }
        }
        return lib;
    }

    /**
     * 判断目录是否包含 native 库。
     *
     * @param dir 目录
     * @return 结果
     */
    public static boolean hasNativeLibs(Path dir) {
        if (dir == null || !Files.isDirectory(dir)) {
            return false;
        }
        try (java.util.stream.Stream<Path> stream = Files.list(dir)) {
            return stream.filter(Files::isRegularFile).anyMatch(p -> {
                String n = p.getFileName().toString().toLowerCase(java.util.Locale.ROOT);
                return n.endsWith(".dll") || n.endsWith(".so") || n.endsWith(".dylib");
            });
        } catch (Exception e) {
            return false;
        }
    }

    /**
     * 是否windows on arm
     *
     * @return 结果
     */
    public static boolean isWoa() {
        return OSUtil.isWindows() && OSUtil.isAarch64();
    }
}
