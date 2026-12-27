package cn.oyzh.pkg.compact;

import cn.oyzh.pkg.compact.CacheRetentionManager;
import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;

import java.io.IOException;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.nio.file.attribute.BasicFileAttributeView;
import java.nio.file.attribute.FileTime;
import java.time.Duration;
import java.time.Instant;
import java.util.Comparator;
import java.util.Locale;
import java.util.concurrent.TimeUnit;
import java.util.jar.Attributes;
import java.util.jar.JarOutputStream;
import java.util.jar.Manifest;
import java.util.stream.Stream;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertTrue;
import static org.junit.Assume.assumeTrue;

/**
 * CacheRetentionManagerTest 测试类。
 *
 * @author oyzh
 * @since 2026-11-13
 */
public class CacheRetentionManagerTest {

    private static final String APPLICATION = "cn.oyzh.example.Main";
    private static final String OTHER_APPLICATION = "cn.oyzh.example.OtherMain";
    private static final Instant NOW = Instant.parse("2026-10-24T12:00:00Z");

    @Rule
    public final TemporaryFolder temporaryFolder = new TemporaryFolder();

    /**
     * 执行removesOnlyExpiredCaches当前Application处理
     *
     * @throws Exception 异常
     */
    @Test
    public void removesOnlyExpiredCachesOfCurrentApplication() throws Exception {
        Path root = temporaryFolder.newFolder("cache-root").toPath();
        Path current = createCache(root, 1, APPLICATION, NOW.minus(Duration.ofDays(60)));
        Path old = createCache(root, 2, APPLICATION, NOW.minus(Duration.ofDays(31)));
        Path boundary = createCache(root, 3, APPLICATION, NOW.minus(CacheRetentionManager.RETENTION));
        Path recent = createCache(root, 4, APPLICATION, NOW.minus(Duration.ofDays(29)));
        Path otherApplication = createCache(root, 5, OTHER_APPLICATION, NOW.minus(Duration.ofDays(60)));
        Path ordinaryFile = root.resolve(cacheName(6));
        Files.writeString(ordinaryFile, "not a cache", StandardCharsets.UTF_8);
        Files.setLastModifiedTime(ordinaryFile, FileTime.from(NOW.minus(Duration.ofDays(60))));
        Path uppercaseName = root.resolve(cacheName(7).toUpperCase(Locale.ROOT));
        Files.createDirectories(uppercaseName);

        assertEquals(1, CacheRetentionManager.cleanupExpired(current, applicationId(APPLICATION), NOW));

        assertTrue(Files.isDirectory(current));
        assertFalse(Files.exists(old));
        assertTrue(Files.isDirectory(boundary));
        assertTrue(Files.isDirectory(recent));
        assertTrue(Files.isDirectory(otherApplication));
        assertTrue(Files.isRegularFile(ordinaryFile));
        assertTrue(Files.isDirectory(uppercaseName));
    }

    /**
     * 执行retainsExpired缓存WhileUsage锁IsHeld处理
     *
     * @throws Exception 异常
     */
    @Test
    public void retainsExpiredCacheWhileUsageLockIsHeld() throws Exception {
        Path root = temporaryFolder.newFolder("locked-cache-root").toPath();
        Path current = createCache(root, 1, APPLICATION, NOW.minus(Duration.ofDays(1)));
        Path old = createCache(root, 2, APPLICATION, NOW.minus(Duration.ofDays(60)));

        try (CacheRetentionManager.UsageLock lock = CacheRetentionManager.acquire(old)) {
            assumeTrue("Shared file locks are unavailable", lock.isHeld());
            assertEquals(0, CacheRetentionManager.cleanupExpired(current, applicationId(APPLICATION), NOW));
            assertTrue(Files.isDirectory(old));
        }

        assertEquals(1, CacheRetentionManager.cleanupExpired(current, applicationId(APPLICATION), NOW));
        assertFalse(Files.exists(old));
    }

    /**
     * 执行recognizesLegacyCachesFromApplicationManifest处理
     *
     * @throws Exception 异常
     */
    @Test
    public void recognizesLegacyCachesFromApplicationManifest() throws Exception {
        Path root = temporaryFolder.newFolder("legacy-cache-root").toPath();
        Path current = createCache(root, 1, APPLICATION, NOW.minus(Duration.ofDays(1)));
        Path legacyStartClass = createLegacyCache(root, 2, NOW.minus(Duration.ofDays(60)), "Start-Class", APPLICATION);
        Path legacyMainClass = createLegacyCache(root, 3, NOW.minus(Duration.ofDays(60)), "Main-Class", APPLICATION);
        Path otherApplication = createLegacyCache(root, 4, NOW.minus(Duration.ofDays(60)),
                "Start-Class", OTHER_APPLICATION);

        assertEquals(2, CacheRetentionManager.cleanupExpired(current, applicationId(APPLICATION), NOW));

        assertTrue(Files.isDirectory(current));
        assertFalse(Files.exists(legacyStartClass));
        assertFalse(Files.exists(legacyMainClass));
        assertTrue(Files.isDirectory(otherApplication));
    }

    /**
     * 执行removesExpiredLegacy缓存WithoutApp标识OrLastUsed处理
     *
     * @throws Exception 异常
     */
    @Test
    public void removesExpiredLegacyCacheWithoutAppIdOrLastUsed() throws Exception {
        Path root = temporaryFolder.newFolder("legacy-without-markers-root").toPath();
        Path current = createCache(root, 1, APPLICATION, NOW.minus(Duration.ofDays(1)));
        Path legacy = createLegacyCache(root, 2, NOW.minus(Duration.ofDays(60)),
                "Start-Class", APPLICATION);
        Files.delete(legacy.resolve("last-used"));
        setCacheTreeTimes(legacy, NOW.minus(Duration.ofDays(60)));

        assertEquals(1, CacheRetentionManager.cleanupExpired(current, applicationId(APPLICATION), NOW));
        assertFalse(Files.exists(legacy));
    }

    /**
     * 执行removesTombstonesDoesNotFollowSymbolicLinks处理
     *
     * @throws Exception 异常
     */
    @Test
    public void removesTombstonesAndDoesNotFollowSymbolicLinks() throws Exception {
        Path root = temporaryFolder.newFolder("special-cache-root").toPath();
        Path current = createCache(root, 1, APPLICATION, NOW);
        Path tombstone = root.resolve(".compact-stale-" + cacheName(2) + "-test");
        Files.createDirectories(tombstone.resolve("lib"));
        Files.writeString(tombstone.resolve("lib/dependency.jar"), "data", StandardCharsets.UTF_8);
        Path external = temporaryFolder.newFolder("external-cache").toPath();
        Files.writeString(external.resolve("keep.txt"), "keep", StandardCharsets.UTF_8);
        Path symbolicLink = root.resolve(cacheName(3));
        try {
            Files.createSymbolicLink(symbolicLink, external);
        } catch (Exception ignored) {
            symbolicLink = null;
        }

        assertEquals(0, CacheRetentionManager.cleanupExpired(current, applicationId(APPLICATION), NOW));

        assertFalse(Files.exists(tombstone));
        assertTrue(Files.exists(external.resolve("keep.txt")));
        if (symbolicLink != null) {
            assertTrue(Files.isSymbolicLink(symbolicLink));
        }
    }

    /**
     * 执行cleanupNeverThrowsForMissingOrInvalidInputs处理
     *
     * @throws Exception 异常
     */
    @Test
    public void cleanupNeverThrowsForMissingOrInvalidInputs() throws Exception {
        Path missingRoot = temporaryFolder.getRoot().toPath().resolve("missing");
        Path current = missingRoot.resolve(cacheName(1));

        assertEquals(0, CacheRetentionManager.cleanupExpired(current, applicationId(APPLICATION), NOW));
        assertEquals(0, CacheRetentionManager.cleanupExpired(null, applicationId(APPLICATION), NOW));
        assertEquals(0, CacheRetentionManager.cleanupExpired(current, null, NOW));
        assertEquals(0, CacheRetentionManager.cleanupExpired(current, applicationId(APPLICATION), null));
    }

    /**
     * 执行cleanupAsyncRemovesExpired缓存InBackground处理
     *
     * @throws Exception 异常
     */
    @Test
    public void cleanupAsyncRemovesExpiredCacheInBackground() throws Exception {
        Path root = temporaryFolder.newFolder("async-cache-root").toPath();
        Path current = createCache(root, 1, APPLICATION, NOW);
        Path old = createCache(root, 2, APPLICATION, Instant.now().minus(Duration.ofDays(60)));

        CacheRetentionManager.cleanupAsync(current, applicationId(APPLICATION));

        long deadline = System.nanoTime() + TimeUnit.SECONDS.toNanos(5);
        while (Files.exists(old) && System.nanoTime() < deadline) {
            Thread.sleep(20);
        }
        assertFalse(Files.exists(old));
    }

    /**
     * 执行retains缓存WhenLastUsedIsMissingBut缓存MarkerIsRecent处理
     *
     * @throws Exception 异常
     */
    @Test
    public void retainsCacheWhenLastUsedIsMissingButCacheMarkerIsRecent() throws Exception {
        Path root = temporaryFolder.newFolder("missing-last-used-root").toPath();
        Path current = createCache(root, 1, APPLICATION, NOW);
        Path old = createCache(root, 2, APPLICATION, NOW.minus(Duration.ofDays(60)));
        Files.delete(old.resolve("last-used"));
        setTimes(old.resolve("cache.ok"), NOW.minus(Duration.ofDays(1)), NOW.minus(Duration.ofDays(60)));

        assertEquals(0, CacheRetentionManager.cleanupExpired(current, applicationId(APPLICATION), NOW));
        assertTrue(Files.isDirectory(old));
    }

    /**
     * 执行retains缓存WhenLastUsedIsMissingButNestedArtifactIsRecent处理
     *
     * @throws Exception 异常
     */
    @Test
    public void retainsCacheWhenLastUsedIsMissingButNestedArtifactIsRecent() throws Exception {
        Path root = temporaryFolder.newFolder("nested-artifact-root").toPath();
        Path current = createCache(root, 1, APPLICATION, NOW);
        Path old = createCache(root, 2, APPLICATION, NOW.minus(Duration.ofDays(60)));
        Files.delete(old.resolve("last-used"));
        Path aot = Files.createDirectories(old.resolve("aot"));
        Path artifact = Files.writeString(aot.resolve("recent.aot"), "aot", StandardCharsets.UTF_8);
        setCacheTreeTimes(old, NOW.minus(Duration.ofDays(60)));
        setTimes(artifact, NOW.minus(Duration.ofDays(1)), NOW.minus(Duration.ofDays(60)));

        assertTrue(CacheRetentionManager.latestCacheTime(old) >= NOW.minus(Duration.ofDays(1)).toEpochMilli());
        assertEquals(0, CacheRetentionManager.cleanupExpired(current, applicationId(APPLICATION), NOW));
        assertTrue(Files.isDirectory(old));
    }

    /**
     * 执行usesRecent文件AccessWhenLastUsedIsMissing处理
     *
     * @throws Exception 异常
     */
    @Test
    public void usesRecentFileAccessWhenLastUsedIsMissing() throws Exception {
        Path root = temporaryFolder.newFolder("access-time-root").toPath();
        Path current = createCache(root, 1, APPLICATION, NOW);
        Path old = createCache(root, 2, APPLICATION, NOW.minus(Duration.ofDays(60)));
        Files.delete(old.resolve("last-used"));
        Path applicationJar = Files.writeString(old.resolve("application.jar"), "jar", StandardCharsets.UTF_8);
        setCacheTreeTimes(old, NOW.minus(Duration.ofDays(60)));
        Instant recentAccess = NOW.minus(Duration.ofDays(1));
        setTimes(applicationJar, NOW.minus(Duration.ofDays(60)), recentAccess);
        assumeTrue("Filesystem does not preserve access time",
                CacheRetentionManager.latestCacheTime(old) >= recentAccess.toEpochMilli());

        assertEquals(0, CacheRetentionManager.cleanupExpired(current, applicationId(APPLICATION), NOW));
        assertTrue(Files.isDirectory(old));
    }

    /**
     * 执行removes旧缓存WithoutLastUsedWhenAllArtifactsExpired处理
     *
     * @throws Exception 异常
     */
    @Test
    public void removesOldCacheWithoutLastUsedWhenAllArtifactsExpired() throws Exception {
        Path root = temporaryFolder.newFolder("expired-artifacts-root").toPath();
        Path current = createCache(root, 1, APPLICATION, NOW);
        Path old = createCache(root, 2, APPLICATION, NOW.minus(Duration.ofDays(60)));
        Files.delete(old.resolve("last-used"));
        setCacheTreeTimes(old, NOW.minus(Duration.ofDays(60)));

        assertEquals(1, CacheRetentionManager.cleanupExpired(current, applicationId(APPLICATION), NOW));
        assertFalse(Files.exists(old));
    }

    /**
     * 执行markUsedRefreshes缓存MarkerAsFallback处理
     *
     * @throws Exception 异常
     */
    @Test
    public void markUsedRefreshesCacheMarkerAsFallback() throws Exception {
        Path root = temporaryFolder.newFolder("marker-refresh-root").toPath();
        Path current = createCache(root, 1, APPLICATION, NOW);
        Path cache = createCache(root, 2, APPLICATION, NOW.minus(Duration.ofDays(60)));
        Instant before = Instant.now().minusSeconds(1);

        CacheRetentionManager.markUsed(cache, applicationId(APPLICATION));
        Files.delete(cache.resolve("last-used"));

        assertTrue(Files.getLastModifiedTime(cache.resolve("cache.ok")).toInstant().isAfter(before));
        assertEquals(0, CacheRetentionManager.cleanupExpired(current, applicationId(APPLICATION), Instant.now()));
        assertTrue(Files.isDirectory(cache));
    }

    /**
     * 执行applicationIdentityIsStableApplicationSpecific处理
     */
    @Test
    public void applicationIdentityIsStableAndApplicationSpecific() {
        assertTrue(applicationId(APPLICATION).matches("[0-9a-f]{64}"));
        assertEquals(applicationId(APPLICATION), applicationId(APPLICATION));
        assertNotEquals(applicationId(APPLICATION), applicationId(OTHER_APPLICATION));
        assertEquals(null, CacheRetentionManager.applicationId(" "));
    }

    /**
     * 创建缓存
     *
     * @param root 根
     * @param index 索引
     * @param startClass start类
     * @param lastUsed lastUsed
     * @return 处理结果
     * @throws IOException 异常
     */
    private static Path createCache(Path root, int index, String startClass, Instant lastUsed) throws IOException {
        Path cache = root.resolve(cacheName(index));
        Files.createDirectories(cache);
        Files.writeString(cache.resolve("cache.ok"), "format=test\n", StandardCharsets.UTF_8);
        CacheRetentionManager.markUsed(cache, applicationId(startClass));
        ageCache(cache, lastUsed);
        return cache;
    }

    /**
     * 创建Legacy缓存
     *
     * @param root 根
     * @param index 索引
     * @param lastUsed lastUsed
     * @param manifestName manifest名称
     * @param startClass start类
     * @return 处理结果
     * @throws IOException 异常
     */
    private static Path createLegacyCache(Path root, int index, Instant lastUsed, String manifestName,
                                          String startClass) throws IOException {
        Path cache = root.resolve(cacheName(index));
        Files.createDirectories(cache);
        Files.writeString(cache.resolve("cache.ok"), "format=test\n", StandardCharsets.UTF_8);
        Files.write(cache.resolve("last-used"), new byte[0]);
        Manifest manifest = new Manifest();
        manifest.getMainAttributes().put(Attributes.Name.MANIFEST_VERSION, "1.0");
        manifest.getMainAttributes().putValue(manifestName, startClass);
        try (OutputStream output = Files.newOutputStream(cache.resolve("application.jar"));
             JarOutputStream jar = new JarOutputStream(output, manifest)) {
        }
        ageCache(cache, lastUsed);
        return cache;
    }

    /**
     * 执行age缓存处理
     *
     * @param cache 缓存
     * @param lastUsed lastUsed
     * @throws IOException 异常
     */
    private static void ageCache(Path cache, Instant lastUsed) throws IOException {
        FileTime time = FileTime.from(lastUsed);
        Files.setLastModifiedTime(cache.resolve("last-used"), time);
        Files.setLastModifiedTime(cache.resolve("cache.ok"), time);
        Files.setLastModifiedTime(cache, time);
    }

    /**
     * 设置缓存树Times
     *
     * @param cache 缓存
     * @param time 时间
     * @throws IOException 异常
     */
    private static void setCacheTreeTimes(Path cache, Instant time) throws IOException {
        try (Stream<Path> paths = Files.walk(cache)) {
            for (Path path : paths.sorted(Comparator.reverseOrder()).toList()) {
                setTimes(path, time, time);
            }
        }
    }

    /**
     * 设置Times
     *
     * @param path 路径
     * @param modified modified
     * @param accessed accessed
     * @throws IOException 异常
     */
    private static void setTimes(Path path, Instant modified, Instant accessed) throws IOException {
        BasicFileAttributeView view = Files.getFileAttributeView(path,
                BasicFileAttributeView.class, LinkOption.NOFOLLOW_LINKS);
        view.setTimes(FileTime.from(modified), FileTime.from(accessed), null);
    }

    /**
     * 获取缓存名称
     *
     * @param value 值
     * @return 结果字符串
     */
    private static String cacheName(int value) {
        return String.format(Locale.ROOT, "%064x", value);
    }

    /**
     * 获取application标识
     *
     * @param startClass start类
     * @return 结果字符串
     */
    private static String applicationId(String startClass) {
        return CacheRetentionManager.applicationId(startClass);
    }
}
