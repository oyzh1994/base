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
     * 验证温和压缩路径在 Windows 可用且不抛异常，Linux 原生标冷接口可安全调用。
     */
    @Test
    public void coldTrimWorksOnSupportedPlatforms() {
        if (OSUtil.isWindows()) {
            assertTrue(SystemUtil.trimWorkingSetCold());
        } else if (OSUtil.isLinux()) {
            assertTrue(LinuxMemoryNative.trimWorkingSetCold());
        }
    }

    /**
     * 验证重复调用压缩加交换不会抛异常；不可用时后续调用持续短路返回 false。
     */
    @Test
    public void trimWorkingSetIsRepeatable() {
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
    }

    /**
     * 验证两种定期注册接口与停止接口重复调用均安全、不抛异常（大延迟避免测试期间触发后台扫描）。
     */
    @Test
    public void trimWorkingSetIntervalLifecycleIsSafe() {
        SystemUtil.stopTrimWorkingSetInterval();
        SystemUtil.trimWorkingSetInterval(600_000, 600_000);
        SystemUtil.trimWorkingSetInterval(600_000, 600_000);
        SystemUtil.stopTrimWorkingSetInterval();
        SystemUtil.trimWorkingSetColdInterval(600_000, 600_000);
        SystemUtil.trimWorkingSetColdInterval(600_000, 600_000);
        SystemUtil.stopTrimWorkingSetInterval();
        SystemUtil.stopTrimWorkingSetInterval();
    }
}
