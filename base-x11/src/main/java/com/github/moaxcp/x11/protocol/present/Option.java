package com.github.moaxcp.x11.protocol.present;

import com.github.moaxcp.x11.protocol.IntValue;
import java.util.HashMap;
import java.util.Map;

public enum Option implements IntValue {
  NONE(0),

  ASYNC(0b1),

  COPY(0b10),

  UST(0b100),

  SUBOPTIMAL(0b1000);

  static final Map<Integer, Option> byCode = new HashMap<>();

  static {
        for(Option e : values()) {
            byCode.put(e.value, e);
        }
  }

  private int value;

  /**
   * 构造Option实例
   *
   * @param value 值
   */
  Option(int value) {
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
  public static Option getByCode(int code) {
    return byCode.get(code);
  }
}
