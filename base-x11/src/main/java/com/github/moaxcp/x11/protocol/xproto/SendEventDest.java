package com.github.moaxcp.x11.protocol.xproto;

import com.github.moaxcp.x11.protocol.IntValue;
import java.util.HashMap;
import java.util.Map;

public enum SendEventDest implements IntValue {
  POINTER_WINDOW(0),

  ITEM_FOCUS(1);

  static final Map<Integer, SendEventDest> byCode = new HashMap<>();

  static {
        for(SendEventDest e : values()) {
            byCode.put(e.value, e);
        }
  }

  private int value;

  /**
   * 构造SendEventDest实例
   *
   * @param value 值
   */
  SendEventDest(int value) {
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
  public static SendEventDest getByCode(int code) {
    return byCode.get(code);
  }
}
