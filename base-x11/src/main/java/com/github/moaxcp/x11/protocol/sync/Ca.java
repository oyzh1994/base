package com.github.moaxcp.x11.protocol.sync;

import com.github.moaxcp.x11.protocol.IntValue;
import java.util.HashMap;
import java.util.Map;

public enum Ca implements IntValue {
  COUNTER(0b1),

  VALUE_TYPE(0b10),

  VALUE(0b100),

  TEST_TYPE(0b1000),

  DELTA(0b10000),

  EVENTS(0b100000);

  static final Map<Integer, Ca> byCode = new HashMap<>();

  static {
        for(Ca e : values()) {
            byCode.put(e.value, e);
        }
  }

  private int value;

  /**
   * 构造Ca实例
   *
   * @param value 值
   */
  Ca(int value) {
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
  public static Ca getByCode(int code) {
    return byCode.get(code);
  }
}
