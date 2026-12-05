package com.github.moaxcp.x11.protocol;

public class X11ProtocolException extends RuntimeException {

  /**
   * 构造X11ProtocolException实例
   *
   * @param message 消息
   */
  public X11ProtocolException(String message) {
    super(message);
  }

  /**
   * 构造X11ProtocolException实例
   *
   * @param message 消息
   * @param throwable 异常
   */
  public X11ProtocolException(String message, Throwable throwable) {
    super(message, throwable);
  }
}
