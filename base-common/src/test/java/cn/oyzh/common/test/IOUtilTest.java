package cn.oyzh.common.test;

import cn.oyzh.common.util.IOUtil;
import org.junit.Assert;
import org.junit.Test;

import java.io.ByteArrayOutputStream;
import java.nio.charset.StandardCharsets;

/**
 * IOUtil 的 ByteArrayOutputStream 空判断单元测试。
 *
 * @author oyzh
 * @since 2026-12-07
 */
public class IOUtilTest {

    @Test
    public void testByteArrayOutputStreamEmpty() {
        Assert.assertTrue(IOUtil.isEmpty((ByteArrayOutputStream) null));
        Assert.assertTrue(IOUtil.isEmpty(new ByteArrayOutputStream()));
        Assert.assertFalse(IOUtil.isNotEmpty(new ByteArrayOutputStream()));
    }

    @Test
    public void testByteArrayOutputStreamNotEmpty() {
        ByteArrayOutputStream stream = new ByteArrayOutputStream();
        stream.writeBytes("x".getBytes(StandardCharsets.UTF_8));
        Assert.assertTrue(IOUtil.isNotEmpty(stream));
        Assert.assertFalse(IOUtil.isEmpty(stream));
    }
}
