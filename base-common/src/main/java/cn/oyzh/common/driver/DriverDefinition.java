package cn.oyzh.common.driver;

import java.util.List;

/**
 * 驱动管理所需的定义信息（协议无关）。
 *
 * <p>只在「解析依赖、下载制品、写入元数据」这些通用流程中使用；
 * 具体协议如何加载类、如何建立连接由各协议自己的管理器负责，
 * 例如 JDBC 由 {@code JdbcDriverManager} 处理 {@code java.sql.Driver}。</p>
 *
 * @author oyzh
 * @since 2026-12-07
 */
public interface DriverDefinition {

    /**
     * 依赖模式：从真实 POM 解析。
     */
    String DEPENDENCY_MODE_POM = "pom";

    /**
     * 依赖模式：仅使用清单显式声明的附加制品。
     */
    String DEPENDENCY_MODE_DECLARED = "declared";

    /**
     * 驱动唯一标识。
     *
     * @return 驱动标识
     */
    String getId();

    /**
     * 驱动服务的协议列表。
     *
     * <p>清单与元数据只使用 {@code protocols} 这一种写法：JDBC 驱动为
     * {@code ["jdbc"]}，协议驱动包可以服务多个协议，例如 {@code commons-net}
     * 同时服务 Telnet、RSH、RLogin、FTP，{@code minio} 同时服务 S3、MinIO、
     * COS、OSS、OBS 等对象存储协议。</p>
     *
     * @return 协议列表
     */
    default List<String> getProtocols() {
        return List.of();
    }

    /**
     * 判断驱动是否服务指定协议。
     *
     * @param protocol 协议标识
     * @return 服务返回 true
     */
    default boolean binds(String protocol) {
        if (protocol == null) {
            return false;
        }
        for (String item : this.getProtocols()) {
            if (protocol.equalsIgnoreCase(item)) {
                return true;
            }
        }
        return false;
    }

    /**
     * 主制品 Maven 坐标，本地驱动为 null。
     *
     * @return Maven 坐标
     */
    String getMaven();

    /**
     * 依赖描述 POM 坐标，为空时使用主制品 POM。
     *
     * @return POM 坐标
     */
    String getDependencyPom();

    /**
     * 依赖解析模式。
     *
     * @return {@link #DEPENDENCY_MODE_POM} 或 {@link #DEPENDENCY_MODE_DECLARED}
     */
    String getDependencyMode();

    /**
     * 显式声明的附加制品。
     *
     * @return 制品列表
     */
    List<DriverArtifact> getArtifacts();

    /**
     * 依赖解析时需要排除的传递依赖。
     *
     * <p>默认不排除；协议驱动用它在清单里对齐应用已有的公共库
     * （例如 S3 用 okhttp-jvm 替换 minio 默认的 okhttp 兼容层）。</p>
     *
     * @return {@code groupId:artifactId} 列表
     */
    default List<String> getExclusions() {
        return List.of();
    }

    /**
     * 驱动要求的最低 JDK 主版本。
     *
     * @return JDK 主版本，可为空
     */
    String getJdkTarget();
}
