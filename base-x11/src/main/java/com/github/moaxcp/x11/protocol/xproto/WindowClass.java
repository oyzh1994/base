package com.github.moaxcp.x11.protocol.xproto;

import com.github.moaxcp.x11.protocol.IntValue;
import java.util.HashMap;
import java.util.Map;

public enum WindowClass implements IntValue {
  COPY_FROM_PARENT(0),

  INPUT_OUTPUT(1),

  INPUT_ONLY(2);

  static final Map<Integer, WindowClass> byCode = new HashMap<>();

  static {
        for(WindowClass e : values()) {
            byCode.put(e.value, e);
        }
  }

  private int value;

  /**
   * 构造WindowClass实例
   *
   * @param value 值
   */
  WindowClass(int value) {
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
  public static WindowClass getByCode(int code) {
    return byCode.get(code);
  }
}
