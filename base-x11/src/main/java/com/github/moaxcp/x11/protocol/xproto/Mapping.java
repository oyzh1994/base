package com.github.moaxcp.x11.protocol.xproto;

import com.github.moaxcp.x11.protocol.IntValue;
import java.util.HashMap;
import java.util.Map;

public enum Mapping implements IntValue {
  MODIFIER(0),

  KEYBOARD(1),

  POINTER(2);

  static final Map<Integer, Mapping> byCode = new HashMap<>();

  static {
        for(Mapping e : values()) {
            byCode.put(e.value, e);
        }
  }

  private int value;

  /**
   * 构造Mapping实例
   *
   * @param value 值
   */
  Mapping(int value) {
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
  public static Mapping getByCode(int code) {
    return byCode.get(code);
  }
}
