package cn.oyzh.common.system;

import com.sun.management.HotSpotDiagnosticMXBean;
import org.junit.Test;

import java.lang.management.ManagementFactory;
import java.lang.management.MemoryUsage;
import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

/**
 * 堆空闲区归还工具测试。
 *
 * @author oyzh
 * @since 2027-01-01
 */
public class HeapTrimmerTest {

    /**
     * 验证缩容触发后已提交堆区下降，且临时调整的可写选项被恢复原值。
     */
    @Test
    public void trimReturnsHeapAndRestoresOptions() {
        HotSpotDiagnosticMXBean diagnostic = ManagementFactory.getPlatformMXBean(HotSpotDiagnosticMXBean.class);
        String maxBefore = diagnostic.getVMOption("MaxHeapFreeRatio").getValue();
        String minBefore = diagnostic.getVMOption("MinHeapFreeRatio").getValue();
        List<byte[]> blocks = new ArrayList<>();
        for (int i = 0; i < 64; i++) {
            blocks.add(new byte[512 * 1024]);
        }
        blocks = null;
        System.gc();
        MemoryUsage before = ManagementFactory.getMemoryMXBean().getHeapMemoryUsage();
        boolean trimmed = HeapTrimmer.trim();
        MemoryUsage after = ManagementFactory.getMemoryMXBean().getHeapMemoryUsage();
        assertTrue(trimmed);
        assertTrue(after.getCommitted() < before.getCommitted());
        assertEquals(maxBefore, diagnostic.getVMOption("MaxHeapFreeRatio").getValue());
        assertEquals(minBefore, diagnostic.getVMOption("MinHeapFreeRatio").getValue());
        assertEquals(maxBefore, diagnostic.getVMOption("MaxHeapFreeRatio").getValue());
    }
}
