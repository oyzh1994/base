package cn.oyzh.pkg.jar;

import cn.oyzh.pkg.config.PackConfig;
import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Set;
import java.util.jar.Attributes;
import java.util.jar.JarEntry;
import java.util.jar.JarFile;
import java.util.jar.JarOutputStream;
import java.util.jar.Manifest;
import java.util.zip.ZipEntry;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

/**
 * JarHandlerTest 测试类。
 *
 * @author oyzh
 * @since 2026-12-03
 */
public class JarHandlerTest {

    @Rule
    public final TemporaryFolder temporaryFolder = new TemporaryFolder();

    /**
     * 执行packagesProcessed目录处理
     *
     * @throws Exception 异常
     */
    @Test
    public void packagesProcessedDirectory() throws Exception {
        Path sourceJar = temporaryFolder.newFile("application.jar").toPath();
        Path emptyLib = createJar("empty.jar", false);
        Path keptLib = createJar("kept.jar", true);
        createApplicationJar(sourceJar, emptyLib, keptLib);
        createApplicationTinyJar(Path.of(sourceJar + ".original"));

        PackConfig config = new PackConfig();
        config.setMainJar(sourceJar.toString());
        config.setDest(temporaryFolder.newFolder("dest").toString());
        config.setJdkPath(System.getProperty("java.home"));
        JarConfig jarConfig = new JarConfig();
        jarConfig.setEnable(true);
        jarConfig.setRemoveEmpty(true);
        jarConfig.setCompact(true);
        jarConfig.setCompactType(2);
        jarConfig.setExcludes(Set.of("pom.xml"));
        config.setJarConfig(jarConfig);

        new JarHandler().handle(config);

        Path clipJar = Path.of(sourceJar.toString().replace(".jar", "_clip.jar"));
        assertTrue(Files.isRegularFile(clipJar));
        try (JarFile jar = new JarFile(clipJar.toFile())) {
            assertNull(jar.getJarEntry("BOOT-INF/classes/fxml/removed.fxml"));
            assertNotNull(jar.getJarEntry("BOOT-INF/classes/fxml/kept.fxml"));
            assertNull(jar.getJarEntry("BOOT-INF/lib/empty.jar"));
            assertNotNull(jar.getJarEntry("BOOT-INF/lib/kept.jar"));
            assertNull(jar.getJarEntry("BOOT-INF/classes/pom.xml"));
            assertEquals(ZipEntry.STORED, jar.getJarEntry("BOOT-INF/lib/kept.jar").getMethod());
            assertEquals(getClass().getName(),
                    jar.getManifest().getMainAttributes().getValue(Attributes.Name.MAIN_CLASS));
        }

        Path classpathIndex = Path.of(config.getJarUnDir(), "BOOT-INF", "classpath.idx");
        assertEquals(List.of("- \"BOOT-INF/lib/kept.jar\""),
                Files.readAllLines(classpathIndex, StandardCharsets.UTF_8));

        Path filteredTinyJar = Path.of(config.getMainTinyJar() + ".filtered.jar");
        try (JarFile jar = new JarFile(filteredTinyJar.toFile())) {
            assertNull(jar.getJarEntry("fxml/removed.fxml"));
            assertNotNull(jar.getJarEntry("fxml/kept.fxml"));
            assertNull(jar.getJarEntry("pom.xml"));
        }
        assertTrue(Files.size(Path.of(config.getCompactMainJar())) > 0);
    }

    /**
     * 创建ApplicationJar
     *
     * @param target 目标
     * @param emptyLib emptyLib
     * @param keptLib keptLib
     * @return 处理结果
     * @throws IOException 异常
     */
    private Path createApplicationJar(Path target, Path emptyLib, Path keptLib) throws IOException {
        try (JarOutputStream output = new JarOutputStream(Files.newOutputStream(target), manifest())) {
            addText(output, "BOOT-INF/classes/fxml/removed.fxml",
                    "<!-- 已停用 -->\n<!-- <VBox/> -->\n");
            addText(output, "BOOT-INF/classes/fxml/kept.fxml",
                    "<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n<VBox/>\n");
            addText(output, "BOOT-INF/classes/pom.xml", "<project/>");
            addText(output, "BOOT-INF/classes/application.properties", "app.name=test\n");
            addText(output, "BOOT-INF/classpath.idx",
                    "- \"BOOT-INF/lib/empty.jar\"\n- \"BOOT-INF/lib/kept.jar\"\n");
            addFile(output, "BOOT-INF/lib/empty.jar", emptyLib);
            addFile(output, "BOOT-INF/lib/kept.jar", keptLib);
        }
        return target;
    }

    /**
     * 创建ApplicationTinyJar
     *
     * @param target 目标
     * @return 处理结果
     * @throws IOException 异常
     */
    private Path createApplicationTinyJar(Path target) throws IOException {
        try (JarOutputStream output = new JarOutputStream(Files.newOutputStream(target), manifest())) {
            addText(output, "fxml/removed.fxml", "<!-- 已停用 -->\n<!-- <VBox/> -->\n");
            addText(output, "fxml/kept.fxml",
                    "<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n<VBox/>\n");
            addText(output, "pom.xml", "<project/>");
            addText(output, "application.properties", "app.name=test\n");
        }
        return target;
    }

    /**
     * 创建Jar
     *
     * @param name 名称
     * @param hasClass has类
     * @return 处理结果
     * @throws IOException 异常
     */
    private Path createJar(String name, boolean hasClass) throws IOException {
        Path jar = temporaryFolder.newFile(name).toPath();
        try (JarOutputStream output = new JarOutputStream(Files.newOutputStream(jar), manifest())) {
            if (hasClass) {
                addText(output, "sample/Kept.class", "class");
            }
        }
        return jar;
    }

    /**
     * 获取manifest
     *
     * @return 处理结果
     */
    private Manifest manifest() {
        Manifest manifest = new Manifest();
        manifest.getMainAttributes().put(Attributes.Name.MANIFEST_VERSION, "1.0");
        manifest.getMainAttributes().put(Attributes.Name.MAIN_CLASS, getClass().getName());
        return manifest;
    }

    /**
     * 添加文本
     *
     * @param output 输出
     * @param name 名称
     * @param value 值
     * @throws IOException 异常
     */
    private void addText(JarOutputStream output, String name, String value) throws IOException {
        output.putNextEntry(new JarEntry(name));
        output.write(value.getBytes(StandardCharsets.UTF_8));
        output.closeEntry();
    }

    /**
     * 添加文件
     *
     * @param output 输出
     * @param name 名称
     * @param source 来源
     * @throws IOException 异常
     */
    private void addFile(JarOutputStream output, String name, Path source) throws IOException {
        output.putNextEntry(new JarEntry(name));
        try (InputStream input = Files.newInputStream(source)) {
            input.transferTo(output);
        }
        output.closeEntry();
    }
}
