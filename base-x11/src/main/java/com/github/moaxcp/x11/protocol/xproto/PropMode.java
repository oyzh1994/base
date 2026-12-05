package com.github.moaxcp.x11.protocol.xproto;

import com.github.moaxcp.x11.protocol.IntValue;
import java.util.HashMap;
import java.util.Map;

public enum PropMode implements IntValue {
  REPLACE(0),

  PREPEND(1),

  APPEND(2);

  static final Map<Integer, PropMode> byCode = new HashMap<>();

  static {
        for(PropMode e : values()) {
            byCode.put(e.value, e);
        }
  }

  private int value;

  /**
   * 构造PropMode实例
   *
   * @param value 值
   */
  PropMode(int value) {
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
  public static PropMode getByCode(int code) {
    return byCode.get(code);
  }
}
