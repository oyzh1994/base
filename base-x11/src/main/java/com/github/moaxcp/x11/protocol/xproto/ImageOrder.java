package com.github.moaxcp.x11.protocol.xproto;

import com.github.moaxcp.x11.protocol.IntValue;
import java.util.HashMap;
import java.util.Map;

public enum ImageOrder implements IntValue {
  L_S_B_FIRST(0),

  M_S_B_FIRST(1);

  static final Map<Integer, ImageOrder> byCode = new HashMap<>();

  static {
        for(ImageOrder e : values()) {
            byCode.put(e.value, e);
        }
  }

  private int value;

  /**
   * 构造ImageOrder实例
   *
   * @param value 值
   */
  ImageOrder(int value) {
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
  public static ImageOrder getByCode(int code) {
    return byCode.get(code);
  }
}
