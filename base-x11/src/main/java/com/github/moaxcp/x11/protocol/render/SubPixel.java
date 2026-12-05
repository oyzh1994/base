package com.github.moaxcp.x11.protocol.render;

import com.github.moaxcp.x11.protocol.IntValue;
import java.util.HashMap;
import java.util.Map;

public enum SubPixel implements IntValue {
  UNKNOWN(0),

  HORIZONTAL_R_G_B(1),

  HORIZONTAL_B_G_R(2),

  VERTICAL_R_G_B(3),

  VERTICAL_B_G_R(4),

  NONE(5);

  static final Map<Integer, SubPixel> byCode = new HashMap<>();

  static {
        for(SubPixel e : values()) {
            byCode.put(e.value, e);
        }
  }

  private int value;

  /**
   * 构造SubPixel实例
   *
   * @param value 值
   */
  SubPixel(int value) {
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
  public static SubPixel getByCode(int code) {
    return byCode.get(code);
  }
}
