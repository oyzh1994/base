package com.github.moaxcp.x11.protocol.xkb;

import com.github.moaxcp.x11.protocol.IntValue;
import java.util.HashMap;
import java.util.Map;

public enum SetOfGroups implements IntValue {
  ANY(0b10000000);

  static final Map<Integer, SetOfGroups> byCode = new HashMap<>();

  static {
        for(SetOfGroups e : values()) {
            byCode.put(e.value, e);
        }
  }

  private int value;

  /**
   * 构造SetOfGroups实例
   *
   * @param value 值
   */
  SetOfGroups(int value) {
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
  public static SetOfGroups getByCode(int code) {
    return byCode.get(code);
  }
}
