package com.github.moaxcp.x11.protocol;

import java.io.IOException;

@FunctionalInterface
public interface XReadFunction<T> {
  /**
   * 读取
   *
   * @param in in
   * @return 处理结果
   * @throws IOException 异常
   */
  T read(X11Input in) throws IOException;
}
