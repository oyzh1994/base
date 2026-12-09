// [DISABLED 2026-12-10] Linux 中文输入 javaagent 兜底方案已弃用。
// 现行方案：base-common 的 cn.oyzh.common.system.ImeEnv / ImeNative，
// 由应用启动类（EasyShellBootstrap）在 JavaFX 初始化前调用 ImeEnv.install()。
// 本文件全文注释保留，仅作历史记录，不参与编译与打包。
//
// package cn.oyzh.pkg.ime;
//
// import java.lang.foreign.Arena;
// import java.lang.foreign.FunctionDescriptor;
// import java.lang.foreign.Linker;
// import java.lang.foreign.MemorySegment;
// import java.lang.foreign.SymbolLookup;
// import java.lang.foreign.ValueLayout;
// import java.lang.invoke.MethodHandle;
//
// /**
//  * 通过 FFM 调用 libc setenv 的独立辅助类。
//  *
//  * <p>单独成类的目的是把 {@code java.lang.foreign} 的符号引用隔离在此，
//  * 避免 agent 主类因字节码校验被 JVM 提前解析 foreign 模块而加载约 13MB 内存。
//  * 只有真正需要写环境变量时，{@link ImeAgent} 才会反射加载本类。</p>
//  *
//  * @author oyzh
//  * @since 2026-12-10
//  */
// public final class ImeNative {
//
//     private ImeNative() {
//     }
//
//     /**
//      * 调用 libc {@code setenv(name, value, overwrite)}。
//      *
//      * @param name      变量名
//      * @param value     变量值
//      * @param overwrite 是否覆盖
//      */
//     public static void setenv(String name, String value, int overwrite) {
//         try {
//             Linker linker = Linker.nativeLinker();
//             SymbolLookup lookup = linker.defaultLookup();
//             MemorySegment symbol = lookup.find("setenv").orElseThrow();
//             MethodHandle handle = linker.downcallHandle(symbol, FunctionDescriptor.of(
//                     ValueLayout.JAVA_INT,
//                     ValueLayout.ADDRESS,
//                     ValueLayout.ADDRESS,
//                     ValueLayout.JAVA_INT));
//             try (Arena arena = Arena.ofConfined()) {
//                 handle.invoke(arena.allocateFrom(name), arena.allocateFrom(value), overwrite);
//             }
//         } catch (Throwable throwable) {
//             throw new IllegalStateException("setenv failed: " + name, throwable);
//         }
//     }
// }
