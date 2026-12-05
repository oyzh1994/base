package com.github.moaxcp.x11.protocol;

import java.io.IOException;

@FunctionalInterface
public interface X11InputConsumer {
  /**
   * 接受
   *
   * @param in in
   * @throws IOException 异常
   */
  void accept(X11Input in) throws IOException;
}
