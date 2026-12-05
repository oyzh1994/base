package cn.oyzh.pkg.util;

import cn.oyzh.common.log.JulLog;
import cn.oyzh.common.system.RuntimeUtil;
import cn.oyzh.common.system.SystemUtil;
import cn.oyzh.common.thread.ProcessExecResult;
import cn.oyzh.common.util.StringUtil;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

/**
 * jmod工具类
 *
 * @author oyzh
 * @since 2026-09-18
 */
public class JModUtil {
    /**
     * 私有构造，禁止实例化
     */
    private JModUtil() {
    }

    /**
     * 解压jmod模块
     *
     * @param modeName 模块文件名
     * @param jdkPath  jdk路径
     * @return 模块解压目录，模块文件不存在时返回 null
     * @throws Exception 异常
     */
    public static String extract(String modeName, String jdkPath) throws Exception {
        String javaHome = SystemUtil.javaHome();
        Path path = Paths.get(javaHome, "jmods", modeName);
        // 检查jmods文件是否存在
        if (Files.exists(path)) {
            String modDir = path.toFile().getName();
            modDir = modDir.substring(0, modDir.lastIndexOf("."));
            Path path1 = Paths.get(javaHome, "jmods", modDir);
            String[] cmd = PkgUtil.getJModCMD(path1.toString(), path.toString());
            cmd = PkgUtil.getJDKExecCMD(jdkPath, cmd);
            String cmdStr = StringUtil.join(" ", cmd);
            JulLog.info("JMod cmd:{}", "\n" + cmdStr);
            ProcessExecResult result = RuntimeUtil.execForResult(cmd);
            JulLog.info("JMod result:{}", result);
            if (!result.isSuccess()) {
                JulLog.error("JMod error:{}", result.getError());
                throw new Exception("JMod error:" + result.getError());
            }
            return path1.toString();
        }
        return null;
    }
}
