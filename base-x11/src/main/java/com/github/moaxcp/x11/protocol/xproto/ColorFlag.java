package com.github.moaxcp.x11.protocol.xproto;

import com.github.moaxcp.x11.protocol.IntValue;
import java.util.HashMap;
import java.util.Map;

public enum ColorFlag implements IntValue {
  RED(0b1),

  GREEN(0b10),

  BLUE(0b100);

  static final Map<Integer, ColorFlag> byCode = new HashMap<>();

  static {
        for(ColorFlag e : values()) {
            byCode.put(e.value, e);
        }
  }

  private int value;

  /**
   * 构造ColorFlag实例
   *
   * @param value 值
   */
  ColorFlag(int value) {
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
  public static ColorFlag getByCode(int code) {
    return byCode.get(code);
  }
}
