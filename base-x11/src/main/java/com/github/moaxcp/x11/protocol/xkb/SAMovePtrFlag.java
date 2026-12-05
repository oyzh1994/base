package com.github.moaxcp.x11.protocol.xkb;

import com.github.moaxcp.x11.protocol.IntValue;
import java.util.HashMap;
import java.util.Map;

public enum SAMovePtrFlag implements IntValue {
  NO_ACCELERATION(0b1),

  MOVE_ABSOLUTE_X(0b10),

  MOVE_ABSOLUTE_Y(0b100);

  static final Map<Integer, SAMovePtrFlag> byCode = new HashMap<>();

  static {
        for(SAMovePtrFlag e : values()) {
            byCode.put(e.value, e);
        }
  }

  private int value;

  /**
   * 构造SAMovePtrFlag实例
   *
   * @param value 值
   */
  SAMovePtrFlag(int value) {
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
  public static SAMovePtrFlag getByCode(int code) {
    return byCode.get(code);
  }
}
