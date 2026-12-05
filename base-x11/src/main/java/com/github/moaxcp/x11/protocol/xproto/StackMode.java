package com.github.moaxcp.x11.protocol.xproto;

import com.github.moaxcp.x11.protocol.IntValue;
import java.util.HashMap;
import java.util.Map;

public enum StackMode implements IntValue {
  ABOVE(0),

  BELOW(1),

  TOP_IF(2),

  BOTTOM_IF(3),

  OPPOSITE(4);

  static final Map<Integer, StackMode> byCode = new HashMap<>();

  static {
        for(StackMode e : values()) {
            byCode.put(e.value, e);
        }
  }

  private int value;

  /**
   * 构造StackMode实例
   *
   * @param value 值
   */
  StackMode(int value) {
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
  public static StackMode getByCode(int code) {
    return byCode.get(code);
  }
}
