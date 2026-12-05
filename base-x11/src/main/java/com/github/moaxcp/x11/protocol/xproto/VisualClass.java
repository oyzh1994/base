package com.github.moaxcp.x11.protocol.xproto;

import com.github.moaxcp.x11.protocol.IntValue;
import java.util.HashMap;
import java.util.Map;

public enum VisualClass implements IntValue {
  STATIC_GRAY(0),

  GRAY_SCALE(1),

  STATIC_COLOR(2),

  PSEUDO_COLOR(3),

  TRUE_COLOR(4),

  DIRECT_COLOR(5);

  static final Map<Integer, VisualClass> byCode = new HashMap<>();

  static {
        for(VisualClass e : values()) {
            byCode.put(e.value, e);
        }
  }

  private int value;

  /**
   * 构造VisualClass实例
   *
   * @param value 值
   */
  VisualClass(int value) {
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
  public static VisualClass getByCode(int code) {
    return byCode.get(code);
  }
}
