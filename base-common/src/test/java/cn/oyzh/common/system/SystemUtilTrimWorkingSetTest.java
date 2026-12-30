package cn.oyzh.common.system;

import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/**
 * 工作集裁剪工具测试。
 *
 * @author oyzh
 * @since 2026-12-30
 */
public class SystemUtilTrimWorkingSetTest {

    /**
     * 验证 Windows、有 swap 的 Linux 及 macOS 可用性，不支持的系统安全返回 false。
     */
    @Test
    public void trimWorkingSetFollowsOsCapability() {
        boolean result = SystemUtil.trimWorkingSet();
        if (OSUtil.isWindows() || (OSUtil.isLinux() && LinuxMemoryNative.hasSwap())) {
            assertTrue(result);
        } else if (!OSUtil.isLinux() && !OSUtil.isMacOS()) {
            assertFalse(result);
        }
    }

    /**
     * 验证重复调用不会抛异常；Windows/Linux 结果稳定，macOS 一旦失败后永久短路不再执行原生调用。
     */
    @Test
    public void trimWorkingSetIsRepeatable() {
        if (OSUtil.isMacOS()) {
            boolean first = SystemUtil.trimWorkingSet();
            for (int i = 0; i < 3; i++) {
                boolean current = SystemUtil.trimWorkingSet();
                if (!first) {
                    assertFalse(current);
                }
                if (!current) {
                    first = false;
                }
            }
            return;
        }
        boolean expected = expectedResult();
        for (int i = 0; i < 3; i++) {
            assertEquals(expected, SystemUtil.trimWorkingSet());
        }
    }

    /**
     * 验证定期注册接口在任意平台均安全返回、不抛异常（大间隔避免测试期间触发后台任务）。
     */
    @Test
    public void trimWorkingSetIntervalDoesNotThrow() {
        SystemUtil.trimWorkingSetInterval(600_000, 600_000);
        SystemUtil.trimWorkingSetInterval(600_000, 600_000);
        assertEquals(expectedResult(), SystemUtil.trimWorkingSet());
    }

    private static boolean expectedResult() {
        return OSUtil.isWindows() || (OSUtil.isLinux() && LinuxMemoryNative.hasSwap());
    }
}
