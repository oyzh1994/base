package cn.oyzh.common.driver;

import org.junit.Assert;
import org.junit.Assume;
import org.junit.Test;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * 驱动文件公共工具测试。
 *
 * @author oyzh
 * @since 2026-12-15
 */
public class DriverFilesTest {

    @Test
    public void writeStringAtomicWritesCompleteContent() throws Exception {
        Path dir = Files.createTempDirectory("driver-files-");
        Path file = dir.resolve("nested/meta.json");

        DriverFiles.writeStringAtomic(file, "{\"version\":\"1.0\"}");

        Assert.assertEquals("{\"version\":\"1.0\"}",
                Files.readString(file, StandardCharsets.UTF_8));
        try (var stream = Files.list(file.getParent())) {
            Assert.assertEquals(1, stream.count());
        }
    }

    @Test
    public void ensureUnderRejectsSymbolicLinkEscape() throws Exception {
        Path root = Files.createTempDirectory("driver-root-");
        Path outside = Files.createTempDirectory("driver-outside-");
        Path link = root.resolve("lib");
        try {
            Files.createSymbolicLink(link, outside);
        } catch (UnsupportedOperationException | java.nio.file.FileSystemException ex) {
            Assume.assumeNoException("symbolic link is not available", ex);
        }

        Assert.assertFalse(DriverFiles.isUnder(root, link.resolve("evil.jar")));
        Assert.assertTrue(DriverFiles.isUnder(root, root.resolve("local.jar")));
    }
}
