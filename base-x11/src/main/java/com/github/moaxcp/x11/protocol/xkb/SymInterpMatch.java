package com.github.moaxcp.x11.protocol.xkb;

import com.github.moaxcp.x11.protocol.IntValue;
import java.util.HashMap;
import java.util.Map;

public enum SymInterpMatch implements IntValue {
  LEVEL_ONE_ONLY(0b10000000),

  OP_MASK(127);

  static final Map<Integer, SymInterpMatch> byCode = new HashMap<>();

  static {
        for(SymInterpMatch e : values()) {
            byCode.put(e.value, e);
        }
  }

  private int value;

  /**
   * 构造SymInterpMatch实例
   *
   * @param value 值
   */
  SymInterpMatch(int value) {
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
  public static SymInterpMatch getByCode(int code) {
    return byCode.get(code);
  }
}
