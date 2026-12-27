package cn.oyzh.common.driver;

import org.junit.Assert;
import org.junit.Test;

/**
 * 驱动版本的服务端范围声明测试。
 *
 * @author oyzh
 * @since 2026-12-08
 */
public class DriverTargetTest {

    /**
     * 只声明下限时展示为「2.6+」。
     */
    @Test
    public void rangeWithLowerBoundOnly() {
        DriverTarget target = new DriverTarget();
        target.setServerMin("2.6");
        Assert.assertEquals("2.6+", target.serverRange());
        Assert.assertTrue(target.hasServerRange());
    }

    /**
     * 上下限都有时上界是「不包含」，展示必须带小于号，避免被读成「支持 9.0」。
     */
    @Test
    public void rangeWithBothBounds() {
        DriverTarget target = new DriverTarget();
        target.setServerMin("3.6");
        target.setServerMaxExclusive("9.0");
        Assert.assertEquals("3.6 ~ <9.0", target.serverRange());

        Assert.assertTrue("3.6 是下界，包含", target.accepts("3.6"));
        Assert.assertTrue("8.2.9 在范围内", target.accepts("8.2.9"));
        Assert.assertFalse("9.0 是上界，不包含", target.accepts("9.0"));
        Assert.assertFalse("3.4 低于下界", target.accepts("3.4"));
    }

    /**
     * 只声明上界时展示为「<9.0」。
     */
    @Test
    public void rangeWithUpperBoundOnly() {
        DriverTarget target = new DriverTarget();
        target.setServerMaxExclusive("9.0");
        Assert.assertEquals("<9.0", target.serverRange());
        Assert.assertTrue(target.accepts("2.6"));
        Assert.assertFalse(target.accepts("9.0"));
    }

    /**
     * 未声明范围时不限制任何服务端，展示为空串。
     */
    @Test
    public void emptyRangeAcceptsEverything() {
        DriverTarget target = new DriverTarget();
        Assert.assertEquals("", target.serverRange());
        Assert.assertFalse(target.hasServerRange());
        Assert.assertTrue(target.accepts("2.6"));
        Assert.assertTrue(target.accepts(null));
    }

    /**
     * 服务端自报版本里的发行后缀不参与比较。
     */
    @Test
    public void ignoresReleaseSuffix() {
        DriverTarget target = new DriverTarget();
        target.setServerMin("4.2");
        Assert.assertTrue(target.accepts("4.2.0-rc0"));
        Assert.assertTrue(target.accepts("4.2"));
        Assert.assertFalse(target.accepts("4.0.28"));
    }

    /**
     * 静态拼装方法：JDBC 驱动的范围声明在驱动级，手上只有两个边界字符串。
     */
    @Test
    public void staticRangeJoinsBounds() {
        Assert.assertEquals("2.6+", DriverTarget.range("2.6", null));
        Assert.assertEquals("3.6 ~ <9.0", DriverTarget.range("3.6", "9.0"));
        Assert.assertEquals("<9.0", DriverTarget.range(" ", "9.0"));
        Assert.assertEquals("", DriverTarget.range(null, null));
    }

    /**
     * 版本号段数不同时按缺位补齐比较，避免「4.2」与「4.2.0」被判成不同。
     */
    @Test
    public void comparesVersionsWithDifferentLengths() {
        DriverTarget target = new DriverTarget();
        target.setServerMin("4.2.0");
        Assert.assertTrue(target.accepts("4.2"));
        Assert.assertTrue(target.accepts("4.2.1"));
        Assert.assertFalse(target.accepts("4.1.9"));
    }
}
