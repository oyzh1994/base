package cn.oyzh.common.system;

import com.sun.management.HotSpotDiagnosticMXBean;
import com.sun.management.VMOption;

import java.lang.management.ManagementFactory;
import java.lang.management.MemoryUsage;

/**
 * JVM 堆空闲区归还工具。
 *
 * <p>macOS 下 XNU 的 phys_footprint（活动监视器“内存”列）按 Dirty 计账并包含已压缩/已换出页，
 * 单纯把页换出或失活只降低 RSS，不会降低该口径；要让数字真正下降，必须让 JVM 把空闲的已提交堆区归还内核。
 * G1 只在 Full GC 后按 {@code MinHeapFreeRatio}/{@code MaxHeapFreeRatio} 决定是否缩容，
 * 而当前启动参数下堆空闲比例刚好卡在阈值边界（不进循环），因此这里通过 JDK 运行时管理接口
 * （{@link HotSpotDiagnosticMXBean}，{@code MaxHeapFreeRatio}/{@code MinHeapFreeRatio} 均为 manageable 可写选项）
 * 临时收紧阈值，触发一次 Full GC 让 G1 缩容，随后立即恢复原阈值。</p>
 * <p>不修改任何 JVM 启动参数，不触碰存活对象；仅调整缩容判定阈值，需重启后仍按原参数运行。
 * 仅当运行环境包含 {@code jdk.management} 模块且相关选项可写时生效，否则静默跳过（不影响主流程）。</p>
 *
 * @author oyzh
 * @since 2027-01-01
 */
final class HeapTrimmer {

    /**
     * 触发缩容所需的最小空闲堆空间基线：2MB
     */
    private static final long MIN_IDLE_BYTES = 2L * 1024 * 1024;

    /**
     * 触发缩容所需的最小空闲堆空间比例：已用堆的 10%
     */
    private static final long MIN_IDLE_DIVISOR = 10;

    /**
     * 临时收紧后的堆空闲比例阈值（百分比）
     */
    private static final String TIGHT_FREE_RATIO = "1";

    private HeapTrimmer() {
    }

    /**
     * 尝试将空闲的已提交堆区归还内核。
     *
     * @return true 表示已执行缩容 GC 并恢复原阈值；false 表示当前环境不支持或空闲空间不足，未执行
     */
    static boolean trim() {
        try {
            MemoryUsage heap = ManagementFactory.getMemoryMXBean().getHeapMemoryUsage();
            long committed = heap.getCommitted();
            long used = heap.getUsed();
            if (committed - used < MIN_IDLE_BYTES + used / MIN_IDLE_DIVISOR) {
                return false;
            }
            HotSpotDiagnosticMXBean diagnostic = ManagementFactory.getPlatformMXBean(HotSpotDiagnosticMXBean.class);
            if (diagnostic == null) {
                return false;
            }
            VMOption maxOption = diagnostic.getVMOption("MaxHeapFreeRatio");
            VMOption minOption = diagnostic.getVMOption("MinHeapFreeRatio");
            if (!maxOption.isWriteable() || !minOption.isWriteable()) {
                return false;
            }
            String maxValue = maxOption.getValue();
            String minValue = minOption.getValue();
            try {
                diagnostic.setVMOption("MinHeapFreeRatio", TIGHT_FREE_RATIO);
                diagnostic.setVMOption("MaxHeapFreeRatio", TIGHT_FREE_RATIO);
                System.gc();
            } finally {
                // 恢复顺序：先恢复上限，再恢复下限，始终满足 MinHeapFreeRatio <= MaxHeapFreeRatio 的约束
                diagnostic.setVMOption("MaxHeapFreeRatio", maxValue);
                diagnostic.setVMOption("MinHeapFreeRatio", minValue);
            }
            return true;
        } catch (Throwable ignoredThrowable) {
            // 运行环境缺少 jdk.management 模块或选项不可写时静默跳过，绝不影响主裁剪流程
            return false;
        }
    }
}
