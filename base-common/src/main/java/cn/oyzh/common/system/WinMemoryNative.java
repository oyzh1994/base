package cn.oyzh.common.system;

import java.lang.foreign.Arena;
import java.lang.foreign.FunctionDescriptor;
import java.lang.foreign.Linker;
import java.lang.foreign.MemorySegment;
import java.lang.foreign.SymbolLookup;
import java.lang.foreign.ValueLayout;
import java.lang.invoke.MethodHandle;

/**
 * Windows 进程内存原生调用工具。
 *
 * <p>单独成类是为了让 {@code java.lang.foreign} 与 kernel32 符号只在真正执行工作集裁剪时才解析，
 * 非 Windows 平台不会加载本类。</p>
 *
 * @author oyzh
 * @since 2026-12-30
 */
final class WinMemoryNative {

    private WinMemoryNative() {
    }

    /**
     * 调用 SetProcessWorkingSetSize(h, -1, -1) 裁剪当前进程工作集。
     *
     * @return 是否裁剪成功
     */
    static boolean trimWorkingSet() {
        try {
            MemorySegment processHandle = (MemorySegment) NativeHolder.GET_CURRENT_PROCESS.invokeExact();
            int ok = (int) NativeHolder.SET_WORKING_SET_SIZE.invokeExact(processHandle, -1L, -1L);
            return ok != 0;
        } catch (Throwable throwable) {
            throw new IllegalStateException("trim working set failed", throwable);
        }
    }

    /**
     * kernel32 符号与方法句柄懒加载持有者。
     */
    private static final class NativeHolder {
        private static final MethodHandle GET_CURRENT_PROCESS;
        private static final MethodHandle SET_WORKING_SET_SIZE;

        static {
            Linker linker = Linker.nativeLinker();
            SymbolLookup lookup = SymbolLookup.libraryLookup("kernel32.dll", Arena.global());
            MemorySegment procSymbol = lookup.find("GetCurrentProcess").orElseThrow();
            MemorySegment wsSymbol = lookup.find("SetProcessWorkingSetSize").orElseThrow();
            GET_CURRENT_PROCESS = linker.downcallHandle(procSymbol, FunctionDescriptor.of(ValueLayout.ADDRESS));
            SET_WORKING_SET_SIZE = linker.downcallHandle(wsSymbol, FunctionDescriptor.of(
                    ValueLayout.JAVA_INT, ValueLayout.ADDRESS, ValueLayout.JAVA_LONG, ValueLayout.JAVA_LONG));
        }
    }
}
