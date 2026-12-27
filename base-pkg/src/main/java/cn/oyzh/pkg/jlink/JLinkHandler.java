package cn.oyzh.pkg.jlink;

import cn.oyzh.common.file.FileUtil;
import cn.oyzh.common.log.JulLog;
import cn.oyzh.common.system.RuntimeUtil;
import cn.oyzh.common.thread.ProcessExecResult;
import cn.oyzh.common.util.StringUtil;
import cn.oyzh.pkg.PackOrder;
import cn.oyzh.pkg.PreHandler;
import cn.oyzh.pkg.SingleHandler;
import cn.oyzh.pkg.config.PackConfig;
// import cn.oyzh.pkg.ime.ImeAgentUtil; // 已停用：中文输入改由 base-common 的 cn.oyzh.common.system.ImeEnv 处理
import cn.oyzh.pkg.util.PkgUtil;

/**
 * jlink处理
 *
 * @author oyzh
 * @since 2026-09-18
 */
public class JLinkHandler implements PreHandler, SingleHandler {

    private int order = PackOrder.ORDER_P5;

    @Override
    public int order() {
        return order;
    }

    @Override
    public void order(int order) {
        this.order = order;
    }

    private boolean executed;

    @Override
    public boolean isExecuted() {
        return executed;
    }

    @Override
    public void setExecuted(boolean executed) {
        this.executed = executed;
    }

    @Override
    public boolean unique() {
        return true;
    }

    @Override
    public void handle(PackConfig packConfig) throws Exception {
        if (this.executed) {
            return;
        }
        JLinkConfig jLinkConfig = packConfig.getJLinkConfig();
        if (jLinkConfig == null) {
            return;
        }
        if (!jLinkConfig.isEnable()) {
            JulLog.warn("jlink is disabled; skipped");
            return;
        }
        String jdkPath = packConfig.getJdkPath();
        if (StringUtil.isBlank(jdkPath)) {
            throw new Exception("jdkPath must not be empty");
        }
        if (FileUtil.exists(jLinkConfig.getOutput())) {
            FileUtil.del(jLinkConfig.getOutput());
        }
        // 已停用：中文输入改由 base-common 的 cn.oyzh.common.system.ImeEnv 处理，不再注入 java.instrument
        // ImeAgentUtil.prepareJLink(jLinkConfig);
        String[] cmd = PkgUtil.getJLinkCMD(jLinkConfig);
        cmd = PkgUtil.getJDKExecCMD(jdkPath, cmd);
        String cmdStr = StringUtil.join(" ", cmd);
        JulLog.info("JLink cmd:{}", "\n" + cmdStr);
        // 执行jlink
        ProcessExecResult result = RuntimeUtil.execForResult(cmd);
        JulLog.info("JLink result:{}", result);
        if (!result.isSuccess()) {
            JulLog.error("JLink error:{}", result.getError());
            throw new Exception("JLink error:" + result.getError());
        }
        // 更新jre路径
        packConfig.setJlinkJre(jLinkConfig.getOutput());
        // 设置为临时文件路径
        packConfig.addTempFile(jLinkConfig.getOutput());
        this.executed = true;
    }

    @Override
    public String name() {
        return "jlink handler";
    }
}
