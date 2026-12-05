package com.github.moaxcp.x11.protocol;

public interface XResponse {
  /**
   * 获取响应代码
   *
   * @return 获取到的响应代码
   */
  byte getResponseCode();
  /**
   * 获取Sequence数值
   *
   * @return 获取到的Sequence数值
   */
  short getSequenceNumber();
}
