package com.github.moaxcp.x11.protocol;

import java.io.IOException;

public interface XEvent extends XObject, XResponse {
  /**
   * 获取数值
   *
   * @return 获取到的数值
   */
  byte getNumber();
  /**
   * 获取First事件偏移量
   *
   * @return 获取到的First事件偏移量
   */
  byte getFirstEventOffset();
  /**
   * 写入
   *
   * @param out out
   * @throws IOException 异常
   */
  void write(X11Output out) throws IOException;
}
