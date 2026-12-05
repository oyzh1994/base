package com.github.moaxcp.x11.protocol.xfixes;

import com.github.moaxcp.x11.protocol.IntValue;
import java.util.HashMap;
import java.util.Map;

public enum SaveSetTarget implements IntValue {
  NEAREST(0),

  ROOT(1);

  static final Map<Integer, SaveSetTarget> byCode = new HashMap<>();

  static {
        for(SaveSetTarget e : values()) {
            byCode.put(e.value, e);
        }
  }

  private int value;

  /**
   * 构造SaveSetTarget实例
   *
   * @param value 值
   */
  SaveSetTarget(int value) {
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
  public static SaveSetTarget getByCode(int code) {
    return byCode.get(code);
  }
}
