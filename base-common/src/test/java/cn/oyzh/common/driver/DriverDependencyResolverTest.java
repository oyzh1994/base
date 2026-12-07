package cn.oyzh.common.driver;

import org.junit.Assert;
import org.junit.Test;

import java.util.ArrayList;
import java.util.List;

/**
 * 依赖解析里的坐标占位替换测试。
 *
 * <p>清单以协议为维度，`maven` 用 `{version}` 占位、版本由清单绑定。解析根 POM 前必须
 * 先替换占位，否则 {@code redis.clients:jedis:{version}} 会被当成非法坐标，安装直接失败。</p>
 *
 * @author oyzh
 * @since 2026-12-08
 */
public class DriverDependencyResolverTest {

    /**
     * 根 POM：jedis 依赖 commons-pool2。
     */
    private static final String ROOT_POM = """
            <project>
              <modelVersion>4.0.0</modelVersion>
              <groupId>redis.clients</groupId>
              <artifactId>jedis</artifactId>
              <version>7.1.0</version>
              <dependencies>
                <dependency>
                  <groupId>org.apache.commons</groupId>
                  <artifactId>commons-pool2</artifactId>
                  <version>2.12.0</version>
                </dependency>
              </dependencies>
            </project>
            """;

    /**
     * 依赖 POM：没有传递依赖。
     */
    private static final String EMPTY_POM = """
            <project>
              <modelVersion>4.0.0</modelVersion>
              <groupId>org.apache.commons</groupId>
              <artifactId>commons-pool2</artifactId>
              <version>2.12.0</version>
            </project>
            """;

    @Test
    public void templatedMavenIsReplacedBeforeResolving() throws Exception {
        DriverPackage driverPackage = new DriverPackage();
        driverPackage.setId("redis");
        driverPackage.setName("Redis");
        driverPackage.setProtocols(List.of("redis"));
        driverPackage.setVersion("7.1.0");
        driverPackage.setMaven("redis.clients:jedis:{version}");
        driverPackage.setDependencyMode(DriverDefinition.DEPENDENCY_MODE_POM);

        List<String> requested = new ArrayList<>();
        List<String> dependencies = DriverDependencyResolver.resolve(driverPackage, "7.1.0",
                coordinate -> {
                    requested.add(coordinate);
                    return coordinate.contains("jedis") ? ROOT_POM : EMPTY_POM;
                });

        // 根 POM 按替换后的坐标去取，模板本身不能进解析
        Assert.assertTrue(requested.toString(),
                requested.stream().anyMatch(coordinate -> coordinate.contains("jedis:7.1.0")));
        Assert.assertEquals(List.of("org.apache.commons:commons-pool2:2.12.0"), dependencies);
    }

    /**
     * 子模块 POM 不写 version（由 parent 继承），dependencyManagement 用
     * {@code ${project.version}} 管版本——这时 {@code project.version} 必须回落到本
     * POM 的坐标版本，否则版本取不到 null，解析直接 NPE。
     */
    @Test
    public void inheritedProjectVersionFallsBackToOwnCoordinate() throws Exception {
        DriverPackage driverPackage = new DriverPackage();
        driverPackage.setId("webdav");
        driverPackage.setName("WebDAV");
        driverPackage.setProtocols(List.of("webdav"));
        driverPackage.setVersion("5.13");
        driverPackage.setMaven("com.demo:sardine:{version}");
        driverPackage.setDependencyMode(DriverDefinition.DEPENDENCY_MODE_POM);

        String rootPom = """
                <project>
                  <modelVersion>4.0.0</modelVersion>
                  <parent>
                    <groupId>com.demo</groupId>
                    <artifactId>parent</artifactId>
                    <version>5.13</version>
                  </parent>
                  <groupId>com.demo</groupId>
                  <artifactId>sardine</artifactId>
                  <dependencyManagement>
                    <dependencies>
                      <dependency>
                        <groupId>com.demo</groupId>
                        <artifactId>lib</artifactId>
                        <version>${project.version}</version>
                      </dependency>
                    </dependencies>
                  </dependencyManagement>
                  <dependencies>
                    <dependency>
                      <groupId>com.demo</groupId>
                      <artifactId>lib</artifactId>
                    </dependency>
                  </dependencies>
                </project>
                """;
        String parentPom = """
                <project>
                  <modelVersion>4.0.0</modelVersion>
                  <groupId>com.demo</groupId>
                  <artifactId>parent</artifactId>
                  <version>5.13</version>
                </project>
                """;

        List<String> dependencies = DriverDependencyResolver.resolve(driverPackage, "5.13",
                coordinate -> coordinate.contains(":lib:") ? EMPTY_POM : coordinate.contains(":parent:")
                        ? parentPom : rootPom);

        Assert.assertEquals(List.of("com.demo:lib:5.13"), dependencies);
    }
}
