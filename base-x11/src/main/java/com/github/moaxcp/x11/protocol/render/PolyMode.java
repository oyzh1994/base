package com.github.moaxcp.x11.protocol.render;

import com.github.moaxcp.x11.protocol.IntValue;
import java.util.HashMap;
import java.util.Map;

public enum PolyMode implements IntValue {
  PRECISE(0),

  IMPRECISE(1);

  static final Map<Integer, PolyMode> byCode = new HashMap<>();

  static {
        for(PolyMode e : values()) {
            byCode.put(e.value, e);
        }
  }

  private int value;

  /**
   * 构造PolyMode实例
   *
   * @param value 值
   */
  PolyMode(int value) {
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
  public static PolyMode getByCode(int code) {
    return byCode.get(code);
  }
}
