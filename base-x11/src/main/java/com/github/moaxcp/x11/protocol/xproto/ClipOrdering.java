package com.github.moaxcp.x11.protocol.xproto;

import com.github.moaxcp.x11.protocol.IntValue;
import java.util.HashMap;
import java.util.Map;

public enum ClipOrdering implements IntValue {
  UNSORTED(0),

  Y_SORTED(1),

  Y_X_SORTED(2),

  Y_X_BANDED(3);

  static final Map<Integer, ClipOrdering> byCode = new HashMap<>();

  static {
        for(ClipOrdering e : values()) {
            byCode.put(e.value, e);
        }
  }

  private int value;

  /**
   * 构造ClipOrdering实例
   *
   * @param value 值
   */
  ClipOrdering(int value) {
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
  public static ClipOrdering getByCode(int code) {
    return byCode.get(code);
  }
}
