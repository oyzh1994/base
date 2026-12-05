package com.github.moaxcp.x11.protocol.xfixes;

import com.github.moaxcp.x11.protocol.IntValue;
import java.util.HashMap;
import java.util.Map;

public enum SelectionEventMask implements IntValue {
  SET_SELECTION_OWNER(0b1),

  SELECTION_WINDOW_DESTROY(0b10),

  SELECTION_CLIENT_CLOSE(0b100);

  static final Map<Integer, SelectionEventMask> byCode = new HashMap<>();

  static {
        for(SelectionEventMask e : values()) {
            byCode.put(e.value, e);
        }
  }

  private int value;

  /**
   * 构造SelectionEventMask实例
   *
   * @param value 值
   */
  SelectionEventMask(int value) {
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
  public static SelectionEventMask getByCode(int code) {
    return byCode.get(code);
  }
}
