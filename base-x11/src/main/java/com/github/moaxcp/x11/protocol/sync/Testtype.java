package com.github.moaxcp.x11.protocol.sync;

import com.github.moaxcp.x11.protocol.IntValue;
import java.util.HashMap;
import java.util.Map;

public enum Testtype implements IntValue {
  POSITIVE_TRANSITION(0),

  NEGATIVE_TRANSITION(1),

  POSITIVE_COMPARISON(2),

  NEGATIVE_COMPARISON(3);

  static final Map<Integer, Testtype> byCode = new HashMap<>();

  static {
        for(Testtype e : values()) {
            byCode.put(e.value, e);
        }
  }

  private int value;

  /**
   * 构造Testtype实例
   *
   * @param value 值
   */
  Testtype(int value) {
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
  public static Testtype getByCode(int code) {
    return byCode.get(code);
  }
}
