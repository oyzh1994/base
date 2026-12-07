package cn.oyzh.common.test;

import cn.oyzh.common.util.ArrayUtil;
import org.junit.Assert;
import org.junit.Test;

/**
 * ArrayUtil 的 primitive 数组空判断单元测试。
 *
 * @author oyzh
 * @since 2026-12-07
 */
public class ArrayUtilTest {

    @Test
    public void testPrimitiveArrayNullAndEmpty() {
        Assert.assertTrue(ArrayUtil.isEmpty((byte[]) null));
        Assert.assertTrue(ArrayUtil.isEmpty(new byte[0]));
        Assert.assertTrue(ArrayUtil.isEmpty((short[]) null));
        Assert.assertTrue(ArrayUtil.isEmpty(new short[0]));
        Assert.assertTrue(ArrayUtil.isEmpty((int[]) null));
        Assert.assertTrue(ArrayUtil.isEmpty(new int[0]));
        Assert.assertTrue(ArrayUtil.isEmpty((long[]) null));
        Assert.assertTrue(ArrayUtil.isEmpty(new long[0]));
        Assert.assertTrue(ArrayUtil.isEmpty((char[]) null));
        Assert.assertTrue(ArrayUtil.isEmpty(new char[0]));
        Assert.assertTrue(ArrayUtil.isEmpty((float[]) null));
        Assert.assertTrue(ArrayUtil.isEmpty(new float[0]));
        Assert.assertTrue(ArrayUtil.isEmpty((double[]) null));
        Assert.assertTrue(ArrayUtil.isEmpty(new double[0]));
        Assert.assertTrue(ArrayUtil.isEmpty((boolean[]) null));
        Assert.assertTrue(ArrayUtil.isEmpty(new boolean[0]));
    }

    @Test
    public void testPrimitiveArrayNotEmpty() {
        Assert.assertTrue(ArrayUtil.isNotEmpty(new byte[]{1}));
        Assert.assertTrue(ArrayUtil.isNotEmpty(new short[]{1}));
        Assert.assertTrue(ArrayUtil.isNotEmpty(new int[]{1}));
        Assert.assertTrue(ArrayUtil.isNotEmpty(new long[]{1L}));
        Assert.assertTrue(ArrayUtil.isNotEmpty(new char[]{'a'}));
        Assert.assertTrue(ArrayUtil.isNotEmpty(new float[]{1f}));
        Assert.assertTrue(ArrayUtil.isNotEmpty(new double[]{1d}));
        Assert.assertTrue(ArrayUtil.isNotEmpty(new boolean[]{true}));
        Assert.assertFalse(ArrayUtil.isNotEmpty(new byte[0]));
        Assert.assertFalse(ArrayUtil.isNotEmpty((byte[]) null));
    }

    @Test
    public void testObjectArrayUnchanged() {
        Assert.assertTrue(ArrayUtil.isEmpty((String[]) null));
        Assert.assertTrue(ArrayUtil.isEmpty(new String[0]));
        Assert.assertTrue(ArrayUtil.isNotEmpty(new String[]{"a"}));
    }
}
