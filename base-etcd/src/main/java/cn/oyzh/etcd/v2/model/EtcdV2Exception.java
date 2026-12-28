package cn.oyzh.etcd.v2.model;

/**
 * etcd v2 错误异常
 *
 * @author oyzh
 * @since 2026-12-28
 */
public class EtcdV2Exception extends RuntimeException {

    /**
     * 错误码
     */
    private final int errorCode;

    /**
     * 原因
     */
    private final String cause;

    /**
     * 索引
     */
    private final long index;

    /**
     * HTTP 状态码
     */
    private final int statusCode;

    /**
     * 构造异常
     *
     * @param message    消息
     * @param errorCode  错误码
     * @param cause      原因
     * @param index      索引
     * @param statusCode HTTP 状态码
     */
    public EtcdV2Exception(String message, int errorCode, String cause, long index, int statusCode) {
        super(message);
        this.errorCode = errorCode;
        this.cause = cause;
        this.index = index;
        this.statusCode = statusCode;
    }

    /**
     * 构造异常
     *
     * @param message 消息
     * @param cause   原因
     */
    public EtcdV2Exception(String message, Throwable cause) {
        super(message, cause);
        this.errorCode = 0;
        this.cause = null;
        this.index = 0;
        this.statusCode = 0;
    }

    /**
     * 获取错误码
     *
     * @return 错误码
     */
    public int getErrorCode() {
        return errorCode;
    }

    /**
     * 获取错误原因
     *
     * @return 错误原因
     */
    public String getErrorCause() {
        return cause;
    }

    /**
     * 获取索引
     *
     * @return 索引
     */
    public long getIndex() {
        return index;
    }

    /**
     * 获取 HTTP 状态码
     *
     * @return 状态码
     */
    public int getStatusCode() {
        return statusCode;
    }
}