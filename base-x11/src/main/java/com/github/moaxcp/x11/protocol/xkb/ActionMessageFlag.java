package com.github.moaxcp.x11.protocol.xkb;

import com.github.moaxcp.x11.protocol.IntValue;
import java.util.HashMap;
import java.util.Map;

public enum ActionMessageFlag implements IntValue {
  ON_PRESS(0b1),

  ON_RELEASE(0b10),

  GEN_KEY_EVENT(0b100);

  static final Map<Integer, ActionMessageFlag> byCode = new HashMap<>();

  static {
        for(ActionMessageFlag e : values()) {
            byCode.put(e.value, e);
        }
  }

  private int value;

  /**
   * 构造ActionMessageFlag实例
   *
   * @param value 值
   */
  ActionMessageFlag(int value) {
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
  public static ActionMessageFlag getByCode(int code) {
    return byCode.get(code);
  }
}
