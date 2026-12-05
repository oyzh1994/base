package com.github.moaxcp.x11.protocol.xkb;

import com.github.moaxcp.x11.protocol.IntValue;
import java.util.HashMap;
import java.util.Map;

public enum AXNDetail implements IntValue {
  S_K_PRESS(0b1),

  S_K_ACCEPT(0b10),

  S_K_REJECT(0b100),

  S_K_RELEASE(0b1000),

  B_K_ACCEPT(0b10000),

  B_K_REJECT(0b100000),

  A_X_K_WARNING(0b1000000);

  static final Map<Integer, AXNDetail> byCode = new HashMap<>();

  static {
        for(AXNDetail e : values()) {
            byCode.put(e.value, e);
        }
  }

  private int value;

  /**
   * 构造AXNDetail实例
   *
   * @param value 值
   */
  AXNDetail(int value) {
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
  public static AXNDetail getByCode(int code) {
    return byCode.get(code);
  }
}
