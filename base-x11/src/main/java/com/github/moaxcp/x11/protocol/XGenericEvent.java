package com.github.moaxcp.x11.protocol;

public interface XGenericEvent extends XEvent {
  /**
   * 获取Extension
   *
   * @return 获取到的Extension
   */
  byte getExtension();
  /**
   * 获取长度
   *
   * @return 获取到的长度
   */
  default int getLength() {
    return ((getSize() + 4 - getSize() % 4) / 4);
  }
  /**
   * 获取事件类型
   *
   * @return 获取到的事件类型
   */
  short getEventType();
}
