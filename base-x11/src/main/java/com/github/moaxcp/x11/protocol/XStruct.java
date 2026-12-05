package com.github.moaxcp.x11.protocol;

import java.io.IOException;

public interface XStruct extends XObject {
  /**
   * 写入
   *
   * @param out out
   * @throws IOException 异常
   */
  void write(X11Output out) throws IOException;
}
