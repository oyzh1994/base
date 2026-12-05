package com.github.moaxcp.x11.protocol.xproto;

import com.github.moaxcp.x11.protocol.IntValue;
import java.util.HashMap;
import java.util.Map;

public enum Family implements IntValue {
  INTERNET(0),

  D_E_CNET(1),

  CHAOS(2),

  SERVER_INTERPRETED(5),

  INTERNET6(6);

  static final Map<Integer, Family> byCode = new HashMap<>();

  static {
        for(Family e : values()) {
            byCode.put(e.value, e);
        }
  }

  private int value;

  /**
   * 构造Family实例
   *
   * @param value 值
   */
  Family(int value) {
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
  public static Family getByCode(int code) {
    return byCode.get(code);
  }
}
