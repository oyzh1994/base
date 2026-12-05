package com.github.moaxcp.x11.protocol.xproto;

import com.github.moaxcp.x11.protocol.IntValue;
import java.util.HashMap;
import java.util.Map;

public enum FillRule implements IntValue {
  EVEN_ODD(0),

  WINDING(1);

  static final Map<Integer, FillRule> byCode = new HashMap<>();

  static {
        for(FillRule e : values()) {
            byCode.put(e.value, e);
        }
  }

  private int value;

  /**
   * 构造FillRule实例
   *
   * @param value 值
   */
  FillRule(int value) {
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
  public static FillRule getByCode(int code) {
    return byCode.get(code);
  }
}
