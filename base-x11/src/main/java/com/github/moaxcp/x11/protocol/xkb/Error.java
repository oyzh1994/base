package com.github.moaxcp.x11.protocol.xkb;

import com.github.moaxcp.x11.protocol.IntValue;
import java.util.HashMap;
import java.util.Map;

public enum Error implements IntValue {
  BAD_DEVICE(255),

  BAD_CLASS(254),

  BAD_ID(253);

  static final Map<Integer, Error> byCode = new HashMap<>();

  static {
        for(Error e : values()) {
            byCode.put(e.value, e);
        }
  }

  private int value;

  /**
   * 构造Error实例
   *
   * @param value 值
   */
  Error(int value) {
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
  public static Error getByCode(int code) {
    return byCode.get(code);
  }
}
