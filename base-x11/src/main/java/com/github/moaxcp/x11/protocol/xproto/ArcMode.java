package com.github.moaxcp.x11.protocol.xproto;

import com.github.moaxcp.x11.protocol.IntValue;
import java.util.HashMap;
import java.util.Map;

public enum ArcMode implements IntValue {
  CHORD(0),

  PIE_SLICE(1);

  static final Map<Integer, ArcMode> byCode = new HashMap<>();

  static {
        for(ArcMode e : values()) {
            byCode.put(e.value, e);
        }
  }

  private int value;

  /**
   * 构造ArcMode实例
   *
   * @param value 值
   */
  ArcMode(int value) {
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
  public static ArcMode getByCode(int code) {
    return byCode.get(code);
  }
}
