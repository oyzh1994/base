package com.github.moaxcp.x11.protocol.xkb;

import com.github.moaxcp.x11.protocol.IntValue;
import java.util.HashMap;
import java.util.Map;

public enum SAIsoLockNoAffect implements IntValue {
  CTRLS(0b1000),

  PTR(0b10000),

  GROUP(0b100000),

  MODS(0b1000000);

  static final Map<Integer, SAIsoLockNoAffect> byCode = new HashMap<>();

  static {
        for(SAIsoLockNoAffect e : values()) {
            byCode.put(e.value, e);
        }
  }

  private int value;

  /**
   * 构造SAIsoLockNoAffect实例
   *
   * @param value 值
   */
  SAIsoLockNoAffect(int value) {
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
  public static SAIsoLockNoAffect getByCode(int code) {
    return byCode.get(code);
  }
}
