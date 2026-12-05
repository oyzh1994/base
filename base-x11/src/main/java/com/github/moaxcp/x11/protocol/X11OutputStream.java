package com.github.moaxcp.x11.protocol;

import java.io.IOException;

public interface X11OutputStream extends X11Output, AutoCloseable {
    /**
     * 执行flush处理
     *
     * @throws IOException 异常
     */
    void flush() throws IOException;

    /**
     * 关闭
     *
     * @throws IOException 异常
     */
    void close() throws IOException;
}
