package com.github.moaxcp.x11.protocol.xkb;

import com.github.moaxcp.x11.protocol.IntValue;
import java.util.HashMap;
import java.util.Map;

public enum SwitchScreenFlag implements IntValue {
  APPLICATION(0b1),

  ABSOLUTE(0b100);

  static final Map<Integer, SwitchScreenFlag> byCode = new HashMap<>();

  static {
        for(SwitchScreenFlag e : values()) {
            byCode.put(e.value, e);
        }
  }

  private int value;

  /**
   * 构造SwitchScreenFlag实例
   *
   * @param value 值
   */
  SwitchScreenFlag(int value) {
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
  public static SwitchScreenFlag getByCode(int code) {
    return byCode.get(code);
  }
}
