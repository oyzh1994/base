package com.github.moaxcp.x11.protocol;

import java.io.IOException;

public interface XRequest extends XObject {
  /**
   * 获取操作代码
   *
   * @return 获取到的操作代码
   */
  byte getOpCode();
  /**
   * 获取长度
   *
   * @return 获取到的长度
   */
  default int getLength() {
    if(getSize() % 4 == 0) {
      return getSize() / 4;
    }
    return (getSize() + 4 - getSize() % 4) / 4;
  }
  /**
   * 写入
   *
   * @param majorOpcode majorOpcode
   * @param out out
   * @throws IOException 异常
   */
  void write(byte majorOpcode, X11Output out) throws IOException;
}
