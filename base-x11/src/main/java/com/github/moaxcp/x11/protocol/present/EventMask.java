package com.github.moaxcp.x11.protocol.present;

import com.github.moaxcp.x11.protocol.IntValue;
import java.util.HashMap;
import java.util.Map;

public enum EventMask implements IntValue {
  NO_EVENT(0),

  CONFIGURE_NOTIFY(0b1),

  COMPLETE_NOTIFY(0b10),

  IDLE_NOTIFY(0b100),

  REDIRECT_NOTIFY(0b1000);

  static final Map<Integer, EventMask> byCode = new HashMap<>();

  static {
        for(EventMask e : values()) {
            byCode.put(e.value, e);
        }
  }

  private int value;

  /**
   * 构造EventMask实例
   *
   * @param value 值
   */
  EventMask(int value) {
    this.value = value;
  }

  @Override
  public int getValue() {
    return value;
  }

  /**
   * 获取By代码
   *
   * @param code 代码
   * @return 获取到的By代码
   */
  public static EventMask getByCode(int code) {
    return byCode.get(code);
  }
}
