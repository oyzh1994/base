package com.github.moaxcp.x11.protocol;

import java.io.IOException;
import java.util.Optional;

public interface XProtocolPlugin {
  /**
   * 获取Plugin名称
   *
   * @return 获取到的Plugin名称
   */
  String getPluginName();
  /**
   * 获取ExtensionX名称
   *
   * @return 获取到的ExtensionX名称
   */
  Optional<String> getExtensionXName();
  /**
   * 获取Extension名称
   *
   * @return 获取到的Extension名称
   */
  Optional<String> getExtensionName();
  /**
   * 获取ExtensionMultiword
   *
   * @return 获取到的ExtensionMultiword
   */
  Optional<Boolean> getExtensionMultiword();
  /**
   * 获取Major版本
   *
   * @return 获取到的Major版本
   */
  Optional<Byte> getMajorVersion();
  /**
   * 获取Minor版本
   *
   * @return 获取到的Minor版本
   */
  Optional<Byte> getMinorVersion();
  /**
   * 获取MajorOpcode
   *
   * @return 获取到的MajorOpcode
   */
  byte getMajorOpcode();
  /**
   * 设置MajorOpcode
   *
   * @param firstOpcode firstOpcode
   */
  void setMajorOpcode(byte firstOpcode);
  /**
   * 获取First事件
   *
   * @return 获取到的First事件
   */
  byte getFirstEvent();
  /**
   * 设置First事件
   *
   * @param firstEvent first事件
   */
  void setFirstEvent(byte firstEvent);
  /**
   * 获取First错误
   *
   * @return 获取到的First错误
   */
  byte getFirstError();
  /**
   * 设置First错误
   *
   * @param firstError first错误
   */
  void setFirstError(byte firstError);
  /**
   * 判断是否supported请求
   *
   * @param request 请求
   * @return 是否满足条件
   */
  boolean supportedRequest(XRequest request);
  /**
   * 判断是否supported请求
   *
   * @param majorOpcode majorOpcode
   * @param minorOpcode minorOpcode
   * @return 是否满足条件
   */
  boolean supportedRequest(byte majorOpcode, byte minorOpcode);
  /**
   * 判断是否supported事件
   *
   * @param number 数值
   * @return 是否满足条件
   */
  boolean supportedEvent(byte number);
  /**
   * 判断是否supported错误
   *
   * @param code 代码
   * @return 是否满足条件
   */
  boolean supportedError(byte code);
  /**
   * 读取请求
   *
   * @param majorOpcode majorOpcode
   * @param minorOpcode minorOpcode
   * @param in in
   * @param <T> 泛型类型
   * @return 处理结果
   * @throws IOException 异常
   */
  <T extends XRequest> T readRequest(byte majorOpcode, byte minorOpcode, X11Input in) throws IOException;
  /**
   * 读取事件
   *
   * @param number 数值
   * @param sentEvent sent事件
   * @param in in
   * @param <T> 泛型类型
   * @return 处理结果
   * @throws IOException 异常
   */
  <T extends XEvent> T readEvent(byte number, boolean sentEvent, X11Input in) throws IOException;
  /**
   * 读取错误
   *
   * @param code 代码
   * @param in in
   * @param <T> 泛型类型
   * @return 处理结果
   * @throws IOException 异常
   */
  <T extends XError> T readError(byte code, X11Input in) throws IOException;
  /**
   * 读取Generic事件
   *
   * @param firstEventOffset first事件偏移量
   * @param sentEvent sent事件
   * @param extension extension
   * @param sequenceNumber sequence数值
   * @param length 长度
   * @param eventType 事件类型
   * @param in in
   * @param <T> 泛型类型
   * @return 处理结果
   * @throws IOException 异常
   */
  <T extends XGenericEvent> T readGenericEvent(byte firstEventOffset, boolean sentEvent, byte extension, short sequenceNumber, int length, short eventType, X11Input in) throws IOException;

}
