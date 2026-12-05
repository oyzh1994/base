package com.github.moaxcp.x11.protocol.xkb;

import com.github.moaxcp.x11.protocol.IntValue;
import java.util.HashMap;
import java.util.Map;

public enum BellClassResult implements IntValue {
  KBD_FEEDBACK_CLASS(0),

  BELL_FEEDBACK_CLASS(5);

  static final Map<Integer, BellClassResult> byCode = new HashMap<>();

  static {
        for(BellClassResult e : values()) {
            byCode.put(e.value, e);
        }
  }

  private int value;

  /**
   * 构造BellClassResult实例
   *
   * @param value 值
   */
  BellClassResult(int value) {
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
  public static BellClassResult getByCode(int code) {
    return byCode.get(code);
  }
}
