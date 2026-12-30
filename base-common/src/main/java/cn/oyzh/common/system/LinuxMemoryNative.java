package cn.oyzh.common.system;

import java.io.BufferedReader;
import java.lang.foreign.FunctionDescriptor;
import java.lang.foreign.Linker;
import java.lang.foreign.MemorySegment;
import java.lang.foreign.SymbolLookup;
import java.lang.foreign.ValueLayout;
import java.lang.invoke.MethodHandle;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;

/**
 * Linux 进程内存页换页原生工具。
 *
 * <p>单独成类是为了让 {@code java.lang.foreign} 与 libc madvise 只在真正执行内存页裁剪时才解析，
 * 非 Linux 平台不会加载本类。使用 {@code MADV_PAGEOUT} 而非 {@code MADV_DONTNEED}/{@code MADV_FREE}，
 * 前者只做正常内核换页回收（脏匿名页写入 swap、干净文件页退回 page cache），不会丢弃或清零页面数据，
 * 即使读取 maps 与调用 madvise 之间发生映射变更也不会破坏进程数据。</p>
 *
 * @author oyzh
 * @since 2026-12-30
 */
final class LinuxMemoryNative {

    private LinuxMemoryNative() {
    }

    /**
     * Linux 内存换页建议值 MADV_PAGEOUT（内核 5.4+）
     */
    private static final int MADV_PAGEOUT = 21;

    /**
     * Linux 冷页失活建议值 MADV_COLD（内核 5.4+，只标冷不立即换出到 swap）
     */
    private static final int MADV_COLD = 20;

    /**
     * 进程内存映射表路径
     */
    private static final Path MAPS_PATH = Path.of("/proc/self/maps");

    /**
     * 进程 meminfo 路径（用于判断系统是否有 swap）
     */
    private static final Path MEMINFO_PATH = Path.of("/proc/meminfo");

    /**
     * SwapTotal 行前缀
     */
    private static final String SWAP_TOTAL_PREFIX = "SwapTotal:";

    /**
     * 当前内核是否支持 MADV_PAGEOUT（全部返回失败时置为 false，避免不支持的老内核每次空扫）
     */
    private static volatile boolean supported = true;

    /**
     * 通过 madvise(MADV_PAGEOUT) 对当前进程可读映射段做内核换页回收（匿名脏页需系统有 swap/zram 才能换出，无 swap 时直接跳过）。
     *
     * @return 是否有映射段成功执行换页建议
     */
    static boolean trimWorkingSet() {
        if (!supported || !hasSwap()) {
            return false;
        }
        return madviseRegions(MADV_PAGEOUT);
    }

    /**
     * 通过 madvise(MADV_COLD) 只把冷页标冷移入非活跃队列，不立即写 swap，尽量依靠内存回收与压缩处理。
     *
     * @return 是否有映射段成功执行标冷建议
     */
    static boolean trimWorkingSetCold() {
        if (!supported) {
            return false;
        }
        return madviseRegions(MADV_COLD);
    }

    /**
     * 扫描 /proc/self/maps 中的可读映射并对每段执行指定 madvise 建议。
     *
     * @param advice madvise 建议值
     * @return 是否至少有一个映射段执行成功
     */
    private static boolean madviseRegions(int advice) {
        long[] addresses = new long[1024];
        long[] lengths = new long[1024];
        int count = 0;
        try (BufferedReader reader = Files.newBufferedReader(MAPS_PATH, StandardCharsets.UTF_8)) {
            String line;
            while ((line = reader.readLine()) != null) {
                int dash = line.indexOf('-');
                int space = dash < 0 ? -1 : line.indexOf(' ', dash);
                if (dash <= 0 || space < 0 || line.length() < space + 5) {
                    continue;
                }
                // 只处理可读映射，跳过 ---p 等 PROT_NONE 大块虚拟地址预留，减少无效扫描
                if (line.charAt(space + 1) != 'r') {
                    continue;
                }
                if (line.endsWith("[vvar]") || line.endsWith("[vdso]") || line.endsWith("[vsyscall]")) {
                    continue;
                }
                long start = Long.parseLong(line, 0, dash, 16);
                long end = Long.parseLong(line, dash + 1, space, 16);
                if (end <= start) {
                    continue;
                }
                if (count == addresses.length) {
                    addresses = Arrays.copyOf(addresses, addresses.length << 1);
                    lengths = Arrays.copyOf(lengths, lengths.length << 1);
                }
                addresses[count] = start;
                lengths[count] = end - start;
                count++;
            }
        } catch (Throwable throwable) {
            throw new IllegalStateException("read proc maps failed", throwable);
        }
        int okCount = 0;
        for (int i = 0; i < count; i++) {
            long address = addresses[i];
            long length = lengths[i];
            try {
                int result = (int) NativeHolder.MADVISE.invokeExact(MemorySegment.ofAddress(address), length, advice);
                if (result == 0) {
                    okCount++;
                }
            } catch (Throwable throwable) {
                throw new IllegalStateException("madvise region failed", throwable);
            }
        }
        if (okCount == 0) {
            supported = false;
            return false;
        }
        return true;
    }

    /**
     * 判断当前系统是否配置了 swap（无 swap 时脏匿名页没有换页接收端，跳过扫描避免无效 CPU 开销）。
     *
     * @return 是否有可用 swap
     */
    static boolean hasSwap() {
        try (BufferedReader reader = Files.newBufferedReader(MEMINFO_PATH, StandardCharsets.UTF_8)) {
            String line;
            while ((line = reader.readLine()) != null) {
                if (line.startsWith(SWAP_TOTAL_PREFIX)) {
                    String value = line.substring(SWAP_TOTAL_PREFIX.length()).trim();
                    int space = value.indexOf(' ');
                    long kb = Long.parseLong(space < 0 ? value : value.substring(0, space));
                    return kb > 0;
                }
            }
            return false;
        } catch (Throwable throwable) {
            // meminfo 读取异常时按有 swap 处理，不影响原有安全裁剪
            return true;
        }
    }

    /**
     * libc madvise 方法句柄懒加载持有者。
     */
    private static final class NativeHolder {
        private static final MethodHandle MADVISE;

        static {
            Linker linker = Linker.nativeLinker();
            SymbolLookup lookup = linker.defaultLookup();
            MemorySegment symbol = lookup.find("madvise").orElseThrow();
            MADVISE = linker.downcallHandle(symbol, FunctionDescriptor.of(
                    ValueLayout.JAVA_INT, ValueLayout.ADDRESS, ValueLayout.JAVA_LONG, ValueLayout.JAVA_INT));
        }
    }
}
