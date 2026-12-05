package com.github.moaxcp.x11.protocol.xproto;

import com.github.moaxcp.x11.protocol.IntValue;
import java.util.HashMap;
import java.util.Map;

public enum MapIndex implements IntValue {
  SHIFT(0),

  LOCK(1),

  CONTROL(2),

  ONE(3),

  TWO(4),

  THREE(5),

  FOUR(6),

  FIVE(7);

  static final Map<Integer, MapIndex> byCode = new HashMap<>();

  static {
        for(MapIndex e : values()) {
            byCode.put(e.value, e);
        }
  }

  private int value;

  /**
   * 构造MapIndex实例
   *
   * @param value 值
   */
  MapIndex(int value) {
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
  public static MapIndex getByCode(int code) {
    return byCode.get(code);
  }
}
