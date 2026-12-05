package org.mosh4j.core.datagram;

/**
 * Decoded SSP datagram payload: sequence number, timestamps, and transport payload.
 */
public final class DatagramPayload {

    private final long seq;
    private final int timestamp;
    private final int timestampReply;
    private final byte[] payload;
    private final boolean serverToClient;

    /**
     * 构造DatagramPayload实例
     *
     * @param seq seq
     * @param timestamp timestamp
     * @param timestampReply timestampReply
     * @param payload 负载
     * @param serverToClient 服务端To客户端
     */
    public DatagramPayload(long seq, int timestamp, int timestampReply, byte[] payload, boolean serverToClient) {
        this.seq = seq;
        this.timestamp = timestamp;
        this.timestampReply = timestampReply;
        this.payload = payload == null ? new byte[0] : payload;
        this.serverToClient = serverToClient;
    }

    /**
     * 获取Seq
     *
     * @return 获取到的Seq
     */
    public long getSeq() {
        return seq;
    }

    /**
     * 获取Timestamp
     *
     * @return 获取到的Timestamp
     */
    public int getTimestamp() {
        return timestamp;
    }

    /**
     * 获取TimestampReply
     *
     * @return 获取到的TimestampReply
     */
    public int getTimestampReply() {
        return timestampReply;
    }

    /**
     * 获取负载
     *
     * @return 获取到的负载
     */
    public byte[] getPayload() {
        return payload.clone();
    }

    /**
     * 判断是否为服务端To客户端
     *
     * @return 是否满足条件
     */
    public boolean isServerToClient() {
        return serverToClient;
    }
}
