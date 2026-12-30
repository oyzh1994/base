package cn.oyzh.common.system;

import cn.oyzh.common.log.JulLog;
import cn.oyzh.common.thread.ExecutorUtil;
import cn.oyzh.common.thread.TaskManager;
import cn.oyzh.common.thread.ThreadUtil;
import cn.oyzh.common.util.JarUtil;
import cn.oyzh.common.util.NumberUtil;
import cn.oyzh.common.util.StringUtil;

import java.io.File;
import java.io.IOException;
import java.lang.management.ClassLoadingMXBean;
import java.lang.management.ManagementFactory;
import java.lang.management.MemoryMXBean;
import java.lang.management.MemoryUsage;
import java.util.Properties;
import java.util.concurrent.Future;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * 系统信息与 JVM 运行时工具类，提供内存、GC、类加载及常用系统属性、环境变量的访问。
 *
 * @author oyzh
 * @since 2024-10-18
 */
public class SystemUtil {
    /**
     * 私有构造，禁止实例化
     */
    private SystemUtil() {
    }

    /**
     * 移除可选属性
     */
    @Deprecated
    public static void removeOptionalProperties() {
        Properties properties = System.getProperties();
        properties.remove("java.vendor");
        properties.remove("user.script");
        properties.remove("user.variant");
        properties.remove("java.vm.vendor");
        properties.remove("java.vendor.url");
        properties.remove("sun.os.patch.level");
        properties.remove("jansi.passthrough");
        properties.remove("java.vendor.url.bug");
        properties.remove("java.vm.specification.name");
        properties.remove("debugger.agent.enable.coroutines");
    }

    /**
     * 内存 MXBean 缓存
     */
    private static MemoryMXBean memoryMXBean;

    /**
     * 获取内存 MXBean
     *
     * @return 内存 MXBean
     */
    private static MemoryMXBean getMemoryMXBean() {
        if (memoryMXBean == null) {
            memoryMXBean = ManagementFactory.getMemoryMXBean();
        }
        return memoryMXBean;
    }

    /**
     * 类加载 MXBean 缓存
     */
    private static ClassLoadingMXBean classLoadingMXBean;

    /**
     * 获取类加载 MXBean
     *
     * @return 类加载 MXBean
     */
    private static ClassLoadingMXBean getClassLoadingMXBean() {
        if (classLoadingMXBean == null) {
            classLoadingMXBean = ManagementFactory.getClassLoadingMXBean();
        }
        return classLoadingMXBean;
    }

    /**
     * 执行gc
     */
    public static void gc() {
        try {
            // 获取 MXBean 实例
            MemoryMXBean memoryMXBean = getMemoryMXBean();
            // OperatingSystemMXBean systemMXBean = ManagementFactory.getPlatformMXBean(OperatingSystemMXBean.class);
            MemoryUsage heapMemoryUsage = memoryMXBean.getHeapMemoryUsage();
            MemoryUsage nonHeapMemoryUsage = memoryMXBean.getNonHeapMemoryUsage();

            // double l1 = systemMXBean.getCommittedVirtualMemorySize();
            double l2 = heapMemoryUsage.getCommitted() + nonHeapMemoryUsage.getCommitted();
            // double l3 = Runtime.getRuntime().totalMemory() - Runtime.getRuntime().freeMemory();

            // gc之前
            double usedMemory = l2;
            // double usedMemory = (l1 + l2 + l3) / 2.7;
            double m1 = NumberUtil.scale(usedMemory / 1024 / 1024, 2);
            ClassLoadingMXBean classLoadingMXBean = getClassLoadingMXBean();
            long currentLoaded = classLoadingMXBean.getLoadedClassCount();
            long totalLoaded = classLoadingMXBean.getTotalLoadedClassCount();
            long unloaded = classLoadingMXBean.getUnloadedClassCount();
            JulLog.info("Estimated memory usage before GC: {} MB, total/loaded/unloaded classes: {}/{}/{}", m1, totalLoaded, currentLoaded, unloaded);
            memoryMXBean.gc();

            // gc之后
            // l1 = systemMXBean.getCommittedVirtualMemorySize();
            l2 = heapMemoryUsage.getCommitted() + nonHeapMemoryUsage.getCommitted();
            // l3 = Runtime.getRuntime().totalMemory() - Runtime.getRuntime().freeMemory();
            usedMemory = l2;
            // usedMemory = (l1 + l2 + l3) / 2.7;
            m1 = NumberUtil.scale(usedMemory / 1024 / 1024, 2);
            currentLoaded = classLoadingMXBean.getLoadedClassCount();
            totalLoaded = classLoadingMXBean.getTotalLoadedClassCount();
            unloaded = classLoadingMXBean.getUnloadedClassCount();
            JulLog.info("Estimated memory usage after GC: {} MB, total/loaded/unloaded classes: {}/{}/{}", m1, totalLoaded, currentLoaded, unloaded);
        } catch (Exception ex) {
            JulLog.error("Exception caught", ex);
        }
    }

    /**
     * 定期gc
     *
     * @param interval 间隔，单位毫秒
     */
    public static void gcInterval(int interval) {
        JulLog.debug("gc interval in {}ms", interval);
        // TaskManager.cancelInterval("gc:task");
        // TaskManager.startInterval("gc:task", SystemUtil::gc, interval);
        TaskManager.startInterval(SystemUtil::gc, interval);
    }

    /**
     * 内存裁剪不可用闩锁（一旦判定不可用，后续所有手动/定时调用直接短路，绝不再触碰原生接口）
     */
    private static final AtomicBoolean TRIM_WORKING_SET_DISABLED = new AtomicBoolean(false);

    /**
     * 内存裁剪定期任务是否已注册
     */
    private static final AtomicBoolean TRIM_WORKING_SET_STARTED = new AtomicBoolean(false);

    /**
     * 内存裁剪定期任务句柄（不可用时主动取消，确保不再执行定期任务）
     */
    private static volatile Future<?> trimWorkingSetFuture;

    /**
     * 裁剪当前进程驻留内存页，用 CPU 与换页空间换取物理驻留内存下降。
     * Windows 裁剪进程工作集；Linux 有 swap 时通过 madvise(MADV_PAGEOUT) 换页回收；
     * macOS 通过 mach_vm_region + madvise(MADV_DONTNEED) 将页面移出活跃工作集（XNU 仅失活不丢弃数据）。
     * 方案不可用时打印警告日志并永久停用，不影响程序正常启动与处理。
     *
     * @return 是否成功触发裁剪
     */
    public static boolean trimWorkingSet() {
        if (TRIM_WORKING_SET_DISABLED.get() || (!OSUtil.isWindows() && !OSUtil.isLinux() && !OSUtil.isMacOS())) {
            return false;
        }
        try {
            if (OSUtil.isLinux()) {
                return LinuxMemoryNative.trimWorkingSet();
            }
            if (OSUtil.isMacOS()) {
                boolean result = MacMemoryNative.trimWorkingSet();
                if (!result) {
                    disableTrimWorkingSet("macOS page deactivation reported failure or unsupported");
                }
                return result;
            }
            return WinMemoryNative.trimWorkingSet();
        } catch (Throwable throwable) {
            disableTrimWorkingSet(throwable.getClass().getSimpleName() + ": " + throwable.getMessage());
            return false;
        }
    }

    /**
     * 定期裁剪驻留内存页（Windows、Linux、macOS 生效，其余系统不注册任务；macOS 首次确认方案不可用后立即取消定时任务）
     *
     * @param interval 间隔，单位毫秒
     * @param delay    首次延迟，单位毫秒
     */
    public static void trimWorkingSetInterval(int interval, int delay) {
        if (TRIM_WORKING_SET_DISABLED.get() || (!OSUtil.isWindows() && !OSUtil.isLinux() && !OSUtil.isMacOS())) {
            return;
        }
        if (TRIM_WORKING_SET_STARTED.compareAndSet(false, true)) {
            try {
                JulLog.debug("trim working set interval in {}ms, delay {}ms", interval, delay);
                trimWorkingSetFuture = TaskManager.startInterval(SystemUtil::trimWorkingSet, interval, delay);
                if (TRIM_WORKING_SET_DISABLED.get() && trimWorkingSetFuture != null) {
                    ExecutorUtil.cancel(trimWorkingSetFuture);
                    trimWorkingSetFuture = null;
                }
            } catch (Throwable throwable) {
                disableTrimWorkingSet(throwable.getClass().getSimpleName() + ": " + throwable.getMessage());
            }
        }
    }

    /**
     * 标记内存裁剪方案不可用：打印一次英文警告日志、取消定期任务 Future 并置永久停用闩锁。
     *
     * @param reason 不可用原因（英文）
     */
    private static void disableTrimWorkingSet(String reason) {
        if (TRIM_WORKING_SET_DISABLED.compareAndSet(false, true)) {
            JulLog.warn("Trim working set is unavailable, disabled and periodic task cancelled: {}", reason);
        }
        Future<?> future = trimWorkingSetFuture;
        if (future != null) {
            ExecutorUtil.cancel(future);
            trimWorkingSetFuture = null;
        }
    }

    /**
     * gc标志位
     */
    private static final AtomicBoolean GC_FLAG = new AtomicBoolean(false);

    /**
     * 延迟gc
     */
    public static void gcLater() {
        ThreadUtil.start(() -> {
            if (GC_FLAG.get()) {
                return;
            }
            try {
                GC_FLAG.set(true);
                SystemUtil.gc();
            } finally {
                GC_FLAG.set(false);
            }
        });
    }

    /**
     * 获取已用内存，单位mb
     *
     * @return 已用内存
     */
    public static double getUsedMemory() {
        MemoryMXBean mxBean = getMemoryMXBean();
        MemoryUsage heapMemoryUsage = mxBean.getHeapMemoryUsage();
        MemoryUsage nonHeapMemoryUsage = mxBean.getNonHeapMemoryUsage();
        long usedMemory = heapMemoryUsage.getUsed() + nonHeapMemoryUsage.getUsed();
        return usedMemory / 1024.0 / 1024;
    }

    /**
     * 获取临时目录
     *
     * @return 临时目录
     */
    public static String tmpdir() {
        String dir = System.getProperty("java.io.tmpdir");
        // windows短名
        if (OSUtil.isWindows()) {
            try {
                return new File(dir).getCanonicalPath();
            } catch (Exception ex) {
                JulLog.error("Exception caught", ex);
            }
        }
        return dir;
    }

    /**
     * 获取用户目录
     *
     * @return 用户目录
     */
    public static String userHome() {
        return System.getProperty("user.home");
    }

    /**
     * 获取java目录
     *
     * @return 结果
     */
    public static String javaHome() {
        return System.getProperty("java.home");
    }

    /**
     * 获取用户目录
     *
     * @return 用户目录
     */
    public static String userDir() {
        return System.getProperty("user.dir");
    }

    /**
     * 打开系统目录
     *
     * @param path 目录路径
     */
    public static void openFolderViaCommand(String path) {
        ProcessBuilder builder = new ProcessBuilder();
        try {
            if (OSUtil.isWindows()) {
                // Windows：使用 explorer 打开目录
                builder.command("explorer", path);
            } else if (OSUtil.isMacOS()) {
                // macOS：使用 open 命令
                builder.command("open", path);
            } else if (OSUtil.isLinux()) {
                // Linux/Unix：使用 xdg-open
                builder.command("xdg-open", path);
            }
            builder.start();
        } catch (IOException ex) {
            JulLog.error("Exception caught", ex);
        }
    }

    /**
     * 判断是否在发布环境
     *
     * @return 结果
     */
    public static boolean isCIEnv() {
        return "true".equalsIgnoreCase(System.getenv("CI"))
                || System.getenv("GITHUB_ACTIONS") != null;
    }

    /**
     * 获取mvn home目录
     *
     * @return 结果
     */
    public static String mvnHomeEnv() {
        String mvnHome = System.getenv("MAVEN_HOME");
        if (StringUtil.isBlank(mvnHome)) {
            mvnHome = System.getenv("M2_HOME");
        }
        return mvnHome;
    }

    /**
     * 获取jdk版本
     *
     * @return 结果
     */
    public static String getJdkVersion() {
        Runtime.Version version = Runtime.version();
        if (version.update() == 0) {
            return version.feature() + "";
        }
        return version.feature() + "." + version.interim() + "." + version.update();
    }

    /**
     * 是否运行在生产中的缓存结果
     */
    private static Boolean isProd;

    /**
     * 判断是否生产环境
     *
     * @return 结果
     */
    public static boolean isProd() {
        if (isProd == null) {
            synchronized (SystemUtil.class) {
                Env env = Env.current();
                if (env == Env.PROD) {
                    isProd = true;
                } else if (env == Env.DEV) {
                    isProd = false;
                }
                if (isProd == null) {
                    // 1. 有 IDE 或构建工具特征
                    String classPath = System.getProperty("java.class.path");
                    if (classPath != null && (
                            classPath.contains("target/classes") ||
                                    classPath.contains("build/classes") ||
                                    classPath.contains("idea_rt.jar"))) {
                        isProd = false;
                    }
                }
                if (isProd == null) {
                    // 2. 常见 IDE 启动器
                    StackTraceElement[] st = Thread.currentThread().getStackTrace();
                    for (StackTraceElement e : st) {
                        String cn = e.getClassName();
                        if (cn.startsWith("com.intellij.") ||
                                cn.startsWith("org.eclipse.") ||
                                cn.startsWith("org.gradle.")) {
                            isProd = false;
                            break;
                        }
                    }
                }
                if (isProd == null) {
                    isProd = JarUtil.isInJar();
                }
            }
        }
        return isProd;
    }
}
