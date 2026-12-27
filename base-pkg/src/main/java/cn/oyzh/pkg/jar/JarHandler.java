package cn.oyzh.pkg.jar;

import cn.oyzh.common.arch.NativeArchDetector;
import cn.oyzh.common.arch.NativeFormat;
import cn.oyzh.common.arch.NativeLibUtil;
import cn.oyzh.common.file.FileNameUtil;
import cn.oyzh.common.file.FileUtil;
import cn.oyzh.common.function.ExceptionConsumer;
import cn.oyzh.common.log.JulLog;
import cn.oyzh.common.system.OSUtil;
import cn.oyzh.common.system.RuntimeUtil;
import cn.oyzh.common.system.SystemUtil;
import cn.oyzh.common.thread.ProcessExecResult;
import cn.oyzh.common.thread.ThreadUtil;
import cn.oyzh.common.util.IOUtil;
import cn.oyzh.common.util.JFXUtil;
import cn.oyzh.common.util.JarUtil;
import cn.oyzh.common.util.NumberUtil;
import cn.oyzh.common.util.StringUtil;
import cn.oyzh.common.util.UUIDUtil;
import cn.oyzh.common.xml.XmlValidator;
import cn.oyzh.pkg.PackOrder;
import cn.oyzh.pkg.PreHandler;
import cn.oyzh.pkg.compact.CompactJarTool;
import cn.oyzh.pkg.compact.CompactJarToolV2;
import cn.oyzh.pkg.config.PackConfig;
import cn.oyzh.pkg.filter.RegFilter;
import cn.oyzh.pkg.util.PkgUtil;
import cn.oyzh.pkg.woa.WoaUtil;

import java.io.BufferedInputStream;
import java.io.File;
import java.io.FileInputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicReference;
import java.util.jar.JarInputStream;
import java.util.zip.ZipEntry;

/**
 * jar处理器
 *
 * @author oyzh
 * @since 2026-09-18
 */
public class JarHandler implements PreHandler {

    private int order = PackOrder.ORDER_P7;

    @Override
    public int order() {
        return order;
    }

    @Override
    public void order(int order) {
        this.order = order;
    }

    private RegFilter filter;

    private RegFilter skipFilter;

    @Override
    public String name() {
        return "JAR handler";
    }

    /**
     * 打包配置
     */
    private PackConfig config;

    @Override
    public void handle(PackConfig packConfig) throws Exception {
        // 检查dest目录
        if (FileUtil.exists(packConfig.getDest()) && !FileUtil.del(packConfig.getDest(), true)) {
            throw new RuntimeException("Dest dir can not delete!");
        }
        JarConfig jarConfig = packConfig.getJarConfig();
        if (jarConfig == null) {
            return;
        }
        if (!jarConfig.isEnable()) {
            JulLog.warn("JAR trimming is disabled; skipped");
            return;
        }
        this.config = packConfig;
        // 处理main jar，非fat
        if (packConfig.getMainTinyJar() == null) {
            if (FileUtil.exists(packConfig.getMainJar() + ".original")) {
                packConfig.setMainTinyJar(packConfig.getMainJar() + ".original");
            }
        }
        String jdkPath = packConfig.getJdkPath();
        if (StringUtil.isBlank(jdkPath)) {
            throw new Exception("jdkPath must not be empty");
        }
        // 过滤器
        this.filter = new RegFilter(jarConfig.getExcludes());
        this.skipFilter = new RegFilter(jarConfig.getSkipsJar());
        // 来源文件
        String src = packConfig.getMainJar();
        // 目标文件
        String dest = src.replace(".jar", "_clip.jar");
        // jar解压目录
        String jarUnDir = src.replace(".jar", "");
        // 删除解压目录，如果存在
        FileUtil.del(jarUnDir);
        // 删除目标文件，如果存在
        FileUtil.del(dest);
        // 解压主jar
        JarUtil.unJar(src, jarUnDir);
        // 处理类库jar
        this.handleLibs(jarUnDir);
        // 同步类库索引
        this.updateClasspathIndex(jarUnDir);
        // 遍历原jar条目，按处理后的目录过滤
        PkgUtil.minimize(src, dest, (source, name) -> this.jarFilterFromDir(source, name, jarUnDir));
        // 合并处理后的类库jar和类库索引
        this.mergeLibs(jarUnDir, dest, jdkPath);
        // 设置最小化后的主程序
        packConfig.setMinimizeMainJar(dest);
        // 设置jar解压目录
        packConfig.setJarUnDir(jarUnDir);
        // 紧凑主jar
        this.compactMainJar();
        // 设置为临时文件路径
        packConfig.addTempFile(dest);
        packConfig.addTempFile(jarUnDir);
    }

    /**
     * 紧凑主jar
     */
    private void compactMainJar() {
        try {
            // 未开启
            JarConfig jarConfig = this.config.getJarConfig();
            if (!jarConfig.isCompact()) {
                JulLog.info("compactMainJar compact not enable.");
                return;
            }
            // 判断非fat jar是否存在
            String mainTinyJar = this.config.getMainTinyJar();
            if (mainTinyJar == null) {
                JulLog.warn("mainTinyJar is null, compactMainJar skip.");
                return;
            }
            String mainJar;
            if (this.config.getMinimizeMainJar() != null) {
                mainJar = this.config.getMinimizeMainJar();
            } else {
                mainJar = this.config.getMainJar();
            }
            Path mainJarPath = Path.of(mainJar);
            String fName = mainJarPath.toFile().getName();
            String name = fName.substring(0, fName.lastIndexOf("."));
            Path compactPath = Path.of(mainJarPath.getParent().toString(), name + "_compact.jar");
            Path compactApplicationJar = this.filteredTinyJar(mainTinyJar);
            int compactType = jarConfig.getCompactType();
            if (compactType == 1) {
                JulLog.info("compactMainJar with xz start...");
                CompactJarTool.compact(mainJarPath, compactApplicationJar, compactPath);
            } else {
                JulLog.info("compactMainJar with zstd start...");
                CompactJarToolV2.compact(mainJarPath, compactApplicationJar, compactPath);
            }
            // 压缩成功
            if (FileUtil.exists(compactPath)) {
                String compactFile = compactPath.toString();
                this.config.setCompactMainJar(compactFile);
                this.config.addTempFile(compactFile);
                JulLog.info("compactMainJar success, before:{} after{}.", NumberUtil.formatSize(Files.size(mainJarPath)), NumberUtil.formatSize(Files.size(compactPath)));
            } else {
                JulLog.warn("compactMainJar fail!");
            }
        } catch (Exception ex) {
            JulLog.error("Exception caught", ex);
            JulLog.error("compactMainJar error", ex);
        }
    }

    /**
     * 按处理后的应用目录生成紧凑压缩使用的非fat jar
     *
     * @param mainTinyJar 原非fat jar
     * @return 过滤后的非fat jar
     * @throws Exception 异常
     */
    private Path filteredTinyJar(String mainTinyJar) throws Exception {
        Path tinyJar = Path.of(mainTinyJar);
        String jarUnDir = this.config.getJarUnDir();
        if (jarUnDir == null) {
            return tinyJar;
        }
        Path classesDir = Path.of(jarUnDir, "BOOT-INF", "classes");
        if (!Files.isDirectory(classesDir)) {
            return tinyJar;
        }
        Path filteredJar = Path.of(mainTinyJar + ".filtered.jar");
        FileUtil.del(filteredJar);
        PkgUtil.minimize(mainTinyJar, filteredJar.toString(),
                (src, name) -> this.filteredTinyJarFilter(src, name, classesDir));
        this.config.addTempFile(filteredJar.toString());
        JulLog.info("Filtered compact app JAR: {}", filteredJar);
        return filteredJar;
    }

    /**
     * 按处理后的BOOT-INF/classes过滤非fat jar条目
     *
     * @param src        非fat jar
     * @param name       jar条目
     * @param classesDir 处理后的应用目录
     * @return 是否保留
     */
    private boolean filteredTinyJarFilter(String src, String name, Path classesDir) {
        if (name.endsWith("/")) {
            return true;
        }
        if (!Files.isRegularFile(classesDir.resolve(name))) {
            JulLog.info("Removed compact app file {} from JAR directory", name);
            return false;
        }
        return this.jarFilter(src, name);
    }

    /**
     * 处理jfx库
     *
     * @param src  路径
     * @param name 名称
     */
    private void handleJfxLib(String src, String name) {
        JarConfig jarConfig = this.config.getJarConfig();
        String javafxPath = jarConfig.getJavafxPath();
        try {
            // 初始化jfx路径
            if (javafxPath == null) {
                Path path = Paths.get(SystemUtil.tmpdir(), "_temp_javafx_" + UUIDUtil.uuidSimple());
                Files.createDirectory(path);
                javafxPath = path.toString();
                jarConfig.setJavafxPath(javafxPath);
                // 设置为临时文件路径
                this.config.addTempFile(javafxPath);
            }
            String modName = null;
            if (src.contains("javafx-graphics-")) {
                modName = "javafx.graphics.jmod";
            } else if (src.contains("javafx-media-")) {
                modName = "javafx.media.jmod";
            } else if (src.contains("javafx-web-")) {
                modName = "javafx.web.jmod";
            }
            if (modName != null) {
                Path libPath;
                //// macos x64兼容性处理
                // if (MacosUtil.isMacos_x64()) {
                //    libPath = MacosUtil.getJfxLibPath(modName.substring(0, modName.lastIndexOf(".")));
                //} else {
                // jmods处理
                String jdkPath = this.config.getJdkPath();
                // 获取lib目录
                libPath = WoaUtil.getJfxLibPath(modName.substring(0, modName.lastIndexOf(".")), jdkPath);
                //}
                // 检查lib文件是否存在
                if (libPath != null) {
                    String finalJavafxPath = javafxPath;
                    // ms库文件
                    List<String> mslibs = JFXUtil.msLibNames();
                    // 遍历文件
                    FileUtil.getAllFiles(libPath.toFile(), (ExceptionConsumer<File>) file -> {
                        // 非库文件，跳过
                        if (!StringUtil.endsWithAny(file.getName(), ".dylib", ".dll", ".so")) {
                            return;
                        }
                        // 微软库依赖，跳过
                        if (mslibs.contains(file.getName())) {
                            return;
                        }
                        Path path2 = Paths.get(finalJavafxPath, file.getName());
                        if (Files.exists(path2)) {
                            return;
                        }
                        Files.copy(file.toPath(), path2);
                    });
                    FileUtil.del(libPath);
                    return;
                }
            }

            // ci环境下，windows arm64、macos x64默认不会复制lib
            if (SystemUtil.isCIEnv() && WoaUtil.isWoa()) {
                // if (SystemUtil.isCIEnv() && (WoaUtil.isWoa() || MacosUtil.isMacos_x64())) {
                return;
            }

            // 普通jar处理
            try (JarInputStream jarIn = new JarInputStream(new BufferedInputStream(new FileInputStream(src)))) {
                ZipEntry entry;
                while ((entry = jarIn.getNextJarEntry()) != null) {
                    if (entry.isDirectory()) {
                        continue;
                    }
                    // 匹配目标条目
                    if (entry.getName().equals(name)) {
                        Files.copy(jarIn, Paths.get(javafxPath, name));
                        break;
                    }
                }
            }
        } catch (Exception ex) {
            throw new RuntimeException(ex);
        }
    }

    /**
     * 处理二进制库
     *
     * @param src  路径
     * @param name 名称
     * @return 结果
     */
    private boolean handleBinLib(String src, String name) {
        boolean extEmpty = FileNameUtil.extName(name).isEmpty();
        boolean isNativeLib = NativeLibUtil.isNativeLibName(name);
        // 有扩展名，但非二进制库
        if (!extEmpty && !isNativeLib) {
            return true;
        }
        // 判断平台
        if (isNativeLib) {
            if (OSUtil.isMacOS() && !NativeLibUtil.isMacosLib(name)) {
                return false;
            }
            if (OSUtil.isLinux() && !NativeLibUtil.isLinuxLib(name)) {
                return false;
            }
            if (OSUtil.isWindows() && !NativeLibUtil.isWindowsLib(name)) {
                return false;
            }
            if (OSUtil.isAix() && !NativeLibUtil.isAixLib(name)) {
                return false;
            }
        }

        boolean result = false;
        try {
            // 普通jar处理
            try (JarInputStream jarIn = new JarInputStream(new BufferedInputStream(new FileInputStream(src)))) {
                ZipEntry entry;
                while ((entry = jarIn.getNextJarEntry()) != null) {
                    if (entry.isDirectory()) {
                        continue;
                    }
                    // 匹配目标条目
                    if (!entry.getName().equals(name)) {
                        continue;
                    }
                    // 只读头部
                    byte[] head = IOUtil.readAtMost(jarIn, 4096);
                    // 无扩展名，先判断是否库，不是库需保留
                    if (extEmpty && NativeArchDetector.detectFormat(head) == NativeFormat.UNKNOWN) {
                        return true;
                    }
                    // 判断库是否符合当前平台
                    result = NativeArchDetector.isCompatibleWithCurrentJvm(head);
                }
            }
        } catch (Exception ex) {
            throw new RuntimeException(ex);
        }
        return result;
    }

    /**
     * jar过滤
     *
     * @param src  源文件
     * @param name 名称
     * @return 结果
     */
    private boolean jarFilter(String src, String name) {
        // jar包不处理
        if (name.endsWith(".jar")) {
            return true;
        }
        JarConfig jarConfig = this.config.getJarConfig();
        if (jarConfig != null && jarConfig.isEnable()) {
            // jfx优化
            if (jarConfig.isJavafxOptimize() && src.endsWith(".jar") && StringUtil.containsAny(src, "javafx-media-", "javafx-graphics-", "javafx-web-") && NativeLibUtil.isNativeLibName(name)) {
                this.handleJfxLib(src, name);
                JulLog.info("Filtered JavaFX module file {}", name);
                return false;
            }
            // 二进制库优化
            if (jarConfig.isBinlibOptimize() && !this.handleBinLib(src, name)) {
                JulLog.info("Filtered native library {} for another platform", name);
                return false;
            }
            //            // 可执行程序优化
            //            if (jarConfig.isExecutableOptimize() && !OSUtil.isWindows() && StringUtil.endsWithAny(name, ".exe")) {
            //                JulLog.info("可执行程序:{}非当前平台，被过滤.", name);
            //                return false;
            //            }
        }

        // 其他文件
        boolean accept = this.filter.apply(name);
        if (!accept) {
            JulLog.info("Filtered file {}", name);
        }
        return accept;
    }

    /**
     * 按处理后的目录过滤jar条目
     *
     * @param src      来源jar
     * @param name     jar条目
     * @param jarUnDir jar解压目录
     * @return 是否保留
     */
    private boolean jarFilterFromDir(String src, String name, String jarUnDir) {
        // 目录项保留
        if (name.endsWith("/")) {
            return true;
        }
        // 文件已被清理
        Path path = Path.of(jarUnDir, name);
        if (!Files.isRegularFile(path)) {
            JulLog.info("Removed file {} from JAR directory", name);
            return false;
        }
        // 类库在mergeLibs中合并处理后的版本
        if (name.startsWith("BOOT-INF/lib/") && name.endsWith(".jar")) {
            return false;
        }
        return this.jarFilter(src, name);
    }

    /**
     * 处理类库
     *
     * @param jarUnDir 主jar解压目录
     */
    private void handleLibs(String jarUnDir) {
        JulLog.info("handleLibs start, jarUnDir: {}.", jarUnDir);
        List<Runnable> tasks = new ArrayList<>();
        List<File> files = FileUtil.getAllFiles(jarUnDir);
        AtomicReference<Exception> errRef = new AtomicReference<>();
        JarConfig jarConfig = this.config.getJarConfig();
        boolean removeEmpty = jarConfig != null && jarConfig.isEnable() && jarConfig.isRemoveEmpty();
        for (File file : files) {
            try {
                String extName = FileNameUtil.extName(file);
                // 移除空文件
                if (removeEmpty
                        && (FileNameUtil.isXmlType(extName) || FileNameUtil.isFxmlType(extName))
                        && XmlValidator.isEffectivelyEmpty(file.toPath())
                ) {
                    FileUtil.del(file);
                    JulLog.warn("Deleted empty XML file {}", file.getName());
                    continue;
                }
                // 非jar，跳过
                if (!JarUtil.isJar(file)) {
                    continue;
                }
                // 符合跳过jar，忽略文件
                if (!this.skipFilter.apply(file.getName())) {
                    JulLog.warn("Skipped library {}", file.getName());
                    continue;
                }
                // 符合排除jar，删除文件
                if (!this.filter.apply(file.getName())) {
                    FileUtil.del(file);
                    JulLog.warn("Excluded and deleted library {}", file.getName());
                    continue;
                }
                // 内容为空
                if (removeEmpty && !JarUtil.hasClass(file.getPath())) {
                    FileUtil.del(file);
                    JulLog.warn("Deleted empty library {}", file.getName());
                    continue;
                }
                // 添加到任务
                tasks.add(() -> {
                    try {
                        // 替换路径
                        JulLog.info("minimize jar: {}.", file.getName());
                        // 裁剪类库
                        PkgUtil.minimize(file.getPath(), file.getPath(), this::jarFilter);
                    } catch (Exception ex) {
                        JulLog.error("Exception caught", ex);
                        errRef.set(ex);
                    }
                });
            } catch (Exception ex) {
                JulLog.error("Exception caught", ex);
                throw new RuntimeException(ex);
            }
        }
        // 执行任务
        ThreadUtil.submitSmart(tasks);
        // 抛出异常
        if (errRef.get() != null) {
            throw new RuntimeException(errRef.get());
        }
        JulLog.info("handleLibs finish.");
    }

    /**
     * 同步类库索引，移除已删除的类库
     *
     * @param jarUnDir 主jar解压目录
     */
    private void updateClasspathIndex(String jarUnDir) throws Exception {
        Path indexPath = Path.of(jarUnDir, "BOOT-INF", "classpath.idx");
        if (!Files.isRegularFile(indexPath)) {
            return;
        }
        List<String> oldLines = Files.readAllLines(indexPath, StandardCharsets.UTF_8);
        List<String> newLines = new ArrayList<>(oldLines.size());
        boolean changed = false;
        for (String line : oldLines) {
            String dependency = this.classpathDependency(line);
            if (dependency != null && !Files.isRegularFile(Path.of(jarUnDir, dependency))) {
                JulLog.warn("Deleted stale library index {}", dependency);
                changed = true;
                continue;
            }
            newLines.add(line);
        }
        if (changed) {
            Files.write(indexPath, newLines, StandardCharsets.UTF_8);
            JulLog.info("Synchronized library index: {}", indexPath);
        }
    }

    /**
     * 获取类库索引中的依赖路径
     *
     * @param line 索引行
     * @return 依赖路径
     */
    private String classpathDependency(String line) {
        int start = line.indexOf('"');
        int end = line.lastIndexOf('"');
        if (start < 0 || end <= start) {
            return null;
        }
        String dependency = line.substring(start + 1, end);
        if (dependency.startsWith("BOOT-INF/lib/") && dependency.endsWith(".jar")) {
            return dependency;
        }
        return null;
    }

    /**
     * 合并类库
     *
     * @param jarUnDir 主jar解压目录
     * @param mainJar  主jar
     * @param jdkPath  jdk路径
     */
    private void mergeLibs(String jarUnDir, String mainJar, String jdkPath) {
        JulLog.info("mergeLibs start, jarUnDir: {} mainJar: {}.", jarUnDir, mainJar);
        // 新jar文件
        File mainJarNewFile = new File(jarUnDir, "temp.jar");
        // 复制解压目录
        FileUtil.copy(new File(mainJar), mainJarNewFile, false);
        // 解压目录
        File dir = new File(jarUnDir);
        // lib目录合并
        if (FileUtil.exists(jarUnDir + "/BOOT-INF/lib")) {
            this.updateJar(jdkPath, dir, mainJarNewFile, "./BOOT-INF/lib");
        } else {
            List<File> files = FileUtil.getAllFiles(dir);
            files = files.parallelStream().filter(f -> f.isFile() && f.getName().endsWith(".jar")).toList();
            for (File file : files) {
                String fName = file.getPath().replace(dir.getPath(), "");
                this.updateJar(jdkPath, dir, mainJarNewFile, "." + fName);
            }
        }
        if (FileUtil.exists(jarUnDir + "/BOOT-INF/classpath.idx")) {
            this.updateJar(jdkPath, dir, mainJarNewFile, "./BOOT-INF/classpath.idx");
        }
        FileUtil.move(mainJarNewFile, new File(mainJar), true);
        JulLog.info("mergeLibs finish.");
    }

    /**
     * 更新jar条目
     *
     * @param jdkPath jdk路径
     * @param dir     工作目录
     * @param jar     jar文件
     * @param paths   条目路径
     */
    private void updateJar(String jdkPath, File dir, File jar, String... paths) {
        List<String> cmdList = new ArrayList<>();
        cmdList.add("jar");
        cmdList.add("-uvf0");
        cmdList.add(jar.getName());
        cmdList.addAll(List.of(paths));
        String[] cmdArr = PkgUtil.getJDKExecCMD(jdkPath, cmdList.toArray(String[]::new));
        String cmdStr = StringUtil.join(" ", cmdArr);
        JulLog.info(cmdStr);
        ProcessExecResult result = RuntimeUtil.execForResult(cmdArr, null, dir);
        if (!result.isSuccess()) {
            JulLog.error("Jar error:{} exitCode:{}", result.getError(), result.getExitCode());
            throw new RuntimeException("Jar error:" + result.getError() + " exitCode:" + result.getExitCode());
        }
    }

}
