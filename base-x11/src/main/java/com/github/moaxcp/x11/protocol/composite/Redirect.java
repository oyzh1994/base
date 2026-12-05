package com.github.moaxcp.x11.protocol.composite;

import com.github.moaxcp.x11.protocol.IntValue;
import java.util.HashMap;
import java.util.Map;

public enum Redirect implements IntValue {
  AUTOMATIC(0),

  MANUAL(1);

  static final Map<Integer, Redirect> byCode = new HashMap<>();

  static {
        for(Redirect e : values()) {
            byCode.put(e.value, e);
        }
  }

  private int value;

  /**
   * 构造Redirect实例
   *
   * @param value 值
   */
  Redirect(int value) {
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
  public static Redirect getByCode(int code) {
    return byCode.get(code);
  }
}
