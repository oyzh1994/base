package cn.oyzh.pkg.config;

import cn.oyzh.common.util.ResourceUtil;
import cn.oyzh.pkg.PackOrder;
import cn.oyzh.pkg.PreHandler;

import java.net.URL;
import java.util.Properties;

/**
 * 项目信息处理器
 *
 * @author oyzh
 * @since 2026-09-18
 */
public class ProjectHandler implements PreHandler {

    /**
     * 排序
     */
    private int order = PackOrder.ORDER_P9;

    @Override
    public int order() {
        return order;
    }

    @Override
    public void order(int order) {
        this.order = order;
    }

    /**
     * 项目信息文件
     */
    private String projectFile = "project.properties";

    /**
     * 构造项目信息处理器实例
     */
    public ProjectHandler() {

    }

    /**
     * 构造项目信息处理器实例
     *
     * @param projectFile 项目信息文件
     */
    public ProjectHandler(String projectFile) {
        this.projectFile = projectFile;
    }

    @Override
    public String name() {
        return "Project info handler";
    }

    @Override
    public void handle(PackConfig packConfig) throws Exception {
        URL url = ResourceUtil.getResource(this.projectFile);
        if (url == null) {
            return;
        }
        Properties properties = new Properties();
        properties.load(url.openStream());
        if (properties.containsKey("project.name")) {
            packConfig.setAppName(properties.getProperty("project.name"));
        }
        if (properties.containsKey("project.version")) {
            packConfig.setAppVersion(properties.getProperty("project.version"));
        }
        if (properties.containsKey("project.type")) {
            packConfig.setBuildType(properties.getProperty("project.type"));
        }
    }
}
