package com.github.moaxcp.x11.protocol.randr;

import com.github.moaxcp.x11.protocol.IntValue;
import java.util.HashMap;
import java.util.Map;

public enum SetConfig implements IntValue {
  SUCCESS(0),

  INVALID_CONFIG_TIME(1),

  INVALID_TIME(2),

  FAILED(3);

  static final Map<Integer, SetConfig> byCode = new HashMap<>();

  static {
        for(SetConfig e : values()) {
            byCode.put(e.value, e);
        }
  }

  private int value;

  /**
   * 构造SetConfig实例
   *
   * @param value 值
   */
  SetConfig(int value) {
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
  public static SetConfig getByCode(int code) {
    return byCode.get(code);
  }
}
