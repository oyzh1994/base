package com.github.moaxcp.x11.protocol.xproto;

import com.github.moaxcp.x11.protocol.IntValue;
import java.util.HashMap;
import java.util.Map;

public enum Property implements IntValue {
  NEW_VALUE(0),

  DELETE(1);

  static final Map<Integer, Property> byCode = new HashMap<>();

  static {
        for(Property e : values()) {
            byCode.put(e.value, e);
        }
  }

  private int value;

  /**
   * 构造Property实例
   *
   * @param value 值
   */
  Property(int value) {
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
  public static Property getByCode(int code) {
    return byCode.get(code);
  }
}
