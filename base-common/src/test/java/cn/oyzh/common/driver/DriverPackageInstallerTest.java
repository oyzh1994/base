package cn.oyzh.common.driver;

import com.alibaba.fastjson2.JSONObject;
import org.junit.Assert;
import org.junit.Test;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/**
 * 协议驱动包安装器测试。
 *
 * <p>用本地 fetcher 替代仓库下载，验证目录布局、元数据内容、重装替换与
 * 坐标占位替换，不依赖网络。</p>
 *
 * @author oyzh
 * @since 2026-12-07
 */
public class DriverPackageInstallerTest {

    /**
     * 创建临时驱动根目录。
     *
     * @return 目录
     * @throws Exception 创建失败
     */
    private Path tempDrivers() throws Exception {
        return Files.createTempDirectory("drivers-");
    }

    /**
     * 构造测试驱动包。
     *
     * @param version 绑定版本
     * @return 驱动包
     */
    private DriverPackage testPackage(String version) {
        DriverPackage driverPackage = new DriverPackage();
        driverPackage.setId("demo-pkg");
        driverPackage.setName("Demo");
        driverPackage.setProtocols(List.of("telnet", "rsh"));
        driverPackage.setVersion(version);
        driverPackage.setMaven("cn.test:demo:{version}");
        driverPackage.setDependencyMode(DriverDefinition.DEPENDENCY_MODE_DECLARED);
        driverPackage.setAnchorClass("cn.test.Demo");
        return driverPackage;
    }

    /**
     * 记录实际下载的坐标并落地假 jar。
     */
    private static final class RecordingFetcher implements DriverPackageInstaller.ArtifactFetcher {

        private final List<String> coordinates = new ArrayList<>();

        @Override
        public void fetch(String coordinate, Path target, java.util.function.Consumer<String> progress) throws Exception {
            this.coordinates.add(coordinate);
            Files.createDirectories(target.getParent());
            Files.writeString(target, "fake-jar:" + coordinate, StandardCharsets.UTF_8);
            if (progress != null) {
                progress.accept("100%");
            }
        }
    }

    @Test
    public void installWritesLayoutAndMetadata() throws Exception {
        Path drivers = this.tempDrivers();
        RecordingFetcher fetcher = new RecordingFetcher();
        DriverPackageInstaller.Installed installed = DriverPackageInstaller.install(
                drivers, null, List.of(), this.testPackage("1.2.3"), null, fetcher);

        Assert.assertEquals(List.of("cn.test:demo:1.2.3"), fetcher.coordinates);
        Assert.assertEquals("1.2.3", installed.version());
        Assert.assertEquals("demo-pkg-remote-1.2.3", installed.dir().getFileName().toString());
        Assert.assertEquals(List.of("demo-1.2.3.jar"), installed.files());
        // jar 落在共享池，包目录里只留元数据
        Assert.assertTrue(Files.isRegularFile(
                DriverLibrary.path(drivers, "cn.test:demo:1.2.3")));
        Assert.assertFalse(Files.exists(installed.dir().resolve("demo-1.2.3.jar")));
        Assert.assertEquals(0, installed.reused());
        Assert.assertEquals(1, installed.downloaded());

        JSONObject metadata = DriverPackageInstaller.readMetadata(installed.dir());
        Assert.assertNotNull(metadata);
        Assert.assertEquals("demo-pkg", metadata.getString("id"));
        // 元数据只使用 protocols 一种写法
        Assert.assertFalse(metadata.containsKey("protocol"));
        Assert.assertEquals(2, metadata.getJSONArray("protocols").size());
        Assert.assertEquals("1.2.3", metadata.getString("version"));
        Assert.assertEquals("cn.test:demo:1.2.3", metadata.getString("maven"));
        Assert.assertEquals(DriverVersionEntry.SOURCE_REMOTE, metadata.getString("source"));
        Assert.assertTrue(metadata.getLongValue("installedAt") > 0);
        // files 是对共享池的引用清单，类加载器按它组装
        Assert.assertEquals(1, metadata.getJSONArray("files").size());
        Assert.assertEquals("cn.test:demo:1.2.3",
                metadata.getJSONArray("files").getJSONObject(0).getString("coordinate"));
        Assert.assertTrue(metadata.getJSONArray("files").getJSONObject(0)
                .getString("path").startsWith("lib/"));
    }

    @Test
    public void reinstallReplacesOutdatedDirectory() throws Exception {
        Path drivers = this.tempDrivers();
        DriverPackageInstaller.install(drivers, null, List.of(), this.testPackage("1.2.3"),
                null, new RecordingFetcher());
        DriverPackageInstaller.Installed installed = DriverPackageInstaller.install(
                drivers, null, List.of(), this.testPackage("1.2.4"), null, new RecordingFetcher());

        Assert.assertEquals("demo-pkg-remote-1.2.4", installed.dir().getFileName().toString());
        // 同一驱动包只保留最新安装的目录，旧目录必须消失
        List<String> names = new ArrayList<>();
        try (var stream = Files.list(drivers)) {
            // 共享池 lib 目录不属于驱动包，只看驱动包目录
            stream.map(path -> path.getFileName().toString())
                    .filter(name -> name.startsWith("demo-pkg-"))
                    .forEach(names::add);
        }
        Assert.assertEquals(List.of("demo-pkg-remote-1.2.4"), names);
        Assert.assertFalse(Files.exists(drivers.resolve("demo-pkg-remote-1.2.3")));
    }

    @Test
    public void failedInstallKeepsPreviousVersion() throws Exception {
        Path drivers = this.tempDrivers();
        DriverPackageInstaller.install(drivers, null, List.of(), this.testPackage("1.2.3"),
                null, new RecordingFetcher());
        DriverPackage failed = this.testPackage("1.2.4");
        failed.setLibraries(List.of("cn.test:demo:1.2.4", "cn.test:broken:1.0"));
        DriverPackageInstaller.ArtifactFetcher fetcher = (coordinate, target, progress) -> {
            if (coordinate.contains("broken")) {
                throw new IOException("simulated download failure");
            }
            Files.writeString(target, "fake-jar:" + coordinate, StandardCharsets.UTF_8);
        };

        try {
            DriverPackageInstaller.install(drivers, null, List.of(), failed, null, fetcher);
            Assert.fail("install should fail");
        } catch (IOException expected) {
            Assert.assertTrue(expected.getMessage().contains("simulated"));
        }

        Assert.assertTrue(Files.isDirectory(drivers.resolve("demo-pkg-remote-1.2.3")));
        Assert.assertFalse(Files.exists(drivers.resolve("demo-pkg-remote-1.2.4")));
    }

    @Test
    public void reinstallSameVersionDropsStaleJars() throws Exception {
        Path drivers = this.tempDrivers();
        DriverPackageInstaller.Installed first = DriverPackageInstaller.install(
                drivers, null, List.of(), this.testPackage("1.3.0"), null, new RecordingFetcher());
        Path stale = first.dir().resolve("leftover.jar");
        Files.writeString(stale, "stale", StandardCharsets.UTF_8);

        DriverPackageInstaller.Installed second = DriverPackageInstaller.install(
                drivers, null, List.of(), this.testPackage("1.3.0"), null, new RecordingFetcher());

        Assert.assertFalse(Files.exists(stale));
        Assert.assertEquals(List.of("demo-1.3.0.jar"), second.files());
    }

    @Test
    public void declaredArtifactsAreFetchedTogether() throws Exception {
        Path drivers = this.tempDrivers();
        DriverPackage driverPackage = this.testPackage("9.0.3");
        // 同一套依赖里的固定版本制品也必须一起下载，否则运行期会缺类
        DriverArtifact companion = new DriverArtifact();
        companion.setMaven("cn.test:companion:5.3.2");
        driverPackage.setArtifacts(List.of(companion));

        RecordingFetcher fetcher = new RecordingFetcher();
        DriverPackageInstaller.Installed installed = DriverPackageInstaller.install(
                drivers, null, List.of(), driverPackage, null, fetcher);

        Assert.assertEquals(2, fetcher.coordinates.size());
        Assert.assertTrue(fetcher.coordinates.contains("cn.test:demo:9.0.3"));
        Assert.assertTrue(fetcher.coordinates.contains("cn.test:companion:5.3.2"));
        Assert.assertTrue(installed.files().contains("companion-5.3.2.jar"));

        JSONObject metadata = DriverPackageInstaller.readMetadata(installed.dir());
        Assert.assertEquals(2, metadata.getJSONArray("files").size());
    }

    @Test
    public void sharedLibraryIsReusedAcrossPackages() throws Exception {
        Path drivers = this.tempDrivers();
        DriverPackage first = this.testPackage("9.0.3");
        first.setLibraries(List.of("cn.test:demo:9.0.3", "cn.test:shared:5.3.2"));
        DriverPackageInstaller.Installed firstInstalled = DriverPackageInstaller.install(
                drivers, null, List.of(), first, null, new RecordingFetcher());
        Assert.assertEquals(0, firstInstalled.reused());
        Assert.assertEquals(2, firstInstalled.downloaded());

        // 第二个包声明同一个共享 jar：物理文件只存一份，下载应当被跳过
        DriverPackage second = this.testPackage("1.0.0");
        second.setId("other-pkg");
        second.setLibraries(List.of("cn.test:demo:1.0.0", "cn.test:shared:5.3.2"));
        RecordingFetcher fetcher = new RecordingFetcher();
        DriverPackageInstaller.Installed secondInstalled = DriverPackageInstaller.install(
                drivers, null, List.of(), second, null, fetcher);

        Assert.assertEquals(1, secondInstalled.reused());
        Assert.assertEquals(1, secondInstalled.downloaded());
        Assert.assertEquals(List.of("cn.test:demo:1.0.0"), fetcher.coordinates);
        Assert.assertEquals(1, Files.list(DriverLibrary.root(drivers)
                .resolve("cn.test").resolve("shared").resolve("5.3.2")).count());
    }

    @Test
    public void pinnedCoordinateWithoutPlaceholderIsKept() {
        DriverPackage driverPackage = this.testPackage("5.13");
        driverPackage.setMaven("com.github.lookfirst:sardine:5.13");
        Assert.assertEquals("com.github.lookfirst:sardine:5.13",
                DriverPackageInstaller.coordinate(driverPackage, "5.13"));
    }
}
