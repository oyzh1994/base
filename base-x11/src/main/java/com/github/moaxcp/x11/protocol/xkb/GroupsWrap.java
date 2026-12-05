package com.github.moaxcp.x11.protocol.xkb;

import com.github.moaxcp.x11.protocol.IntValue;
import java.util.HashMap;
import java.util.Map;

public enum GroupsWrap implements IntValue {
  WRAP_INTO_RANGE(0),

  CLAMP_INTO_RANGE(0b1000000),

  REDIRECT_INTO_RANGE(0b10000000);

  static final Map<Integer, GroupsWrap> byCode = new HashMap<>();

  static {
        for(GroupsWrap e : values()) {
            byCode.put(e.value, e);
        }
  }

  private int value;

  /**
   * 构造GroupsWrap实例
   *
   * @param value 值
   */
  GroupsWrap(int value) {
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
  public static GroupsWrap getByCode(int code) {
    return byCode.get(code);
  }
}
