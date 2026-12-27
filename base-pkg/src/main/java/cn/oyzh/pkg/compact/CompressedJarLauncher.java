package cn.oyzh.pkg.compact;

import org.tukaani.xz.XZInputStream;

import java.io.BufferedOutputStream;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.net.URI;
import java.net.URISyntaxException;
import java.net.URL;
import java.nio.channels.FileChannel;
import java.nio.channels.FileLock;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.charset.StandardCharsets;
import java.nio.file.DirectoryStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.nio.file.StandardOpenOption;
import java.nio.file.attribute.PosixFileAttributeView;
import java.nio.file.attribute.PosixFilePermission;
import java.security.MessageDigest;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentSkipListMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.jar.Attributes;
import java.util.jar.JarEntry;
import java.util.jar.JarFile;
import java.util.jar.JarOutputStream;
import java.util.jar.Manifest;
import java.util.stream.Stream;
import java.util.zip.CRC32;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;

/**
 * 压缩 JAR 的通用启动器。
 * <p>
 * 启动器根据当前用户和自身 JAR 的 SHA-256 选择缓存目录，并行重建应用和依赖 JAR，
 * 再在当前 JVM（AOT/AppCDS 关闭）或独立子 JVM（AOT 或 AppCDS 开启）中启动实际主类。
 *
 * @author oyzh
 * @since 2026-11-13
 */
public final class CompressedJarLauncher {

    private static final String PAYLOAD_INDEX_ENTRY = "META-INF/compact-index.tsv";
    private static final String APPLICATION_PREFIX = "a/";
    private static final String DEPENDENCY_PREFIX = "d/";
    private static final String APPLICATION_JAR = "application.jar";
    private static final String CACHE_DIRECTORY_PROPERTY = "compact.jar.cache.dir";
    private static final String UNPACK_THREADS_PROPERTY = "compact.jar.unpack.threads";
    private static final String CACHE_MODE_PROPERTY = "compact.jar.cache.mode";
    private static final int IO_BUFFER_SIZE = 256 * 1024;
    private static final ThreadLocal<byte[]> COPY_BUFFERS =
            ThreadLocal.withInitial(() -> new byte[IO_BUFFER_SIZE]);
    //    private static final String RESTART_CLASSPATH_PROPERTY = "compact.jar.restart.classpath";
    //    private static final String RESTART_START_CLASS_PROPERTY = "compact.jar.restart.start.class";

    /**
     * 缓存 JAR 条目写入模式；默认压缩缓存以节省磁盘。
     */
    private enum CacheMode {
        DEFLATE("deflate"),
        STORED("stored"),
        HYBRID("hybrid");

        private final String value;

        /**
         * 构造CacheMode实例
         *
         * @param value 值
         */
        CacheMode(String value) {
            this.value = value;
        }
    }

    /**
     * HYBRID 模式下直接存储通常已经压缩、再次 DEFLATE 收益有限的资源。
     */
    private static Set<String> hybridStoredExtensions;

    /**
     * 获取hybridStoredExtensions
     *
     * @return 结果字符串
     */
    private static synchronized Set<String> hybridStoredExtensions() {
        if (hybridStoredExtensions == null) {
            hybridStoredExtensions = Set.of(
                    "7z", "aac", "apk", "appimage", "avi", "bz2", "deb", "dmg", "docx", "ear", "epub",
                    "flac", "gif", "gz", "ico", "ipa", "jpeg", "jpg", "lz4", "m4a", "m4v",
                    "jar", "mkv", "mov", "mp3", "mp4", "mpeg", "mpg", "ods", "odt", "ogg",
                    "opus", "pdf", "png", "pptx", "rar", "rpm", "svgz", "tgz", "tif", "tiff",
                    "war", "wav", "webm", "webp", "whl", "woff", "woff2", "xlsx", "xz",
                    "zip", "zst");
        }
        return hybridStoredExtensions;
    }

    /**
     * 构造CompressedJarLauncher实例
     */
    private CompressedJarLauncher() {
    }

    /**
     * 压缩 JAR 的启动入口。
     *
     * @param args 传递给实际应用主类的参数
     * @throws Exception 缓存准备或子进程启动失败
     */
    public static void main(String[] args) throws Exception {
        Path launcherJar = getLauncherJar();
        Manifest manifest = readManifest(launcherJar);
        String payloadEntry = required(manifest, "Payload-Entry");
        String startClass = required(manifest, "Start-Class");
        String payloadSha256 = required(manifest, "Payload-SHA256");
        String applicationSha256 = required(manifest, "Application-JAR-SHA256");
        List<Long> payloadChunkSizes = parseChunkSizes(manifest);
        int dependencyCount = parseDependencyCount(manifest);
        String launcherSha256 = sha256(launcherJar);
        Path cache = cacheDirectory(launcherSha256);
        String applicationId = CacheRetentionManager.applicationId(startClass);
        int status;
        try (CacheRetentionManager.UsageLock ignored = CacheRetentionManager.acquire(cache)) {
            prepareCache(launcherJar, cache, payloadEntry, launcherSha256, payloadSha256,
                    applicationSha256, payloadChunkSizes, dependencyCount, resolveCacheMode());
            CacheRetentionManager.markUsed(cache, applicationId);
            try {
                status = launch(cache, startClass, args, launcherSha256, applicationId);
            } finally {
                CacheRetentionManager.markUsed(cache, applicationId);
            }
        }
        System.exit(status);
    }

    /**
     * 获取LauncherJar
     *
     * @return 获取到的LauncherJar
     * @throws URISyntaxException 异常
     */
    private static Path getLauncherJar() throws URISyntaxException {
        Path path = Paths.get(CompressedJarLauncher.class.getProtectionDomain().getCodeSource().getLocation().toURI());
        if (!Files.isRegularFile(path)) {
            throw new IllegalStateException("Launcher must run from a jar");
        }
        return path.toAbsolutePath();
    }

    /**
     * 读取Manifest
     *
     * @param launcherJar launcherJar
     * @return 处理结果
     * @throws IOException 异常
     */
    private static Manifest readManifest(Path launcherJar) throws IOException {
        try (JarFile jarFile = new JarFile(launcherJar.toFile())) {
            Manifest manifest = jarFile.getManifest();
            if (manifest == null) {
                throw new IOException("Missing launcher manifest");
            }
            return manifest;
        }
    }

    /**
     * 提前准备指定压缩 JAR 的运行缓存，适合在安装或打包阶段调用。
     *
     * @param launcherJar 压缩后的可执行 JAR
     * @throws Exception 缓存创建失败
     */
    public static void warmCache(Path launcherJar) throws Exception {
        Path absoluteLauncherJar = launcherJar.toAbsolutePath();
        Manifest manifest = readManifest(absoluteLauncherJar);
        String payloadEntry = required(manifest, "Payload-Entry");
        String payloadSha256 = required(manifest, "Payload-SHA256");
        String applicationSha256 = required(manifest, "Application-JAR-SHA256");
        List<Long> payloadChunkSizes = parseChunkSizes(manifest);
        int dependencyCount = parseDependencyCount(manifest);
        String launcherSha256 = sha256(absoluteLauncherJar);
        Path cache = cacheDirectory(launcherSha256);
        String applicationId = CacheRetentionManager.applicationId(required(manifest, "Start-Class"));
        try (CacheRetentionManager.UsageLock ignored = CacheRetentionManager.acquire(cache)) {
            prepareCache(absoluteLauncherJar, cache, payloadEntry, launcherSha256, payloadSha256,
                    applicationSha256, payloadChunkSizes, dependencyCount, resolveCacheMode());
            CacheRetentionManager.markUsed(cache, applicationId);
        }
    }

    /**
     * 获取required
     *
     * @param manifest manifest
     * @param name 名称
     * @return 结果字符串
     */
    private static String required(Manifest manifest, String name) {
        String value = manifest.getMainAttributes().getValue(name);
        if (value == null || value.isBlank()) {
            throw new IllegalStateException("Missing manifest attribute: " + name);
        }
        return value;
    }

    /**
     * 读取并校验 payload 分块长度；旧格式没有分块信息时按单个 XZ 流处理。
     *
     * @param manifest 参数
     */
    private static List<Long> parseChunkSizes(Manifest manifest) {
        String value = manifest.getMainAttributes().getValue("Payload-Chunk-Sizes");
        if (value == null || value.isBlank()) {
            return List.of(-1L);
        }
        List<Long> sizes = new ArrayList<>();
        for (String item : value.split(",")) {
            long size = Long.parseLong(item.trim());
            if (size <= 0) {
                throw new IllegalArgumentException("Invalid payload chunk size: " + size);
            }
            sizes.add(size);
        }
        return List.copyOf(sizes);
    }

    /**
     * 读取预期依赖数量；旧格式没有该属性时仅校验依赖 ID 是否连续。
     *
     * @param manifest 参数
     */
    private static int parseDependencyCount(Manifest manifest) {
        String value = manifest.getMainAttributes().getValue("Dependency-Count");
        if (value == null || value.isBlank()) {
            return -1;
        }
        int count = Integer.parseInt(value.trim());
        if (count < 0) {
            throw new IllegalArgumentException("Invalid dependency count: " + count);
        }
        return count;
    }

    /**
     * 根据当前用户和压缩 JAR 的完整 SHA-256 选择缓存目录。
     * <p>
     * 用户标识会散列为稳定目录名，因此不同系统用户即使运行完全相同的 JAR，
     * 也不会共享或覆盖彼此无权访问的缓存；同一用户仍可跨进程复用缓存。
     *
     * @param launcherSha256 launcherSha256
     */
    private static Path cacheDirectory(String launcherSha256) throws Exception {
        String configured = System.getProperty(CACHE_DIRECTORY_PROPERTY);
        Path root = configured == null || configured.isBlank() ? defaultCacheRoot() : Paths.get(configured);
        return root.toAbsolutePath().normalize()
                .resolve(userCacheId())
                .resolve(launcherSha256);
    }

    /**
     * 默认缓存放在当前用户主目录下，避免多用户共享临时目录时发生目录所有权冲突。
     */
    private static Path defaultCacheRoot() {
        String userHome = System.getProperty("user.home");
        if (userHome == null || userHome.isBlank()) {
            throw new IllegalStateException("Missing system property: user.home");
        }
        return Paths.get(userHome, ".cache", "compact-jar-cache");
    }

    /**
     * 生成不含用户名明文的稳定用户缓存标识；用户名或主目录变化后允许重新创建缓存。
     */
    private static String userCacheId() throws Exception {
        String userName = System.getProperty("user.name", "");
        String userHome = System.getProperty("user.home", "");
        byte[] identity = ("user.name=" + userName + "\nuser.home=" + userHome)
                .getBytes(StandardCharsets.UTF_8);
        return toHex(MessageDigest.getInstance("SHA-256").digest(identity)).substring(0, 16);
    }

    /**
     * 解析缓存 JAR 写入模式；默认使用 STORED 换取首次启动速度，DEFLATE 用 CPU 换取磁盘空间。
     */
    private static CacheMode resolveCacheMode() {
        String value = System.getProperty(CACHE_MODE_PROPERTY);
        if (value == null || value.isBlank()) {
            return CacheMode.STORED;
        }
        for (CacheMode mode : CacheMode.values()) {
            if (mode.value.equalsIgnoreCase(value.trim())) {
                return mode;
            }
        }
        throw new IllegalArgumentException(
                CACHE_MODE_PROPERTY + " must be 'deflate', 'stored' or 'hybrid': " + value);
    }

    /**
     * 判断条目是否属于 HYBRID 模式的直接存储扩展名；未知、类文件和普通文本仍使用 DEFLATE。
     *
     * @param name 名称
     */
    private static boolean isHybridStoredEntry(String name) {
        int separator = Math.max(name.lastIndexOf('/'), name.lastIndexOf('\\'));
        int dot = name.lastIndexOf('.');
        if (dot <= separator || dot == name.length() - 1) {
            return false;
        }
        String extension = name.substring(dot + 1).toLowerCase(Locale.ROOT);
        return hybridStoredExtensions().contains(extension);
    }

    /**
     * 使用文件锁准备缓存；只有完整重建成功后才写入校验标记。
     *
     * @param launcherJar launcherJar
     * @param cache 缓存
     * @param payloadEntry 负载条目
     * @param launcherSha256 launcherSha256
     * @param payloadSha256 负载Sha256
     * @param applicationSha256 applicationSha256
     * @param payloadChunkSizes 负载数据块Sizes
     * @param dependencyCount dependency数量
     * @param cacheMode 缓存模式
     */
    private static void prepareCache(Path launcherJar, Path cache, String payloadEntry, String launcherSha256,
                                     String payloadSha256, String applicationSha256,
                                     List<Long> payloadChunkSizes, int dependencyCount, CacheMode cacheMode) throws Exception {
        createPrivateDirectories(cache.getParent());
        createPrivateDirectories(cache);
        Path lockPath = cache.resolve("cache.lock");
        try (FileChannel channel = FileChannel.open(lockPath, StandardOpenOption.CREATE, StandardOpenOption.WRITE);
             FileLock ignored = channel.lock()) {
            if (isCacheValid(cache, launcherSha256, payloadSha256, applicationSha256, cacheMode)) {
                return;
            }
            clearCache(cache, lockPath);
            try (JarFile launcher = new JarFile(launcherJar.toFile())) {
                unpackPayload(launcher, payloadEntry, payloadChunkSizes, dependencyCount, cache, cacheMode);
            }
            String marker = "launcher=" + launcherSha256 + "\n"
                    + "payload=" + payloadSha256 + "\n"
                    + "application=" + applicationSha256 + "\n"
                    + "cache-mode=" + cacheMode.value + "\n"
                    + "classpath-order=" + sha256(cache.resolve("classpath.order")) + "\n";
            Files.writeString(cache.resolve("cache.ok"), marker, StandardCharsets.UTF_8);
        }
    }

    /**
     * 创建仅当前用户可访问的缓存目录；非 POSIX 文件系统使用其默认访问控制。
     *
     * @param directory 目录
     */
    private static void createPrivateDirectories(Path directory) throws IOException {
        Files.createDirectories(directory);
        if (Files.getFileAttributeView(directory, PosixFileAttributeView.class) == null) {
            return;
        }
        Files.setPosixFilePermissions(directory, Set.of(
                PosixFilePermission.OWNER_READ,
                PosixFilePermission.OWNER_WRITE,
                PosixFilePermission.OWNER_EXECUTE));
    }

    /**
     * 检查缓存标记和必要文件，防止使用不完整或旧版本缓存。
     *
     * @param cache 缓存
     * @param launcherSha256 launcherSha256
     * @param payloadSha256 负载Sha256
     * @param applicationSha256 applicationSha256
     * @param cacheMode 缓存模式
     */
    private static boolean isCacheValid(Path cache, String launcherSha256, String payloadSha256,
                                        String applicationSha256, CacheMode cacheMode) throws Exception {
        Path marker = cache.resolve("cache.ok");
        if (!Files.isRegularFile(marker) || !Files.isRegularFile(cache.resolve(APPLICATION_JAR))
                || !Files.isRegularFile(cache.resolve("classpath.order")) || !Files.isRegularFile(cache.resolve("classpath.jar"))) {
            return false;
        }
        String value = Files.readString(marker, StandardCharsets.UTF_8);
        if (!value.contains("launcher=" + launcherSha256)
                || !value.contains("payload=" + payloadSha256)
                || !value.contains("application=" + applicationSha256)
                || !value.contains("cache-mode=" + cacheMode.value)
                || !value.contains("classpath-order=" + sha256(cache.resolve("classpath.order")))) {
            return false;
        }
        Path lib = cache.resolve("lib");
        if (!Files.isDirectory(lib)) {
            return false;
        }
        List<String> dependencies = Files.readAllLines(cache.resolve("classpath.order"), StandardCharsets.UTF_8);
        for (String dependency : dependencies) {
            if (!isSafeDependencyName(dependency)
                    || !Files.isRegularFile(lib.resolve(dependency))) {
                return false;
            }
        }
        return true;
    }

    /**
     * 判断是否为SafeDependency名称
     *
     * @param name 名称
     * @return 是否满足条件
     */
    private static boolean isSafeDependencyName(String name) {
        return name != null && !name.isBlank() && !name.equals(".") && !name.equals("..")
                && name.endsWith(".jar")
                && name.indexOf('/') < 0 && name.indexOf('\\') < 0
                && name.indexOf('\t') < 0 && name.indexOf('\r') < 0 && name.indexOf('\n') < 0;
    }

    /**
     * 清空缓存
     *
     * @param cache 缓存
     * @param lockPath 锁路径
     * @throws IOException 异常
     */
    private static void clearCache(Path cache, Path lockPath) throws IOException {
        try (DirectoryStream<Path> entries = Files.newDirectoryStream(cache)) {
            for (Path entry : entries) {
                if (!entry.equals(lockPath)) {
                    deleteTree(entry);
                }
            }
        }
    }

    /**
     * 删除树
     *
     * @param path 路径
     * @throws IOException 异常
     */
    private static void deleteTree(Path path) throws IOException {
        if (!Files.exists(path)) {
            return;
        }
        try (Stream<Path> paths = Files.walk(path)) {
            for (Path item : paths.sorted(Comparator.reverseOrder()).toList()) {
                Files.deleteIfExists(item);
            }
        }
    }

    /**
     * 移动Atomically
     *
     * @param source 来源
     * @param target 目标
     * @throws IOException 异常
     */
    private static void moveAtomically(Path source, Path target) throws IOException {
        try {
            Files.move(source, target, StandardCopyOption.ATOMIC_MOVE);
        } catch (AtomicMoveNotSupportedException ex) {
            Files.move(source, target, StandardCopyOption.REPLACE_EXISTING);
        }
    }

    /**
     * 解压多段 payload，并以有限并发重建应用 JAR 和依赖 JAR。
     * <p>
     * 每段都是独立 XZ 流。读取线程只保留尚未处理的压缩分块，
     * 解压线程每完成一个依赖 JAR 就立即交给重建线程，避免累计完整解压数据。
     *
     * @param launcher 参数
     * @param payloadEntryName 负载条目名称
     * @param payloadChunkSizes 负载数据块Sizes
     * @param dependencyCount dependency数量
     * @param cache 缓存
     * @param cacheMode 缓存模式
     */
    private static void unpackPayload(JarFile launcher, String payloadEntryName, List<Long> payloadChunkSizes,
                                      int dependencyCount, Path cache, CacheMode cacheMode) throws Exception {
        JarEntry payloadEntry = launcher.getJarEntry(payloadEntryName);
        if (payloadEntry == null) {
            throw new IOException("Missing launcher payload: " + payloadEntryName);
        }
        Path lib = cache.resolve("lib");
        Files.createDirectories(lib);
        Map<Integer, String> dependencies = new ConcurrentSkipListMap<>();
        AtomicBoolean applicationPayloadSeen = new AtomicBoolean();
        validateChunkSizes(payloadChunkSizes, payloadEntry.getSize());
        int defaultUnpackThreads = Math.min(payloadChunkSizes.size(),
                Math.clamp(Runtime.getRuntime().availableProcessors(), 1, 6));
        int unpackThreads = Integer.getInteger(UNPACK_THREADS_PROPERTY, defaultUnpackThreads);
        //        if (unpackThreads < 1 || unpackThreads > 16) {
        //            throw new IllegalArgumentException(UNPACK_THREADS_PROPERTY + " must be between 1 and 16");
        //        }
        if (unpackThreads < 1) {
            unpackThreads = 1;
        }
        int decodeThreads = Math.min(payloadChunkSizes.size(), unpackThreads);
        ExecutorService decodeExecutor = Executors.newFixedThreadPool(decodeThreads);
        List<Future<?>> decodeJobs = new ArrayList<>();
        try {
            try (InputStream payload = launcher.getInputStream(payloadEntry)) {
                for (long chunkSize : payloadChunkSizes) {
                    byte[] compressedChunk = readChunk(payload, chunkSize, payloadEntry.getSize());
                    decodeJobs.add(decodeExecutor.submit(() -> {
                        unpackChunk(compressedChunk, cache, dependencies, applicationPayloadSeen, cacheMode);
                        return null;
                    }));
                }
                if (payload.read() >= 0) {
                    throw new IOException("Trailing bytes after payload chunks");
                }
            }
            for (Future<?> job : decodeJobs) {
                job.get();
            }
            if (!applicationPayloadSeen.get()) {
                throw new IOException("Missing application payload");
            }
            validateDependencies(dependencies, dependencyCount);
        } finally {
            cancelJobs(decodeJobs);
            decodeExecutor.shutdownNow();
        }
        Files.write(cache.resolve("classpath.order"), dependencies.values(), StandardCharsets.UTF_8);
        writeClasspathJar(cache, dependencies.values());
    }

    /**
     * 校验所有依赖 ID 连续且数量与 Manifest 一致，避免部分 payload 被误认为完整缓存。
     *
     * @param dependencies 参数
     * @param expectedCount expected数量
     */
    private static void validateDependencies(Map<Integer, String> dependencies, int expectedCount) throws IOException {
        if (expectedCount >= 0 && dependencies.size() != expectedCount) {
            throw new IOException("Dependency count mismatch: expected=" + expectedCount + ", actual=" + dependencies.size());
        }
        for (int id = 0; id < dependencies.size(); id++) {
            if (!dependencies.containsKey(id)) {
                throw new IOException("Missing dependency id: " + id);
            }
        }
    }

    /**
     * 校验 Manifest 分块长度总和，防止截断、重复或伪造的 payload 布局进入缓存。
     *
     * @param chunkSizes 数据块Sizes
     * @param payloadSize 负载大小
     */
    private static void validateChunkSizes(List<Long> chunkSizes, long payloadSize) throws IOException {
        if (payloadSize < 0 || (chunkSizes.size() == 1 && chunkSizes.get(0) < 0)) {
            return;
        }
        long total = 0;
        for (long chunkSize : chunkSizes) {
            if (chunkSize <= 0 || total > Long.MAX_VALUE - chunkSize) {
                throw new IOException("Invalid payload chunk sizes");
            }
            total += chunkSize;
        }
        if (total != payloadSize) {
            throw new IOException("Payload chunk sizes do not match payload entry size");
        }
    }

    /**
     * 按 Manifest 长度读取一个独立 XZ 块，避免把整个 payload 同时载入内存。
     *
     * @param payload 负载
     * @param declaredSize declared大小
     * @param totalSize 总数大小
     */
    private static byte[] readChunk(InputStream payload, long declaredSize, long totalSize) throws IOException {
        if (declaredSize < 0) {
            return payload.readAllBytes();
        }
        if (declaredSize > Integer.MAX_VALUE || (totalSize >= 0 && declaredSize > totalSize)) {
            throw new IOException("Invalid payload chunk size: " + declaredSize);
        }
        byte[] data = payload.readNBytes((int) declaredSize);
        if (data.length != declaredSize) {
            throw new IOException("Unexpected end of payload chunk");
        }
        return data;
    }

    /**
     * 解压一个独立 XZ 块，并直接流式写入应用或依赖 JAR。
     * <p>
     * 不再把整个 JAR 的条目收集到内存队列中，单个超大资源也只使用固定大小的复制缓冲区。
     *
     * @param compressedChunk compressed数据块
     * @param cache 缓存
     * @param dependencies 参数
     * @param applicationPayloadSeen application负载Seen
     * @param cacheMode 缓存模式
     */
    private static void unpackChunk(byte[] compressedChunk, Path cache, Map<Integer, String> dependencies,
                                    AtomicBoolean applicationPayloadSeen, CacheMode cacheMode) throws Exception {
        Path lib = cache.resolve("lib");
        Path applicationTarget = cache.resolve(APPLICATION_JAR);
        JarTarget application = null;
        JarTarget dependency = null;
        int currentId = -1;
        boolean success = false;
        try (XZInputStream xz = new XZInputStream(new ByteArrayInputStream(compressedChunk));
             ZipInputStream zip = new ZipInputStream(xz)) {
            ZipEntry entry;
            while ((entry = zip.getNextEntry()) != null) {
                if (PAYLOAD_INDEX_ENTRY.equals(entry.getName())) {
                    parseIndex(zip.readAllBytes(), dependencies);
                    continue;
                }
                String name = entry.getName();
                if (name.startsWith(APPLICATION_PREFIX)) {
                    if (application == null) {
                        if (!applicationPayloadSeen.compareAndSet(false, true)) {
                            throw new IOException("Duplicate application payload");
                        }
                        application = new JarTarget(applicationTarget, cacheMode);
                    }
                    application.add(entry.getName().substring(APPLICATION_PREFIX.length()), entry, zip);
                    continue;
                }
                if (!name.startsWith(DEPENDENCY_PREFIX)) {
                    throw new IOException("Unknown payload entry: " + name);
                }
                String relative = name.substring(DEPENDENCY_PREFIX.length());
                int separator = relative.indexOf('/');
                if (separator <= 0 || separator == relative.length() - 1) {
                    throw new IOException("Invalid payload entry: " + name);
                }
                int id = Integer.parseInt(relative.substring(0, separator));
                if (id < 0) {
                    throw new IOException("Invalid dependency id: " + id);
                }
                String originalName = relative.substring(separator + 1);
                if (id != currentId) {
                    String dependencyName = dependencies.get(id);
                    if (dependencyName == null) {
                        throw new IOException("Missing dependency index: " + id);
                    }
                    if (dependency != null) {
                        dependency.commit();
                    }
                    dependency = new JarTarget(lib.resolve(dependencyName), cacheMode);
                    currentId = id;
                }
                dependency.add(originalName, entry, zip);
            }
            if (dependency != null) {
                dependency.commit();
                dependency = null;
            }
            if (application != null) {
                application.commit();
                application = null;
            }
            success = true;
        } finally {
            if (!success) {
                closeQuietly(dependency);
                closeQuietly(application);
            }
        }
    }

    /**
     * 取消尚未执行或仍在执行的任务，保证异常路径能够尽快释放线程。
     *
     * @param jobs 参数
     */
    private static void cancelJobs(Iterable<? extends Future<?>> jobs) {
        for (Future<?> job : jobs) {
            job.cancel(true);
        }
    }

    /**
     * 关闭Quietly
     *
     * @param target 目标
     */
    private static void closeQuietly(JarTarget target) {
        if (target != null) {
            try {
                target.close();
            } catch (IOException ignored) {
            }
        }
    }

    /**
     * 使用工作线程私有的大缓冲区复制 ZIP 条目，减少首次缓存重建时的系统调用。
     *
     * @param input 输入
     * @param output 输出
     */
    private static void copy(InputStream input, OutputStream output) throws IOException {
        byte[] buffer = COPY_BUFFERS.get();
        int length;
        while ((length = input.read(buffer)) >= 0) {
            output.write(buffer, 0, length);
        }
    }

    /**
     * 目标 JAR 的流式写入器；提交前只保留临时文件，不保留条目内容。
     */
    private static final class JarTarget implements AutoCloseable {
        private final Path target;
        private final Path temporary;
        private final JarOutputStream output;
        private final CacheMode cacheMode;
        private boolean committed;

        /**
         * 构造JarTarget实例
         *
         * @param target 目标
         * @param cacheMode 缓存模式
         * @throws IOException 异常
         */
        private JarTarget(Path target, CacheMode cacheMode) throws IOException {
            this.target = target;
            this.temporary = target.resolveSibling(target.getFileName() + ".tmp");
            this.output = new JarOutputStream(
                    new BufferedOutputStream(Files.newOutputStream(temporary), IO_BUFFER_SIZE));
            this.cacheMode = cacheMode;
            if (cacheMode == CacheMode.DEFLATE) {
                this.output.setLevel(java.util.zip.Deflater.BEST_SPEED);
            }
        }

        /**
         * 添加
         *
         * @param name 名称
         * @param sourceEntry 来源条目
         * @param input 输入
         * @throws IOException 异常
         */
        private void add(String name, ZipEntry sourceEntry, InputStream input) throws IOException {
            if (cacheMode == CacheMode.STORED
                    || (cacheMode == CacheMode.HYBRID && isHybridStoredEntry(name))) {
                addStored(name, sourceEntry, input);
                return;
            }
            ZipEntry outputEntry = new ZipEntry(name);
            if (sourceEntry.getTime() >= 0) {
                outputEntry.setTime(sourceEntry.getTime());
            }
            output.putNextEntry(outputEntry);
            copy(input, output);
            output.closeEntry();
        }

        /**
         * STORED 条目必须在写入前提供长度和 CRC。正常 payload 已保存元数据；
         * 旧格式元数据不完整时先流式写入临时文件，避免占用大块堆内存。
         *
         * @param name 名称
         * @param sourceEntry 来源条目
         * @param input 输入
         */
        private void addStored(String name, ZipEntry sourceEntry, InputStream input) throws IOException {
            long size = sourceEntry.getSize();
            long crc = sourceEntry.getCrc();
            if (size >= 0 && crc >= 0) {
                writeStoredEntry(name, input, size, crc, sourceEntry.getTime());
                return;
            }
            Path entryTemporary = Files.createTempFile(temporary.getParent(), "compact-entry-", ".tmp");
            try {
                CRC32 checksum = new CRC32();
                long total = 0;
                try (OutputStream fileOutput = Files.newOutputStream(entryTemporary)) {
                    byte[] buffer = new byte[IO_BUFFER_SIZE];
                    int length;
                    while ((length = input.read(buffer)) >= 0) {
                        fileOutput.write(buffer, 0, length);
                        checksum.update(buffer, 0, length);
                        total += length;
                    }
                }
                try (InputStream fileInput = Files.newInputStream(entryTemporary)) {
                    writeStoredEntry(name, fileInput, total, checksum.getValue(), sourceEntry.getTime());
                }
            } finally {
                Files.deleteIfExists(entryTemporary);
            }
        }

        /**
         * 写入Stored条目
         *
         * @param name 名称
         * @param input 输入
         * @param size 大小
         * @param crc crc
         * @param time 时间
         * @throws IOException 异常
         */
        private void writeStoredEntry(String name, InputStream input, long size, long crc, long time) throws IOException {
            ZipEntry outputEntry = new ZipEntry(name);
            outputEntry.setMethod(ZipEntry.STORED);
            outputEntry.setSize(size);
            outputEntry.setCompressedSize(size);
            outputEntry.setCrc(crc);
            if (time >= 0) {
                outputEntry.setTime(time);
            }
            output.putNextEntry(outputEntry);
            copy(input, output);
            output.closeEntry();
        }

        /**
         * 执行commit处理
         *
         * @throws IOException 异常
         */
        private void commit() throws IOException {
            output.close();
            moveAtomically(temporary, target);
            committed = true;
        }

        @Override
        public void close() throws IOException {
            if (!committed) {
                output.close();
                Files.deleteIfExists(temporary);
            }
        }
    }

    /**
     * 生成 Manifest 路径 JAR，避免把完整依赖列表写入子进程命令行。
     *
     * @param cache 缓存
     * @param dependencies 参数
     */
    private static void writeClasspathJar(Path cache, Iterable<String> dependencies) throws Exception {
        StringBuilder classPath = new StringBuilder(new URI(null, null, APPLICATION_JAR, null).toASCIIString());
        for (String dependency : dependencies) {
            classPath.append(' ').append(new URI(null, null, "lib/" + dependency, null).toASCIIString());
        }
        Manifest manifest = new Manifest();
        manifest.getMainAttributes().put(Attributes.Name.MANIFEST_VERSION, "1.0");
        manifest.getMainAttributes().putValue("Class-Path", classPath.toString());
        Path target = cache.resolve("classpath.jar");
        Path temporary = cache.resolve("classpath.jar.tmp");
        try {
            try (JarOutputStream output = new JarOutputStream(new BufferedOutputStream(Files.newOutputStream(temporary)), manifest)) {
            }
            moveAtomically(temporary, target);
        } finally {
            Files.deleteIfExists(temporary);
        }
    }

    /**
     * 解析索引
     *
     * @param data 数据
     * @param dependencies dependencies
     */
    private static void parseIndex(byte[] data, Map<Integer, String> dependencies) {
        String value = new String(data, StandardCharsets.UTF_8);
        boolean formatSeen = false;
        for (String line : value.split("\\R")) {
            if (line.startsWith("format\t")) {
                if (!"format\t1".equals(line)) {
                    throw new IllegalArgumentException("Unsupported payload index format: " + line);
                }
                formatSeen = true;
                continue;
            }
            String[] fields = line.split("\t", 2);
            if (fields.length != 2) {
                throw new IllegalArgumentException("Invalid payload index line: " + line);
            }
            int id = Integer.parseInt(fields[0]);
            String name = fields[1];
            if (id < 0 || !isSafeDependencyName(name)) {
                throw new IllegalArgumentException("Invalid payload dependency: " + line);
            }
            String previous = dependencies.putIfAbsent(id, name);
            if (previous != null && !previous.equals(name)) {
                throw new IllegalArgumentException("Conflicting payload dependency id: " + id);
            }
        }
        if (!formatSeen) {
            throw new IllegalArgumentException("Missing payload index format");
        }
    }

    /**
     * 启动实际应用；AOT 开启时优先使用 AOT 缓存（Java 24+），否则回退 AppCDS
     * （Java 10+）。两者都不可用时直接使用当前 JVM。
     *
     * @param cache 缓存
     * @param startClass start类
     * @param args 参数
     * @param applicationIdentity applicationIdentity
     * @param applicationId application标识
     */
    private static int launch(Path cache, String startClass, String[] args, String applicationIdentity,
                              String applicationId) throws Exception {
        CacheRetentionManager.cleanupAsync(cache, applicationId);
        try (AotCacheManager.Session aot = AotCacheManager.open(cache, applicationIdentity)) {
            if (aot.requiresChildProcess()) {
                return launchChild(cache, startClass, args, aot.jvmArguments(), aot::complete);
            }
            try (CdsCacheManager.Session cds = CdsCacheManager.open(cache, applicationIdentity)) {
                if (!cds.requiresChildProcess()) {
                    launchInProcess(cache, startClass, args);
                    return 0;
                }
                return launchChild(cache, startClass, args, cds.jvmArguments(), cds::complete);
            }
        }
    }

    /**
     * 在独立子 JVM 中启动应用，退出后执行缓存收尾（训练归档）。
     *
     * @param cache 缓存
     * @param startClass start类
     * @param args 参数
     * @param jvmArguments jvmArguments
     * @param onComplete onComplete
     */
    private static int launchChild(Path cache, String startClass, String[] args,
                                   List<String> jvmArguments, Runnable onComplete) throws Exception {
        List<String> command = new ArrayList<>();
        command.add(javaExecutable());
        command.addAll(jvmArguments);
        command.add("-cp");
        command.add(classPath(cache));
        command.add(startClass);
        command.addAll(List.of(args));
        Process process = new ProcessBuilder(command).inheritIO().start();
        int status = waitFor(process);
        onComplete.run();
        return status;
    }

    /**
     * AOT 未启用时直接在当前 JVM 加载应用，避免额外启动 java 子进程。
     *
     * @param cache 缓存
     * @param startClass start类
     * @param args 参数
     */
    private static void launchInProcess(Path cache, String startClass, String[] args) throws Exception {
        List<URL> urls = new ArrayList<>();
        urls.add(cache.resolve(APPLICATION_JAR).toUri().toURL());
        Path lib = cache.resolve("lib");
        for (String dependency : Files.readAllLines(cache.resolve("classpath.order"), StandardCharsets.UTF_8)) {
            urls.add(lib.resolve(dependency).toUri().toURL());
        }
        Thread thread = Thread.currentThread();
        ClassLoader previousLoader = thread.getContextClassLoader();
        String previousClassPath = System.getProperty("java.class.path");
        // 用 LauncherClassLoader 而不是标准 URLClassLoader：业务侧要在运行期把
        // 按需下载的协议驱动 jar 接进应用类路径（见 LauncherClassLoader 的说明）
        try (LauncherClassLoader loader = new LauncherClassLoader(urls.toArray(URL[]::new),
                ClassLoader.getSystemClassLoader())) {
            thread.setContextClassLoader(loader);
            System.setProperty("java.class.path", classPath(cache));
            try {
                Class<?> type = Class.forName(startClass, true, loader);
                Method main = type.getMethod("main", String[].class);
                main.invoke(null, (Object) args);
            } catch (InvocationTargetException ex) {
                Throwable cause = ex.getCause();
                if (cause instanceof Exception exception) {
                    throw exception;
                }
                if (cause instanceof Error error) {
                    throw error;
                }
                throw new RuntimeException(cause);
            }
            awaitNonDaemonThreads();
        } finally {
            thread.setContextClassLoader(previousLoader);
            if (previousClassPath == null) {
                System.clearProperty("java.class.path");
            } else {
                System.setProperty("java.class.path", previousClassPath);
            }
        }
    }

    /**
     * 等待NonDaemonThreads
     *
     * @throws InterruptedException 异常
     */
    private static void awaitNonDaemonThreads() throws InterruptedException {
        Thread current = Thread.currentThread();
        while (true) {
            List<Thread> threads = Thread.getAllStackTraces().keySet().stream()
                    .filter(thread -> thread != current && thread.isAlive() && !thread.isDaemon())
                    .toList();
            if (threads.isEmpty()) {
                return;
            }
            threads.get(0).join();
        }
    }

    /**
     * 等待For
     *
     * @param process process
     * @return 处理结果
     * @throws InterruptedException 异常
     */
    private static int waitFor(Process process) throws InterruptedException {
        try {
            return process.waitFor();
        } catch (InterruptedException ex) {
            process.destroyForcibly();
            while (true) {
                try {
                    process.waitFor();
                    break;
                } catch (InterruptedException retry) {
                }
            }
            Thread.currentThread().interrupt();
            throw ex;
        }
    }

    /**
     * 获取javaExecutable
     *
     * @return 结果字符串
     */
    private static String javaExecutable() {
        String executable = javaExecutableName(System.getProperty("os.name", ""));
        return Paths.get(System.getProperty("java.home"), "bin", executable).toString();
    }

    /**
     * 获取javaExecutable名称
     *
     * @param osName os名称
     * @return 结果字符串
     */
    static String javaExecutableName(String osName) {
        return osName.toLowerCase(Locale.ROOT).startsWith("windows") ? "java.exe" : "java";
    }

    /**
     * 获取类路径
     *
     * @param cache 缓存
     * @return 结果字符串
     * @throws IOException 异常
     */
    private static String classPath(Path cache) throws IOException {
        return cache.resolve("classpath.jar").toString();
    }

    /**
     * 获取sha256
     *
     * @param file 文件
     * @return 结果字符串
     * @throws Exception 异常
     */
    private static String sha256(Path file) throws Exception {
        MessageDigest digest = MessageDigest.getInstance("SHA-256");
        try (InputStream input = Files.newInputStream(file)) {
            byte[] buffer = new byte[64 * 1024];
            int length;
            while ((length = input.read(buffer)) >= 0) {
                digest.update(buffer, 0, length);
            }
        }
        return toHex(digest.digest());
    }

    /**
     * 转换为Hex
     *
     * @param value 值
     * @return 结果字符串
     */
    private static String toHex(byte[] value) {
        StringBuilder text = new StringBuilder(value.length * 2);
        for (byte item : value) {
            text.append(String.format(Locale.ROOT, "%02x", item));
        }
        return text.toString();
    }
}
