package com.github.moaxcp.x11.protocol.dpms;

import com.github.moaxcp.x11.protocol.IntValue;
import java.util.HashMap;
import java.util.Map;

public enum DPMSMode implements IntValue {
  ON(0),

  STANDBY(1),

  SUSPEND(2),

  OFF(3);

  static final Map<Integer, DPMSMode> byCode = new HashMap<>();

  static {
        for(DPMSMode e : values()) {
            byCode.put(e.value, e);
        }
  }

  private int value;

  /**
   * 构造DPMSMode实例
   *
   * @param value 值
   */
  DPMSMode(int value) {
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
  public static DPMSMode getByCode(int code) {
    return byCode.get(code);
  }
}
