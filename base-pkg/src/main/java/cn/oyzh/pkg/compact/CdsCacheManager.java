package cn.oyzh.pkg.compact;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.lang.management.ManagementFactory;
import java.net.URISyntaxException;
import java.nio.channels.FileChannel;
import java.nio.channels.FileLock;
import java.nio.channels.OverlappingFileLockException;
import java.nio.charset.StandardCharsets;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.nio.file.StandardOpenOption;
import java.nio.file.attribute.PosixFileAttributeView;
import java.nio.file.attribute.PosixFilePermission;
import java.security.CodeSource;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Properties;
import java.util.Set;

/**
 * AppCDS 缓存管理器。
 * <p>
 * 相比 {@link AotCacheManager} 的 AOT 方案（需要 Java 24 及以上的 JEP 483），
 * AppCDS 的静态归档流程从 Java 10 起即可使用，且归档阶段不需要重新执行应用，
 * 只需要按训练得到的类列表加载类并落盘，成本远低于 AOT 装配。整体流程：
 * <ol>
 * <li>首次启动：应用 JVM 以 {@code -Xshare:off -XX:DumpLoadedClassList=<list>} 正常
 *     运行，退出时只额外写出一个类名列表，训练几乎零开销；</li>
 * <li>归档：应用退出后（退出前同步，或由独立后台进程异步）执行
 *     {@code java -Xshare:dump -XX:SharedClassListFile=<list> -XX:SharedArchiveFile=<jsa>
 *     -cp <classpath>}，该进程不运行应用逻辑，通常数秒内完成；</li>
 * <li>后续启动：注入 {@code -XX:SharedArchiveFile=<jsa>}，配合默认的
 *     {@code -Xshare:auto}，归档不可用时 JVM 静默回退，不影响启动。</li>
 * </ol>
 * 归档与 JDK 版本、classpath、关键 JVM 参数强相关，任何变化都会通过签名机制触发重新训练。
 *
 * @author oyzh
 * @since 2026-12-02
 */
final class CdsCacheManager {

    private static final String ENABLED_PROPERTY = "compact.jar.cds";
    private static final String ASSEMBLY_PROPERTY = "compact.jar.cds.assembly";
    private static final String CACHE_SUFFIX = ".jsa";
    private static final String MARKER_SUFFIX = ".ok";
    private static final String CLASSLIST_SUFFIX = ".classlist";
    private static final String STATE_SUFFIX = ".cds.state";
    private static final String STATE_LOG_SUFFIX = ".cds.log";
    private static final String TEMP_SUFFIX = ".jsa.tmp";
    private static final String LOCK_FILE = "cache.lock";
    private static final String MARKER_FORMAT = "format=1";
    private static final String STATE_FORMAT = "format=1";
    private static final int MAX_MARKER_SIZE = 4096;
    private static final int MAX_STATE_ARGUMENTS = 2048;
    private static final int MAX_IGNORED_REPORTS = 8;
    private static final int MINIMUM_JAVA_FEATURE = 10;
    private static final long ASSEMBLY_LOCK_WAIT_MILLIS = 10_000;
    private static final long ASSEMBLY_LOCK_RETRY_MILLIS = 50;
    private static final List<String> JVM_OPTION_ENVIRONMENTS =
            List.of("JAVA_TOOL_OPTIONS", "JDK_JAVA_OPTIONS", "_JAVA_OPTIONS");

    /**
     * 构造CdsCacheManager实例
     */
    private CdsCacheManager() {
    }

    /**
     * 打开
     *
     * @param runtimeCache runtime缓存
     * @param applicationIdentity applicationIdentity
     * @return 处理结果
     */
    static Session open(Path runtimeCache, String applicationIdentity) {
        List<String> inputArguments;
        try {
            inputArguments = List.copyOf(ManagementFactory.getRuntimeMXBean().getInputArguments());
        } catch (Exception ex) {
            return Session.disabled(List.of());
        }
        if (!isEnabled() || hasConflictingEnvironment(System.getenv())) {
            return Session.disabled(inputArguments);
        }
        try {
            if (isDisabledByArguments(inputArguments)) {
                return Session.disabled(inputArguments);
            }
            // 托管开启后调用方的 -Xshare 参数被忽略并输出警告；
            // 后续放弃管理的路径仍使用原始参数，保证调用方意图不被破坏。
            List<String> managedArguments = ignoreXShareArguments(inputArguments);
            Path directory = runtimeCache.resolve("cds");
            createPrivateDirectory(directory);
            String signature = signature(runtimeCache, applicationIdentity, managedArguments);
            Path archive = directory.resolve(signature + CACHE_SUFFIX);
            Path marker = directory.resolve(signature + MARKER_SUFFIX);
            Path classlist = directory.resolve(signature + CLASSLIST_SUFFIX);
            Path state = archive.resolveSibling(archive.getFileName() + STATE_SUFFIX);
            if (isValid(archive, marker, signature)) {
                return Session.use(archive, managedArguments, signature);
            }

            Path lockPath = directory.resolve(LOCK_FILE);
            FileChannel channel = null;
            FileLock lock = null;
            try {
                channel = FileChannel.open(lockPath, StandardOpenOption.CREATE, StandardOpenOption.WRITE);
                try {
                    lock = channel.tryLock();
                } catch (OverlappingFileLockException ignored) {
                }
                if (lock == null) {
                    // 另一个进程正在训练同一签名，本次启动直接放弃 CDS，避免阻塞。
                    closeQuietly(null, channel);
                    return Session.disabled(inputArguments);
                }
                if (isValid(archive, marker, signature)) {
                    closeQuietly(lock, channel);
                    return Session.use(archive, inputArguments, signature);
                }
                Files.deleteIfExists(marker);
                Files.deleteIfExists(marker.resolveSibling(marker.getFileName() + ".tmp"));
                Files.deleteIfExists(archive);
                Files.deleteIfExists(temporaryArchive(archive));
                Files.deleteIfExists(state);
                // 覆盖可能存在的残缺类列表，训练运行会在退出时重写。
                Files.deleteIfExists(classlist);
                if (!writeState(state, classlist, runtimeCache, signature, inputArguments)) {
                    closeQuietly(lock, channel);
                    return Session.disabled(inputArguments);
                }
                return Session.training(archive, marker, classlist, state, stateLog(archive),
                        managedArguments, signature, assemblyMode(), channel, lock);
            } catch (Exception ex) {
                closeQuietly(lock, channel);
                return Session.disabled(inputArguments);
            }
        } catch (Exception ex) {
            return Session.disabled(inputArguments);
        }
    }

    /**
     * 判断是否为Enabled
     *
     * @return 是否满足条件
     */
    static boolean isEnabled() {
        if (Runtime.version().feature() < MINIMUM_JAVA_FEATURE
                || !isSupportedVm(System.getProperty("java.vm.name", ""))) {
            return false;
        }
        String value = System.getProperty(ENABLED_PROPERTY);
        return value != null && Boolean.parseBoolean(value.trim());
    }

    /**
     * 判断是否为SupportedVm
     *
     * @param vmName vm名称
     * @return 是否满足条件
     */
    static boolean isSupportedVm(String vmName) {
        String normalized = vmName.toLowerCase(Locale.ROOT);
        return !normalized.isBlank()
                && !normalized.contains("openj9")
                && !normalized.contains("substrate")
                && !normalized.contains("j9");
    }

    /**
     * 调用方显式传入的 -XX 形式经典 CDS 参数与托管流程冲突时放弃管理，保留原始启动方式。
     * {@code -Xshare} 参数不在此列：托管开启时被忽略并输出警告（见 {@link #ignoreXShareArguments}）。
     *
     * @param arguments 参数
     */
    static boolean isDisabledByArguments(List<String> arguments) {
        return arguments.stream().anyMatch(argument ->
                isUnsupportedSharedArchiveArgument(argument.toLowerCase(Locale.ROOT)));
    }

    /**
     * 判断是否包含ConflictingEnvironment
     *
     * @param environment environment
     * @return 是否满足条件
     */
    static boolean hasConflictingEnvironment(Map<String, String> environment) {
        for (Map.Entry<String, String> entry : environment.entrySet()) {
            if (JVM_OPTION_ENVIRONMENTS.stream().noneMatch(name -> name.equalsIgnoreCase(entry.getKey()))) {
                continue;
            }
            for (String value : entry.getValue().trim().split("\\s+")) {
                String argument = unquote(value);
                if (!argument.isEmpty() && (isXShareArgument(argument)
                        || isManagedArgument(argument)
                        || isUnsupportedSharedArchiveArgument(argument.toLowerCase(Locale.ROOT)))) {
                    return true;
                }
            }
        }
        return false;
    }

    /**
     * 去除引号
     *
     * @param value 值
     * @return 结果字符串
     */
    private static String unquote(String value) {
        if (value.length() >= 2) {
            char first = value.charAt(0);
            char last = value.charAt(value.length() - 1);
            if (first == last && (first == '"' || first == '\'')) {
                return value.substring(1, value.length() - 1);
            }
        }
        return value;
    }

    /**
     * 获取signature
     *
     * @param runtimeCache runtime缓存
     * @param applicationIdentity applicationIdentity
     * @param inputArguments 输入Arguments
     * @return 结果字符串
     */
    private static String signature(Path runtimeCache, String applicationIdentity, List<String> inputArguments) {
        List<String> compatibleArguments = compatibleArguments(inputArguments);
        StringBuilder identity = new StringBuilder("cds format=1\n");
        appendField(identity, "application", applicationIdentity);
        appendField(identity, "classpath", runtimeCache.resolve("classpath.jar").toAbsolutePath().normalize());
        appendField(identity, "java.home", System.getProperty("java.home", ""));
        appendField(identity, "java.version", System.getProperty("java.version", ""));
        appendField(identity, "java.runtime.version", System.getProperty("java.runtime.version", ""));
        appendField(identity, "java.vm.name", System.getProperty("java.vm.name", ""));
        appendField(identity, "java.vm.version", System.getProperty("java.vm.version", ""));
        appendField(identity, "java.vm.vendor", System.getProperty("java.vm.vendor", ""));
        appendField(identity, "os.name", System.getProperty("os.name", ""));
        appendField(identity, "os.arch", System.getProperty("os.arch", ""));
        appendField(identity, "max.memory", Runtime.getRuntime().maxMemory());
        appendField(identity, "arguments", sha256(String.join("\u0000", compatibleArguments)));
        return sha256(identity.toString());
    }

    /**
     * 获取compatibleArguments
     *
     * @param inputArguments 输入Arguments
     * @return 结果字符串
     */
    private static List<String> compatibleArguments(List<String> inputArguments) {
        return inputArguments.stream()
                .filter(argument -> !isManagedArgument(argument))
                .toList();
    }

    /**
     * 追加字段
     *
     * @param identity identity
     * @param name 名称
     * @param value 值
     */
    private static void appendField(StringBuilder identity, String name, Object value) {
        String text = String.valueOf(value);
        identity.append(name).append('=').append(text.length()).append(':').append(text).append('\n');
    }

    /**
     * 判断是否为Valid
     *
     * @param archive archive
     * @param marker marker
     * @param signature signature
     * @return 是否满足条件
     * @throws IOException 异常
     */
    static boolean isValid(Path archive, Path marker, String signature) throws IOException {
        if (!Files.isRegularFile(archive) || !Files.isRegularFile(marker)) {
            return false;
        }
        long archiveSize = Files.size(archive);
        int markerSize = (int) Math.min(Files.size(marker), (long) MAX_MARKER_SIZE + 1);
        if (archiveSize == 0 || markerSize == 0 || markerSize > MAX_MARKER_SIZE) {
            return false;
        }
        String expected = MARKER_FORMAT + "\n"
                + "signature=" + signature + "\n"
                + "size=" + archiveSize + "\n";
        try (InputStream input = Files.newInputStream(marker)) {
            byte[] data = input.readNBytes(MAX_MARKER_SIZE + 1);
            return data.length <= MAX_MARKER_SIZE
                    && expected.equals(new String(data, StandardCharsets.UTF_8));
        }
    }

    /**
     * 托管参数由启动器注入；来自调用方的同名参数一律剔除，避免重复或覆盖。
     * 不包含 {@code -Xshare}，该参数由 {@link #ignoreXShareArguments} 单独处理。
     *
     * @param argument 参数
     */
    private static boolean isManagedArgument(String argument) {
        String normalized = argument.toLowerCase(Locale.ROOT);
        return normalized.startsWith("-xx:dumploadedclasslist=")
                || normalized.startsWith("-xx:sharedclasslistfile=")
                || normalized.startsWith("-xx:sharedarchivefile=")
                || normalized.startsWith("-xx:sharedarchiveconfigfile=")
                || normalized.startsWith("-xx:archiveclassesatexit=")
                || normalized.startsWith("-xx:extrasharedclasslistfile=")
                || normalized.equals("-xx:+autocreatesharedarchive")
                || normalized.equals("-xx:+printsharedarchiveandexit")
                || normalized.equals("-xx:+usesharedspaces")
                || normalized.equals("-xx:+requiresharedspaces");
    }

    /**
     * 判断是否为XShareArgument
     *
     * @param argument argument
     * @return 是否满足条件
     */
    private static boolean isXShareArgument(String argument) {
        String normalized = argument.toLowerCase(Locale.ROOT);
        return normalized.startsWith("-xshare:") || normalized.startsWith("-xshare=");
    }

    /**
     * 托管开启后，调用方传入的 {@code -Xshare} 参数与启动器注入的共享参数冲突，
     * 直接忽略并向控制台输出警告。管理未开启或放弃管理的路径不经过本方法，
     * 这些参数保持原样传递。
     *
     * @param arguments 参数
     */
    static List<String> ignoreXShareArguments(List<String> arguments) {
        List<String> ignored = null;
        for (String argument : arguments) {
            if (isXShareArgument(argument)) {
                if (ignored == null) {
                    ignored = new ArrayList<>();
                }
                if (ignored.size() < MAX_IGNORED_REPORTS) {
                    ignored.add(argument);
                }
            }
        }
        if (ignored == null) {
            return arguments;
        }
        for (String argument : ignored) {
            notifyConsole("Ignored caller-supplied " + argument
                    + "; shared arguments are managed by the launcher when compact.jar.cds is enabled");
        }
        List<String> result = new ArrayList<>(arguments);
        result.removeIf(CdsCacheManager::isXShareArgument);
        return List.copyOf(result);
    }

    /**
     * 通知Console
     *
     * @param message 消息
     */
    private static void notifyConsole(String message) {
        try {
            System.out.println("[compact-jar] " + message);
        } catch (Exception ignored) {
        }
    }

    /**
     * 判断是否为UnsupportedSharedArchiveArgument
     *
     * @param normalized normalized
     * @return 是否满足条件
     */
    private static boolean isUnsupportedSharedArchiveArgument(String normalized) {
        return normalized.startsWith("-xx:dumploadedclasslist=")
                || normalized.startsWith("-xx:sharedclasslistfile=")
                || normalized.startsWith("-xx:sharedarchivefile=")
                || normalized.startsWith("-xx:sharedarchiveconfigfile=")
                || normalized.startsWith("-xx:archiveclassesatexit=")
                || normalized.startsWith("-xx:extrasharedclasslistfile=")
                || normalized.equals("-xx:+autocreatesharedarchive")
                || normalized.equals("-xx:+printsharedarchiveandexit")
                || normalized.equals("-xx:+usesharedspaces")
                || normalized.equals("-xx:+requiresharedspaces");
    }

    /**
     * 创建Private目录
     *
     * @param directory 目录
     * @throws IOException 异常
     */
    private static void createPrivateDirectory(Path directory) throws IOException {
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
     * 获取sha256
     *
     * @param value 值
     * @return 结果字符串
     */
    private static String sha256(String value) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            return toHex(digest.digest(value.getBytes(StandardCharsets.UTF_8)));
        } catch (NoSuchAlgorithmException ex) {
            throw new IllegalStateException("SHA-256 is unavailable", ex);
        }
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

    /**
     * 关闭Quietly
     *
     * @param lock 锁
     * @param channel 通道
     */
    private static void closeQuietly(FileLock lock, FileChannel channel) {
        try {
            if (lock != null && lock.isValid()) {
                lock.release();
            }
        } catch (IOException ignored) {
        }
        if (channel != null) {
            try {
                channel.close();
            } catch (IOException ignored) {
            }
        }
    }

    /**
     * 删除Quietly
     *
     * @param path 路径
     */
    private static void deleteQuietly(Path path) {
        if (path == null) {
            return;
        }
        try {
            Files.deleteIfExists(path);
        } catch (IOException ignored) {
        }
    }

    /**
     * 获取状态
     *
     * @param archive archive
     * @return 处理结果
     */
    private static Path state(Path archive) {
        return archive.resolveSibling(archive.getFileName() + STATE_SUFFIX);
    }

    /**
     * 获取状态日志
     *
     * @param archive archive
     * @return 处理结果
     */
    private static Path stateLog(Path archive) {
        return archive.resolveSibling(archive.getFileName() + STATE_LOG_SUFFIX);
    }

    /**
     * 获取temporaryArchive
     *
     * @param archive archive
     * @return 处理结果
     */
    private static Path temporaryArchive(Path archive) {
        String name = archive.getFileName().toString();
        String signature = name.substring(0, name.length() - CACHE_SUFFIX.length());
        return archive.resolveSibling(signature + TEMP_SUFFIX);
    }

    /**
     * 装配模式。AppCDS 的归档必须由独立的 dump JVM 完成，因此没有 AOT 的单阶段
     * 进程内装配；one-step 与 two-step 均表示"应用退出前同步完成归档"。
     */
    private static AssemblyMode assemblyMode() {
        String value = System.getProperty(ASSEMBLY_PROPERTY, "auto").trim().toLowerCase(Locale.ROOT);
        return switch (value) {
            case "one-step", "two-step" -> AssemblyMode.EXIT;
            case "async" -> AssemblyMode.ASYNC;
            default -> AssemblyMode.ASYNC;
        };
    }

    /**
     * 写入状态
     *
     * @param state 状态
     * @param classlist classlist
     * @param runtimeCache runtime缓存
     * @param signature signature
     * @param inputArguments 输入Arguments
     * @return 是否满足条件
     */
    private static boolean writeState(Path state, Path classlist, Path runtimeCache,
                                      String signature, List<String> inputArguments) {
        Path temporary = state.resolveSibling(state.getFileName() + ".tmp");
        Properties properties = new Properties();
        properties.setProperty("format", STATE_FORMAT);
        properties.setProperty("signature", signature);
        properties.setProperty("classlist", classlist.toAbsolutePath().normalize().toString());
        properties.setProperty("classpath",
                runtimeCache.resolve("classpath.jar").toAbsolutePath().normalize().toString());
        List<String> arguments = compatibleArguments(inputArguments);
        properties.setProperty("argument.count", Integer.toString(arguments.size()));
        for (int index = 0; index < arguments.size(); index++) {
            properties.setProperty("argument." + index, arguments.get(index));
        }
        try (OutputStream output = Files.newOutputStream(temporary, StandardOpenOption.CREATE,
                StandardOpenOption.TRUNCATE_EXISTING, StandardOpenOption.WRITE)) {
            properties.store(output, "compact-jar AppCDS assembly state");
            moveAtomically(temporary, state);
            return true;
        } catch (Exception ex) {
            deleteQuietly(temporary);
            return false;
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
            Files.move(source, target, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
        } catch (AtomicMoveNotSupportedException ex) {
            Files.move(source, target, StandardCopyOption.REPLACE_EXISTING);
        }
    }

    /**
     * 追加日志
     *
     * @param log 日志
     * @param message 消息
     */
    private static void appendLog(Path log, String message) {
        if (log == null) {
            return;
        }
        try {
            Files.writeString(log, "[" + java.time.Instant.now() + "] " + message + System.lineSeparator(),
                    StandardCharsets.UTF_8, StandardOpenOption.CREATE, StandardOpenOption.APPEND,
                    StandardOpenOption.WRITE);
        } catch (Exception ignored) {
        }
    }

    /**
     * 写入Marker
     *
     * @param archive archive
     * @param marker marker
     * @param signature signature
     * @return 是否满足条件
     */
    private static boolean writeMarker(Path archive, Path marker, String signature) {
        if (!Files.isRegularFile(archive)) {
            return false;
        }
        try {
            long archiveSize = Files.size(archive);
            if (archiveSize <= 0) {
                return false;
            }
            String value = MARKER_FORMAT + "\n"
                    + "signature=" + signature + "\n"
                    + "size=" + archiveSize + "\n";
            Path temporaryMarker = marker.resolveSibling(marker.getFileName() + ".tmp");
            Files.writeString(temporaryMarker, value, StandardCharsets.UTF_8,
                    StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING);
            moveAtomically(temporaryMarker, marker);
            return true;
        } catch (Exception ex) {
            deleteQuietly(marker);
            deleteQuietly(marker.resolveSibling(marker.getFileName() + ".tmp"));
            return false;
        }
    }

    /**
     * 执行cleanupOperationFiles处理
     *
     * @param archive archive
     */
    private static void cleanupOperationFiles(Path archive) {
        deleteQuietly(classlistOf(archive));
        deleteQuietly(state(archive));
        deleteQuietly(temporaryArchive(archive));
    }

    /**
     * 执行cleanupTraining处理
     *
     * @param archive archive
     * @param marker marker
     */
    private static void cleanupTraining(Path archive, Path marker) {
        deleteQuietly(marker);
        deleteQuietly(marker.resolveSibling(marker.getFileName() + ".tmp"));
        deleteQuietly(archive);
        deleteQuietly(temporaryArchive(archive));
        deleteQuietly(classlistOf(archive));
        deleteQuietly(state(archive));
    }

    /**
     * 获取classlist
     *
     * @param archive archive
     * @return 处理结果
     */
    private static Path classlistOf(Path archive) {
        String name = archive.getFileName().toString();
        String signature = name.substring(0, name.length() - CACHE_SUFFIX.length());
        return archive.resolveSibling(signature + CLASSLIST_SUFFIX);
    }

    /**
     * 启动Assembly辅助类
     *
     * @param archive archive
     * @param signature signature
     * @return 是否满足条件
     */
    private static boolean startAssemblyHelper(Path archive, String signature) {
        Path log = stateLog(archive);
        try {
            List<String> command = new ArrayList<>();
            command.add(helperJavaExecutable());
            command.add("-cp");
            command.add(helperClassPath());
            command.add(CdsAssemblyMain.class.getName());
            command.add(archive.getParent().toAbsolutePath().normalize().toString());
            command.add(signature);
            ProcessBuilder builder = new ProcessBuilder(command)
                    .redirectErrorStream(true)
                    .redirectOutput(ProcessBuilder.Redirect.appendTo(log.toFile()));
            Process process = builder.start();
            appendLog(log, "detached AppCDS dump started, pid=" + process.pid());
            return true;
        } catch (Exception ex) {
            appendLog(log, "unable to start detached AppCDS dump: " + ex);
            return false;
        }
    }

    /**
     * 判断是否为Windows
     *
     * @return 是否满足条件
     */
    private static boolean isWindows() {
        return System.getProperty("os.name", "").toLowerCase(Locale.ROOT).startsWith("windows");
    }

    /**
     * 获取辅助类JavaExecutable
     *
     * @return 结果字符串
     */
    private static String helperJavaExecutable() {
        String executable = isWindows() ? "javaw.exe" : "java";
        Path path = Path.of(System.getProperty("java.home"), "bin", executable);
        if (!Files.isRegularFile(path)) {
            path = Path.of(System.getProperty("java.home"), "bin", isWindows() ? "java.exe" : "java");
        }
        return path.toString();
    }

    /**
     * 获取辅助类类路径
     *
     * @return 结果字符串
     * @throws URISyntaxException 异常
     */
    private static String helperClassPath() throws URISyntaxException {
        CodeSource source = CdsAssemblyMain.class.getProtectionDomain().getCodeSource();
        if (source != null) {
            return Path.of(source.getLocation().toURI()).toString();
        }
        return System.getProperty("java.class.path", "");
    }

    /**
     * 使用训练得到的类列表创建归档。dump 进程不运行应用，classpath 必须与运行时
     * 字面一致，JVM 参数保留训练进程的有效参数，保证压缩指针等归档元数据可被复用。
     *
     * @param archive 参数
     * @param marker 参数
     * @param classlist 参数
     * @param state 状态
     * @param log 日志
     * @param signature 参数
     */
    private static boolean assemble(Path archive, Path marker, Path classlist, Path state, Path log,
                                    String signature) {
        Path temporary = temporaryArchive(archive);
        deleteQuietly(temporary);
        try {
            Properties properties = readState(state, signature);
            if (properties == null) {
                appendLog(log, "assembly state is missing or invalid: " + state);
                cleanupTraining(archive, marker);
                return false;
            }
            if (!Files.isRegularFile(classlist) || Files.size(classlist) <= 0) {
                appendLog(log, "AppCDS class list is missing or empty: " + classlist);
                cleanupTraining(archive, marker);
                return false;
            }
            String classpath = properties.getProperty("classpath");
            if (classpath == null || classpath.isBlank()) {
                appendLog(log, "AppCDS assembly classpath is missing");
                cleanupTraining(archive, marker);
                return false;
            }
            List<String> arguments = assemblyArguments(properties);
            if (arguments == null) {
                appendLog(log, "AppCDS assembly arguments are invalid");
                cleanupTraining(archive, marker);
                return false;
            }

            List<String> command = new ArrayList<>();
            command.add(helperJavaExecutable());
            command.addAll(arguments);
            command.add("-Xshare:dump");
            command.add("-XX:SharedClassListFile=" + classlist);
            command.add("-XX:SharedArchiveFile=" + temporary);
            command.add("-cp");
            command.add(classpath);
            appendLog(log, "AppCDS dump started, classlistBytes=" + Files.size(classlist));
            long started = System.nanoTime();
            ProcessBuilder builder = new ProcessBuilder(command)
                    .redirectErrorStream(true)
                    .redirectOutput(ProcessBuilder.Redirect.appendTo(log.toFile()));
            Process process = builder.start();
            int status = process.waitFor();
            long elapsedMillis = (System.nanoTime() - started) / 1_000_000L;
            if (status != 0 || !Files.isRegularFile(temporary) || Files.size(temporary) <= 0) {
                appendLog(log, "AppCDS dump failed, status=" + status + ", elapsedMs=" + elapsedMillis);
                cleanupTraining(archive, marker);
                return false;
            }
            moveAtomically(temporary, archive);
            if (!writeMarker(archive, marker, signature)) {
                appendLog(log, "AppCDS archive marker could not be written");
                cleanupTraining(archive, marker);
                return false;
            }
            appendLog(log, "AppCDS dump complete, elapsedMs=" + elapsedMillis
                    + ", archiveBytes=" + Files.size(archive));
            cleanupOperationFiles(archive);
            return true;
        } catch (InterruptedException ex) {
            Thread.currentThread().interrupt();
            appendLog(log, "AppCDS dump interrupted");
            cleanupTraining(archive, marker);
            return false;
        } catch (Exception ex) {
            appendLog(log, "AppCDS dump failed: " + ex);
            cleanupTraining(archive, marker);
            return false;
        } finally {
            deleteQuietly(temporary);
        }
    }

    /**
     * 读取状态
     *
     * @param state 状态
     * @param signature signature
     * @return 处理结果
     */
    private static Properties readState(Path state, String signature) {
        Properties properties = new Properties();
        try (InputStream input = Files.newInputStream(state)) {
            properties.load(input);
            if (!STATE_FORMAT.equals(properties.getProperty("format"))
                    || !signature.equals(properties.getProperty("signature"))) {
                return null;
            }
            int count = Integer.parseInt(properties.getProperty("argument.count", "-1"));
            if (count < 0 || count > MAX_STATE_ARGUMENTS) {
                return null;
            }
            return properties;
        } catch (Exception ex) {
            return null;
        }
    }

    /**
     * 获取assemblyArguments
     *
     * @param properties properties
     * @return 结果字符串
     */
    private static List<String> assemblyArguments(Properties properties) {
        int count = Integer.parseInt(properties.getProperty("argument.count", "0"));
        List<String> arguments = new ArrayList<>(count);
        for (int index = 0; index < count; index++) {
            String argument = properties.getProperty("argument." + index);
            if (argument == null) {
                return null;
            }
            if (!isManagedArgument(argument)) {
                arguments.add(argument);
            }
        }
        return arguments;
    }

    /**
     * 独立后台归档入口：由 {@link CdsAssemblyMain} 在应用退出后调用。
     *
     * @param directory 目录
     * @param signature 参数
     */
    static int assembleDetachedArchive(Path directory, String signature) {
        if (directory == null || !isSignature(signature)) {
            return 2;
        }
        Path cdsDirectory = directory.toAbsolutePath().normalize();
        Path archive = cdsDirectory.resolve(signature + CACHE_SUFFIX);
        Path marker = cdsDirectory.resolve(signature + MARKER_SUFFIX);
        Path classlist = cdsDirectory.resolve(signature + CLASSLIST_SUFFIX);
        Path state = state(archive);
        Path log = stateLog(archive);
        FileChannel channel = null;
        FileLock lock = null;
        try {
            channel = FileChannel.open(cdsDirectory.resolve(LOCK_FILE), StandardOpenOption.CREATE,
                    StandardOpenOption.WRITE);
            long deadline = System.nanoTime() + ASSEMBLY_LOCK_WAIT_MILLIS * 1_000_000L;
            while (lock == null && System.nanoTime() < deadline) {
                try {
                    lock = channel.tryLock();
                } catch (OverlappingFileLockException ignored) {
                }
                if (lock == null) {
                    try {
                        Thread.sleep(ASSEMBLY_LOCK_RETRY_MILLIS);
                    } catch (InterruptedException ex) {
                        Thread.currentThread().interrupt();
                        return 3;
                    }
                }
            }
            if (lock == null) {
                appendLog(log, "AppCDS dump skipped because cache lock is busy");
                return 3;
            }
            if (isValid(archive, marker, signature)) {
                cleanupOperationFiles(archive);
                return 0;
            }
            return assemble(archive, marker, classlist, state, log, signature) ? 0 : 1;
        } catch (Exception ex) {
            appendLog(log, "detached AppCDS dump failed: " + ex);
            return 1;
        } finally {
            closeQuietly(lock, channel);
        }
    }

    /**
     * 判断是否为Signature
     *
     * @param value 值
     * @return 是否满足条件
     */
    private static boolean isSignature(String value) {
        if (value == null || value.length() != 64) {
            return false;
        }
        for (int index = 0; index < value.length(); index++) {
            char item = value.charAt(index);
            if (!((item >= '0' && item <= '9') || (item >= 'a' && item <= 'f'))) {
                return false;
            }
        }
        return true;
    }

    static final class Session implements AutoCloseable {

        private final Mode mode;
        private final Path archive;
        private final Path marker;
        private final Path classlist;
        private final Path state;
        private final Path assemblyLog;
        private final List<String> inputArguments;
        private final String signature;
        private final AssemblyMode assemblyMode;
        private final FileChannel channel;
        private final FileLock lock;
        private boolean completed;

        /**
         * 构造Session实例
         *
         * @param mode 模式
         * @param archive archive
         * @param marker marker
         * @param classlist classlist
         * @param state 状态
         * @param assemblyLog assembly日志
         * @param inputArguments 输入Arguments
         * @param signature signature
         * @param assemblyMode assembly模式
         * @param channel 通道
         * @param lock 锁
         */
        private Session(Mode mode, Path archive, Path marker, Path classlist, Path state,
                        Path assemblyLog, List<String> inputArguments, String signature,
                        AssemblyMode assemblyMode, FileChannel channel, FileLock lock) {
            this.mode = mode;
            this.archive = archive;
            this.marker = marker;
            this.classlist = classlist;
            this.state = state;
            this.assemblyLog = assemblyLog;
            this.inputArguments = inputArguments;
            this.signature = signature;
            this.assemblyMode = assemblyMode;
            this.channel = channel;
            this.lock = lock;
        }

        /**
         * 获取disabled
         *
         * @param inputArguments 输入Arguments
         * @return 处理结果
         */
        static Session disabled(List<String> inputArguments) {
            return new Session(Mode.DISABLED, null, null, null, null, null,
                    inputArguments, null, null, null, null);
        }

        /**
         * 获取use
         *
         * @param archive archive
         * @param inputArguments 输入Arguments
         * @param signature signature
         * @return 处理结果
         */
        private static Session use(Path archive, List<String> inputArguments, String signature) {
            return new Session(Mode.USE, archive, null, null, null, null,
                    inputArguments, signature, null, null, null);
        }

        /**
         * 获取training
         *
         * @param archive archive
         * @param marker marker
         * @param classlist classlist
         * @param state 状态
         * @param assemblyLog assembly日志
         * @param inputArguments 输入Arguments
         * @param signature signature
         * @param assemblyMode assembly模式
         * @param channel 通道
         * @param lock 锁
         * @return 处理结果
         */
        private static Session training(Path archive, Path marker, Path classlist, Path state,
                                        Path assemblyLog, List<String> inputArguments, String signature,
                                        AssemblyMode assemblyMode, FileChannel channel, FileLock lock) {
            return new Session(Mode.TRAINING, archive, marker, classlist, state, assemblyLog,
                    inputArguments, signature, assemblyMode, channel, lock);
        }

        /**
         * 判断是否requires子级Process
         *
         * @return 是否满足条件
         */
        boolean requiresChildProcess() {
            return mode != Mode.DISABLED;
        }

        /**
         * 获取jvmArguments
         *
         * @return 结果字符串
         */
        List<String> jvmArguments() {
            if (mode == Mode.DISABLED) {
                List<String> result = new ArrayList<>(inputArguments);
                result.removeIf(CdsCacheManager::isManagedArgument);
                return List.copyOf(result);
            }
            List<String> result = new ArrayList<>(inputArguments);
            result.removeIf(CdsCacheManager::isManagedArgument);
            if (mode == Mode.TRAINING) {
                // 关闭共享并记录启动期间实际加载的所有类；训练运行本身几乎无额外开销。
                result.add("-Xshare:off");
                result.add("-XX:DumpLoadedClassList=" + classlist);
            } else if (mode == Mode.USE) {
                // 显式 auto：归档失效时 JVM 静默回退到常规加载，不会阻塞启动。
                result.add("-XX:SharedArchiveFile=" + archive);
                result.add("-Xshare:auto");
            }
            return List.copyOf(result);
        }

        /**
         * 执行complete处理
         */
        void complete() {
            if (mode != Mode.TRAINING || completed) {
                return;
            }
            completed = true;
            boolean handedToHelper = false;
            try {
                if (assemblyMode == AssemblyMode.ASYNC) {
                    handedToHelper = startAssemblyHelper(archive, signature);
                    if (!handedToHelper) {
                        cleanupTraining(archive, marker);
                    }
                } else {
                    // 退出前同步归档；dump 不运行应用，通常只有数秒。
                    if (!assemble(archive, marker, classlist, state, assemblyLog, signature)) {
                        cleanupTraining(archive, marker);
                    }
                }
            } catch (Exception ex) {
                if (!handedToHelper) {
                    cleanupTraining(archive, marker);
                }
            } finally {
                if (!handedToHelper) {
                    cleanupOperationFiles(archive);
                }
                closeQuietly(lock, channel);
            }
        }

        @Override
        public void close() {
            if (mode == Mode.TRAINING && !completed) {
                cleanupTraining(archive, marker);
            }
            if (channel != null) {
                closeQuietly(lock, channel);
            }
        }
    }

    private enum AssemblyMode {
        EXIT,
        ASYNC
    }

    private enum Mode {
        DISABLED,
        TRAINING,
        USE
    }
}
