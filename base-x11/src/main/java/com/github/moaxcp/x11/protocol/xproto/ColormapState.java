package com.github.moaxcp.x11.protocol.xproto;

import com.github.moaxcp.x11.protocol.IntValue;
import java.util.HashMap;
import java.util.Map;

public enum ColormapState implements IntValue {
  UNINSTALLED(0),

  INSTALLED(1);

  static final Map<Integer, ColormapState> byCode = new HashMap<>();

  static {
        for(ColormapState e : values()) {
            byCode.put(e.value, e);
        }
  }

  private int value;

  /**
   * 构造ColormapState实例
   *
   * @param value 值
   */
  ColormapState(int value) {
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
  public static ColormapState getByCode(int code) {
    return byCode.get(code);
  }
}
