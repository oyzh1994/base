package com.github.moaxcp.x11.protocol.present;

import com.github.moaxcp.x11.protocol.IntValue;
import java.util.HashMap;
import java.util.Map;

public enum CompleteKind implements IntValue {
  PIXMAP(0),

  NOTIFY_M_S_C(1);

  static final Map<Integer, CompleteKind> byCode = new HashMap<>();

  static {
        for(CompleteKind e : values()) {
            byCode.put(e.value, e);
        }
  }

  private int value;

  /**
   * 构造CompleteKind实例
   *
   * @param value 值
   */
  CompleteKind(int value) {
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
  public static CompleteKind getByCode(int code) {
    return byCode.get(code);
  }
}
