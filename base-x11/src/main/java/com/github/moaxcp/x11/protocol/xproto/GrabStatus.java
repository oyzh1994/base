package com.github.moaxcp.x11.protocol.xproto;

import com.github.moaxcp.x11.protocol.IntValue;
import java.util.HashMap;
import java.util.Map;

public enum GrabStatus implements IntValue {
  SUCCESS(0),

  ALREADY_GRABBED(1),

  INVALID_TIME(2),

  NOT_VIEWABLE(3),

  FROZEN(4);

  static final Map<Integer, GrabStatus> byCode = new HashMap<>();

  static {
        for(GrabStatus e : values()) {
            byCode.put(e.value, e);
        }
  }

  private int value;

  /**
   * 构造GrabStatus实例
   *
   * @param value 值
   */
  GrabStatus(int value) {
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
  public static GrabStatus getByCode(int code) {
    return byCode.get(code);
  }
}
