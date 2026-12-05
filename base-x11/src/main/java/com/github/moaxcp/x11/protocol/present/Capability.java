package com.github.moaxcp.x11.protocol.present;

import com.github.moaxcp.x11.protocol.IntValue;
import java.util.HashMap;
import java.util.Map;

public enum Capability implements IntValue {
  NONE(0),

  ASYNC(0b1),

  FENCE(0b10),

  UST(0b100);

  static final Map<Integer, Capability> byCode = new HashMap<>();

  static {
        for(Capability e : values()) {
            byCode.put(e.value, e);
        }
  }

  private int value;

  /**
   * 构造Capability实例
   *
   * @param value 值
   */
  Capability(int value) {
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
  public static Capability getByCode(int code) {
    return byCode.get(code);
  }
}
