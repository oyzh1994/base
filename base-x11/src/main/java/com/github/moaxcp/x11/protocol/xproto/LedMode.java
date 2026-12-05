package com.github.moaxcp.x11.protocol.xproto;

import com.github.moaxcp.x11.protocol.IntValue;
import java.util.HashMap;
import java.util.Map;

public enum LedMode implements IntValue {
  OFF(0),

  ON(1);

  static final Map<Integer, LedMode> byCode = new HashMap<>();

  static {
        for(LedMode e : values()) {
            byCode.put(e.value, e);
        }
  }

  private int value;

  /**
   * 构造LedMode实例
   *
   * @param value 值
   */
  LedMode(int value) {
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
  public static LedMode getByCode(int code) {
    return byCode.get(code);
  }
}
