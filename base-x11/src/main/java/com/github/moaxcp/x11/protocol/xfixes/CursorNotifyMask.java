package com.github.moaxcp.x11.protocol.xfixes;

import com.github.moaxcp.x11.protocol.IntValue;
import java.util.HashMap;
import java.util.Map;

public enum CursorNotifyMask implements IntValue {
  DISPLAY_CURSOR(0b1);

  static final Map<Integer, CursorNotifyMask> byCode = new HashMap<>();

  static {
        for(CursorNotifyMask e : values()) {
            byCode.put(e.value, e);
        }
  }

  private int value;

  /**
   * 构造CursorNotifyMask实例
   *
   * @param value 值
   */
  CursorNotifyMask(int value) {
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
  public static CursorNotifyMask getByCode(int code) {
    return byCode.get(code);
  }
}
