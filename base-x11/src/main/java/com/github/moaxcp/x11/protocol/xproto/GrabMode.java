package com.github.moaxcp.x11.protocol.xproto;

import com.github.moaxcp.x11.protocol.IntValue;
import java.util.HashMap;
import java.util.Map;

public enum GrabMode implements IntValue {
  SYNC(0),

  ASYNC(1);

  static final Map<Integer, GrabMode> byCode = new HashMap<>();

  static {
        for(GrabMode e : values()) {
            byCode.put(e.value, e);
        }
  }

  private int value;

  /**
   * 构造GrabMode实例
   *
   * @param value 值
   */
  GrabMode(int value) {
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
  public static GrabMode getByCode(int code) {
    return byCode.get(code);
  }
}
