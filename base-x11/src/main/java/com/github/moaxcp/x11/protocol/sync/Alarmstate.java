package com.github.moaxcp.x11.protocol.sync;

import com.github.moaxcp.x11.protocol.IntValue;
import java.util.HashMap;
import java.util.Map;

public enum Alarmstate implements IntValue {
  ACTIVE(0),

  INACTIVE(1),

  DESTROYED(2);

  static final Map<Integer, Alarmstate> byCode = new HashMap<>();

  static {
        for(Alarmstate e : values()) {
            byCode.put(e.value, e);
        }
  }

  private int value;

  /**
   * 构造Alarmstate实例
   *
   * @param value 值
   */
  Alarmstate(int value) {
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
  public static Alarmstate getByCode(int code) {
    return byCode.get(code);
  }
}
