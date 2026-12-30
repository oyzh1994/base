package cn.oyzh.common.system;

import org.junit.Test;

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
     * 验证 Windows 及有 swap 的 Linux 下原生裁剪返回成功，无 swap 的 Linux 与其他平台安全返回 false。
     */
    @Test
    public void trimWorkingSetFollowsOsCapability() {
        boolean expected = expectedResult();
        boolean result = SystemUtil.trimWorkingSet();
        if (expected) {
            assertTrue(result);
        } else {
            assertFalse(result);
        }
    }

    /**
     * 验证重复调用不会抛异常，结果保持一致。
     */
    @Test
    public void trimWorkingSetIsRepeatable() {
        boolean expected = expectedResult();
        for (int i = 0; i < 3; i++) {
            assertTrue(SystemUtil.trimWorkingSet() == expected);
        }
    }

    private static boolean expectedResult() {
        return OSUtil.isWindows() || (OSUtil.isLinux() && LinuxMemoryNative.hasSwap());
    }
}
