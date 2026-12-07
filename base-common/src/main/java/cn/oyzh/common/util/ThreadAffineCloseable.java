package cn.oyzh.common.util;

import java.util.concurrent.Executor;

/**
 * 线程绑定资源标记接口。
 * <p>
 * 某些资源（如 JavaFX 控件、部分 JDBC 连接、线程亲和的原生资源）必须在
 * 特定线程上执行 {@link #close()}，否则可能抛错或状态异常。实现本接口并
 * 通过 {@link #closeExecutor()} 声明关闭所用的执行器后，
 * {@link IOUtil#closeAsync(AutoCloseable)} 会自动把关闭任务投递到该执行器，
 * 而非默认的虚拟线程。
 * <p>
 * 未实现本接口的普通资源（网络客户端、流、连接池等）仍按异步虚拟线程关闭，
 * 避免阻塞调用方线程（尤其是 UI 线程）。
 *
 * @author oyzh
 * @since 2026-12-07
 */
public interface ThreadAffineCloseable extends AutoCloseable {

    /**
     * 返回用于执行关闭的执行器。
     * <p>
     * 返回非 null 时，{@link IOUtil#closeAsync(AutoCloseable)} 会把关闭任务投递到该执行器；
     * 返回 null 时退化为虚拟线程异步关闭。
     *
     * @return 关闭所用的执行器；null 表示无线程绑定要求
     */
    default Executor closeExecutor() {
        return null;
    }
}
