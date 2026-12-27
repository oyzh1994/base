package cn.oyzh.common.driver;

import cn.oyzh.common.util.StringUtil;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 一个协议驱动的清单声明，与 JDBC 驱动同构。
 *
 * <p>JDBC 的驱动清单按「数据库类型 + 版本线」组织，可以自由从仓库挑版本；
 * 其余协议（MongoDB、Redis、串口、SMB、S3、HTTP、WebDAV、Telnet、RSH、RLogin、FTP）
 * 的接入代码与类库强绑定，所以只有清单显式声明过的版本才能安装。声明里
 * {@code version} 是应用推荐（并参与一致性校验）的版本，{@code versions}
 * 是允许并存的其他版本，两者一起构成 {@link #declaredVersions()}。</p>
 *
 * <p><b>声明以协议为维度，一个协议一条</b>：Telnet、RSH、RLogin、FTP 虽然共用
 * {@code commons-net} 这一个制品，但仍是四个独立协议，各自声明自己需要的
 * {@code libraries}；S3 也只对应 s3 一个协议。同名 jar 落到共享类库池里只有一份，
 * 所以「多声明几份」不会重复下载，也不会把协议关系搅混。</p>
 *
 * @author oyzh
 * @since 2026-12-07
 */
public class DriverPackage implements DriverDefinition {

    /**
     * 驱动标识，与协议标识一致（jdbc 驱动不由本类描述）。
     */
    private String id;

    /**
     * 显示名称。
     */
    private String name;

    /**
     * 绑定的协议标识，与连接配置中的 protocol 一致。
     */
    private List<String> protocols = new ArrayList<>();

    /**
     * 驱动标签。
     *
     * <p>标准（{@code standard}）表示原生级别支持的驱动，兼容（{@code compat}）表示通用
     * 兼容驱动；每个驱动要么标准、要么兼容，只有一个标签。
     * 标签来自 {@code /driver/drivers.json} 清单声明，不读取客户端本地元数据；
     * 旧数据未声明标签时由调用方按标准（原生级别支持）处理。</p>
     */
    private List<String> tags = new ArrayList<>();

    /**
     * 后端/厂商标签，只用于展示，不参与协议绑定。
     *
     * <p>对象存储整族都是同一个 {@code s3} 协议，MinIO、COS、OSS、OBS 只是
     * 同一套接入代码支持的后端，不是独立协议。</p>
     */
    private List<String> vendors = new ArrayList<>();

    /**
     * 显式声明的类库坐标，非空时直接使用，不再解析依赖树。
     *
     * <p>共享池按坐标去重，每个协议只需要声明自己要哪些 jar；
     * 多个协议声明同一个 jar 时，池里仍然只有一份。</p>
     */
    private List<String> libraries = new ArrayList<>();

    /**
     * 按版本覆盖 {@link #libraries}，键为版本号。
     *
     * <p>同一个驱动的不同版本可能差一个构件：ZooKeeper 3.10 把 jute 拆成独立制品
     * （{@code zookeeper-jute}），3.4 则把它内联在 {@code zookeeper} 里、根本没有
     * 同名制品可下。一条驱动线要在版本间切换，就只能按版本声明这份差异，否则 3.4
     * 会去仓库找一个不存在的 {@code zookeeper-jute:3.4.14}。</p>
     */
    private Map<String, List<String>> versionLibraries = new LinkedHashMap<>();

    /**
     * 应用编译期对接的版本，即期望版本。
     */
    private String version;

    /**
     * 允许安装的其他版本，{@link #version} 不在其中时会被自动补齐。
     *
     * <p>协议驱动可以像 JDBC 一样多版本并存（驱动目录按版本分目录），
     * 但只允许清单显式声明过的版本，避免装进一份接不上的类库。</p>
     */
    private List<String> versions = new ArrayList<>();

    /**
     * 每个版本所服务的服务端版本范围，键为版本号。
     *
     * <p>协议驱动的多个版本往往对应不同代的服务端（不兼容才拆线），
     * 只写在一处 {@code notes} 里说不清「该装哪个」，所以按版本声明。</p>
     */
    private Map<String, DriverTarget> targets = new LinkedHashMap<>();

    /**
     * 主制品 Maven 坐标，版本可使用 {@code {version}} 占位。
     */
    private String maven;

    /**
     * 依赖描述 POM 坐标，为空时使用主制品 POM。
     */
    private String dependencyPom;

    /**
     * 依赖解析模式，默认 {@link #DEPENDENCY_MODE_DECLARED}。
     *
     * <p>协议类库通常只依赖少量公共库，并且大多与应用已有版本对齐，
     * 因此默认按清单显式声明下载，避免把整棵依赖树拖进来。</p>
     */
    private String dependencyMode = DEPENDENCY_MODE_DECLARED;

    /**
     * declared 模式下显式声明的附加制品。
     */
    private List<DriverArtifact> artifacts = new ArrayList<>();

    /**
     * 依赖解析时需要排除的传递依赖。
     */
    private List<String> exclusions = new ArrayList<>();

    /**
     * 版本一致性策略，默认 {@link DriverVersionPolicy#EXACT}。
     */
    private String policy = DriverVersionPolicy.EXACT.value();

    /**
     * 版本不一致时是否阻断该协议的使用。
     */
    private boolean strict;

    /**
     * 驱动入口类，与 JDBC 清单的 {@code driverClass} 同义。
     *
     * <p>清单里写 {@code driverClass}；元数据里写 {@code anchorClass}，
     * 两个方法名读写的是同一个字段。</p>
     */
    private String anchorClass;

    /**
     * 驱动要求的最低 JDK 主版本。
     */
    private String jdkTarget;

    /**
     * 备注，用于驱动页说明。
     */
    private String notes;

    @Override
    public String getId() {
        return this.id;
    }

    /**
     * 设置标识。
     *
     * @param id 标识。
     */
    public void setId(String id) {
        this.id = id;
    }

    /**
     * 获取显示名称
     *
     * @return 获取到的显示名称
     */
    public String getName() {
        return this.name;
    }

    /**
     * 设置名称。
     *
     * @param name 名称。
     */
    public void setName(String name) {
        this.name = name;
    }

    /**
     * 获取绑定的协议列表
     *
     * @return 获取到的协议列表
     */
    public List<String> getProtocols() {
        if (this.protocols == null) {
            this.protocols = new ArrayList<>();
        }
        return this.protocols;
    }

    /**
     * 设置Protocols。
     *
     * @param protocols 参数 protocols。
     */
    public void setProtocols(List<String> protocols) {
        this.protocols = protocols == null ? new ArrayList<>() : new ArrayList<>(protocols);
    }

    /**
     * 获取驱动标签列表（如 {@code standard} 标准、{@code compat} 兼容）
     *
     * @return 获取到的标签列表
     */
    public List<String> getTags() {
        if (this.tags == null) {
            this.tags = new ArrayList<>();
        }
        return this.tags;
    }

    /**
     * 设置标签列表。
     *
     * @param tags 标签列表。
     */
    public void setTags(List<String> tags) {
        this.tags = tags == null ? new ArrayList<>() : new ArrayList<>(tags);
    }

    /**
     * 是否带有指定标签（忽略大小写）
     *
     * @param tag 标签
     * @return 带有返回 true
     */
    public boolean hasTag(String tag) {
        if (tag == null) {
            return false;
        }
        for (String value : this.getTags()) {
            if (tag.equalsIgnoreCase(value)) {
                return true;
            }
        }
        return false;
    }

    /**
     * 获取后端/厂商标签
     *
     * @return 获取到的厂商标签
     */
    public List<String> getVendors() {
        if (this.vendors == null) {
            this.vendors = new ArrayList<>();
        }
        return this.vendors;
    }

    /**
     * 设置Vendors。
     *
     * @param vendors 参数 vendors。
     */
    public void setVendors(List<String> vendors) {
        this.vendors = vendors == null ? new ArrayList<>() : new ArrayList<>(vendors);
    }

    /**
     * 获取显式声明的类库坐标
     *
     * @return 获取到的类库坐标
     */
    public List<String> getLibraries() {
        if (this.libraries == null) {
            this.libraries = new ArrayList<>();
        }
        return this.libraries;
    }

    /**
     * 设置Libraries。
     *
     * @param libraries 参数 libraries。
     */
    public void setLibraries(List<String> libraries) {
        this.libraries = libraries == null ? new ArrayList<>() : new ArrayList<>(libraries);
    }

    /**
     * 获取按版本覆盖的类库坐标
     *
     * @return 版本号到类库坐标的映射
     */
    public Map<String, List<String>> getVersionLibraries() {
        if (this.versionLibraries == null) {
            this.versionLibraries = new LinkedHashMap<>();
        }
        return this.versionLibraries;
    }

    /**
     * 设置版本Libraries。
     *
     * @param versionLibraries 版本Libraries。
     */
    public void setVersionLibraries(Map<String, List<String>> versionLibraries) {
        this.versionLibraries = versionLibraries == null
                ? new LinkedHashMap<>() : new LinkedHashMap<>(versionLibraries);
    }

    /**
     * 取某个版本实际需要的类库坐标。
     *
     * <p>版本有单独声明时用单独的，否则用驱动级 {@link #getLibraries()}；都没有时返回空列表，
     * 由调用方回落到依赖树解析。</p>
     *
     * @param version 版本号，可为空
     * @return 类库坐标，未声明时为空列表
     */
    public List<String> librariesFor(String version) {
        if (StringUtil.isNotBlank(version)) {
            List<String> scoped = this.getVersionLibraries().get(version.trim());
            if (scoped != null && !scoped.isEmpty()) {
                return scoped;
            }
        }
        return this.getLibraries();
    }

    /**
     * 获取期望版本
     *
     * @return 获取到的期望版本
     */
    public String getVersion() {
        return this.version;
    }

    /**
     * 设置版本。
     *
     * @param version 版本。
     */
    public void setVersion(String version) {
        this.version = version;
    }

    /**
     * 获取允许安装的其他版本
     *
     * @return 获取到的版本列表
     */
    public List<String> getVersions() {
        if (this.versions == null) {
            this.versions = new ArrayList<>();
        }
        return this.versions;
    }

    /**
     * 设置Versions。
     *
     * @param versions 参数 versions。
     */
    public void setVersions(List<String> versions) {
        this.versions = versions == null ? new ArrayList<>() : new ArrayList<>(versions);
    }

    /**
     * 获取各版本的服务端范围声明
     *
     * @return 版本号到范围声明的映射
     */
    public Map<String, DriverTarget> getTargets() {
        if (this.targets == null) {
            this.targets = new LinkedHashMap<>();
        }
        return this.targets;
    }

    /**
     * 设置Targets。
     *
     * @param targets 参数 targets。
     */
    public void setTargets(Map<String, DriverTarget> targets) {
        this.targets = targets == null ? new LinkedHashMap<>() : new LinkedHashMap<>(targets);
    }

    /**
     * 获取指定版本的服务端范围声明。
     *
     * @param version 版本号
     * @return 范围声明，未声明时返回 null
     */
    public DriverTarget target(String version) {
        if (StringUtil.isBlank(version)) {
            return null;
        }
        return this.getTargets().get(version.trim());
    }

    /**
     * 清单声明过的全部版本，推荐版本排在最前。
     *
     * @return 版本列表，未声明任何版本时为空
     */
    public List<String> declaredVersions() {
        List<String> result = new ArrayList<>();
        if (this.version != null && !this.version.isBlank()) {
            result.add(this.version.trim());
        }
        for (String item : this.getVersions()) {
            if (item == null || item.isBlank()) {
                continue;
            }
            String value = item.trim();
            if (!result.contains(value)) {
                result.add(value);
            }
        }
        return result;
    }

    /**
     * 是否声明了多个可安装版本。
     *
     * <p>只声明一个版本时，安装新版本即替换旧版本（协议与类库强绑定的场景）；
     * 声明了多个版本则允许并存，与 JDBC 一致。</p>
     *
     * @return 多版本返回 true
     */
    public boolean isMultiVersion() {
        return this.declaredVersions().size() > 1;
    }

    /**
     * 判断是否允许安装指定版本。
     *
     * @param version 版本号
     * @return 允许返回 true
     */
    public boolean supportsVersion(String version) {
        if (version == null || version.isBlank()) {
            return false;
        }
        for (String item : this.declaredVersions()) {
            if (item.equalsIgnoreCase(version.trim())) {
                return true;
            }
        }
        return false;
    }

    @Override
    public String getMaven() {
        return this.maven;
    }

    /**
     * 设置Maven。
     *
     * @param maven 参数 maven。
     */
    public void setMaven(String maven) {
        this.maven = maven;
    }

    @Override
    public String getDependencyPom() {
        return this.dependencyPom;
    }

    /**
     * 设置DependencyPom。
     *
     * @param dependencyPom 参数 dependencyPom。
     */
    public void setDependencyPom(String dependencyPom) {
        this.dependencyPom = dependencyPom;
    }

    @Override
    public String getDependencyMode() {
        return this.dependencyMode;
    }

    /**
     * 设置Dependency模式。
     *
     * @param dependencyMode dependency模式。
     */
    public void setDependencyMode(String dependencyMode) {
        this.dependencyMode = dependencyMode;
    }

    @Override
    public List<DriverArtifact> getArtifacts() {
        if (this.artifacts == null) {
            this.artifacts = new ArrayList<>();
        }
        return this.artifacts;
    }

    /**
     * 设置Artifacts。
     *
     * @param artifacts 参数 artifacts。
     */
    public void setArtifacts(List<DriverArtifact> artifacts) {
        this.artifacts = artifacts == null ? new ArrayList<>() : new ArrayList<>(artifacts);
    }

    @Override
    public List<String> getExclusions() {
        if (this.exclusions == null) {
            this.exclusions = new ArrayList<>();
        }
        return this.exclusions;
    }

    /**
     * 设置Exclusions。
     *
     * @param exclusions 参数 exclusions。
     */
    public void setExclusions(List<String> exclusions) {
        this.exclusions = exclusions == null ? new ArrayList<>() : new ArrayList<>(exclusions);
    }

    /**
     * 获取版本策略配置值
     *
     * @return 获取到的版本策略配置值
     */
    public String getPolicy() {
        return this.policy;
    }

    /**
     * 设置Policy。
     *
     * @param policy 参数 policy。
     */
    public void setPolicy(String policy) {
        this.policy = policy;
    }

    /**
     * 解析版本策略。
     *
     * @return 版本策略，未配置时 {@link DriverVersionPolicy#EXACT}
     */
    public DriverVersionPolicy versionPolicy() {
        return DriverVersionPolicy.of(this.policy);
    }

    /**
     * 判断是否Strict
     *
     * @return 是否满足条件
     */
    public boolean isStrict() {
        return this.strict;
    }

    /**
     * 设置Strict。
     *
     * @param strict 参数 strict。
     */
    public void setStrict(boolean strict) {
        this.strict = strict;
    }

    /**
     * 获取版本探测锚点类
     *
     * @return 获取到的版本探测锚点类
     */
    public String getAnchorClass() {
        return this.anchorClass;
    }

    /**
     * 设置AnchorClass。
     *
     * @param anchorClass 参数 anchorClass。
     */
    public void setAnchorClass(String anchorClass) {
        this.anchorClass = anchorClass;
    }

    /**
     * 获取驱动入口类，与 JDBC 清单的 {@code driverClass} 同义。
     *
     * @return 获取到的驱动入口类
     */
    public String getDriverClass() {
        return this.anchorClass;
    }

    /**
     * 设置驱动入口类，清单里使用 {@code driverClass}。
     *
     * @param driverClass 驱动入口类
     */
    public void setDriverClass(String driverClass) {
        this.anchorClass = driverClass;
    }

    @Override
    public String getJdkTarget() {
        return this.jdkTarget;
    }

    /**
     * 设置Jdk目标。
     *
     * @param jdkTarget jdk目标。
     */
    public void setJdkTarget(String jdkTarget) {
        this.jdkTarget = jdkTarget;
    }

    /**
     * 获取备注
     *
     * @return 获取到的备注
     */
    public String getNotes() {
        return this.notes;
    }

    /**
     * 设置Notes。
     *
     * @param notes 参数 notes。
     */
    public void setNotes(String notes) {
        this.notes = notes;
    }

    /**
     * 是否支持从仓库下载安装。
     *
     * <p>只有声明了 Maven 坐标的驱动才能被安装或修复。</p>
     *
     * @return 支持下载返回 true
     */
    public boolean isAutoDownload() {
        return StringUtil.isNotBlank(this.maven) && StringUtil.isNotBlank(this.version);
    }

    /**
     * 获取显示名称，未配置时退回标识。
     *
     * @return 显示名称
     */
    public String displayName() {
        return this.name == null || this.name.isBlank() ? this.id : this.name;
    }

    @Override
    public String toString() {
        return this.displayName() + " " + this.version;
    }
}
