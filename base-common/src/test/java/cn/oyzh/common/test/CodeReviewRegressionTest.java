package cn.oyzh.common.test;

import cn.oyzh.common.Const;
import cn.oyzh.common.date.DateHelper;
import cn.oyzh.common.file.PropertiesFile;
import cn.oyzh.common.util.ArrayUtil;
import cn.oyzh.common.util.ClassUtil;
import cn.oyzh.common.util.CollectionUtil;
import cn.oyzh.common.util.Competitor;
import cn.oyzh.common.util.IOUtil;
import cn.oyzh.common.util.NumberUtil;
import cn.oyzh.common.util.Pool;
import cn.oyzh.common.util.ReflectUtil;
import cn.oyzh.common.util.StringUtil;
import cn.oyzh.common.util.TextUtil;
import cn.oyzh.common.util.ThreadAffineCloseable;
import org.junit.Test;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.lang.reflect.Field;
import java.text.SimpleDateFormat;
import java.lang.reflect.Method;
import java.net.URL;
import java.net.URLClassLoader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.AbstractList;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.UUID;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.Executor;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicReference;
import java.util.jar.JarEntry;
import java.util.jar.JarOutputStream;

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

/**
 * 代码审查修复项的回归测试。
 *
 * @author oyzh
 * @since 2026-12-07
 */
public class CodeReviewRegressionTest {

    @Test
    public void collectionIndexOfSupportsFirstElement() {
        assertEquals("a", CollectionUtil.indexOf(List.of("a", "b"), 0));
        assertEquals("b", CollectionUtil.indexOf(List.of("a", "b"), 1));
        assertEquals(null, CollectionUtil.indexOf(List.of("a", "b"), -1));
    }

    @Test
    public void collectionSplitRejectsNonPositiveLimit() {
        try {
            CollectionUtil.split(List.of("a", "b"), 0);
            fail("limit=0 should be rejected instead of looping forever");
        } catch (IllegalArgumentException expected) {
            // expected
        }
        assertEquals(2, CollectionUtil.split(List.of("a", "b", "c"), 2).size());
    }

    @Test
    public void removeRandomRemovesByIndex() {
        TrackingList list = new TrackingList("a", "b", "c");
        assertEquals(3, list.size());
        String removed = CollectionUtil.removeRandom(list);
        assertNotNull(removed);
        assertEquals(2, list.size());
        assertFalse("remove(Object) removes the first equal element, not the random index", list.removedByObject);
    }

    @Test
    public void arrayUtilsHandleNullsAndMultiCharSeparator() {
        assertNull(ArrayUtil.indexOf(null, 0));
        assertTrue(ArrayUtil.contains(new String[]{null, "a"}, "a"));
        assertEquals("a, b", ArrayUtil.join(new String[]{"a", "b"}, ", "));
        assertEquals("", ArrayUtil.join(new String[0], ","));
    }

    @Test
    public void stringUtilsHandleReviewedEdgeCases() {
        StringBuilder builder = new StringBuilder("abc;;");
        StringUtil.deleteLast(builder, ";;");
        assertEquals("abc", builder.toString());
        StringUtil.deleteLast(new StringBuilder());
        assertTrue(StringUtil.startWith("HELLO", "HEL"));
        assertFalse(StringUtil.startWith("HELLO", "hel"));
        assertEquals("", StringUtil.join(",", List.of()));
        assertEquals("a, b", StringUtil.join(", ", Arrays.asList("a", "b")));
        assertEquals(0, StringUtil.count("abc", ""));
        assertEquals(1.0, StringUtil.similarity("", ""), 0.0);
        assertEquals(null, StringUtil.replaceNTimes(null, "a", "b", 1));
    }

    @Test
    public void ioUtilReadsAndWritesFiles() throws Exception {
        Path file = Files.createTempFile("review-io-", ".bin");
        try {
            byte[] expected = "hello".getBytes(StandardCharsets.UTF_8);
            IOUtil.saveToFile(new ByteArrayInputStream(expected), file.toString());
            assertArrayEquals(expected, IOUtil.readBytes(file.toString()));
        } finally {
            Files.deleteIfExists(file);
        }
    }

    @Test
    public void propertiesFileReportsMissingResource() {
        try {
            new PropertiesFile("missing-" + UUID.randomUUID() + ".properties");
            fail("missing resource should throw IOException");
        } catch (IOException expected) {
            assertTrue(expected.getMessage().contains("resource not found"));
        }
    }

    @Test
    public void classUtilHandlesInterfaces() {
        assertNotNull(ClassUtil.getInterfaces(Runnable.class));
        assertTrue(ClassUtil.getInterfaces(java.io.Serializable.class).isEmpty());
        assertFalse(ClassUtil.getInterfaces(ArrayList.class).isEmpty());
    }

    @Test
    public void reflectUtilPrefersSubclassMembers() throws Exception {
        Field field = ReflectUtil.getField2(Child.class, "name");
        assertEquals("child", field.get(new Child()));
        Method method = ReflectUtil.getMethod(Child.class, "hello", true, true);
        assertEquals(Child.class, method.getDeclaringClass());
    }

    @Test
    public void competitorDoesNotExceedMaxUnderConcurrency() throws Exception {
        Competitor competitor = new Competitor(1);
        Object held = new Object();
        assertTrue(competitor.tryLock(held));
        CountDownLatch start = new CountDownLatch(1);
        Runnable task = () -> {
            try {
                start.await();
                competitor.tryLock(new Object());
            } catch (InterruptedException ex) {
                Thread.currentThread().interrupt();
            }
        };
        Thread t1 = new Thread(task);
        Thread t2 = new Thread(task);
        t1.start();
        t2.start();
        start.countDown();
        Thread.sleep(50);
        assertTrue(competitor.release(held));
        t1.join(500);
        t2.join(500);
        if (t1.isAlive()) {
            t1.interrupt();
        }
        if (t2.isAlive()) {
            t2.interrupt();
        }
        @SuppressWarnings("unchecked")
        List<Object> locked = (List<Object>) ReflectUtil.getFieldValue(competitor, "list");
        assertTrue("max concurrent locks exceeded: " + locked.size(), locked.size() <= 1);
        for (Object obj : new ArrayList<>(locked)) {
            competitor.release(obj);
        }
    }

    @Test
    public void poolAllowsReturnWhileBorrowIsWaiting() throws Exception {
        Pool<String> pool = new Pool<>(0, 1) {
            @Override
            protected String newObject() {
                return null;
            }
        };
        pool.setWaitingBorrow(true);
        AtomicReference<String> borrowed = new AtomicReference<>();
        Thread thread = new Thread(() -> borrowed.set(pool.borrowObject()));
        thread.start();
        Thread.sleep(50);
        pool.returnObject("obj");
        thread.join(1000);
        if (thread.isAlive()) {
            thread.interrupt();
            fail("borrowObject held the lock and blocked returnObject");
        }
        assertEquals("obj", borrowed.get());
    }

    @Test
    public void textUtilDetectsBinaryContent() {
        assertTrue(TextUtil.isBinaryStr("a\u0000b"));
        assertFalse(TextUtil.isBinaryStr("abc+"));
        assertFalse(TextUtil.isBinaryStr("hello\nworld"));
    }

    @Test
    public void sharedDateFormatsAreThreadSafe() throws Exception {
        long[] timestamps = {0L, 1000L, 123456789L, 1700000000000L};
        String[] expected = new String[timestamps.length];
        for (int i = 0; i < timestamps.length; i++) {
            expected[i] = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss.SSS").format(new Date(timestamps[i]));
        }
        ExecutorService pool = Executors.newFixedThreadPool(8);
        CountDownLatch start = new CountDownLatch(1);
        List<Future<Boolean>> futures = new ArrayList<>();
        for (int thread = 0; thread < 8; thread++) {
            futures.add(pool.submit(() -> {
                start.await();
                for (int round = 0; round < 100; round++) {
                    int index = round % timestamps.length;
                    if (!expected[index].equals(Const.DATE_TIME_FORMAT.format(new Date(timestamps[index])))) {
                        return false;
                    }
                    if (!expected[index].equals(DateHelper.formatDateTime(new Date(timestamps[index])))) {
                        return false;
                    }
                }
                return true;
            }));
        }
        start.countDown();
        try {
            for (Future<Boolean> future : futures) {
                assertTrue("shared date format produced wrong value under concurrency", future.get(10, TimeUnit.SECONDS));
            }
        } finally {
            pool.shutdownNow();
        }
    }

    @Test
    public void detectTypeDecodesBytesDeterministically() throws Exception {
        byte[] utf8 = "{\"a\":1}".getBytes(StandardCharsets.UTF_8);
        byte[] bomJson = new byte[utf8.length + 3];
        bomJson[0] = (byte) 0xEF;
        bomJson[1] = (byte) 0xBB;
        bomJson[2] = (byte) 0xBF;
        System.arraycopy(utf8, 0, bomJson, 3, utf8.length);
        assertEquals(1, TextUtil.detectType(bomJson));
        assertEquals(5, TextUtil.detectType("中文abc".getBytes("GB18030")));
        assertEquals(2, TextUtil.detectType(new byte[]{0, 1, 2}));
    }

    @Test
    public void checkBoundUsesClosedIntervals() {
        assertTrue(NumberUtil.checkBound(0, 0, 0, 10));
        assertTrue(NumberUtil.checkBound(5, 10, 5, 10));
        assertTrue(NumberUtil.checkBound(5, 10, 10, 15));
        assertTrue(NumberUtil.checkBound(0, 10, 0, 5));
        assertTrue(NumberUtil.checkBound(10, 5, 15, 10));
        assertFalse(NumberUtil.checkBound(0, 4, 5, 10));
        assertFalse(NumberUtil.checkBound(11, 15, 5, 10));
        assertTrue(NumberUtil.checkBound(5, 5, 5, 5));
    }

    @Test
    public void constDateFormatsMatchTheirNames() {
        assertTrue(Const.DATE_FORMAT.format(new Date(0L)).matches("\\d{4}-\\d{2}-\\d{2}"));
        assertTrue(Const.DATE_TIME_FORMAT.format(new Date(0L)).matches("\\d{4}-\\d{2}-\\d{2} \\d{2}:\\d{2}:\\d{2}\\.\\d{3}"));
        assertTrue(Const.TIME_FORMAT.format(new Date(0L)).matches("\\d{2}:\\d{2}:\\d{2}\\.\\d{3}"));
    }

    @Test
    public void stringCaseConversionIgnoresDefaultLocale() {
        Locale previous = Locale.getDefault();
        try {
            Locale.setDefault(Locale.forLanguageTag("tr-TR"));
            assertEquals("ISTANBUL", StringUtil.toUpperCase("istanbul"));
            assertEquals("istanbul", StringUtil.toLowerCase("ISTANBUL"));
            assertEquals("I", StringUtil.upperFirst("i"));
            assertEquals("i", StringUtil.lowerFirst("I"));
            assertTrue(StringUtil.startWithIgnoreCase("Istanbul", "istanbul"));
        } finally {
            Locale.setDefault(previous);
        }
    }

    @Test
    public void scanClassesClosesPrivateJarHandle() throws Exception {
        Path jar = Files.createTempFile("review-scan-", ".jar");
        String entryName = "cn/oyzh/common/test/CodeReviewRegressionTest$JarScanFixture.class";
        byte[] classBytes;
        try (InputStream stream = getClass().getClassLoader().getResourceAsStream(entryName)) {
            assertNotNull(stream);
            classBytes = stream.readAllBytes();
        }
        String directoryEntry = "cn/oyzh/common/test/";
        try (JarOutputStream output = new JarOutputStream(Files.newOutputStream(jar))) {
            output.putNextEntry(new JarEntry(directoryEntry));
            output.closeEntry();
            output.putNextEntry(new JarEntry(entryName));
            output.write(classBytes);
            output.closeEntry();
        }
        URLClassLoader loader = new URLClassLoader(new URL[]{jar.toUri().toURL()}, ClassLoader.getPlatformClassLoader());
        ClassLoader previous = Thread.currentThread().getContextClassLoader();
        try {
            Thread.currentThread().setContextClassLoader(loader);
            List<Class<?>> found = ClassUtil.scanClasses("cn.oyzh.common.test", clazz -> clazz == JarScanFixture.class);
            assertTrue("jar branch should scan the fixture", found.size() == 1);
            assertNotNull("closing the private JarFile must not break the URLClassLoader", loader.loadClass(JarScanFixture.class.getName()));
        } finally {
            Thread.currentThread().setContextClassLoader(previous);
            loader.close();
            Files.deleteIfExists(jar);
        }
    }

    @Test
    public void closeAsyncUsesDeclaredExecutorForThreadAffineResource() throws Exception {
        // 线程绑定资源：必须投递到声明的执行器，而非虚拟线程
        ExecutorService executor = Executors.newSingleThreadExecutor();
        CountDownLatch latch = new CountDownLatch(1);
        AtomicReference<Thread> closeThread = new AtomicReference<>();
        try {
            IOUtil.closeAsync(new ThreadAffineCloseable() {
                @Override
                public Executor closeExecutor() {
                    return executor;
                }

                @Override
                public void close() {
                    closeThread.set(Thread.currentThread());
                    latch.countDown();
                }
            });
            assertTrue("thread-affine resource should be closed", latch.await(3, TimeUnit.SECONDS));
            assertEquals("close must run on the declared executor", executor.submit(() -> Thread.currentThread()).get(), closeThread.get());
        } finally {
            executor.shutdownNow();
        }
    }

    @Test
    public void closeAsyncFallsBackToSyncWhenExecutorRejects() throws Exception {
        // 执行器已关闭而拒绝任务：同步兜底，保证资源不泄漏
        ExecutorService executor = Executors.newSingleThreadExecutor();
        executor.shutdownNow();
        CountDownLatch latch = new CountDownLatch(1);
        IOUtil.closeAsync(new ThreadAffineCloseable() {
            @Override
            public Executor closeExecutor() {
                return executor;
            }

            @Override
            public void close() {
                latch.countDown();
            }
        });
        assertTrue("rejected task must fall back to synchronous close", latch.await(3, TimeUnit.SECONDS));
    }

    @Test
    public void closeAsyncKeepsVirtualThreadForPlainResource() throws Exception {
        // 普通资源维持虚拟线程异步关闭，不阻塞调用方
        CountDownLatch latch = new CountDownLatch(1);
        AtomicReference<Thread> closeThread = new AtomicReference<>();
        IOUtil.closeAsync((AutoCloseable) () -> {
            closeThread.set(Thread.currentThread());
            latch.countDown();
        });
        assertTrue("plain resource should be closed", latch.await(3, TimeUnit.SECONDS));
        assertTrue("plain resource should use a virtual thread", closeThread.get().isVirtual());
    }

    /**
     * 供 jar 扫描测试使用的类，编译后的字节会写入临时 jar。
     */
    private static class JarScanFixture {
    }

    private static class Parent {

        private String name = "parent";

        public void hello() {
        }
    }

    private static class Child extends Parent {

        private String name = "child";

        @Override
        public void hello() {
        }
    }

    /**
     * 用于区分按索引删除与按对象删除的列表。
     */
    private static class TrackingList extends AbstractList<String> {

        private final List<String> delegate = new ArrayList<>();

        private boolean removedByObject;

        TrackingList(String... values) {
            this.delegate.addAll(Arrays.asList(values));
        }

        @Override
        public String get(int index) {
            return this.delegate.get(index);
        }

        @Override
        public int size() {
            return this.delegate.size();
        }

        @Override
        public boolean remove(Object o) {
            this.removedByObject = true;
            return this.delegate.remove(o);
        }

        @Override
        public String remove(int index) {
            return this.delegate.remove(index);
        }
    }
}
