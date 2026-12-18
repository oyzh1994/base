package cn.oyzh.common.driver;

import java.util.Locale;

/**
 * 连接协议及其驱动形态。
 *
 * <p>驱动分两类：{@code bundled} 为随应用发布的实现（SSH、VNC、RDP 等），
 * 不参与外部驱动安装与版本校验；其余协议依赖第三方类库，类库以独立制品安装到
 * 驱动目录，并与应用编译时使用的版本绑定。</p>
 *
 * @author oyzh
 * @since 2026-12-07
 */
public enum DriverProtocol {

    /**
     * JDBC，驱动可自由升级，按数据库类型区分版本线。
     */
    JDBC("jdbc", false, DriverVersionPolicy.NONE),

    /**
     * MongoDB，绑定 mongodb-driver-sync。
     */
    MONGODB("mongodb", false, DriverVersionPolicy.EXACT),

    /**
     * Redis，绑定 jedis。
     */
    REDIS("redis", false, DriverVersionPolicy.EXACT),

    /**
     * Valkey，绑定 valkey-java。
     */
    VALKEY("valkey", false, DriverVersionPolicy.EXACT),

    /**
     * 串口，绑定 jSerialComm。
     */
    SERIAL("serial", false, DriverVersionPolicy.EXACT),

    /**
     * SMB，绑定 smbj。
     */
    SMB("smb", false, DriverVersionPolicy.EXACT),

    /**
     * S3，绑定 minio 与 okhttp。
     *
     * <p>MinIO、腾讯云 COS、阿里云 OSS、华为云 OBS、RustFS 都是同一套接入代码
     * 支持的后端，不是独立协议；它们作为驱动包的 {@code vendors} 展示。</p>
     */
    S3("s3", false, DriverVersionPolicy.EXACT),

    /**
     * WebDAV，绑定 sardine。
     */
    WEBDAV("webdav", false, DriverVersionPolicy.EXACT),

    /**
     * IPMI（RMCP+），绑定 ipmi-java。
     */
    IPMI("ipmi", false, DriverVersionPolicy.EXACT),

    /**
     * Telnet，绑定 commons-net。
     */
    TELNET("telnet", false, DriverVersionPolicy.EXACT),

    /**
     * RSH，绑定 commons-net。
     */
    RSH("rsh", false, DriverVersionPolicy.EXACT),

    /**
     * RLogin，绑定 commons-net。
     */
    RLOGIN("rlogin", false, DriverVersionPolicy.EXACT),

    /**
     * FTP，绑定 commons-net。
     */
    FTP("ftp", false, DriverVersionPolicy.EXACT),

    /**
     * HTTP，当前由对象存储包附带的 okhttp 提供，后续计划切换为 JDK HttpClient。
     */
    HTTP("http", false, DriverVersionPolicy.EXACT),

    /**
     * SFTP，内置实现。
     */
    SFTP("sftp", true, DriverVersionPolicy.NONE),

    /**
     * SSH，内置实现。
     */
    SSH("ssh", true, DriverVersionPolicy.NONE),

    /**
     * Mosh，业务代码随应用发布，protobuf 类库由外部协议驱动提供。
     */
    MOSH("mosh", false, DriverVersionPolicy.EXACT),

    /**
     * VNC，内置实现。
     */
    VNC("vnc", true, DriverVersionPolicy.NONE),

    /**
     * RDP，内置实现。
     */
    RDP("rdp", true, DriverVersionPolicy.NONE),

    /**
     * ZooKeeper，官方客户端由驱动外置。
     *
     * <p>3.10 与 3.4 是两条互不兼容的驱动线（清单里的 zookeeper / zookeeper34），
     * base-zookeeper 只保留补丁层随包；版本按 EXACT 策略校验。</p>
     */
    ZOOKEEPER("zookeeper", false, DriverVersionPolicy.EXACT),

    /**
     * X11，内置实现。
     */
    X11("x11", true, DriverVersionPolicy.NONE);

    /**
     * 协议标识，与连接配置、元数据中的 protocol 一致。
     */
    private final String id;

    /**
     * 实现是否随应用发布。
     */
    private final boolean bundled;

    /**
     * 默认版本策略。
     */
    private final DriverVersionPolicy defaultPolicy;

    /**
     * 构造DriverProtocol实例
     *
     * @param id            协议标识
     * @param bundled       是否内置
     * @param defaultPolicy 默认版本策略
     */
    DriverProtocol(String id, boolean bundled, DriverVersionPolicy defaultPolicy) {
        this.id = id;
        this.bundled = bundled;
        this.defaultPolicy = defaultPolicy;
    }

    /**
     * 获取协议标识
     *
     * @return 获取到的协议标识
     */
    public String id() {
        return this.id;
    }

    /**
     * 判断是否为Bundled
     *
     * @return 是否满足条件
     */
    public boolean isBundled() {
        return this.bundled;
    }

    /**
     * 获取默认版本策略
     *
     * @return 获取到的默认版本策略
     */
    public DriverVersionPolicy defaultPolicy() {
        return this.defaultPolicy;
    }

    /**
     * 按标识查找协议，忽略大小写。
     *
     * @param id 协议标识
     * @return 协议，未识别返回 null
     */
    public static DriverProtocol of(String id) {
        if (id == null || id.isBlank()) {
            return null;
        }
        String value = id.trim().toLowerCase(Locale.ROOT);
        for (DriverProtocol protocol : values()) {
            if (protocol.id.equals(value)) {
                return protocol;
            }
        }
        return null;
    }

    /**
     * 判断标识是否为内置协议。
     *
     * @param id 协议标识
     * @return 内置协议返回 true
     */
    public static boolean isBundled(String id) {
        DriverProtocol protocol = of(id);
        return protocol != null && protocol.isBundled();
    }

    @Override
    public String toString() {
        return this.id;
    }
}
