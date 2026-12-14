package cn.oyzh.common.driver;

import cn.oyzh.common.log.JulLog;
import cn.oyzh.common.util.StringUtil;
import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONArray;
import com.alibaba.fastjson2.JSONObject;
import com.alibaba.fastjson2.JSONWriter;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Stream;

/**
 * 协议协议驱动安装器：把清单声明的协议驱动下载到驱动目录并写入元数据。
 *
 * <p>与 JDBC 的安装流程同源（{@link DriverArtifactResolver} 解析制品、
 * {@link DriverDownloader} 下载校验、{@link DriverLayout} 组织目录、
 * {@code meta.json} 描述身份），差别只在语义：</p>
 *
 * <ul>
 *     <li>JDBC 允许同一数据库并存多个版本；协议协议驱动与应用编译期版本强绑定，
 *     同一协议驱动只保留一个版本目录，重复安装即替换，避免旧版本被再次链接。</li>
 *     <li>协议协议驱动可以服务多个协议，元数据统一写 {@code protocols} 列表，
 *     与 JDBC 驱动共用同一套字段。</li>
 * </ul>
 *
 * @author oyzh
 * @since 2026-12-07
 */
public final class DriverPackageInstaller {

    /**
     * 构造DriverPackageInstaller实例
     */
    private DriverPackageInstaller() {
    }

    /**
     * 制品下载器，便于在无网络环境下替换为本地实现。
     */
    @FunctionalInterface
    public interface ArtifactFetcher {

        /**
         * 下载单个制品到目标文件。
         *
         * @param coordinate Maven 坐标
         * @param target     落地文件
         * @param progress   进度回调，可为 null
         * @throws Exception 下载失败
         */
        void fetch(String coordinate, Path target, java.util.function.Consumer<String> progress) throws Exception;
    }

    /**
     * 安装结果。
     *
     * @param dir        协议驱动目录
     * @param version    安装版本
     * @param coordinate 主制品坐标
     * @param jarFile    主制品文件名
     * @param files      该包引用的全部 jar 文件名
     * @param reused     共享池中已存在、直接复用的类库数量
     * @param downloaded 本次实际下载的类库数量
     */
    public record Installed(Path dir, String version, String coordinate,
                            String jarFile, List<String> files,
                            int reused, int downloaded) {
    }

    /**
     * 安装协议驱动，使用默认的 Maven 仓库下载。
     *
     * @param driversDir   驱动根目录
     * @param preferredBase 用户指定的仓库根地址，可为 null
     * @param mirrors      清单配置的镜像
     * @param driverPackage 协议驱动
     * @param progress     进度回调，可为 null
     * @return 安装结果
     * @throws Exception 坐标非法、依赖解析或下载失败
     */
    public static Installed install(Path driversDir, String preferredBase, List<DriverMirror> mirrors,
                                    DriverPackage driverPackage,
                                    java.util.function.Consumer<String> progress) throws Exception {
        return install(driversDir, preferredBase, mirrors, driverPackage,
                driverPackage == null ? null : driverPackage.getVersion(), progress, null);
    }

    /**
     * 安装协议驱动的指定版本。
     *
     * @param driversDir    驱动根目录
     * @param preferredBase 用户指定的仓库根地址，可为 null
     * @param mirrors       清单配置的镜像
     * @param driverPackage 协议驱动
     * @param version       安装版本，为空时使用清单推荐版本
     * @param progress      进度回调，可为 null
     * @return 安装结果
     * @throws Exception 坐标非法、依赖解析或下载失败
     */
    public static Installed install(Path driversDir, String preferredBase, List<DriverMirror> mirrors,
                                    DriverPackage driverPackage, String version,
                                    java.util.function.Consumer<String> progress) throws Exception {
        return install(driversDir, preferredBase, mirrors, driverPackage, version, progress, null);
    }

    /**
     * 安装协议驱动（使用清单推荐版本，自定义下载器）。
     *
     * @param driversDir    驱动根目录
     * @param preferredBase 用户指定的仓库根地址，可为 null
     * @param mirrors       清单配置的镜像
     * @param driverPackage 协议驱动
     * @param progress      进度回调，可为 null
     * @param fetcher       制品下载器，为 null 时使用默认仓库下载
     * @return 安装结果
     * @throws Exception 坐标非法、依赖解析或下载失败
     */
    public static Installed install(Path driversDir, String preferredBase, List<DriverMirror> mirrors,
                                    DriverPackage driverPackage,
                                    java.util.function.Consumer<String> progress,
                                    ArtifactFetcher fetcher) throws Exception {
        return install(driversDir, preferredBase, mirrors, driverPackage,
                driverPackage == null ? null : driverPackage.getVersion(), progress, fetcher);
    }

    /**
     * 安装协议驱动。
     *
     * @param driversDir    驱动根目录
     * @param preferredBase 用户指定的仓库根地址，可为 null
     * @param mirrors       清单配置的镜像
     * @param driverPackage 协议驱动
     * @param version       安装版本，为空时使用清单推荐版本
     * @param progress      进度回调，可为 null
     * @param fetcher       制品下载器，为 null 时使用默认仓库下载
     * @return 安装结果
     * @throws Exception 坐标非法、依赖解析或下载失败
     */
    public static Installed install(Path driversDir, String preferredBase, List<DriverMirror> mirrors,
                                    DriverPackage driverPackage, String version,
                                    java.util.function.Consumer<String> progress,
                                    ArtifactFetcher fetcher) throws Exception {
        if (driversDir == null) {
            throw new IllegalArgumentException("drivers directory is required");
        }
        if (driverPackage == null || StringUtil.isBlank(driverPackage.getId())) {
            throw new IllegalArgumentException("invalid driver package");
        }
        if (!driverPackage.isAutoDownload()) {
            throw new IllegalStateException("driver package has no maven coordinate: "
                    + driverPackage.getId());
        }
        if (StringUtil.isBlank(version)) {
            version = driverPackage.getVersion();
        }
        if (StringUtil.isBlank(version)) {
            throw new IllegalStateException("driver package has no pinned version: "
                    + driverPackage.getId());
        }
        version = version.trim();
        // 只允许清单声明过的版本：协议类库与接入代码强绑定，随手装一个版本只会一连就炸
        if (!driverPackage.supportsVersion(version)) {
            throw new IllegalStateException("unsupported driver version: "
                    + driverPackage.getId() + " " + version);
        }
        String coordinate = coordinate(driverPackage, version);
        String fileName = DriverCoordinate.jarFileName(coordinate);
        if (StringUtil.isBlank(fileName)) {
            throw new IllegalArgumentException("invalid maven coordinate: " + coordinate);
        }
        Path versionDir = DriverLayout.versionDir(driversDir, driverPackage.getId(),
                DriverVersionEntry.SOURCE_REMOTE, version, driverPackage.getJdkTarget());
        ArtifactFetcher downloader = fetcher == null
                ? (coordinate0, target, sub) ->
                DriverDownloader.download(preferredBase, coordinate0, target, mirrors, sub)
                : fetcher;

        // 需要的类库：清单显式声明优先，否则按依赖树解析
        List<DriverArtifactResolver.ResolvedArtifact> artifacts = artifacts(
                driverPackage, coordinate, version, preferredBase, mirrors);

        // 先把类库落进共享池：池里已有的直接复用，不重复下载
        List<String> files = new ArrayList<>();
        int reused = 0;
        int downloaded = 0;
        for (int i = 0; i < artifacts.size(); i++) {
            DriverArtifactResolver.ResolvedArtifact artifact = artifacts.get(i);
            String artifactCoordinate = artifact.coordinate();
            Path target = DriverLibrary.path(driversDir, artifactCoordinate);
            if (target == null) {
                throw new IOException("invalid driver artifact coordinate: " + artifactCoordinate);
            }
            files.add(target.getFileName().toString());
            if (DriverLibrary.ready(target, 0)) {
                reused++;
                continue;
            }
            Files.createDirectories(target.getParent());
            int fileIndex = i;
            Path temp = Files.createTempFile(target.getParent(), "driver-", DriverLibrary.TEMP_SUFFIX);
            try {
                downloader.fetch(artifactCoordinate, temp, text ->
                        report(progress, fileIndex, artifacts.size(), text));
                DriverFiles.moveAtomic(temp, target);
                downloaded++;
            } catch (Exception ex) {
                if (artifact.required()) {
                    throw ex;
                }
                JulLog.warn("optional driver artifact unavailable: "
                        + artifactCoordinate + ", " + ex.getMessage());
            } finally {
                Files.deleteIfExists(temp);
            }
        }
        if (progress != null) {
            progress.accept("100%");
        }

        JSONObject metadata = metadata(driverPackage, version, coordinate,
                fileName, artifacts, driversDir);
        Files.createDirectories(driversDir);
        Path staging = Files.createTempDirectory(driversDir, ".driver-install-");
        try {
            // 先写完整元数据，提交成功后才动旧版本目录；中途失败不影响原安装。
            DriverFiles.writeStringAtomic(staging.resolve(DriverLayout.METADATA_FILE),
                    JSON.toJSONString(metadata, JSONWriter.Feature.PrettyFormat));
            Files.createDirectories(versionDir);
            // 包目录里现在只放 meta.json，清掉历史遗留的 jar
            deleteJars(versionDir);
            DriverFiles.moveAtomic(staging.resolve(DriverLayout.METADATA_FILE),
                    versionDir.resolve(DriverLayout.METADATA_FILE));
            // 当前版本已经落地，再清同一协议的其他版本；失败也至少保留本次安装。
            if (!driverPackage.isMultiVersion()) {
                removeOtherVersions(driversDir, driverPackage.getId(), versionDir);
            }
        } finally {
            DriverFiles.deleteRecursively(staging);
        }
        return new Installed(versionDir, version, coordinate, fileName,
                files, reused, downloaded);
    }

    /**
     * 解析协议驱动的最终主制品坐标。
     *
     * <p>清单里的 {@code maven} 既可能带 {@code {version}} 占位，也可能写死版本，
     * 前者按绑定版本替换，后者仍以绑定版本为准（协议包只能使用对接版本）。</p>
     *
     * @param driverPackage 协议驱动
     * @param version       绑定版本
     * @return 最终坐标，非法时返回 null
     */
    public static String coordinate(DriverPackage driverPackage, String version) {
        if (driverPackage == null || StringUtil.isBlank(driverPackage.getMaven())) {
            return null;
        }
        String value = driverPackage.getMaven().trim().replace("{version}",
                version == null ? "" : version.trim());
        DriverCoordinate.Parsed parsed = DriverCoordinate.parse(value);
        if (parsed == null) {
            return null;
        }
        String coordinate = parsed.groupId() + ":" + parsed.artifactId() + ":" + parsed.version();
        if (StringUtil.isNotBlank(parsed.classifier())) {
            coordinate += "@" + parsed.classifier();
        }
        return coordinate;
    }

    /**
     * 解析协议驱动需要的全部类库。
     *
     * <p>清单显式声明 {@code libraries} 时按声明取，否则按主制品 + 依赖树解析。
     * 两条路径都按坐标去重，避免同一个 jar 被重复列进 {@code files}。</p>
     *
     * @param driverPackage 协议驱动
     * @param coordinate    主制品坐标
     * @param version       绑定版本
     * @param preferredBase 用户指定的仓库根地址，可为 null
     * @param mirrors       清单配置的镜像
     * @return 类库清单
     * @throws Exception 依赖解析失败
     */
    private static List<DriverArtifactResolver.ResolvedArtifact> artifacts(
            DriverPackage driverPackage, String coordinate, String version,
            String preferredBase, List<DriverMirror> mirrors) throws Exception {
        Map<String, DriverArtifactResolver.ResolvedArtifact> resolved = new LinkedHashMap<>();
        // 版本可以覆盖类库清单：同一条驱动线的不同版本可能差一个构件（ZooKeeper 3.10 拆出
        // zookeeper-jute，3.4 内联），按版本取值才不会去找不存在的制品
        List<String> libraries = driverPackage.librariesFor(version);
        if (!libraries.isEmpty()) {
            for (String library : libraries) {
                String value = library.trim().replace("{version}", version);
                if (DriverCoordinate.parse(value) == null) {
                    throw new IllegalArgumentException("invalid driver library: " + library);
                }
                resolved.put(value, new DriverArtifactResolver.ResolvedArtifact(value, true));
            }
            return new ArrayList<>(resolved.values());
        }
        resolved.put(coordinate, new DriverArtifactResolver.ResolvedArtifact(coordinate, true));
        List<DriverArtifactResolver.ResolvedArtifact> dependencies =
                DriverArtifactResolver.resolve(preferredBase, driverPackage, version,
                        coordinate, DriverCoordinate.jarFileName(coordinate), mirrors);
        for (DriverArtifactResolver.ResolvedArtifact dependency : dependencies) {
            resolved.putIfAbsent(dependency.coordinate(), dependency);
        }
        return new ArrayList<>(resolved.values());
    }

    /**
     * 写入协议驱动元数据，供版本探测与驱动页识别。
     *
     * @param versionDir 版本目录
     * @param metadata   元数据
     * @throws IOException 写入失败
     */
    public static void writeMetadata(Path versionDir, JSONObject metadata) throws IOException {
        Files.createDirectories(versionDir);
        DriverFiles.writeStringAtomic(versionDir.resolve(DriverLayout.METADATA_FILE),
                JSON.toJSONString(metadata, JSONWriter.Feature.PrettyFormat));
    }

    /**
     * 构造协议驱动元数据。
     *
     * <p>{@code files} 是该包对共享池的引用清单：类加载器按这份清单组装，
     * 而不是把包目录里有什么就加载什么。{@code path} 存相对路径，便于整体迁移。</p>
     *
     * @param driverPackage 协议驱动
     * @param version       版本
     * @param coordinate    主制品坐标
     * @param jarFile       主制品文件名
     * @param artifacts     类库清单
     * @param driversDir    驱动根目录
     * @return 元数据
     */
    public static JSONObject metadata(DriverPackage driverPackage, String version, String coordinate,
                                      String jarFile,
                                      List<DriverArtifactResolver.ResolvedArtifact> artifacts,
                                      Path driversDir) {
        return metadata(driverPackage, version, coordinate, jarFile, artifacts,
                driversDir, DriverVersionEntry.SOURCE_REMOTE);
    }

    /**
     * 构造协议驱动元数据，并指定来源。
     *
     * @param driverPackage 协议驱动
     * @param version       版本
     * @param coordinate    主制品坐标
     * @param jarFile       主制品文件名
     * @param artifacts     类库清单
     * @param driversDir    驱动根目录
     * @param source        来源：remote 或 local
     * @return 元数据
     */
    public static JSONObject metadata(DriverPackage driverPackage, String version, String coordinate,
                                      String jarFile,
                                      List<DriverArtifactResolver.ResolvedArtifact> artifacts,
                                      Path driversDir, String source) {
        JSONObject root = new JSONObject();
        root.put("id", driverPackage.getId());
        root.put("name", driverPackage.displayName());
        root.put("protocols", driverPackage.getProtocols());
        if (!driverPackage.getVendors().isEmpty()) {
            root.put("vendors", driverPackage.getVendors());
        }
        root.put("version", version);
        root.put("maven", coordinate);
        root.put("source", StringUtil.isBlank(source) ? DriverVersionEntry.SOURCE_REMOTE : source);
        root.put("jarFile", jarFile);
        JSONArray files = new JSONArray();
        if (artifacts != null) {
            for (DriverArtifactResolver.ResolvedArtifact artifact : artifacts) {
                Path file = DriverLibrary.path(driversDir, artifact.coordinate());
                JSONObject entry = new JSONObject();
                entry.put("coordinate", artifact.coordinate());
                entry.put("path", file == null ? null : DriverLibrary.relative(driversDir, file));
                entry.put("size", size(file));
                files.add(entry);
            }
        }
        root.put("files", files);
        root.put("anchorClass", driverPackage.getAnchorClass());
        root.put("policy", driverPackage.getPolicy());
        root.put("strict", driverPackage.isStrict());
        if (StringUtil.isNotBlank(driverPackage.getJdkTarget())) {
            root.put("jdkTarget", driverPackage.getJdkTarget());
        }
        if (StringUtil.isNotBlank(driverPackage.getNotes())) {
            root.put("notes", driverPackage.getNotes());
        }
        // 该版本服务的服务端范围跟着元数据走，驱动页不必再回查清单
        DriverTarget target = driverPackage.target(version);
        if (target != null && target.hasServerRange()) {
            root.put("serverMin", target.getServerMin());
            root.put("serverMaxExclusive", target.getServerMaxExclusive());
            if (StringUtil.isNotBlank(target.getNotes())) {
                root.put("targetNotes", target.getNotes());
            }
        }
        root.put("installedAt", System.currentTimeMillis());
        return root;
    }

    /**
     * 读取文件大小，失败返回 0。
     *
     * @param file 文件
     * @return 大小
     */
    private static long size(Path file) {
        if (file == null || !Files.isRegularFile(file)) {
            return 0;
        }
        try {
            return Files.size(file);
        } catch (IOException ex) {
            return 0;
        }
    }

    /**
     * 读取目录内元数据，不存在或损坏时返回 null。
     *
     * @param dir 版本目录
     * @return 元数据
     */
    public static JSONObject readMetadata(Path dir) {
        if (dir == null) {
            return null;
        }
        Path metadata = dir.resolve(DriverLayout.METADATA_FILE);
        if (!Files.isRegularFile(metadata)) {
            return null;
        }
        try {
            return JSON.parseObject(Files.readString(metadata, StandardCharsets.UTF_8));
        } catch (Exception ex) {
            JulLog.debug("read driver metadata failed: " + metadata, ex);
            return null;
        }
    }

    /**
     * 删除同一协议驱动的其他版本目录。
     *
     * @param driversDir    驱动根目录
     * @param identifier    协议驱动标识
     * @param keep          需要保留的目录
     */
    private static void removeOtherVersions(Path driversDir, String identifier, Path keep) {
        if (!Files.isDirectory(driversDir)) {
            return;
        }
        try (Stream<Path> stream = Files.list(driversDir)) {
            List<Path> dirs = stream.filter(Files::isDirectory).toList();
            for (Path dir : dirs) {
                if (dir.equals(keep)) {
                    continue;
                }
                JSONObject metadata = readMetadata(dir);
                if (metadata == null) {
                    continue;
                }
                String id = metadata.getString("id");
                if (identifier.equalsIgnoreCase(id)) {
                    deleteRecursively(driversDir, dir);
                }
            }
        } catch (IOException ex) {
            JulLog.debug("scan driver versions failed", ex);
        }
    }

    /**
     * 删除版本目录内的 jar，重装时避免旧制品残留。
     *
     * @param versionDir 版本目录
     */
    private static void deleteJars(Path versionDir) {
        if (!Files.isDirectory(versionDir)) {
            return;
        }
        try (Stream<Path> stream = Files.list(versionDir)) {
            List<Path> jars = stream.filter(Files::isRegularFile)
                    .filter(path -> path.getFileName().toString().toLowerCase().endsWith(".jar"))
                    .toList();
            for (Path jar : jars) {
                Files.deleteIfExists(jar);
            }
        } catch (IOException ex) {
            JulLog.warn("clean installed driver jars failed: " + versionDir, ex);
        }
    }

    /**
     * 删除一个驱动版本目录。
     *
     * <p>版本目录里只有 {@code meta.json}，jar 都在共享类库池里，所以这里
     * 不需要也不允许顺带清理池：同一个 jar 可能还被其他协议引用。</p>
     *
     * @param dir 版本目录
     * @throws IOException 删除失败
     */
    public static void deleteDirectory(Path dir) throws IOException {
        if (dir == null || !Files.exists(dir)) {
            return;
        }
        try (Stream<Path> stream = Files.walk(dir)) {
            List<Path> paths = stream.sorted(Comparator.reverseOrder()).toList();
            for (Path path : paths) {
                Files.deleteIfExists(path);
            }
        }
    }

    /**
     * 递归删除目录，始终限制在驱动根目录内。
     *
     * @param driversDir 驱动根目录
     * @param dir        待删除目录
     */
    private static void deleteRecursively(Path driversDir, Path dir) {
        Path normalized;
        try {
            normalized = DriverFiles.ensureUnder(driversDir, dir);
            if (normalized.equals(driversDir.toAbsolutePath().normalize())) {
                throw new IOException("refuse to delete driver root");
            }
            DriverFiles.deleteRecursively(normalized);
            JulLog.debug("removed outdated driver directory: " + dir);
        } catch (IOException ex) {
            JulLog.warn("refuse to delete driver directory outside root: " + dir, ex);
        }
    }

    /**
     * 合并多制品下载进度。
     *
     * @param progress 进度回调
     * @param index    当前制品序号
     * @param total    制品总数
     * @param text     单制品进度文本
     */
    private static void report(java.util.function.Consumer<String> progress,
                               int index, int total, String text) {
        if (progress == null || total <= 0) {
            return;
        }
        int percent = 0;
        if (text != null && text.endsWith("%")) {
            try {
                percent = Integer.parseInt(text.substring(0, text.length() - 1));
            } catch (NumberFormatException ignored) {
                percent = 0;
            }
        }
        int overall = (int) Math.min(99, (index * 100L + percent) / total);
        progress.accept(overall + "%");
    }
}
