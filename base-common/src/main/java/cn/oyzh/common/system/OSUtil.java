package cn.oyzh.common.system;

import cn.oyzh.common.util.StringUtil;

import java.util.Locale;

/**
 * 系统工具类
 *
 * @author oyzh
 * @since 2024-10-18
 */
public class OSUtil {
    /**
     * 私有构造，禁止实例化
     */
    private OSUtil() {
    }

    /**
     * 获取系统类型
     *
     * @return 系统类型
     */
    public static String getOSType() {
        return System.getProperty("os.name", "").toUpperCase(Locale.ROOT);
    }

    /** linux 判断结果缓存 */
    private static Boolean isLinux;

    /**
     * 是否linux
     *
     * @return 结果
     */
    public synchronized static boolean isLinux() {
        if (isLinux == null) {
            synchronized (OSUtil.class) {
                isLinux = getOSType().contains("LINUX");
            }
        }
        return isLinux;
    }

    /** windows 判断结果缓存 */
    private static Boolean isWindows;

    /**
     * 是否windows
     *
     * @return 结果
     */
    public static boolean isWindows() {
        if (isWindows == null) {
            synchronized (OSUtil.class) {
                isWindows = getOSType().contains("WINDOWS");
            }
        }
        return isWindows;
    }

    /** Windows NT 判断结果缓存 */
    private static Boolean isWindowsNT;

    /**
     * 是否Windows NT
     *
     * @return 结果
     */
    public static boolean isWindowsNT() {
        if (isWindowsNT == null) {
            synchronized (OSUtil.class) {
                isWindowsNT = getOSType().contains("WINDOWS NT");
            }
        }
        return isWindowsNT;
    }

    /** Windows 95/98 判断结果缓存 */
    private static Boolean isWindows95;

    /**
     * 是否Windows 95/98
     *
     * @return 结果
     */
    public static boolean isWindows95() {
        if (isWindows95 == null) {
            synchronized (OSUtil.class) {
                String osName = getOSType();
                isWindows95 = osName.contains("WINDOWS 95") || osName.contains("WINDOWS 98");
            }
        }
        return isWindows95;
    }

    /** OS/2 判断结果缓存 */
    private static Boolean isOS2;

    /**
     * 是否OS/2
     *
     * @return 结果
     */
    public static boolean isOS2() {
        if (isOS2 == null) {
            synchronized (OSUtil.class) {
                isOS2 = getOSType().contains("OS/2");
            }
        }
        return isOS2;
    }

    /** macos 判断结果缓存 */
    private static Boolean isMacos;

    /**
     * 是否macos
     *
     * @return 结果
     */
    public static boolean isMacOS() {
        if (isMacos == null) {
            synchronized (OSUtil.class) {
                isMacos = getOSType().contains("MAC");
            }
        }
        return isMacos;
    }

    /** macOS X 判断结果缓存 */
    private static Boolean isMacosX;

    /**
     * 是否macOS X
     *
     * @return 结果
     */
    public static boolean isMacOSX() {
        if (isMacosX == null) {
            synchronized (OSUtil.class) {
                isMacosX = getOSType().contains("MAC OS X");
            }
        }
        return isMacosX;
    }

    /** unix 判断结果缓存 */
    private static Boolean isUnix;

    /**
     * 是否unix系（Linux、macOS、FreeBSD、AIX、SunOS等）
     *
     * @return 结果
     */
    public static boolean isUnix() {
        if (isUnix == null) {
            synchronized (OSUtil.class) {
                String osName = getOSType();
                isUnix = !osName.contains("WINDOWS")
                        && !osName.contains("OS/2")
                        && !osName.contains("AIX");
            }
        }
        return isUnix;
    }

    /** aix 判断结果缓存 */
    private static Boolean isAix;

    /**
     * 是否aix系
     *
     * @return 结果
     */
    public static boolean isAix() {
        if (isAix == null) {
            synchronized (OSUtil.class) {
                String osName = getOSType();
                isAix = osName.contains("AIX");
            }
        }
        return isAix;
    }

    /** arm32 判断结果缓存 */
    private static Boolean isArm32;

    /**
     * 是否arm32架构
     *
     * @return 结果
     */
    public static boolean isArm32() {
        if (isArm32 == null) {
            synchronized (OSUtil.class) {
                // 获取系统架构
                String osArch = System.getProperty("os.arch");
                isArm32 = StringUtil.containsAnyIgnoreCase(osArch, "arm");
            }
        }
        return isArm32;
    }

    /** arm64 判断结果缓存 */
    private static Boolean isAarch64;

    /**
     * 是否arm64架构
     *
     * @return 结果
     */
    public static boolean isAarch64() {
        if (isAarch64 == null) {
            synchronized (OSUtil.class) {
                // 获取系统架构
                String osArch = System.getProperty("os.arch");
                isAarch64 = StringUtil.containsAnyIgnoreCase(osArch, "aarch64", "arm64");
            }
        }
        return isAarch64;
    }

    /** x64 判断结果缓存 */
    private static Boolean isX64;

    /**
     * 是否x64架构
     *
     * @return 结果
     */
    public static boolean isX64() {
        if (isX64 == null) {
            synchronized (OSUtil.class) {
                // 获取系统架构
                String osArch = System.getProperty("os.arch");
                isX64 = StringUtil.containsAnyIgnoreCase(osArch, "x86_64", "amd64");
            }
        }
        return isX64;
    }

    /** x86 判断结果缓存 */
    private static Boolean isX86;

    /**
     * 是否x86架构
     *
     * @return 结果
     */
    public static boolean isX86() {
        if (isX86 == null) {
            synchronized (OSUtil.class) {
                // 获取系统架构
                String osArch = System.getProperty("os.arch");
                isX86 = StringUtil.containsAnyIgnoreCase(osArch, "x86");
            }
        }
        return isX86;
    }

    /**
     * 获取平台架构名称
     *
     * @return 结果
     */
    public static String getArchName() {
        if (isAarch64()) {
            return "arm64";
        }
        if (isArm32()) {
            return "arm32";
        }
        if (isX64()) {
            return "x64";
        }
        if (isX86()) {
            return "x86";
        }
        return "unknown";
    }
}
