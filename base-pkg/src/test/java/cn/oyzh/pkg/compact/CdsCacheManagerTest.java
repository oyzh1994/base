package cn.oyzh.pkg.compact;

import org.junit.After;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;

import java.io.FileOutputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Properties;
import java.util.stream.Stream;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import static org.junit.Assume.assumeFalse;
import static org.junit.Assume.assumeTrue;

/**
 * CdsCacheManagerTest 测试类。
 *
 * @author oyzh
 * @since 2026-12-02
 */
public class CdsCacheManagerTest {

    private static final String SIGNATURE =
            "0123456789abcdef0123456789abcdef0123456789abcdef0123456789abcdef";

    @Rule
    public final TemporaryFolder temporaryFolder = new TemporaryFolder();

    /**
     * 初始化测试环境
     */
    @Before
    public void setUp() {
        System.setProperty("compact.jar.cds", "true");
        System.setProperty("compact.jar.cds.assembly", "async");
    }

    /**
     * 清理测试环境
     */
    @After
    public void tearDown() {
        System.clearProperty("compact.jar.cds");
        System.clearProperty("compact.jar.cds.assembly");
    }

    /**
     * 执行assumeSupported处理
     */
    private void assumeSupported() {
        assumeTrue(Runtime.version().feature() >= 10);
        assumeTrue(CdsCacheManager.isSupportedVm(System.getProperty("java.vm.name", "")));
        assumeFalse(CdsCacheManager.hasConflictingEnvironment(System.getenv()));
    }

    /**
     * 执行enabledOnlyWhen属性IsSet处理
     */
    @Test
    public void enabledOnlyWhenPropertyIsSet() {
        String property = "compact.jar.cds";
        String previous = System.getProperty(property);
        try {
            System.clearProperty(property);
            assertFalse(CdsCacheManager.isEnabled());
            System.setProperty(property, "true");
            assertTrue(CdsCacheManager.isEnabled());
            System.setProperty(property, "false");
            assertFalse(CdsCacheManager.isEnabled());
        } finally {
            if (previous == null) {
                System.clearProperty(property);
            } else {
                System.setProperty(property, previous);
            }
        }
    }

    /**
     * 打开SkipsCdsWhen属性IsAbsent
     *
     * @throws Exception 异常
     */
    @Test
    public void openSkipsCdsWhenPropertyIsAbsent() throws Exception {
        assumeSupported();
        System.clearProperty("compact.jar.cds");
        Path runtimeCache = temporaryFolder.newFolder("disabled-cache").toPath();

        try (CdsCacheManager.Session session = CdsCacheManager.open(runtimeCache, "application")) {
            assertFalse(session.jvmArguments().stream()
                    .map(argument -> argument.toLowerCase(Locale.ROOT))
                    .anyMatch(argument -> argument.startsWith("-xx:sharedarchivefile")));
        }
        assertFalse(Files.exists(runtimeCache.resolve("cds")));
    }

    /**
     * 执行disabled会话RemovesInheritedCdsArguments处理
     */
    @Test
    public void disabledSessionRemovesInheritedCdsArguments() {
        try (CdsCacheManager.Session session = CdsCacheManager.Session.disabled(List.of(
                "-XX:SharedArchiveFile=old-cache.jsa",
                "-XX:DumpLoadedClassList=classes.txt",
                "-Dapp.env=prod"))) {
            assertEquals(List.of("-Dapp.env=prod"), session.jvmArguments());
        }
    }

    /**
     * 执行detectsClassicCdsArgumentsIgnoringCase处理
     */
    @Test
    public void detectsClassicCdsArgumentsIgnoringCase() {
        // -Xshare 参数在托管开启时被忽略并告警，不再放弃管理。
        assertFalse(CdsCacheManager.isDisabledByArguments(List.of("-XShare:Auto")));
        assertFalse(CdsCacheManager.isDisabledByArguments(List.of("-Xshare:off")));
        assertFalse(CdsCacheManager.isDisabledByArguments(List.of("-Xshare:dump")));
        assertTrue(CdsCacheManager.isDisabledByArguments(List.of("-XX:SHAREDARCHIVEFILE=cache.jsa")));
        assertTrue(CdsCacheManager.isDisabledByArguments(List.of("-XX:DUMPLOADEDCLASSLIST=classes.txt")));
        assertTrue(CdsCacheManager.isDisabledByArguments(List.of("-XX:SharedClassListFile=classes.txt")));
        assertTrue(CdsCacheManager.isDisabledByArguments(List.of("-XX:ArchiveClassesAtExit=cache.jsa")));
        assertTrue(CdsCacheManager.isDisabledByArguments(List.of("-XX:SharedArchiveConfigFile=config.txt")));
        assertTrue(CdsCacheManager.isDisabledByArguments(List.of("-XX:+AutoCreateSharedArchive")));
        assertTrue(CdsCacheManager.isDisabledByArguments(List.of("-XX:+PrintSharedArchiveAndExit")));
        assertFalse(CdsCacheManager.isDisabledByArguments(List.of("-Dapp.env=prod")));
    }

    /**
     * 执行xShareArgumentsAreIgnored警告WhenManaged处理
     */
    @Test
    public void xShareArgumentsAreIgnoredWithWarningWhenManaged() {
        List<String> filtered = CdsCacheManager.ignoreXShareArguments(List.of(
                "-Xshare:off", "-Dapp.env=prod", "-XShare:auto"));
        assertEquals(List.of("-Dapp.env=prod"), filtered);

        // 不包含 -Xshare 参数时原样返回。
        List<String> unchanged = List.of("-Dapp.env=prod", "-Xmx512m");
        assertEquals(unchanged, CdsCacheManager.ignoreXShareArguments(unchanged));
    }

    /**
     * 执行detectsConflictsInJvm选项EnvironmentVariables处理
     */
    @Test
    public void detectsConflictsInJvmOptionEnvironmentVariables() {
        assertTrue(CdsCacheManager.hasConflictingEnvironment(Map.of("JAVA_TOOL_OPTIONS", "-Xshare:off")));
        assertTrue(CdsCacheManager.hasConflictingEnvironment(
                Map.of("java_tool_options", "-Dapp.env=prod -XX:SharedArchiveFile=cache.jsa")));
        assertTrue(CdsCacheManager.hasConflictingEnvironment(
                Map.of("JDK_JAVA_OPTIONS", "-XX:DumpLoadedClassList=classes.txt")));
        assertTrue(CdsCacheManager.hasConflictingEnvironment(
                Map.of("JAVA_TOOL_OPTIONS", "\"-Xshare:on\"")));
        assertFalse(CdsCacheManager.hasConflictingEnvironment(
                Map.of("JAVA_TOOL_OPTIONS", "-Dapp.env=-Xshare:off")));
        assertFalse(CdsCacheManager.hasConflictingEnvironment(Map.of("OTHER_OPTIONS", "-Xshare:off")));
    }

    /**
     * 执行training会话Injects类列表ArgumentsCleansUpOnClose处理
     *
     * @throws Exception 异常
     */
    @Test
    public void trainingSessionInjectsClassListArgumentsAndCleansUpOnClose() throws Exception {
        assumeSupported();
        Path runtimeCache = temporaryFolder.newFolder("training cache").toPath();
        Path cds = runtimeCache.resolve("cds");

        try (CdsCacheManager.Session session = CdsCacheManager.open(runtimeCache, "application")) {
            List<String> arguments = session.jvmArguments();
            assertTrue(arguments.contains("-Xshare:off"));
            assertTrue(arguments.stream().anyMatch(argument ->
                    argument.startsWith("-XX:DumpLoadedClassList=") && argument.endsWith(".classlist")));
            assertFalse(arguments.stream().anyMatch(argument ->
                    argument.startsWith("-XX:SharedArchiveFile=")));
            try (Stream<Path> paths = Files.list(cds)) {
                List<String> names = paths.map(path -> path.getFileName().toString()).toList();
                assertTrue(names.stream().anyMatch(name -> name.endsWith(".cds.state")));
            }
        }

        // 训练未完成即关闭时，训练产物必须被清理，避免下次启动误用。
        try (Stream<Path> paths = Files.list(cds)) {
            List<String> names = paths.map(path -> path.getFileName().toString()).toList();
            assertFalse(names.stream().anyMatch(name -> name.endsWith(".classlist")));
            assertFalse(names.stream().anyMatch(name -> name.endsWith(".cds.state")));
            assertFalse(names.stream().anyMatch(name -> name.endsWith(".jsa")));
        }
    }

    /**
     * 执行concurrentTraining会话FallsBackWithoutBlocking处理
     *
     * @throws Exception 异常
     */
    @Test
    public void concurrentTrainingSessionFallsBackWithoutBlocking() throws Exception {
        assumeSupported();
        Path runtimeCache = temporaryFolder.newFolder("concurrent cache").toPath();

        try (CdsCacheManager.Session first = CdsCacheManager.open(runtimeCache, "application")) {
            assertTrue(first.jvmArguments().stream()
                    .anyMatch(argument -> argument.startsWith("-XX:DumpLoadedClassList=")));
            try (CdsCacheManager.Session second = CdsCacheManager.open(runtimeCache, "application")) {
                assertFalse(second.jvmArguments().stream()
                        .map(argument -> argument.toLowerCase(Locale.ROOT))
                        .anyMatch(argument -> argument.startsWith("-xx:sharedarchivefile")));
            }
        }
    }

    /**
     * 执行use会话RequiresValidArchiveMarker处理
     *
     * @throws Exception 异常
     */
    @Test
    public void useSessionRequiresValidArchiveAndMarker() throws Exception {
        assumeSupported();
        Path runtimeCache = temporaryFolder.newFolder("use cache").toPath();
        Path cds = runtimeCache.resolve("cds");

        // 先进入训练模式，从注入参数中取得运行时计算出的真实签名。
        String signature;
        try (CdsCacheManager.Session session = CdsCacheManager.open(runtimeCache, "application")) {
            List<String> arguments = session.jvmArguments();
            assertTrue(arguments.contains("-Xshare:off"));
            String classlistArgument = arguments.stream()
                    .filter(argument -> argument.startsWith("-XX:DumpLoadedClassList="))
                    .findFirst().orElseThrow();
            signature = Path.of(classlistArgument.substring("-XX:DumpLoadedClassList=".length()))
                    .getFileName().toString().replace(".classlist", "");
        }

        Path archive = cds.resolve(signature + ".jsa");
        Path marker = cds.resolve(signature + ".ok");

        // 无归档、无标记时处于训练模式；训练会话结束后重新构造归档和标记。
        try (CdsCacheManager.Session session = CdsCacheManager.open(runtimeCache, "application")) {
            assertTrue(session.jvmArguments().stream()
                    .anyMatch(argument -> argument.startsWith("-XX:DumpLoadedClassList=")));
        }
        Files.writeString(archive, "archive", StandardCharsets.UTF_8);
        Files.writeString(marker, "format=1\nsignature=" + signature + "\nsize=7\n",
                StandardCharsets.UTF_8);
        try (CdsCacheManager.Session session = CdsCacheManager.open(runtimeCache, "application")) {
            List<String> arguments = session.jvmArguments();
            assertTrue(arguments.contains("-XX:SharedArchiveFile=" + archive));
            assertTrue(arguments.contains("-Xshare:auto"));
        }
    }

    /**
     * 使用当前 JDK 真实执行一次 {@code -Xshare:dump}，验证归档命令、标记写入和
     * 训练产物清理的完整链路。
     */
    @Test
    public void detachedAssemblyCreatesUsableArchive() throws Exception {
        assumeSupported();
        Path runtimeCache = temporaryFolder.newFolder("assembly cache").toPath();
        Path cds = runtimeCache.resolve("cds");
        Files.createDirectories(cds);

        Path classpathJar = runtimeCache.resolve("classpath.jar");
        try (FileOutputStream output = new FileOutputStream(classpathJar.toFile())) {
            java.util.jar.JarOutputStream jar = new java.util.jar.JarOutputStream(output);
            jar.close();
        }

        Path classlist = cds.resolve(SIGNATURE + ".classlist");
        Files.write(classlist, List.of(
                "java/lang/Object",
                "java/lang/String",
                "java/util/ArrayList",
                "java/util/HashMap"), StandardCharsets.UTF_8);

        Properties state = new Properties();
        state.setProperty("format", "format=1");
        state.setProperty("signature", SIGNATURE);
        state.setProperty("classlist", classlist.toAbsolutePath().normalize().toString());
        state.setProperty("classpath", classpathJar.toAbsolutePath().normalize().toString());
        state.setProperty("argument.count", "0");
        try (java.io.OutputStream output = Files.newOutputStream(cds.resolve(SIGNATURE + ".jsa.cds.state"))) {
            state.store(output, "test");
        }

        assertEquals(0, CdsCacheManager.assembleDetachedArchive(cds, SIGNATURE));
        Path archive = cds.resolve(SIGNATURE + ".jsa");
        Path marker = cds.resolve(SIGNATURE + ".ok");
        assertTrue(CdsCacheManager.isValid(archive, marker, SIGNATURE));

        // 归档成功后训练产物（类列表与状态文件）应被清理。
        try (Stream<Path> paths = Files.list(cds)) {
            List<String> names = paths.map(path -> path.getFileName().toString()).toList();
            assertFalse(names.stream().anyMatch(name -> name.endsWith(".classlist")));
            assertFalse(names.stream().anyMatch(name -> name.endsWith(".cds.state")));
            assertFalse(names.stream().anyMatch(name -> name.endsWith(".tmp")));
        }

        // 重复执行应直接跳过（幂等）。
        assertEquals(0, CdsCacheManager.assembleDetachedArchive(cds, SIGNATURE));
    }

    /**
     * 执行recognizesOnlySupportedVirtualMachines处理
     */
    @Test
    public void recognizesOnlySupportedVirtualMachines() {
        assertTrue(CdsCacheManager.isSupportedVm("OpenJDK 64-Bit Server VM"));
        assertTrue(CdsCacheManager.isSupportedVm("Java HotSpot(TM) 64-Bit Server VM"));
        assertFalse(CdsCacheManager.isSupportedVm(""));
        assertFalse(CdsCacheManager.isSupportedVm("Eclipse OpenJ9 VM"));
        assertFalse(CdsCacheManager.isSupportedVm("Substrate VM"));
    }
}
