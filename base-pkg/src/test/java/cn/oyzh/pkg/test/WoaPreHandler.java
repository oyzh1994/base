package cn.oyzh.pkg.test;

import cn.oyzh.common.system.SystemUtil;
import cn.oyzh.pkg.woa.WinArmHandler;
import cn.oyzh.pkg.woa.WoaHandler;
import org.junit.Test;

/**
 * 测试 Windows on ARM 平台下 JavaFX 本地库的处理流程。
 *
 * @author oyzh
 * @since 2026-09-19
 */
public class WoaPreHandler {

    private String jfxVersion;

    private boolean githubAction;

    /**
     * 执行运行逻辑
     *
     * @throws Exception 异常
     */
    @Test
    public void run() throws Exception {
        WinArmHandler handler = new WinArmHandler();
        handler.setJfxVersion(this.jfxVersion);
        handler.run();
    }

    /**
     * 执行run2处理
     *
     * @throws Exception 异常
     */
    @Test
    public void run2() throws Exception {
        WoaHandler handler = new WoaHandler();
        handler.setJfxVersion(this.jfxVersion);
        handler.run();
    }

    /**
     * 程序入口
     *
     * @param args 参数
     * @throws Exception 异常
     */
    public static void main(String[] args) throws Exception {
        WoaPreHandler pack = new WoaPreHandler();
        if (args != null && args.length > 0 && args[0] != null) {
            pack.jfxVersion = args[0];
        }
        pack.githubAction = SystemUtil.isCIEnv();
        pack.run2();
    }
}
