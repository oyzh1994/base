package cn.oyzh.pkg.config;

import cn.oyzh.common.file.FileUtil;
import cn.oyzh.common.log.JulLog;
import cn.oyzh.common.util.StringUtil;
import cn.oyzh.pkg.PackCost;
import cn.oyzh.pkg.PackOrder;
import cn.oyzh.pkg.PreHandler;

import java.io.File;
import java.util.List;

/**
 * 打包信息处理器
 *
 * @author oyzh
 * @since 2026-09-18
 */
public class PackConfigHandler implements PreHandler {

    /**
     * 排序
     */
    private int order = PackOrder.ORDER_P8;

    @Override
    public int order() {
        return order;
    }

    @Override
    public void order(int order) {
        this.order = order;
    }

    @Override
    public String name() {
        return "Package config handler";
    }

    @Override
    public void handle(PackConfig packConfig) throws Exception {
        if (StringUtil.equals(packConfig.getJdkPath(), "$SYSTEM")) {
            String javaHome = System.getenv("JAVA_HOME");
            if (StringUtil.isBlank(javaHome)) {
                JulLog.warn("Failed to read JAVA_HOME from the environment; falling back to system property");
                javaHome = System.getProperty("java.home");
                if (StringUtil.isBlank(javaHome)) {
                    JulLog.warn("Failed to read java.home from system properties");
                }
            }
            packConfig.setJdkPath(javaHome);
        }
        String appVersion = packConfig.mainAppVersion();
        if (appVersion != null) {
            packConfig.setDest(StringUtil.replace(packConfig.getDest(), "${appVersion}", appVersion));
            packConfig.setMainJar(StringUtil.replace(packConfig.getMainJar(), "${appVersion}", appVersion));
        }
        String pkgPath = (String) packConfig.getProperty(PackCost.PKG_PATH);
        if (pkgPath != null) {
            packConfig.setAppImageRuntime(StringUtil.replace(packConfig.getAppImageRuntime(), "${" + PackCost.PKG_PATH + "}", pkgPath));
        }
        String projectPath = (String) packConfig.getProperty(PackCost.PROJECT_PATH);
        if (projectPath != null) {
            packConfig.setMainJar(StringUtil.replace(packConfig.getMainJar(), "${" + PackCost.PROJECT_PATH + "}", projectPath));
            packConfig.setAppIcon(StringUtil.replace(packConfig.getAppIcon(), "${" + PackCost.PROJECT_PATH + "}", projectPath));
            packConfig.setAppImageRuntime(StringUtil.replace(packConfig.getAppImageRuntime(), "${" + PackCost.PROJECT_PATH + "}", projectPath));
        }
        // 清除打包目录
        List<File> files = FileUtil.getAllFiles(packConfig.getDest());
        for (File file : files) {
            FileUtil.del(file);
        }
    }
}
