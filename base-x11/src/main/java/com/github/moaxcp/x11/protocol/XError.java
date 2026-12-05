package com.github.moaxcp.x11.protocol;

import java.io.IOException;

public interface XError extends XObject, XResponse {
  /**
   * 获取响应代码
   *
   * @return 获取到的响应代码
   */
  default byte getResponseCode() {
    return 0;
  }
  /**
   * 获取代码
   *
   * @return 获取到的代码
   */
  byte getCode();
  /**
   * 获取First错误偏移量
   *
   * @return 获取到的First错误偏移量
   */
  byte getFirstErrorOffset();
  /**
   * 获取MinorOpcode
   *
   * @return 获取到的MinorOpcode
   */
  short getMinorOpcode();
  /**
   * 获取MajorOpcode
   *
   * @return 获取到的MajorOpcode
   */
  byte getMajorOpcode();
  /**
   * 写入
   *
   * @param out out
   * @throws IOException 异常
   */
  void write(X11Output out) throws IOException;
}
