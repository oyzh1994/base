package com.github.moaxcp.x11.protocol.xtest;

import com.github.moaxcp.x11.protocol.IntValue;
import java.util.HashMap;
import java.util.Map;

public enum Cursor implements IntValue {
  NONE(0),

  CURRENT(1);

  static final Map<Integer, Cursor> byCode = new HashMap<>();

  static {
        for(Cursor e : values()) {
            byCode.put(e.value, e);
        }
  }

  private int value;

  /**
   * 构造Cursor实例
   *
   * @param value 值
   */
  Cursor(int value) {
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
  public static Cursor getByCode(int code) {
    return byCode.get(code);
  }
}
