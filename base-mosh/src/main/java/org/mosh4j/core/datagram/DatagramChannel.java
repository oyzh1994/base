package org.mosh4j.core.datagram;

import java.net.InetSocketAddress;

/**
 * Abstraction for sending and receiving UDP datagrams (allows tests to mock).
 */
public interface DatagramChannel {

    /**
     * 发送
     *
     * @param target 目标
     * @param data 数据
     */
    void send(InetSocketAddress target, byte[] data);

    /**
     * Receive one datagram; blocks until one is available or the channel is closed.
     *
     * @return [0] = source address, [1] = packet bytes; null if closed
     */
    ReceiveResult receive();

    /**
     * 关闭
     */
    void close();

    /**
     * 判断是否为Open
     *
     * @return 是否满足条件
     */
    boolean isOpen();

    record ReceiveResult(InetSocketAddress source, byte[] packet) {}
}
