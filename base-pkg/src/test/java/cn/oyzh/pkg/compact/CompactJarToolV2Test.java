package cn.oyzh.pkg.compact;

import cn.oyzh.pkg.compact.CacheRetentionManager;
import cn.oyzh.pkg.compact.CompactJarTool;
import cn.oyzh.pkg.compact.CompactJarToolV2;
import cn.oyzh.pkg.compact.CompressedJarLauncher;
import cn.oyzh.pkg.compact.CompressedJarLauncherV2;
import com.github.luben.zstd.Zstd;
import org.junit.After;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.attribute.FileTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;
import java.util.function.UnaryOperator;
import java.util.jar.Attributes;
import java.util.jar.JarEntry;
import java.util.jar.JarFile;
import java.util.jar.JarOutputStream;
import java.util.jar.Manifest;
import java.util.zip.ZipEntry;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

/**
 * Zstd V2 压缩组件集成测试。
 * <p>
 * 测试会创建带多个依赖、特殊 ZIP 条目名和资源的 Spring Boot 布局 JAR，
 * 再通过真实 {@code java -jar} 进程验证启动、缓存复用与三种缓存模式。
 *
 * @author oyzh
 * @since 2026-11-13
 */
public class CompactJarToolV2Test {

    @Rule
    public final TemporaryFolder temporaryFolder = new TemporaryFolder();

    private Path cacheDirectory;
    private long lastProcessPid;

    /**
     * 初始化测试环境
     *
     * @throws IOException 异常
     */
    @Before
    public void setUp() throws IOException {
        cacheDirectory = temporaryFolder.newFolder("cache with spaces").toPath();
        System.setProperty("compact.jar.cache.dir", cacheDirectory.toString());
        System.setProperty("compact.jar.cache.mode", "deflate");
        System.setProperty("compact.jar.aot", "true");
        System.setProperty("compact.jar.aot.assembly", "one-step");
    }

    /**
     * 清理测试环境
     */
    @After
    public void tearDown() {
        System.clearProperty("compact.jar.cache.dir");
        System.clearProperty("compact.jar.cache.mode");
        System.clearProperty("compact.jar.aot");
        System.clearProperty("compact.jar.aot.assembly");
        System.clearProperty("compact.jar.sanitize.dependencies");
        System.clearProperty("compact.jar.zstd.window.log");
        System.clearProperty("compact.jar.zstd.compress.threads");
        System.clearProperty("compact.jar.xz.dependency-chunks");
    }

    /**
     * 执行compactLaunchRealProcess处理
     *
     * @throws Exception 异常
     */
    @Test
    public void compactAndLaunchRealProcess() throws Exception {
        TestFixture fixture = createFixture(2);
        CompactJarToolV2.compact(fixture.executableJar(), fixture.applicationJar(), fixture.outputJar());

        assertTrue(Files.size(fixture.outputJar()) > 0);
        assertRuntimeResources(fixture.outputJar());
        assertManifest(fixture.outputJar());
        assertEquals("V2_OK:--message=hello world|dependency-one|resource, \"quoted\"\nline",
                runJar(fixture.outputJar(), "--message=hello world"));
        Path cache = findSingleCache();
        assertAotCache(cache);
        assertTrue(Files.isRegularFile(cache.resolve("last-used")));
        assertEquals(CacheRetentionManager.applicationId(TestMain.class.getName()),
                Files.readString(cache.resolve("app-id"), StandardCharsets.UTF_8));
        assertApplicationRoundTrip(fixture.applicationJar());
    }

    /**
     * 执行unicode缓存路径WorksWhenAotDisabled处理
     *
     * @throws Exception 异常
     */
    @Test
    public void unicodeCachePathWorksWhenAotDisabled() throws Exception {
        cacheDirectory = temporaryFolder.newFolder("cache with spaces-中文").toPath();
        System.setProperty("compact.jar.aot", "false");
        TestFixture fixture = createFixture(1);
        CompactJarToolV2.compact(fixture.executableJar(), fixture.applicationJar(), fixture.outputJar());

        assertEquals("V2_OK:--message=hello world|dependency-one|resource, " + '"' + "quoted" + '"'
                + "\nline", runJar(fixture.outputJar(), "--message=hello world"));
        assertFalse(Files.exists(findSingleCache().resolve("aot")));
    }

    /**
     * 执行launchesInSameProcessWhenAotDisabled处理
     *
     * @throws Exception 异常
     */
    @Test
    public void launchesInSameProcessWhenAotDisabled() throws Exception {
        System.setProperty("compact.jar.aot", "false");
        TestFixture fixture = createFixture(0);
        CompactJarToolV2.compact(fixture.executableJar(), fixture.applicationJar(), fixture.outputJar());

        String output = runJar(fixture.outputJar(), "--pid");
        assertEquals("V2_PID:" + lastProcessPid, output);
    }

    /**
     * 执行waitsForApplicationThreadsWhenAotDisabled处理
     *
     * @throws Exception 异常
     */
    @Test
    public void waitsForApplicationThreadsWhenAotDisabled() throws Exception {
        System.setProperty("compact.jar.aot", "false");
        TestFixture fixture = createFixture(0);
        CompactJarToolV2.compact(fixture.executableJar(), fixture.applicationJar(), fixture.outputJar());

        assertEquals("V2_BACKGROUND", runJar(fixture.outputJar(), "--background"));
    }

    /**
     * 执行compactLaunchXzRealProcess处理
     *
     * @throws Exception 异常
     */
    @Test
    public void compactAndLaunchXzRealProcess() throws Exception {
        System.setProperty("compact.jar.aot", "false");
        TestFixture fixture = createFixture(2);
        CompactJarTool.compact(fixture.executableJar(), fixture.applicationJar(), fixture.outputJar());

        assertEquals("V2_OK:--message=hello world|dependency-one|resource, \"quoted\"\nline",
                runJar(fixture.outputJar(), "--message=hello world"));
        String pidOutput = runJar(fixture.outputJar(), "--pid");
        assertEquals("V2_PID:" + lastProcessPid, pidOutput);
        try (JarFile jar = new JarFile(fixture.outputJar().toFile())) {
            assertTrue(jar.getJarEntry("compact-payload.xz") != null);
            assertTrue(jar.getJarEntry("cn/oyzh/pkg/compact/AotCacheManager.class") != null);
            assertTrue(jar.getJarEntry("cn/oyzh/pkg/compact/AotAssemblyMain.class") != null);
            assertTrue(jar.getJarEntry("cn/oyzh/pkg/compact/CacheRetentionManager.class") != null);
            assertTrue(jar.getJarEntry("cn/oyzh/pkg/compact/CacheRetentionManager$UsageLock.class") != null);
            assertTrue(jar.getJarEntry("cn/oyzh/pkg/compact/CompressedJarLauncherV2.class") == null);
            assertEquals(CompressedJarLauncher.class.getName(),
                    jar.getManifest().getMainAttributes().getValue("Main-Class"));
        }
    }

    /**
     * 执行configuresXzDependency数据块数量处理
     *
     * @throws Exception 异常
     */
    @Test
    public void configuresXzDependencyChunkCount() throws Exception {
        System.setProperty("compact.jar.aot", "false");
        System.setProperty("compact.jar.xz.dependency-chunks", "4");
        TestFixture fixture = createFixture(6);
        CompactJarTool.compact(fixture.executableJar(), fixture.applicationJar(), fixture.outputJar());

        try (JarFile jar = new JarFile(fixture.outputJar().toFile())) {
            String chunkSizes = jar.getManifest().getMainAttributes().getValue("Payload-Chunk-Sizes");
            assertNotNull(chunkSizes);
            assertEquals(5, chunkSizes.split(",").length);
        }
        assertEquals("V2_OK:chunked|dependency-one|resource, \"quoted\"\nline",
                runJar(fixture.outputJar(), "chunked"));
    }

    /**
     * 执行warm缓存ReusesRefreshesSha缓存处理
     *
     * @throws Exception 异常
     */
    @Test
    public void warmCacheReusesAndRefreshesShaCache() throws Exception {
        TestFixture fixture = createFixture(2);
        CompactJarToolV2.compact(fixture.executableJar(), fixture.applicationJar(), fixture.outputJar());

        CompressedJarLauncherV2.warmCache(fixture.outputJar());
        Path cache = findSingleCache();
        Path marker = cache.resolve("cache.ok");
        assertTrue(Files.isRegularFile(marker));
        String markerContent = Files.readString(marker, StandardCharsets.UTF_8);
        long expectedMarkerTime = Files.getLastModifiedTime(marker).toMillis() - 2000;
        Files.setLastModifiedTime(marker, FileTime.fromMillis(expectedMarkerTime));

        CompressedJarLauncherV2.warmCache(fixture.outputJar());
        assertEquals(markerContent, Files.readString(marker, StandardCharsets.UTF_8));
        assertTrue(Files.getLastModifiedTime(marker).toMillis() > expectedMarkerTime);

        Files.delete(marker);
        CompressedJarLauncherV2.warmCache(fixture.outputJar());
        assertTrue(Files.isRegularFile(marker));
    }

    /**
     * 执行changedLauncherUsesDifferentSha缓存处理
     *
     * @throws Exception 异常
     */
    @Test
    public void changedLauncherUsesDifferentShaCache() throws Exception {
        TestFixture fixture = createFixture(1);
        Path firstOutput = fixture.outputJar();
        CompactJarToolV2.compact(fixture.executableJar(), fixture.applicationJar(), firstOutput);
        CompressedJarLauncherV2.warmCache(firstOutput);
        Path firstCache = findSingleCache();

        Path secondOutput = temporaryFolder.newFolder("changed").toPath().resolve("changed.jar");
        CompactJarToolV2.compact(fixture.executableJar(), fixture.applicationJar(), secondOutput, 1);
        CompressedJarLauncherV2.warmCache(secondOutput);

        List<Path> caches = findCaches();
        assertEquals(2, caches.size());
        assertNotEquals(firstCache, caches.get(0).equals(firstCache) ? caches.get(1) : caches.get(0));
    }

    /**
     * 执行supportsDeflateStoredHybrid缓存Modes处理
     *
     * @throws Exception 异常
     */
    @Test
    public void supportsDeflateStoredAndHybridCacheModes() throws Exception {
        TestFixture fixture = createFixture(2);
        CompactJarToolV2.compact(fixture.executableJar(), fixture.applicationJar(), fixture.outputJar());

        for (String mode : List.of("deflate", "stored", "hybrid")) {
            Path modeCache = temporaryFolder.newFolder("cache-" + mode).toPath();
            System.setProperty("compact.jar.cache.dir", modeCache.toString());
            System.setProperty("compact.jar.cache.mode", mode);
            CompressedJarLauncherV2.warmCache(fixture.outputJar());
            Path cache = findSingleCache(modeCache);
            assertTrue(Files.isRegularFile(cache.resolve("cache.ok")));
            assertApplicationRoundTrip(cache.resolve("application.jar"));
        }
    }

    /**
     * 执行supportsNoDependencyApplication处理
     *
     * @throws Exception 异常
     */
    @Test
    public void supportsNoDependencyApplication() throws Exception {
        TestFixture fixture = createFixture(0);
        CompactJarToolV2.compact(fixture.executableJar(), fixture.applicationJar(), fixture.outputJar());
        assertEquals("V2_OK:empty|dependency-one|resource, \"quoted\"\nline",
                runJar(fixture.outputJar(), "empty"));
    }

    /**
     * 执行aot缓存ReusesRetrainsAfterApplication更新处理
     *
     * @throws Exception 异常
     */
    @Test
    public void aotCacheReusesAndRetrainsAfterApplicationUpdate() throws Exception {
        TestFixture firstFixture = createFixture(2, "version-one");
        CompactJarToolV2.compact(firstFixture.executableJar(), firstFixture.applicationJar(), firstFixture.outputJar());
        String trainingArguments = runJar(firstFixture.outputJar(), "--vm-args", "-Xshare:off");
        assertTrue(trainingArguments.contains("-XX:AOTCacheOutput="));
        assertFalse(trainingArguments.contains("-XX:AOTCache="));
        assertFalse(trainingArguments.contains("-Xshare="));

        Path firstCache = findSingleCache();
        Path firstAotMarker = findSingleAotMarker(firstCache);
        long markerTime = Files.getLastModifiedTime(firstAotMarker).toMillis() - 2000;
        Files.setLastModifiedTime(firstAotMarker, FileTime.fromMillis(markerTime));
        String reuseArguments = runJar(firstFixture.outputJar(), "--vm-args", "-Xshare:off");
        assertTrue(reuseArguments.contains("-XX:AOTCache="));
        assertFalse(reuseArguments.contains("-XX:AOTCacheOutput="));
        assertFalse(reuseArguments.contains("-Xshare="));
        assertEquals(markerTime, Files.getLastModifiedTime(firstAotMarker).toMillis());

        TestFixture updatedFixture = createFixture(2, "version-two");
        CompactJarToolV2.compact(updatedFixture.executableJar(), updatedFixture.applicationJar(),
                updatedFixture.outputJar());
        runJar(updatedFixture.outputJar(), "updated");

        List<Path> caches = findCaches();
        assertEquals(2, caches.size());
        assertNotEquals(firstCache, caches.get(0).equals(firstCache) ? caches.get(1) : caches.get(0));
        for (Path cache : caches) {
            assertAotCache(cache);
        }
    }

    /**
     * 执行aot缓存RecoversFromInvalidMarker处理
     *
     * @throws Exception 异常
     */
    @Test
    public void aotCacheRecoversFromInvalidMarker() throws Exception {
        TestFixture fixture = createFixture(1);
        CompactJarToolV2.compact(fixture.executableJar(), fixture.applicationJar(), fixture.outputJar());
        runJar(fixture.outputJar(), "--vm-args");

        Path marker = findSingleAotMarker(findSingleCache());
        Files.write(marker, new byte[] {(byte) 0xFF, 0, 1, 2});
        String trainingArguments = runJar(fixture.outputJar(), "--vm-args");

        assertTrue(trainingArguments.contains("-XX:AOTCacheOutput="));
        assertFalse(trainingArguments.contains("-XX:AOTCache="));
        assertAotCache(findSingleCache());
    }

    /**
     * 执行aotTwo步骤TrainingUses配置Reuses缓存处理
     *
     * @throws Exception 异常
     */
    @Test
    public void aotTwoStepTrainingUsesConfigurationAndReusesCache() throws Exception {
        System.setProperty("compact.jar.aot.assembly", "two-step");
        TestFixture fixture = createFixture(1);
        CompactJarToolV2.compact(fixture.executableJar(), fixture.applicationJar(), fixture.outputJar());

        String trainingArguments = runJar(fixture.outputJar(), "--vm-args", "-Xshare:off", "-Xlog:aot=info");
        assertTrue(trainingArguments.contains("-XX:AOTMode=record"));
        assertTrue(trainingArguments.contains("-XX:AOTConfiguration="));
        assertFalse(trainingArguments.contains("-XX:AOTCacheOutput="));
        assertAotCache(findSingleCache());

        String reuseArguments = runJar(fixture.outputJar(), "--vm-args", "-Xshare:off", "-Xlog:aot=info");
        assertTrue(reuseArguments.contains("-XX:AOTCache="));
        assertFalse(reuseArguments.contains("-XX:AOTMode=record"));
        assertTrue(reuseArguments.contains("Opened AOT cache"));
        assertFalse(reuseArguments.contains("Unable to map shared spaces"));
    }

    /**
     * 执行aotAsyncAssemblyFinishesAfterLauncherExit处理
     *
     * @throws Exception 异常
     */
    @Test
    public void aotAsyncAssemblyFinishesAfterLauncherExit() throws Exception {
        System.setProperty("compact.jar.aot.assembly", "async");
        TestFixture fixture = createFixture(1);
        CompactJarToolV2.compact(fixture.executableJar(), fixture.applicationJar(), fixture.outputJar());

        String trainingArguments = runJar(fixture.outputJar(), "--vm-args", "-Xshare:off", "-Xlog:aot=info");
        assertTrue(trainingArguments.contains("-XX:AOTMode=record"));
        assertFalse(trainingArguments.contains("-XX:AOTCacheOutput="));
        Path cache = findSingleCache();
        awaitAotCache(cache, 30);
        assertAotCache(cache);

        String reuseArguments = runJar(fixture.outputJar(), "--vm-args", "-Xshare:off", "-Xlog:aot=info");
        assertTrue(reuseArguments.contains("-XX:AOTCache="));
        assertFalse(reuseArguments.contains("-XX:AOTMode=record"));
        assertTrue(reuseArguments.contains("Opened AOT cache"));
        assertFalse(reuseArguments.contains("Unable to map shared spaces"));
    }

    /**
     * 执行corruptedAot缓存DoesNotPreventLaunch处理
     *
     * @throws Exception 异常
     */
    @Test
    public void corruptedAotCacheDoesNotPreventLaunch() throws Exception {
        TestFixture fixture = createFixture(1);
        CompactJarToolV2.compact(fixture.executableJar(), fixture.applicationJar(), fixture.outputJar());
        runJar(fixture.outputJar(), "trained");

        Path cache = findSingleCache();
        Path aotCache;
        try (Stream<Path> paths = Files.list(cache.resolve("aot"))) {
            aotCache = paths.filter(path -> path.getFileName().toString().endsWith(".aot"))
                    .findFirst().orElseThrow();
        }
        byte[] data = Files.readAllBytes(aotCache);
        java.util.Arrays.fill(data, 0, Math.min(64, data.length), (byte) 0);
        Files.write(aotCache, data);

        String output = runJar(fixture.outputJar(), "after-corruption");

        assertTrue(output, output.contains("V2_OK:after-corruption"));
    }

    /**
     * 执行conflictingJavaToolOptionsDoNotBreakLaunch处理
     *
     * @throws Exception 异常
     */
    @Test
    public void conflictingJavaToolOptionsDoNotBreakLaunch() throws Exception {
        TestFixture fixture = createFixture(1);
        CompactJarToolV2.compact(fixture.executableJar(), fixture.applicationJar(), fixture.outputJar());

        String arguments = runJar(Map.of("JAVA_TOOL_OPTIONS", "-Xshare:off"),
                fixture.outputJar(), "--vm-args");

        assertTrue(arguments.contains("-Xshare:off"));
        assertFalse(arguments.contains("-XX:AOT"));
    }

    /**
     * 执行selectsJavaExecutableForWindowsWithoutMatchingDarwin处理
     */
    @Test
    public void selectsJavaExecutableForWindowsWithoutMatchingDarwin() {
        assertEquals("java.exe", CompressedJarLauncher.javaExecutableName("Windows 11"));
        assertEquals("java.exe", CompressedJarLauncherV2.javaExecutableName("Windows Server 2022"));
        assertEquals("java", CompressedJarLauncher.javaExecutableName("Darwin"));
        assertEquals("java", CompressedJarLauncherV2.javaExecutableName("Mac OS X"));
        assertEquals("java", CompressedJarLauncher.javaExecutableName("Linux"));
    }

    /**
     * 执行rejectsInvalidArguments处理
     *
     * @throws Exception 异常
     */
    @Test
    public void rejectsInvalidArguments() throws Exception {
        TestFixture fixture = createFixture(1);
        Path output = fixture.outputJar();
        try {
            CompactJarToolV2.compact(fixture.executableJar(), fixture.applicationJar(), output,
                    Zstd.maxCompressionLevel() + 1);
            fail("Expected invalid Zstd level to fail");
        } catch (IllegalArgumentException expected) {
            assertTrue(expected.getMessage().contains("Zstd level"));
        }
        try {
            CompactJarToolV2.compact(fixture.executableJar(), fixture.applicationJar(), fixture.executableJar());
            fail("Expected output overwrite to fail");
        } catch (IllegalArgumentException expected) {
            assertTrue(expected.getMessage().contains("must not overwrite"));
        }
    }

    /**
     * 执行rejectsInvalidOrTruncated负载处理
     *
     * @throws Exception 异常
     */
    @Test
    public void rejectsInvalidOrTruncatedPayload() throws Exception {
        TestFixture fixture = createFixture(1);
        CompactJarToolV2.compact(fixture.executableJar(), fixture.applicationJar(), fixture.outputJar());
        Path invalidChunks = temporaryFolder.newFolder("invalid-chunks").toPath().resolve("invalid.jar");
        rewriteJar(fixture.outputJar(), invalidChunks, manifest -> {
            manifest.getMainAttributes().putValue("Payload-Chunk-Sizes", "0");
            return manifest;
        }, UnaryOperator.identity());

        try {
            CompressedJarLauncherV2.warmCache(invalidChunks);
            fail("Expected invalid chunk size to fail");
        } catch (IllegalArgumentException expected) {
            assertTrue(expected.getMessage().contains("chunk size"));
        }

        Path truncated = temporaryFolder.newFolder("truncated").toPath().resolve("truncated.jar");
        rewriteJar(fixture.outputJar(), truncated, UnaryOperator.identity(), data ->
                java.util.Arrays.copyOf(data, Math.max(1, data.length / 2)));
        try {
            CompressedJarLauncherV2.warmCache(truncated);
            fail("Expected truncated payload to fail");
        } catch (IOException expected) {
            assertTrue(expected.getMessage().contains("chunk sizes"));
        }

        Path corrupted = temporaryFolder.newFolder("corrupted").toPath().resolve("corrupted.jar");
        rewriteJar(fixture.outputJar(), corrupted, UnaryOperator.identity(), data -> {
            data[data.length - 8] ^= 1;
            return data;
        });
        boolean corruptedPayloadRejected = false;
        try {
            CompressedJarLauncherV2.warmCache(corrupted);
        } catch (Exception expected) {
            corruptedPayloadRejected = true;
        }
        assertTrue("Expected corrupted Zstd frame to fail", corruptedPayloadRejected);
    }

    /**
     * 执行stripsDependencySignaturesManifestDigestsForAotTraining处理
     *
     * @throws Exception 异常
     */
    @Test
    public void stripsDependencySignaturesAndManifestDigestsForAotTraining() throws Exception {
        TestFixture fixture = createFixture(1, "version-one", true);
        CompactJarToolV2.compact(fixture.executableJar(), fixture.applicationJar(), fixture.outputJar());
        CompressedJarLauncherV2.warmCache(fixture.outputJar());

        Path dependency = findSingleCache().resolve("lib/dependency-1.jar");
        try (JarFile jar = new JarFile(dependency.toFile())) {
            assertNull(jar.getJarEntry("META-INF/TEST.SF"));
            assertNull(jar.getJarEntry("META-INF/TEST.RSA"));
            assertNotNull(jar.getJarEntry(classEntryName(DependencyMarker.class)));
            String manifest = new String(jar.getInputStream(
                    jar.getJarEntry("META-INF/MANIFEST.MF")).readAllBytes(), StandardCharsets.UTF_8);
            assertFalse(manifest.contains("Name:"));
            assertFalse(manifest.contains("SHA-256-Digest"));
        }
    }

    /**
     * 创建Fixture
     *
     * @param dependencyCount dependency数量
     * @return 处理结果
     * @throws Exception 异常
     */
    private TestFixture createFixture(int dependencyCount) throws Exception {
        return createFixture(dependencyCount, "version-one", false);
    }

    /**
     * 创建Fixture
     *
     * @param dependencyCount dependency数量
     * @param applicationVersion application版本
     * @return 处理结果
     * @throws Exception 异常
     */
    private TestFixture createFixture(int dependencyCount, String applicationVersion) throws Exception {
        return createFixture(dependencyCount, applicationVersion, false);
    }

    /**
     * 创建Fixture
     *
     * @param dependencyCount dependency数量
     * @param applicationVersion application版本
     * @param digestDependency digestDependency
     * @return 处理结果
     * @throws Exception 异常
     */
    private TestFixture createFixture(int dependencyCount, String applicationVersion,
                                      boolean digestDependency) throws Exception {
        Path root = temporaryFolder.newFolder("fixture with spaces-中文-" + System.nanoTime()).toPath();
        Path applicationJar = root.resolve("application.jar");
        Path executableJar = root.resolve("executable.jar");
        Path outputJar = root.resolve("compact-v2.jar");

        Map<String, byte[]> applicationEntries = new LinkedHashMap<>();
        applicationEntries.put(classEntryName(TestMain.class), classBytes(TestMain.class));
        if (dependencyCount == 0) {
            applicationEntries.put(classEntryName(DependencyMarker.class), classBytes(DependencyMarker.class));
        }
        applicationEntries.put("resource, \"quoted\"\nline.txt",
                "resource, \"quoted\"\nline".getBytes(StandardCharsets.UTF_8));
        applicationEntries.put("empty.txt", new byte[0]);
        applicationEntries.put("application-version.txt",
                applicationVersion.getBytes(StandardCharsets.UTF_8));
        writeJar(applicationJar, manifest("Main-Class", TestMain.class.getName()), applicationEntries);

        List<String> dependencies = new ArrayList<>();
        for (int index = 0; index < dependencyCount; index++) {
            String name = "dependency-" + (index + 1) + ".jar";
            Path dependency = root.resolve(name);
            Map<String, byte[]> entries = new LinkedHashMap<>();
            if (digestDependency && index == 0) {
                entries.put("META-INF/MANIFEST.MF", digestedDependencyManifest());
                entries.put("META-INF/TEST.SF", "Signature-Version: 1.0\n".getBytes(StandardCharsets.UTF_8));
                entries.put("META-INF/TEST.RSA", new byte[] {1, 2, 3});
            }
            entries.put(classEntryName(DependencyMarker.class), classBytes(DependencyMarker.class));
            entries.put("dependency/resource.txt", ("dependency-" + (index + 1)).getBytes(StandardCharsets.UTF_8));
            writeJar(dependency, null, entries);
            dependencies.add(name);
        }

        Manifest executableManifest = manifest("Start-Class", TestMain.class.getName());
        Map<String, byte[]> executableEntries = new LinkedHashMap<>();
        StringBuilder classpathIndex = new StringBuilder();
        for (String dependency : dependencies) {
            String entryName = "BOOT-INF/lib/" + dependency;
            executableEntries.put(entryName, Files.readAllBytes(root.resolve(dependency)));
            classpathIndex.append("- \"").append(entryName).append("\"\n");
        }
        executableEntries.put("BOOT-INF/classpath.idx",
                classpathIndex.toString().getBytes(StandardCharsets.UTF_8));
        writeJar(executableJar, executableManifest, executableEntries);
        return new TestFixture(executableJar, applicationJar, outputJar);
    }

    /**
     * 获取digestedDependencyManifest
     *
     * @return 结果集合
     */
    private static byte[] digestedDependencyManifest() {
        return ("Manifest-Version: 1.0\r\n"
                + "Created-By: test\r\n"
                + "\r\n"
                + "Name: " + classEntryName(DependencyMarker.class) + "\r\n"
                + "SHA-256-Digest: abc\r\n").getBytes(StandardCharsets.UTF_8);
    }

    /**
     * 运行Jar
     *
     * @param jar jar
     * @param argument argument
     * @return 结果字符串
     * @throws Exception 异常
     */
    private String runJar(Path jar, String argument) throws Exception {
        return runJar(jar, argument, new String[0]);
    }

    /**
     * 运行Jar
     *
     * @param jar jar
     * @param argument argument
     * @param jvmArguments jvmArguments
     * @return 结果字符串
     * @throws Exception 异常
     */
    private String runJar(Path jar, String argument, String... jvmArguments) throws Exception {
        return runJar(Map.of(), jar, argument, jvmArguments);
    }

    /**
     * 运行Jar
     *
     * @param environment environment
     * @param jar jar
     * @param argument argument
     * @param jvmArguments jvmArguments
     * @return 结果字符串
     * @throws Exception 异常
     */
    private String runJar(Map<String, String> environment, Path jar, String argument,
                          String... jvmArguments) throws Exception {
        List<String> command = new ArrayList<>();
        String executable = CompressedJarLauncherV2.javaExecutableName(System.getProperty("os.name", ""));
        command.add(Paths.get(System.getProperty("java.home"), "bin", executable).toString());
        command.add("--enable-native-access=ALL-UNNAMED");
        command.add("-Dcompact.jar.cache.dir=" + cacheDirectory);
        command.add("-Dcompact.jar.cache.mode=" + System.getProperty("compact.jar.cache.mode", "deflate"));
        command.add("-Dcompact.jar.aot=" + System.getProperty("compact.jar.aot", "false"));
        command.add("-Dcompact.jar.aot.assembly="
                + System.getProperty("compact.jar.aot.assembly", "one-step"));
        command.addAll(List.of(jvmArguments));
        command.add("-jar");
        command.add(jar.toString());
        command.add(argument);
        Path processOutput = temporaryFolder.newFile("process-output-" + System.nanoTime() + ".log").toPath();
        try {
            ProcessBuilder builder = new ProcessBuilder(command)
                    .redirectErrorStream(true)
                    .redirectOutput(processOutput.toFile());
            builder.environment().putAll(environment);
            Process process = builder.start();
            lastProcessPid = process.pid();
            if (!process.waitFor(30, TimeUnit.SECONDS)) {
                process.destroyForcibly();
                process.waitFor(5, TimeUnit.SECONDS);
                fail("Process timed out");
            }
            String output = new String(Files.readAllBytes(processOutput), StandardCharsets.UTF_8);
            assertEquals("Process failed: " + output, 0, process.exitValue());
            output = output.lines()
                    .filter(line -> !line.contains("[warning][aot]"))
                    .collect(Collectors.joining("\n"));
            int aotLog = output.indexOf("\nTemporary AOTConfiguration recorded:");
            return (aotLog < 0 ? output : output.substring(0, aotLog)).strip();
        } finally {
            Files.deleteIfExists(processOutput);
        }
    }

    /**
     * 断言RuntimeResources
     *
     * @param outputJar 输出Jar
     * @throws IOException 异常
     */
    private void assertRuntimeResources(Path outputJar) throws IOException {
        try (JarFile jar = new JarFile(outputJar.toFile())) {
            assertTrue(jar.getJarEntry("compact-payload.zst") != null);
            assertTrue(jar.getJarEntry("META-INF/compact-index.tsv") == null);
            assertTrue(jar.getJarEntry("cn/oyzh/pkg/compact/AotCacheManager.class") != null);
            assertTrue(jar.getJarEntry("cn/oyzh/pkg/compact/AotAssemblyMain.class") != null);
            assertTrue(jar.getJarEntry("cn/oyzh/pkg/compact/CacheRetentionManager.class") != null);
            assertTrue(jar.getJarEntry("cn/oyzh/pkg/compact/CacheRetentionManager$UsageLock.class") != null);
            assertTrue(jar.getJarEntry("cn/oyzh/pkg/compact/CompressedJarLauncher.class") == null);
            assertTrue(jar.getJarEntry("com/github/luben/zstd/ZstdInputStream.class") != null);
            assertTrue(jar.stream().anyMatch(entry -> entry.getName().startsWith("linux/amd64/libzstd-jni-")
                    && entry.getName().endsWith(".so")));
            assertTrue(jar.stream().anyMatch(entry -> entry.getName().startsWith("darwin/aarch64/libzstd-jni-")
                    && entry.getName().endsWith(".dylib")));
            assertTrue(jar.stream().anyMatch(entry -> entry.getName().startsWith("win/amd64/libzstd-jni-")
                    && entry.getName().endsWith(".dll")));
        }
    }

    /**
     * 断言Manifest
     *
     * @param outputJar 输出Jar
     * @throws IOException 异常
     */
    private void assertManifest(Path outputJar) throws IOException {
        try (JarFile jar = new JarFile(outputJar.toFile())) {
            Attributes attributes = jar.getManifest().getMainAttributes();
            assertEquals("compact-payload.zst", attributes.getValue("Payload-Entry"));
            assertEquals(CompressedJarLauncherV2.class.getName(), attributes.getValue("Main-Class"));
            assertEquals(Integer.toString(Zstd.maxCompressionLevel()), attributes.getValue("Zstd-Level"));
            assertTrue(attributes.getValue("Payload-SHA256").matches("[0-9a-f]{64}"));
            assertTrue(attributes.getValue("Application-JAR-SHA256").matches("[0-9a-f]{64}"));
        }
    }

    /**
     * 断言ApplicationRoundTrip
     *
     * @param applicationJar applicationJar
     * @throws IOException 异常
     */
    private void assertApplicationRoundTrip(Path applicationJar) throws IOException {
        try (JarFile jar = new JarFile(applicationJar.toFile())) {
            assertEquals("resource, \"quoted\"\nline",
                    new String(jar.getInputStream(jar.getJarEntry("resource, \"quoted\"\nline.txt"))
                            .readAllBytes(), StandardCharsets.UTF_8));
            assertEquals(0, jar.getInputStream(jar.getJarEntry("empty.txt")).readAllBytes().length);
        }
    }

    /**
     * 查找Single缓存
     *
     * @return 处理结果
     * @throws IOException 异常
     */
    private Path findSingleCache() throws IOException {
        return findSingleCache(cacheDirectory);
    }

    /**
     * 查找Single缓存
     *
     * @param root 根
     * @return 处理结果
     * @throws IOException 异常
     */
    private Path findSingleCache(Path root) throws IOException {
        List<Path> caches = findCaches(root);
        assertEquals("Expected one cache under " + root + ": " + caches, 1, caches.size());
        return caches.get(0);
    }

    /**
     * 查找Caches
     *
     * @return 结果集合
     * @throws IOException 异常
     */
    private List<Path> findCaches() throws IOException {
        return findCaches(cacheDirectory);
    }

    /**
     * 查找Caches
     *
     * @param root 根
     * @return 结果集合
     * @throws IOException 异常
     */
    private List<Path> findCaches(Path root) throws IOException {
        List<Path> result = new ArrayList<>();
        try (var paths = Files.walk(root)) {
            paths.filter(path -> path.getFileName().toString().equals("cache.ok"))
                    .map(Path::getParent)
                    .sorted()
                    .forEach(result::add);
        }
        return result;
    }

    /**
     * 断言Aot缓存
     *
     * @param cache 缓存
     * @throws IOException 异常
     */
    private void assertAotCache(Path cache) throws IOException {
        Path marker;
        try {
            marker = findSingleAotMarker(cache);
        } catch (AssertionError error) {
            throw new AssertionError(error.getMessage() + diagnosticLog(cache), error);
        }
        assertTrue(Files.isRegularFile(marker));
        try (Stream<Path> paths = Files.list(cache.resolve("aot"))) {
            List<Path> caches = paths.filter(path -> path.getFileName().toString().endsWith(".aot")).toList();
            assertEquals("Expected one AOT cache under " + cache + ": " + caches, 1, caches.size());
            assertTrue(Files.size(caches.get(0)) > 0);
        }
    }

    /**
     * 等待Aot缓存
     *
     * @param cache 缓存
     * @param timeoutSeconds 超时时间Seconds
     * @throws Exception 异常
     */
    private void awaitAotCache(Path cache, int timeoutSeconds) throws Exception {
        long deadline = System.nanoTime() + TimeUnit.SECONDS.toNanos(timeoutSeconds);
        Path aot = cache.resolve("aot");
        Path marker = findAotMarker(aot);
        while (marker == null && System.nanoTime() < deadline) {
            Thread.sleep(50);
            marker = findAotMarker(aot);
        }
        if (marker == null) {
            Path log;
            try (Stream<Path> paths = Files.list(aot)) {
                log = paths.filter(path -> path.getFileName().toString().endsWith(".assembly.log"))
                        .findFirst().orElse(null);
            }
            fail("AOT cache was not assembled in time. Log: "
                    + (log == null ? "missing" : Files.readString(log)));
        }
    }

    /**
     * 查找AotMarker
     *
     * @param aot aot
     * @return 处理结果
     * @throws IOException 异常
     */
    private Path findAotMarker(Path aot) throws IOException {
        try (Stream<Path> paths = Files.list(aot)) {
            return paths.filter(path -> path.getFileName().toString().endsWith(".ok"))
                    .findFirst().orElse(null);
        }
    }

    /**
     * 获取diagnostic日志
     *
     * @param cache 缓存
     * @return 结果字符串
     * @throws IOException 异常
     */
    private String diagnosticLog(Path cache) throws IOException {
        Path aot = cache.resolve("aot");
        if (!Files.isDirectory(aot)) {
            return "";
        }
        try (Stream<Path> paths = Files.list(aot)) {
            Path log = paths.filter(path -> path.getFileName().toString().endsWith(".assembly.log"))
                    .findFirst().orElse(null);
            return log == null ? "" : "\nAssembly log:\n" + Files.readString(log);
        }
    }

    /**
     * 查找SingleAotMarker
     *
     * @param cache 缓存
     * @return 处理结果
     * @throws IOException 异常
     */
    private Path findSingleAotMarker(Path cache) throws IOException {
        try (Stream<Path> paths = Files.list(cache.resolve("aot"))) {
            List<Path> markers = paths.filter(path -> path.getFileName().toString().endsWith(".ok")).toList();
            assertEquals("Expected one AOT marker under " + cache + ": " + markers, 1, markers.size());
            return markers.get(0);
        }
    }

    /**
     * 获取manifest
     *
     * @param name 名称
     * @param value 值
     * @return 处理结果
     */
    private static Manifest manifest(String name, String value) {
        Manifest manifest = new Manifest();
        manifest.getMainAttributes().put(Attributes.Name.MANIFEST_VERSION, "1.0");
        manifest.getMainAttributes().putValue(name, value);
        return manifest;
    }

    /**
     * 写入Jar
     *
     * @param target 目标
     * @param manifest manifest
     * @param entries entries
     * @throws IOException 异常
     */
    private static void writeJar(Path target, Manifest manifest, Map<String, byte[]> entries) throws IOException {
        try (JarOutputStream output = manifest == null
                ? new JarOutputStream(Files.newOutputStream(target))
                : new JarOutputStream(Files.newOutputStream(target), manifest)) {
            for (Map.Entry<String, byte[]> item : entries.entrySet()) {
                JarEntry entry = new JarEntry(item.getKey());
                entry.setMethod(ZipEntry.STORED);
                entry.setSize(item.getValue().length);
                entry.setCompressedSize(item.getValue().length);
                entry.setCrc(crc32(item.getValue()));
                output.putNextEntry(entry);
                output.write(item.getValue());
                output.closeEntry();
            }
        }
    }

    /**
     * 执行rewriteJar处理
     *
     * @param source 来源
     * @param target 目标
     * @param manifestTransform manifestTransform
     * @param payloadTransform 负载Transform
     * @throws IOException 异常
     */
    private static void rewriteJar(Path source, Path target, UnaryOperator<Manifest> manifestTransform,
                                   UnaryOperator<byte[]> payloadTransform) throws IOException {
        try (JarFile input = new JarFile(source.toFile());
             JarOutputStream output = new JarOutputStream(Files.newOutputStream(target),
                     manifestTransform.apply(input.getManifest()))) {
            var entries = input.entries();
            while (entries.hasMoreElements()) {
                JarEntry sourceEntry = entries.nextElement();
                if (sourceEntry.isDirectory() || sourceEntry.getName().equals("META-INF/MANIFEST.MF")) {
                    continue;
                }
                byte[] data = input.getInputStream(sourceEntry).readAllBytes();
                if (sourceEntry.getName().equals("compact-payload.zst")) {
                    data = payloadTransform.apply(data);
                }
                JarEntry targetEntry = new JarEntry(sourceEntry.getName());
                targetEntry.setMethod(ZipEntry.STORED);
                targetEntry.setSize(data.length);
                targetEntry.setCompressedSize(data.length);
                targetEntry.setCrc(crc32(data));
                output.putNextEntry(targetEntry);
                output.write(data);
                output.closeEntry();
            }
        }
    }

    /**
     * 获取crc32
     *
     * @param value 值
     * @return 处理结果
     */
    private static long crc32(byte[] value) {
        java.util.zip.CRC32 crc = new java.util.zip.CRC32();
        crc.update(value);
        return crc.getValue();
    }

    /**
     * 获取类条目名称
     *
     * @param type 类型
     * @return 结果字符串
     */
    private static String classEntryName(Class<?> type) {
        return type.getName().replace('.', '/') + ".class";
    }

    /**
     * 获取类字节数组
     *
     * @param type 类型
     * @return 结果集合
     * @throws IOException 异常
     */
    private static byte[] classBytes(Class<?> type) throws IOException {
        String name = classEntryName(type);
        try (InputStream input = type.getClassLoader().getResourceAsStream(name)) {
            if (input == null) {
                throw new IOException("Missing test class resource: " + name);
            }
            return input.readAllBytes();
        }
    }

    private record TestFixture(Path executableJar, Path applicationJar, Path outputJar) {
    }

    /** 可由压缩启动器转发的最小测试主类。 */
    public static final class TestMain {
        /**
         * 构造TestMain实例
         */
        private TestMain() {
        }

        /**
         * 程序入口
         *
         * @param args 参数
         */
        public static void main(String[] args) {
            if (args.length == 1 && "--pid".equals(args[0])) {
                System.out.println("V2_PID:" + ProcessHandle.current().pid());
                return;
            }
            if (args.length == 1 && "--background".equals(args[0])) {
                Thread thread = new Thread(() -> {
                    try {
                        Thread.sleep(100L);
                    } catch (InterruptedException ex) {
                        Thread.currentThread().interrupt();
                        return;
                    }
                    System.out.println("V2_BACKGROUND");
                }, "v2-background");
                thread.start();
                return;
            }
            if (args.length == 1 && "--vm-args".equals(args[0])) {
                System.out.println("V2_VM_ARGS:" + String.join("|",
                        java.lang.management.ManagementFactory.getRuntimeMXBean().getInputArguments()));
                return;
            }
            String message = args.length == 0 ? "" : args[0];
            System.out.println("V2_OK:" + message + "|" + DependencyMarker.message()
                    + "|resource, \"quoted\"\nline");
        }
    }

    /** 放入依赖 JAR，验证缓存重建后的类路径顺序。 */
    public static final class DependencyMarker {
        /**
         * 构造DependencyMarker实例
         */
        private DependencyMarker() {
        }

        /**
         * 获取消息
         *
         * @return 结果字符串
         */
        public static String message() {
            return "dependency-one";
        }
    }
}
