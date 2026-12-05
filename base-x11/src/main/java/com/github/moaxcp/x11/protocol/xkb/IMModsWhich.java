package com.github.moaxcp.x11.protocol.xkb;

import com.github.moaxcp.x11.protocol.IntValue;
import java.util.HashMap;
import java.util.Map;

public enum IMModsWhich implements IntValue {
  USE_COMPAT(0b10000),

  USE_EFFECTIVE(0b1000),

  USE_LOCKED(0b100),

  USE_LATCHED(0b10),

  USE_BASE(0b1);

  static final Map<Integer, IMModsWhich> byCode = new HashMap<>();

  static {
        for(IMModsWhich e : values()) {
            byCode.put(e.value, e);
        }
  }

  private int value;

  /**
   * 构造IMModsWhich实例
   *
   * @param value 值
   */
  IMModsWhich(int value) {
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
  public static IMModsWhich getByCode(int code) {
    return byCode.get(code);
  }
}
