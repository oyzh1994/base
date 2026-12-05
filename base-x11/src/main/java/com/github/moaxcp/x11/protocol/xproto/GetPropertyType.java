package com.github.moaxcp.x11.protocol.xproto;

import com.github.moaxcp.x11.protocol.IntValue;
import java.util.HashMap;
import java.util.Map;

public enum GetPropertyType implements IntValue {
  ANY(0);

  static final Map<Integer, GetPropertyType> byCode = new HashMap<>();

  static {
        for(GetPropertyType e : values()) {
            byCode.put(e.value, e);
        }
  }

  private int value;

  /**
   * 构造GetPropertyType实例
   *
   * @param value 值
   */
  GetPropertyType(int value) {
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
  public static GetPropertyType getByCode(int code) {
    return byCode.get(code);
  }
}
