package cn.oyzh.common.driver;

import java.util.List;

/**
 * 驱动的一个已安装版本（协议无关）。
 *
 * <p>每个版本拥有独立目录与独立 ClassLoader，同一驱动允许并存多个版本，
 * 连接按保存的版本号选择，互不干扰。</p>
 *
 * @author oyzh
 * @since 2026-12-07
 */
public interface DriverVersionEntry {

    /**
     * 来源：仓库下载。
     */
    String SOURCE_REMOTE = "remote";

    /**
     * 来源：本地导入。
     */
    String SOURCE_LOCAL = "local";

    /**
     * 无法识别版本时使用的默认版本。
     */
    String UNKNOWN_VERSION = "unknown";

    /**
     * 版本号。
     *
     * @return 版本号，可能为空
     */
    String getVersion();

    /**
     * 来源。
     *
     * @return {@link #SOURCE_REMOTE} 或 {@link #SOURCE_LOCAL}
     */
    String getSource();

    /**
     * 版本目录名，相对驱动根目录。
     *
     * @return 目录名
     */
    String getJarDir();

    /**
     * 协议入口类，JDBC 为 {@code java.sql.Driver} 实现类；
     * 其他协议可为空（由协议适配器自行发现）。
     *
     * @return 入口类名，可为空
     */
    String getEntryClass();

    /**
     * 除主制品外的依赖文件名。
     *
     * @return 文件名列表
     */
    List<String> getDepFiles();

    /**
     * 主制品与全部依赖是否均已就位。
     *
     * @return 就位返回 true
     */
    boolean isInstalled();
}
