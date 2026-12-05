package com.github.moaxcp.x11.protocol.xkb;

import com.github.moaxcp.x11.protocol.IntValue;
import java.util.HashMap;
import java.util.Map;

public enum CMDetail implements IntValue {
  SYM_INTERP(0b1),

  GROUP_COMPAT(0b10);

  static final Map<Integer, CMDetail> byCode = new HashMap<>();

  static {
        for(CMDetail e : values()) {
            byCode.put(e.value, e);
        }
  }

  private int value;

  /**
   * 构造CMDetail实例
   *
   * @param value 值
   */
  CMDetail(int value) {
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
  public static CMDetail getByCode(int code) {
    return byCode.get(code);
  }
}
