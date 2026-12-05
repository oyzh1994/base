package com.github.moaxcp.x11.protocol.xproto;

import com.github.moaxcp.x11.protocol.IntValue;
import java.util.HashMap;
import java.util.Map;

public enum BackingStore implements IntValue {
  NOT_USEFUL(0),

  WHEN_MAPPED(1),

  ALWAYS(2);

  static final Map<Integer, BackingStore> byCode = new HashMap<>();

  static {
        for(BackingStore e : values()) {
            byCode.put(e.value, e);
        }
  }

  private int value;

  /**
   * 构造BackingStore实例
   *
   * @param value 值
   */
  BackingStore(int value) {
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
  public static BackingStore getByCode(int code) {
    return byCode.get(code);
  }
}
