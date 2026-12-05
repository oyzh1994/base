package com.github.moaxcp.x11.protocol;

import java.io.IOException;

@FunctionalInterface
public interface XReplyFunction<T extends XReply> {
  /**
   * 获取
   *
   * @param field 字段
   * @param sequenceNumber sequence数值
   * @param in in
   * @return 获取到的结果
   * @throws IOException 异常
   */
  T get(byte field, short sequenceNumber, X11Input in) throws IOException;
}
