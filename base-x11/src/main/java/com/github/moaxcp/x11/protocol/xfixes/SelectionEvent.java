package com.github.moaxcp.x11.protocol.xfixes;

import com.github.moaxcp.x11.protocol.IntValue;
import java.util.HashMap;
import java.util.Map;

public enum SelectionEvent implements IntValue {
  SET_SELECTION_OWNER(0),

  SELECTION_WINDOW_DESTROY(1),

  SELECTION_CLIENT_CLOSE(2);

  static final Map<Integer, SelectionEvent> byCode = new HashMap<>();

  static {
        for(SelectionEvent e : values()) {
            byCode.put(e.value, e);
        }
  }

  private int value;

  /**
   * 构造SelectionEvent实例
   *
   * @param value 值
   */
  SelectionEvent(int value) {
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
  public static SelectionEvent getByCode(int code) {
    return byCode.get(code);
  }
}
