package com.github.moaxcp.x11.protocol.xkb;

import com.github.moaxcp.x11.protocol.IntValue;
import java.util.HashMap;
import java.util.Map;

public enum SetOfGroup implements IntValue {
  GROUP1(0b1),

  GROUP2(0b10),

  GROUP3(0b100),

  GROUP4(0b1000);

  static final Map<Integer, SetOfGroup> byCode = new HashMap<>();

  static {
        for(SetOfGroup e : values()) {
            byCode.put(e.value, e);
        }
  }

  private int value;

  /**
   * 构造SetOfGroup实例
   *
   * @param value 值
   */
  SetOfGroup(int value) {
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
  public static SetOfGroup getByCode(int code) {
    return byCode.get(code);
  }
}
