package com.github.moaxcp.x11.protocol.xproto;

import com.github.moaxcp.x11.protocol.IntValue;
import java.util.HashMap;
import java.util.Map;

public enum SubwindowMode implements IntValue {
  CLIP_BY_CHILDREN(0),

  INCLUDE_INFERIORS(1);

  static final Map<Integer, SubwindowMode> byCode = new HashMap<>();

  static {
        for(SubwindowMode e : values()) {
            byCode.put(e.value, e);
        }
  }

  private int value;

  /**
   * 构造SubwindowMode实例
   *
   * @param value 值
   */
  SubwindowMode(int value) {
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
  public static SubwindowMode getByCode(int code) {
    return byCode.get(code);
  }
}
