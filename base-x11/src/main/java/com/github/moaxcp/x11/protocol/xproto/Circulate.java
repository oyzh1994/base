package com.github.moaxcp.x11.protocol.xproto;

import com.github.moaxcp.x11.protocol.IntValue;
import java.util.HashMap;
import java.util.Map;

public enum Circulate implements IntValue {
  RAISE_LOWEST(0),

  LOWER_HIGHEST(1);

  static final Map<Integer, Circulate> byCode = new HashMap<>();

  static {
        for(Circulate e : values()) {
            byCode.put(e.value, e);
        }
  }

  private int value;

  /**
   * 构造Circulate实例
   *
   * @param value 值
   */
  Circulate(int value) {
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
  public static Circulate getByCode(int code) {
    return byCode.get(code);
  }
}
