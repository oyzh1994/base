package com.github.moaxcp.x11.protocol;

import java.io.IOException;

public interface X11InputStream extends X11Input, AutoCloseable {

    /**
     * 执行mark处理
     *
     * @param readLimit 读取限制
     */
    void mark(int readLimit);

    /**
     * 重置
     *
     * @throws IOException 异常
     */
    void reset() throws IOException;

    /**
     * 关闭
     *
     * @throws IOException 异常
     */
    void close() throws IOException;
}
