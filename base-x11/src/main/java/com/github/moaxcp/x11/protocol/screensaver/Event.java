package com.github.moaxcp.x11.protocol.screensaver;

import com.github.moaxcp.x11.protocol.IntValue;
import java.util.HashMap;
import java.util.Map;

public enum Event implements IntValue {
  NOTIFY_MASK(0b1),

  CYCLE_MASK(0b10);

  static final Map<Integer, Event> byCode = new HashMap<>();

  static {
        for(Event e : values()) {
            byCode.put(e.value, e);
        }
  }

  private int value;

  /**
   * 构造Event实例
   *
   * @param value 值
   */
  Event(int value) {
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
  public static Event getByCode(int code) {
    return byCode.get(code);
  }
}
