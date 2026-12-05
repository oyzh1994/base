package com.github.moaxcp.x11.protocol.randr;

import com.github.moaxcp.x11.protocol.IntValue;
import java.util.HashMap;
import java.util.Map;

public enum Rotation implements IntValue {
  ROTATE0(0b1),

  ROTATE90(0b10),

  ROTATE180(0b100),

  ROTATE270(0b1000),

  REFLECT_X(0b10000),

  REFLECT_Y(0b100000);

  static final Map<Integer, Rotation> byCode = new HashMap<>();

  static {
        for(Rotation e : values()) {
            byCode.put(e.value, e);
        }
  }

  private int value;

  /**
   * 构造Rotation实例
   *
   * @param value 值
   */
  Rotation(int value) {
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
  public static Rotation getByCode(int code) {
    return byCode.get(code);
  }
}
