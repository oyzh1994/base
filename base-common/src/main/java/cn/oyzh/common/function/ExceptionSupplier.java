package cn.oyzh.common.function;

/**
 * 异常Supplier
 *
 * @param <T> 形参
 * @author oyzh
 * @since 2026-10-24
 */
public interface ExceptionSupplier<T> {

    /**
     * Gets a result.
     *
     * @return a result
     */
    T get() throws Exception;

}
