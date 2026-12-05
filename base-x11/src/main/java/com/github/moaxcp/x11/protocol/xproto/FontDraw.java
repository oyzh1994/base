package com.github.moaxcp.x11.protocol.xproto;

import com.github.moaxcp.x11.protocol.IntValue;
import java.util.HashMap;
import java.util.Map;

public enum FontDraw implements IntValue {
  LEFT_TO_RIGHT(0),

  RIGHT_TO_LEFT(1);

  static final Map<Integer, FontDraw> byCode = new HashMap<>();

  static {
        for(FontDraw e : values()) {
            byCode.put(e.value, e);
        }
  }

  private int value;

  /**
   * 构造FontDraw实例
   *
   * @param value 值
   */
  FontDraw(int value) {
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
  public static FontDraw getByCode(int code) {
    return byCode.get(code);
  }
}
