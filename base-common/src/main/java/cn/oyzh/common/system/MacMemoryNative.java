package cn.oyzh.common.system;

import java.lang.foreign.Arena;
import java.lang.foreign.FunctionDescriptor;
import java.lang.foreign.Linker;
import java.lang.foreign.MemorySegment;
import java.lang.foreign.SymbolLookup;
import java.lang.foreign.ValueLayout;
import java.lang.invoke.MethodHandle;
import java.util.Optional;

/**
 * macOS 进程内存页失活回收原生工具。
 *
 * <p>单独成类是为了让 {@code java.lang.foreign} 与 libSystem Mach 符号只在真正执行内存裁剪时才解析，
 * 非 macOS 平台不会加载本类。依据 Apple 开源 XNU 公开源码与头文件（bsd/sys/mman.h、
 * osfmk/mach/vm_region.h、osfmk/mach/mach_vm.defs、osfmk/vm/vm_map.c）实现：</p>
 * <ul>
 *     <li>使用 {@code madvise(MADV_DONTNEED)}（值为 4）：XNU 将 MADV_DONTNEED 映射为
 *     VM_BEHAVIOR_DONTNEED，进而调用 vm_map_msync(VM_SYNC_DEACTIVATE | VM_SYNC_CONTIGUOUS)，
 *     以 kill_pages=0 调用 vm_object_deactivate_pages 把常驻页移出活跃工作集进入非活跃队列，
 *     由内核压缩器/换页器按内存压力回收；数据保留、后续访问按需重新调入，不会清零丢数据。</li>
 *     <li>严禁使用 MADV_FREE（值为 5）：XNU 映射为 VM_BEHAVIOR_FREE（VM_SYNC_KILLPAGES），
 *     会丢弃页面内容且回收后再次访问返回零页，对活跃 Java 堆有致命数据损坏风险。</li>
 *     <li>不使用 MADV_PAGEOUT（XNU 值为 10）：XNU 内核源码中仅在 #if MACH_ASSERT 调试内核下开放，
 *     正式版内核直接返回 ENOTSUP。</li>
 *     <li>内存映射段通过公开 Mach 接口 {@code mach_vm_region}（VM_REGION_BASIC_INFO_64）遍历，
 *     返回的 object_name 端口权通过 mach_port_deallocate 归还，避免端口泄漏。</li>
 * </ul>
 * <p>只针对可读写（RW）映射段执行失活，跳过代码段与只读共享段以减少重缺页抖动；失活后顺带调用
 * {@code mach_vm_purgable_control(VM_PURGABLE_PURGE_ALL)} 清除已声明 volatile 的缓存对象、
 * {@code malloc_zone_pressure_relief} 释放 libmalloc 已空闲的缓存块（均不触碰活跃堆数据）。
 * 真机口径说明：XNU 的 phys_footprint（活动监视器“内存”列）按 Dirty 计账且包含已压缩页，冷页被压缩器回收后
 * 常驻内存 RSS 会显著下降，而 Footprint 直接下降主要来自空闲块与 volatile 缓存释放。</p>
 *
 * @author oyzh
 * @since 2026-12-30
 */
final class MacMemoryNative {

    private MacMemoryNative() {
    }

    /**
     * XNU bsd/sys/mman.h 中 MADV_DONTNEED 建议值（POSIX_MADV_DONTNEED=4）
     */
    private static final int MADV_DONTNEED = 4;

    /**
     * XNU osfmk/mach/vm_region.h 中 VM_REGION_BASIC_INFO_64 常量
     */
    private static final int VM_REGION_BASIC_INFO_64 = 9;

    /**
     * XNU osfmk/mach/vm_prot.h 中 VM_PROT_READ 保护位
     */
    private static final int VM_PROT_READ = 0x01;

    /**
     * XNU osfmk/mach/vm_prot.h 中 VM_PROT_WRITE 保护位（仅裁剪可读写私有数据页，跳过代码段减少重缺页抖动）
     */
    private static final int VM_PROT_WRITE = 0x02;

    /**
     * XNU osfmk/mach/vm_purgable.h 中 VM_PURGABLE_PURGE_ALL 控制码（仅清除应用已声明为 volatile 的可清除缓存对象）
     */
    private static final int VM_PURGABLE_PURGE_ALL = 2;

    /**
     * libmalloc pressure relief 目标释放量：size_t 最大值表示尽可能释放所有空闲缓存页
     */
    private static final long MALLOC_PRESSURE_GOAL_ALL = -1L;

    /**
     * Mach kern_return_t KERN_SUCCESS
     */
    private static final int KERN_SUCCESS = 0;

    /**
     * info 输出缓冲区字节数（vm_region_basic_info_64 约 36 字节，预留充足空间）
     */
    private static final int INFO_BUFFER_BYTES = 256;

    /**
     * info 缓冲区按 natural_t/int（4 字节）计的容量
     */
    private static final int INFO_BUFFER_WORDS = INFO_BUFFER_BYTES / 4;

    /**
     * 单次扫描的最大内存区域数上限（防地址空间异常时死循环）
     */
    private static final int MAX_REGIONS = 65536;

    /**
     * 当前系统 macOS 裁剪是否可用（全部失活失败或首次枚举失败时置 false，本类内也不再执行原生调用）
     */
    private static volatile boolean supported = true;

    /**
     * 通过 mach_vm_region 遍历当前任务可读内存映射，并对每段调用 madvise(MADV_DONTNEED) 失活页面。
     *
     * @return 是否有映射段成功执行失活；false 表示方案在当前系统不可用或执行失败
     */
    static synchronized boolean trimWorkingSet() {
        if (!supported) {
            return false;
        }
        try (Arena arena = Arena.ofConfined()) {
            int taskPort = NativeHolder.taskPort();
            if (taskPort == 0) {
                supported = false;
                return false;
            }
            MemorySegment addressSeg = arena.allocate(ValueLayout.JAVA_LONG);
            MemorySegment sizeSeg = arena.allocate(ValueLayout.JAVA_LONG);
            MemorySegment infoSeg = arena.allocate(ValueLayout.JAVA_INT, INFO_BUFFER_WORDS);
            MemorySegment countSeg = arena.allocate(ValueLayout.JAVA_INT);
            MemorySegment objectNameSeg = arena.allocate(ValueLayout.JAVA_INT);
            addressSeg.set(ValueLayout.JAVA_LONG, 0, 0L);
            int okCount = 0;
            for (int regionIndex = 0; regionIndex < MAX_REGIONS; regionIndex++) {
                countSeg.set(ValueLayout.JAVA_INT, 0, INFO_BUFFER_WORDS);
                objectNameSeg.set(ValueLayout.JAVA_INT, 0, 0);
                int kr = (int) NativeHolder.MACH_VM_REGION.invokeExact(
                        taskPort, addressSeg, sizeSeg, VM_REGION_BASIC_INFO_64, infoSeg, countSeg, objectNameSeg);
                int objectName = objectNameSeg.get(ValueLayout.JAVA_INT, 0);
                if (objectName != 0) {
                    deallocatePort(taskPort, objectName);
                }
                if (kr != KERN_SUCCESS) {
                    if (regionIndex == 0) {
                        supported = false;
                        return false;
                    }
                    break;
                }
                long regionAddress = addressSeg.get(ValueLayout.JAVA_LONG, 0);
                long regionSize = sizeSeg.get(ValueLayout.JAVA_LONG, 0);
                if (regionSize <= 0 || regionAddress < 0 || regionAddress + regionSize < regionAddress) {
                    break;
                }
                long nextAddress = regionAddress + regionSize;
                int protection = infoSeg.get(ValueLayout.JAVA_INT, 0);
                if ((protection & VM_PROT_READ) != 0 && (protection & VM_PROT_WRITE) != 0) {
                    int result = (int) NativeHolder.MADVISE.invokeExact(
                            MemorySegment.ofAddress(regionAddress), regionSize, MADV_DONTNEED);
                    if (result == 0) {
                        okCount++;
                    }
                }
                addressSeg.set(ValueLayout.JAVA_LONG, 0, nextAddress);
            }
            if (okCount == 0) {
                supported = false;
                return false;
            }
            purgeVolatileMemory(taskPort);
            relieveMallocPressure();
            return true;
        } catch (Throwable throwable) {
            throw new IllegalStateException("macOS madvise deactivation failed", throwable);
        }
    }

    /**
     * 清除当前任务内已声明为 volatile 的可清除缓存对象（由系统库主动声明可丢弃的缓存，不触碰普通堆数据）。
     *
     * @param taskPort 当前任务端口
     */
    private static void purgeVolatileMemory(int taskPort) {
        try (Arena arena = Arena.ofConfined()) {
            MemorySegment stateSeg = arena.allocate(ValueLayout.JAVA_INT);
            stateSeg.set(ValueLayout.JAVA_INT, 0, 0);
            int purgeResult = (int) NativeHolder.MACH_VM_PURGABLE_CONTROL.invokeExact(taskPort, 0L, VM_PURGABLE_PURGE_ALL, stateSeg);
            if (purgeResult != 0) {
                return;
            }
        } catch (Throwable ignoredThrowable) {
            // 可清除缓存回收属于补充优化，单次失败不影响主裁剪路径
        }
    }

    /**
     * 触发 libmalloc 压力释放，让内存分配器把已 free 的空闲缓存块通过 munmap 归还内核（不释放任何活跃分配）。
     */
    private static void relieveMallocPressure() {
        try {
            long freed = (long) NativeHolder.MALLOC_ZONE_PRESSURE_RELIEF.invokeExact(MemorySegment.NULL, MALLOC_PRESSURE_GOAL_ALL);
            if (freed < 0) {
                return;
            }
        } catch (Throwable ignoredThrowable) {
            // 分配器空闲页回收属于补充优化，单次失败不影响主裁剪路径
        }
    }

    /**
     * 归还 mach_vm_region 返回的 object_name 端口权，忽略单次归还错误。
     *
     * @param taskPort 当前任务端口
     * @param name     端口名
     */
    private static void deallocatePort(int taskPort, int name) {
        try {
            int ignored = (int) NativeHolder.MACH_PORT_DEALLOCATE.invokeExact(taskPort, name);
        } catch (Throwable ignoredThrowable) {
            // 端口权归还不是裁剪主流程，失败不影响数据安全
        }
    }

    /**
     * 按候选名称在默认库与 libSystem 中查找原生符号（含变量与函数符号）。
     *
     * @param lookup 符号查找器
     * @param names  候选符号名
     * @return 找到的符号地址段
     */
    private static MemorySegment findSymbol(SymbolLookup lookup, String... names) {
        for (String name : names) {
            Optional<MemorySegment> segment = lookup.find(name);
            if (segment.isPresent()) {
                return segment.get();
            }
        }
        throw new UnsatisfiedLinkError("macOS symbol not found: " + String.join(",", names));
    }

    /**
     * libSystem Mach / libc 方法句柄懒加载持有者。
     */
    private static final class NativeHolder {
        private static final MethodHandle MADVISE;
        private static final MethodHandle MACH_VM_REGION;
        private static final MethodHandle MACH_PORT_DEALLOCATE;
        private static final MethodHandle MACH_VM_PURGABLE_CONTROL;
        private static final MethodHandle MALLOC_ZONE_PRESSURE_RELIEF;
        private static final MemorySegment MACH_TASK_SELF_SEGMENT;
        private static final MethodHandle MACH_TASK_SELF_METHOD;

        static {
            Linker linker = Linker.nativeLinker();
            SymbolLookup defaultLookup = linker.defaultLookup();
            SymbolLookup lookup = defaultLookup.find("madvise").isPresent()
                    ? defaultLookup : SymbolLookup.libraryLookup("libSystem.B.dylib", Arena.global());
            MADVISE = linker.downcallHandle(findSymbol(lookup, "madvise"), FunctionDescriptor.of(
                    ValueLayout.JAVA_INT, ValueLayout.ADDRESS, ValueLayout.JAVA_LONG, ValueLayout.JAVA_INT));
            MACH_VM_REGION = linker.downcallHandle(findSymbol(lookup, "mach_vm_region"), FunctionDescriptor.of(
                    ValueLayout.JAVA_INT, ValueLayout.JAVA_INT, ValueLayout.ADDRESS, ValueLayout.ADDRESS,
                    ValueLayout.JAVA_INT, ValueLayout.ADDRESS, ValueLayout.ADDRESS, ValueLayout.ADDRESS));
            MACH_PORT_DEALLOCATE = linker.downcallHandle(findSymbol(lookup, "mach_port_deallocate"),
                    FunctionDescriptor.of(ValueLayout.JAVA_INT, ValueLayout.JAVA_INT, ValueLayout.JAVA_INT));
            MACH_VM_PURGABLE_CONTROL = linker.downcallHandle(findSymbol(lookup, "mach_vm_purgable_control"),
                    FunctionDescriptor.of(ValueLayout.JAVA_INT, ValueLayout.JAVA_INT, ValueLayout.JAVA_LONG,
                            ValueLayout.JAVA_INT, ValueLayout.ADDRESS));
            MALLOC_ZONE_PRESSURE_RELIEF = linker.downcallHandle(findSymbol(lookup, "malloc_zone_pressure_relief"),
                    FunctionDescriptor.of(ValueLayout.JAVA_LONG, ValueLayout.ADDRESS, ValueLayout.JAVA_LONG));
            Optional<MemorySegment> taskSelfVar = lookup.find("mach_task_self_");
            if (taskSelfVar.isPresent()) {
                MACH_TASK_SELF_SEGMENT = taskSelfVar.get().reinterpret(Integer.BYTES);
                MACH_TASK_SELF_METHOD = null;
            } else {
                MACH_TASK_SELF_SEGMENT = null;
                MACH_TASK_SELF_METHOD = linker.downcallHandle(findSymbol(lookup, "mach_task_self"),
                        FunctionDescriptor.of(ValueLayout.JAVA_INT));
            }
        }

        /**
         * 获取当前进程 Mach task 端口（优先读 dyld 初始化的 mach_task_self_ 全局变量，其次调 mach_task_self 函数）。
         *
         * @return 当前任务端口名
         */
        static int taskPort() {
            try {
                if (MACH_TASK_SELF_SEGMENT != null) {
                    return MACH_TASK_SELF_SEGMENT.get(ValueLayout.JAVA_INT, 0);
                }
                return (int) MACH_TASK_SELF_METHOD.invokeExact();
            } catch (Throwable throwable) {
                throw new IllegalStateException("read mach_task_self failed", throwable);
            }
        }
    }
}
