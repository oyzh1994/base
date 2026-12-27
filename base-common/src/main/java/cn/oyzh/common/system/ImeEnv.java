package cn.oyzh.common.system;

import cn.oyzh.common.log.JulLog;
import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.IOException;

/**
 * Linux JavaFX 中文输入环境修复。
 *
 * <p>JavaFX 的 GTK 输入法模块在 native 层读取 {@code IBUS_ADDRESS}、{@code XMODIFIERS}
 * 等环境变量。jpackage 的 {@code --java-options} 无法设置环境变量，而在独立 PID
 * namespace 中 libibus 又会因看不到 {@code IBUS_DAEMON_PID} 而丢弃地址文件里的地址，
 * 结果输入框只能收到拼音字母。本类在 JavaFX toolkit 启动前直接调用 libc setenv 补齐环境。</p>
 *
 * <p>典型用法：在程序主入口最早期（JavaFX 初始化之前）调用 {@link #install()}。</p>
 *
 * @author oyzh
 * @since 2026-12-10
 */
public final class ImeEnv {

    private ImeEnv() {
    }

    /**
     * 在 JavaFX 启动前补齐 Linux 输入法环境变量。非 Linux 环境直接返回。
     */
    public static void install() {
        try {
            if (!OSUtil.isLinux()) {
                return;
            }
            String display = System.getenv("DISPLAY");
            if (!present(display)) {
                return;
            }

            String ibusAddress = System.getenv("IBUS_ADDRESS");
            // 不能只看非空：GNOME 会话给双击启动的程序注入 XMODIFIERS=@im=none、
            // GTK_IM_MODULE=xim，这些都是"已设置但禁用输入法"的值，必须纠正。
            String xmodifiersValue = System.getenv("XMODIFIERS");
            String gtkImValue = System.getenv("GTK_IM_MODULE");
            String qtImValue = System.getenv("QT_IM_MODULE");
            String clutterImValue = System.getenv("CLUTTER_IM_MODULE");
            boolean xmodifiers = xmodifiersReady(xmodifiersValue);
            boolean gtkIm = imReady(gtkImValue);
            boolean qtIm = imReady(qtImValue);
            boolean clutterIm = imReady(clutterImValue);

            if (present(ibusAddress) && xmodifiers && gtkIm && qtIm && clutterIm) {
                log("all IM env ready");
                return;
            }

            BusInfo bus = findBus(display);
            if (!present(ibusAddress) && bus != null && present(bus.address)) {
                // 即使 ibus-daemon PID 可见，只要 IBUS_ADDRESS 是空字符串，
                // libibus 也会优先采用这个空值而不再读地址文件，导致输入法失效。
                // 因此空地址一律用 bus 文件里的真实值覆盖写入（覆盖写，overwrite=1）。
                ImeNative.setenv("IBUS_ADDRESS", bus.address, 1);
                log("setenv IBUS_ADDRESS");
            }

            if (!xmodifiers) {
                ImeNative.setenv("XMODIFIERS", "@im=ibus", 1);
                log("setenv XMODIFIERS");
            }
            if (!gtkIm) {
                ImeNative.setenv("GTK_IM_MODULE", "ibus", 1);
                log("setenv GTK_IM_MODULE");
            }
            if (!qtIm) {
                ImeNative.setenv("QT_IM_MODULE", "ibus", 1);
                log("setenv QT_IM_MODULE");
            }
            if (!clutterIm) {
                ImeNative.setenv("CLUTTER_IM_MODULE", "ibus", 1);
                log("setenv CLUTTER_IM_MODULE");
            }
        } catch (Throwable throwable) {
            if (debug()) {
                JulLog.error("Exception caught", throwable);
            }
        }
    }

    /** 调试开关：环境变量 EASYSHELL_IME_DEBUG=1 时打印注入日志。 */
    private static final String DEBUG_ENV = "EASYSHELL_IME_DEBUG";

    private static boolean present(String value) {
        return value != null && value.length() > 0;
    }

    /**
     * XMODIFIERS 是否可用。{@code @im=none} 会显式禁用输入法，必须视为未配置。
     */
    private static boolean xmodifiersReady(String value) {
        if (!present(value)) {
            return false;
        }
        return value.indexOf("@im=none") < 0;
    }

    /**
     * IM 模块变量是否可用。{@code xim}/{@code none} 不是 ibus，需纠正为 ibus。
     */
    private static boolean imReady(String value) {
        if (!present(value)) {
            return false;
        }
        return !"xim".equals(value) && !"none".equals(value);
    }

    private static boolean debug() {
        return "1".equals(System.getenv(DEBUG_ENV));
    }

    private static void log(String message) {
        if (debug()) {
            JulLog.debug("IME-ENV: {}", message);
        }
    }

    private static BusInfo findBus(String display) {
        int colon = display.indexOf(':');
        if (colon < 0) {
            return null;
        }
        String number = display.substring(colon + 1);
        int dot = number.indexOf('.');
        if (dot >= 0) {
            number = number.substring(0, dot);
        }
        if (!present(number)) {
            return null;
        }

        File dir = new File(System.getProperty("user.home"), ".config/ibus/bus");
        File[] files = dir.listFiles();
        if (files == null) {
            return null;
        }
        String exact = "-unix-" + number;
        for (int i = 0; i < files.length; i++) {
            if (files[i].getName().endsWith(exact)) {
                BusInfo info = readBus(files[i]);
                if (info != null && present(info.address)) {
                    return info;
                }
            }
        }
        for (int i = 0; i < files.length; i++) {
            if (files[i].getName().indexOf("-unix-wayland-") >= 0) {
                BusInfo info = readBus(files[i]);
                if (info != null && present(info.address)) {
                    return info;
                }
            }
        }
        for (int i = 0; i < files.length; i++) {
            BusInfo info = readBus(files[i]);
            if (info != null && present(info.address)) {
                return info;
            }
        }
        return null;
    }

    private static BusInfo readBus(File file) {
        BusInfo info = new BusInfo();
        BufferedReader reader = null;
        try {
            reader = new BufferedReader(new FileReader(file));
            String line;
            while ((line = reader.readLine()) != null) {
                if (line.startsWith("IBUS_ADDRESS=")) {
                    info.address = line.substring("IBUS_ADDRESS=".length()).trim();
                } else if (line.startsWith("IBUS_DAEMON_PID=")) {
                    info.pid = line.substring("IBUS_DAEMON_PID=".length()).trim();
                }
            }
        } catch (IOException ignored) {
            // 忽略不可读文件
        } finally {
            if (reader != null) {
                try {
                    reader.close();
                } catch (IOException ignored) {
                    // ignore
                }
            }
        }
        return info;
    }

    private static final class BusInfo {
        private String address;
        private String pid;
    }
}
