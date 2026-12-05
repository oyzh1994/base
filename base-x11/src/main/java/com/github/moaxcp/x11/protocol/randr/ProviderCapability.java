package com.github.moaxcp.x11.protocol.randr;

import com.github.moaxcp.x11.protocol.IntValue;
import java.util.HashMap;
import java.util.Map;

public enum ProviderCapability implements IntValue {
  SOURCE_OUTPUT(0b1),

  SINK_OUTPUT(0b10),

  SOURCE_OFFLOAD(0b100),

  SINK_OFFLOAD(0b1000);

  static final Map<Integer, ProviderCapability> byCode = new HashMap<>();

  static {
        for(ProviderCapability e : values()) {
            byCode.put(e.value, e);
        }
  }

  private int value;

  /**
   * 构造ProviderCapability实例
   *
   * @param value 值
   */
  ProviderCapability(int value) {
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
  public static ProviderCapability getByCode(int code) {
    return byCode.get(code);
  }
}
