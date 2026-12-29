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
     * 验证 Windows 下原生裁剪返回成功，其他平台安全返回 false。
     */
    @Test
    public void trimWorkingSetFollowsOsCapability() {
        boolean result = SystemUtil.trimWorkingSet();
        if (OSUtil.isWindows()) {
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
        for (int i = 0; i < 3; i++) {
            assertTrue(SystemUtil.trimWorkingSet() == OSUtil.isWindows());
        }
    }
}
