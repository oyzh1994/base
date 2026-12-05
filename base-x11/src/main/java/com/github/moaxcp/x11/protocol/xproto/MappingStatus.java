package com.github.moaxcp.x11.protocol.xproto;

import com.github.moaxcp.x11.protocol.IntValue;
import java.util.HashMap;
import java.util.Map;

public enum MappingStatus implements IntValue {
  SUCCESS(0),

  BUSY(1),

  FAILURE(2);

  static final Map<Integer, MappingStatus> byCode = new HashMap<>();

  static {
        for(MappingStatus e : values()) {
            byCode.put(e.value, e);
        }
  }

  private int value;

  /**
   * 构造MappingStatus实例
   *
   * @param value 值
   */
  MappingStatus(int value) {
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
  public static MappingStatus getByCode(int code) {
    return byCode.get(code);
  }
}
