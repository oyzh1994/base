package com.github.moaxcp.x11.protocol;

import java.io.IOException;

public interface XReply extends XObject, XResponse {
  @Override
  default byte getResponseCode() {
    return 1;
  }
  /**
   * 获取长度
   *
   * @return 获取到的长度
   */
  default int getLength() {
    return (short) ((getSize() + 4 - getSize() % 4) / 4);
  }
  /**
   * 写入
   *
   * @param out out
   * @throws IOException 异常
   */
  void write(X11Output out) throws IOException;
}
