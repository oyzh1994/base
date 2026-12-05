package com.github.moaxcp.x11.protocol.xproto;

import com.github.moaxcp.x11.protocol.IntValue;
import java.util.HashMap;
import java.util.Map;

public enum ColormapAlloc implements IntValue {
  NONE(0),

  ALL(1);

  static final Map<Integer, ColormapAlloc> byCode = new HashMap<>();

  static {
        for(ColormapAlloc e : values()) {
            byCode.put(e.value, e);
        }
  }

  private int value;

  /**
   * 构造ColormapAlloc实例
   *
   * @param value 值
   */
  ColormapAlloc(int value) {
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
  public static ColormapAlloc getByCode(int code) {
    return byCode.get(code);
  }
}
