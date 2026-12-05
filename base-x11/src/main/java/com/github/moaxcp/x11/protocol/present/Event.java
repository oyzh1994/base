package com.github.moaxcp.x11.protocol.present;

import com.github.moaxcp.x11.protocol.IntValue;
import java.util.HashMap;
import java.util.Map;

public enum Event implements IntValue {
  CONFIGURE_NOTIFY(0),

  COMPLETE_NOTIFY(1),

  IDLE_NOTIFY(2),

  REDIRECT_NOTIFY(3);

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
