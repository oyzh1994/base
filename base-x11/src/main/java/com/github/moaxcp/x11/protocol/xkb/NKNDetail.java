package com.github.moaxcp.x11.protocol.xkb;

import com.github.moaxcp.x11.protocol.IntValue;
import java.util.HashMap;
import java.util.Map;

public enum NKNDetail implements IntValue {
  KEYCODES(0b1),

  GEOMETRY(0b10),

  DEVICE_I_D(0b100);

  static final Map<Integer, NKNDetail> byCode = new HashMap<>();

  static {
        for(NKNDetail e : values()) {
            byCode.put(e.value, e);
        }
  }

  private int value;

  /**
   * 构造NKNDetail实例
   *
   * @param value 值
   */
  NKNDetail(int value) {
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
  public static NKNDetail getByCode(int code) {
    return byCode.get(code);
  }
}
