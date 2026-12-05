package com.github.moaxcp.x11.protocol.xproto;

import com.github.moaxcp.x11.protocol.IntValue;
import java.util.HashMap;
import java.util.Map;

public enum ImageFormat implements IntValue {
  X_Y_BITMAP(0),

  X_Y_PIXMAP(1),

  Z_PIXMAP(2);

  static final Map<Integer, ImageFormat> byCode = new HashMap<>();

  static {
        for(ImageFormat e : values()) {
            byCode.put(e.value, e);
        }
  }

  private int value;

  /**
   * 构造ImageFormat实例
   *
   * @param value 值
   */
  ImageFormat(int value) {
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
  public static ImageFormat getByCode(int code) {
    return byCode.get(code);
  }
}
