package cn.oyzh.common.test;

import cn.oyzh.common.compress.CompressUtil;
import org.apache.commons.compress.archivers.ArchiveException;
import org.junit.Test;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.Assert.assertTrue;

/**
 * 测试压缩工具 CompressUtil 对多个文件或目录的打包功能。
 *
 * @author oyzh
 * @since 2025-09-26
 */
public class CompressTest {

    /**
     * 在临时目录中创建两个文件并打包为 tar.gz。
     *
     * @throws IOException      异常
     * @throws ArchiveException 异常
     */
    @Test
    public void test1() throws IOException, ArchiveException {
        Path dir = Files.createTempDirectory("base-common-compress-");
        Path f1 = Files.writeString(dir.resolve("a.txt"), "aaa");
        Path f2 = Files.writeString(dir.resolve("b.txt"), "bbb");
        Path compressFile = dir.resolve("archive.tar.gz");
        CompressUtil.compress(List.of(f1.toFile(), f2.toFile()), compressFile.toString(), CompressUtil.CompressType.TAR_GZ);
        assertTrue(Files.exists(compressFile));
        assertTrue(Files.size(compressFile) > 0);
    }
}
