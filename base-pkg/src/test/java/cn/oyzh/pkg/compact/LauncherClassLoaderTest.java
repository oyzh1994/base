package cn.oyzh.pkg.compact;

import org.junit.Assert;
import org.junit.Test;

import javax.tools.JavaCompiler;
import javax.tools.ToolProvider;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.jar.JarEntry;
import java.util.jar.JarOutputStream;

/**
 * 启动器类加载器的追加能力测试。
 *
 * <p>发行包里协议驱动的 jar 是用户装进驱动目录的，启动时不在类路径上；
 * 业务代码又必须在「定义自己的那一个」加载器里解析这些类库，所以只能运行期追加。
 * 这里用一编译即用的探针 jar 证明追加真的生效，而不是只记了个 URL 列表。</p>
 *
 * @author oyzh
 * @since 2026-12-08
 */
public class LauncherClassLoaderTest {

    @Test
    public void appendedJarIsVisibleToTheLoader() throws Exception {
        Path work = Files.createTempDirectory("launcher-loader-");
        Path jar = this.probeJar(work);
        URL url = jar.toUri().toURL();

        try (LauncherClassLoader loader = new LauncherClassLoader(
                new URL[0], LauncherClassLoaderTest.class.getClassLoader())) {
            Assert.assertFalse(loader.appended(url));
            // 追加生效，重复追加去重
            Assert.assertTrue(loader.append(url));
            Assert.assertFalse(loader.append(url));
            Assert.assertTrue(loader.appended(url));

            Class<?> probe = Class.forName("probe.Probe", true, loader);
            Assert.assertEquals("pong", probe.getMethod("ping").invoke(null));
            // 父加载器仍可见（java.* 与测试类路径上的类不受影响）
            Assert.assertSame(this.getClass(), loader.loadClass(this.getClass().getName()));
        }
    }

    @Test
    public void classBeforeAppendIsInvisible() throws Exception {
        Path work = Files.createTempDirectory("launcher-loader-");
        URL url = this.probeJar(work).toUri().toURL();

        try (LauncherClassLoader loader = new LauncherClassLoader(
                new URL[0], LauncherClassLoaderTest.class.getClassLoader())) {
            boolean visible;
            try {
                Class.forName("probe.Probe", true, loader);
                visible = true;
            } catch (ClassNotFoundException ex) {
                visible = false;
            }
            Assert.assertFalse(visible);

            Assert.assertTrue(loader.append(url));
            Assert.assertNotNull(Class.forName("probe.Probe", true, loader));
        }
    }

    /**
     * 现场编译一个探针类并打成 jar。
     *
     * @param work 工作目录
     * @return jar 文件
     */
    private Path probeJar(Path work) throws Exception {
        Path source = work.resolve("src/probe");
        Files.createDirectories(source);
        Path javaFile = source.resolve("Probe.java");
        Files.writeString(javaFile,
                "package probe; public class Probe { public static String ping(){ return \"pong\"; } }",
                StandardCharsets.UTF_8);
        Path classes = work.resolve("classes");
        Files.createDirectories(classes);
        JavaCompiler compiler = ToolProvider.getSystemJavaCompiler();
        Assert.assertNotNull("需要 JDK 才能编译探针类", compiler);
        int status = compiler.run(null, null, null, "-d", classes.toString(), javaFile.toString());
        Assert.assertEquals(0, status);

        Path jar = work.resolve("probe.jar");
        try (JarOutputStream output = new JarOutputStream(Files.newOutputStream(jar))) {
            output.putNextEntry(new JarEntry("probe/Probe.class"));
            output.write(Files.readAllBytes(classes.resolve("probe/Probe.class")));
            output.closeEntry();
        }
        return jar;
    }
}
