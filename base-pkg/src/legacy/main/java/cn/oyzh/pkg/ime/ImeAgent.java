// [DISABLED 2026-12-10] Linux 中文输入 javaagent 兜底方案已弃用。
// 现行方案：base-common 的 cn.oyzh.common.system.ImeEnv / ImeNative，
// 由应用启动类（EasyShellBootstrap）在 JavaFX 初始化前调用 ImeEnv.install()。
// 本文件全文注释保留，仅作历史记录，不参与编译与打包。
//
// package cn.oyzh.pkg.ime;
//
// import java.io.BufferedReader;
// import java.io.File;
// import java.io.FileReader;
// import java.io.IOException;
//
// /**
//  * Linux 中文输入修复 agent。
//  *
//  * <p>jpackage 的 {@code --java-options} 不能设置环境变量，而 JavaFX 的 GTK/ibus
//  * 模块在 native 层用 {@code getenv("IBUS_ADDRESS")} 读取 IBus 私有总线地址。
//  * 本 agent 在 JVM 启动早期（JavaFX 加载之前）补齐必要的环境变量，使
//  * app-image / deb / rpm / AppImage 都能输入中文。</p>
//  *
//  * <p>内存优化：正常桌面环境下 ibus 守护进程可见、IM 变量齐全，本类只用
//  * {@code java.io} 做轻量检查即返回，不加载 nio.file / stream / FFM，
//  * 额外内存约 6MB（javaagent 机制本身，无法避免）。只有在 PID 隔离等确实
//  * 需要写环境变量的场景才加载 FFM（{@link ImeNative}）调用 libc setenv。</p>
//  *
//  * @author oyzh
//  * @since 2026-12-10
//  */
// public final class ImeAgent {
//
//     private ImeAgent() {
//     }
//
//     /**
//      * Java agent 入口。
//      */
//     public static void premain(String args, java.lang.instrument.Instrumentation inst) {
//         install();
//     }
//
//     /**
//      * 动态 attach 入口。
//      */
//     public static void agentmain(String args, java.lang.instrument.Instrumentation inst) {
//         install();
//     }
//
//     private static boolean present(String value) {
//         return value != null && value.length() > 0;
//     }
//
//     /** XMODIFIERS 是否可用。{@code @im=none} 显式禁用输入法，必须视为未配置。 */
//     private static boolean xmodifiersReady(String value) {
//         if (!present(value)) {
//             return false;
//         }
//         return value.indexOf("@im=none") < 0;
//     }
//
//     /** IM 模块变量是否可用。{@code xim}/{@code none} 不是 ibus，需纠正为 ibus。 */
//     private static boolean imReady(String value) {
//         if (!present(value)) {
//             return false;
//         }
//         return !"xim".equals(value) && !"none".equals(value);
//     }
//
//     private static boolean debug() {
//         return "1".equals(System.getenv("EASYSHELL_IME_DEBUG"));
//     }
//
//     private static void log(String message) {
//         if (debug()) {
//             System.err.println("IME-AGENT: " + message);
//         }
//     }
//
//     private static void install() {
//         try {
//             String ibusAddress = System.getenv("IBUS_ADDRESS");
//             // GNOME 会话给双击启动的程序注入 XMODIFIERS=@im=none、GTK_IM_MODULE=xim，
//             // 属于"已设置但禁用输入法"，必须纠正而非仅看非空。
//             boolean xmodifiers = xmodifiersReady(System.getenv("XMODIFIERS"));
//             boolean gtkIm = imReady(System.getenv("GTK_IM_MODULE"));
//             boolean qtIm = imReady(System.getenv("QT_IM_MODULE"));
//             boolean clutterIm = imReady(System.getenv("CLUTTER_IM_MODULE"));
//
//             // 全部就绪：无需任何操作，直接返回（最轻路径）
//             if (present(ibusAddress) && xmodifiers && gtkIm && qtIm && clutterIm) {
//                 log("all IM env ready");
//                 return;
//             }
//
//             // 探测 IBus 地址文件（仅用 java.io，避免 nio.file/stream 的类加载开销）
//             BusInfo bus = findBus();
//             if (!present(ibusAddress) && bus != null && present(bus.address)) {
//                 // IBUS_ADDRESS 为空字符串时 libibus 会优先采用这个空值而不再读地址文件，
//                 // 即便 daemon PID 可见也会导致输入法失效，因此一律覆盖写入真实地址。
//                 ImeNative.setenv("IBUS_ADDRESS", bus.address, 1);
//                 log("setenv IBUS_ADDRESS");
//             }
//
//             if (!xmodifiers) {
//                 ImeNative.setenv("XMODIFIERS", "@im=ibus", 1);
//                 log("setenv XMODIFIERS");
//             }
//             if (!gtkIm) {
//                 ImeNative.setenv("GTK_IM_MODULE", "ibus", 1);
//                 log("setenv GTK_IM_MODULE");
//             }
//             if (!qtIm) {
//                 ImeNative.setenv("QT_IM_MODULE", "ibus", 1);
//                 log("setenv QT_IM_MODULE");
//             }
//             if (!clutterIm) {
//                 ImeNative.setenv("CLUTTER_IM_MODULE", "ibus", 1);
//                 log("setenv CLUTTER_IM_MODULE");
//             }
//         } catch (Throwable throwable) {
//             if (debug()) {
//                 throwable.printStackTrace();
//             }
//         }
//     }
//
//     /**
//      * 在 ~/.config/ibus/bus 下查找当前 DISPLAY 对应的地址文件。
//      */
//     private static BusInfo findBus() {
//         String display = System.getenv("DISPLAY");
//         if (display == null) {
//             return null;
//         }
//         int colon = display.indexOf(':');
//         if (colon < 0) {
//             return null;
//         }
//         String number = display.substring(colon + 1);
//         int dot = number.indexOf('.');
//         if (dot >= 0) {
//             number = number.substring(0, dot);
//         }
//         if (number.length() == 0) {
//             return null;
//         }
//
//         File dir = new File(System.getProperty("user.home"), ".config/ibus/bus");
//         File[] files = dir.listFiles();
//         if (files == null) {
//             return null;
//         }
//         String exact = "-unix-" + number;
//         // 优先精确匹配当前 DISPLAY 的 X11 地址文件
//         for (int i = 0; i < files.length; i++) {
//             if (files[i].getName().endsWith(exact)) {
//                 BusInfo info = readBus(files[i]);
//                 if (info != null && present(info.address)) {
//                     return info;
//                 }
//             }
//         }
//         // 其次 wayland 地址文件
//         for (int i = 0; i < files.length; i++) {
//             if (files[i].getName().indexOf("-unix-wayland-") >= 0) {
//                 BusInfo info = readBus(files[i]);
//                 if (info != null && present(info.address)) {
//                     return info;
//                 }
//             }
//         }
//         // 兜底：任意带地址的文件
//         for (int i = 0; i < files.length; i++) {
//             BusInfo info = readBus(files[i]);
//             if (info != null && present(info.address)) {
//                 return info;
//             }
//         }
//         return null;
//     }
//
//     private static BusInfo readBus(File file) {
//         BusInfo info = new BusInfo();
//         BufferedReader reader = null;
//         try {
//             reader = new BufferedReader(new FileReader(file));
//             String line;
//             while ((line = reader.readLine()) != null) {
//                 if (line.startsWith("IBUS_ADDRESS=")) {
//                     info.address = line.substring("IBUS_ADDRESS=".length()).trim();
//                 } else if (line.startsWith("IBUS_DAEMON_PID=")) {
//                     info.pid = line.substring("IBUS_DAEMON_PID=".length()).trim();
//                 }
//             }
//         } catch (IOException ignored) {
//             // 忽略不可读文件
//         } finally {
//             if (reader != null) {
//                 try {
//                     reader.close();
//                 } catch (IOException ignored) {
//                     // ignore
//                 }
//             }
//         }
//         return info;
//     }
//
//     private static final class BusInfo {
//         private String address;
//         private String pid;
//     }
// }
