package com.github.moaxcp.x11.protocol.xproto;

import com.github.moaxcp.x11.protocol.IntValue;
import java.util.HashMap;
import java.util.Map;

public enum Motion implements IntValue {
  NORMAL(0),

  HINT(1);

  static final Map<Integer, Motion> byCode = new HashMap<>();

  static {
        for(Motion e : values()) {
            byCode.put(e.value, e);
        }
  }

  private int value;

  /**
   * 构造Motion实例
   *
   * @param value 值
   */
  Motion(int value) {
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
  public static Motion getByCode(int code) {
    return byCode.get(code);
  }
}
