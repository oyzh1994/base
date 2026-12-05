package com.github.moaxcp.x11.protocol.xkb;

import com.github.moaxcp.x11.protocol.IntValue;
import java.util.HashMap;
import java.util.Map;

public enum Groups implements IntValue {
  ANY(254),

  ALL(255);

  static final Map<Integer, Groups> byCode = new HashMap<>();

  static {
        for(Groups e : values()) {
            byCode.put(e.value, e);
        }
  }

  private int value;

  /**
   * 构造Groups实例
   *
   * @param value 值
   */
  Groups(int value) {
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
  public static Groups getByCode(int code) {
    return byCode.get(code);
  }
}
