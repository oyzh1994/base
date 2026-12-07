package cn.oyzh.common.driver;

import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * 驱动 ClassLoader 的连接租约计数。
 *
 * <p>卸载驱动前必须确认没有活动连接：ClassLoader 一旦关闭，仍持有连接的
 * 线程后续调用会抛 {@code NoClassDefFoundError}。</p>
 *
 * @author oyzh
 * @since 2026-12-07
 */
public class DriverLeaseTracker {

    /**
     * 活动引用计数，按「驱动标识@来源@版本」聚合。
     */
    private final Map<String, AtomicInteger> leases = new ConcurrentHashMap<>();

    /**
     * 登记一次活动引用。
     *
     * @param key 驱动版本键
     */
    public void acquire(String key) {
        if (key == null) {
            return;
        }
        this.leases.compute(key, (ignored, count) -> count == null
                ? new AtomicInteger(1) : increment(count));
    }

    /**
     * 释放一次活动引用。
     *
     * @param key 驱动版本键
     */
    public void release(String key) {
        if (key == null) {
            return;
        }
        this.leases.computeIfPresent(key, (ignored, count) ->
                count.decrementAndGet() <= 0 ? null : count);
    }

    /**
     * 查询活动引用数量。
     *
     * @param key 驱动版本键
     * @return 数量
     */
    public int count(String key) {
        AtomicInteger count = key == null ? null : this.leases.get(key);
        return count == null ? 0 : count.get();
    }

    /**
     * 驱动版本键：{@code 驱动标识@来源@版本}。
     *
     * @param driverId 驱动标识
     * @param source   来源
     * @param version  版本
     * @return 键
     */
    public static String key(String driverId, String source, String version) {
        if (driverId == null || driverId.isBlank()) {
            return "unknown@" + source + "@" + (version == null ? "" : version);
        }
        return driverId + "@" + source + "@" + (version == null ? "" : version);
    }

    /**
     * 清空全部租约，仅用于退出时兜底。
     */
    public void clear() {
        this.leases.clear();
    }

    /**
     * 当前占用的键集合，用于诊断。
     *
     * @return 键列表
     */
    public List<String> keys() {
        return List.copyOf(this.leases.keySet());
    }

    /**
     * 递增计数。
     *
     * @param count 计数
     * @return 计数本身
     */
    private static AtomicInteger increment(AtomicInteger count) {
        count.incrementAndGet();
        return count;
    }
}
