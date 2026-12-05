package com.github.moaxcp.x11.protocol.present;

import com.github.moaxcp.x11.protocol.IntValue;
import java.util.HashMap;
import java.util.Map;

public enum CompleteMode implements IntValue {
  COPY(0),

  FLIP(1),

  SKIP(2),

  SUBOPTIMAL_COPY(3);

  static final Map<Integer, CompleteMode> byCode = new HashMap<>();

  static {
        for(CompleteMode e : values()) {
            byCode.put(e.value, e);
        }
  }

  private int value;

  /**
   * 构造CompleteMode实例
   *
   * @param value 值
   */
  CompleteMode(int value) {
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
  public static CompleteMode getByCode(int code) {
    return byCode.get(code);
  }
}
