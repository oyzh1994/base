package com.github.moaxcp.x11.protocol.res;

import com.github.moaxcp.x11.protocol.IntValue;
import java.util.HashMap;
import java.util.Map;

public enum ClientIdMask implements IntValue {
  CLIENT_X_I_D(0b1),

  LOCAL_CLIENT_P_I_D(0b10);

  static final Map<Integer, ClientIdMask> byCode = new HashMap<>();

  static {
        for(ClientIdMask e : values()) {
            byCode.put(e.value, e);
        }
  }

  private int value;

  /**
   * 构造ClientIdMask实例
   *
   * @param value 值
   */
  ClientIdMask(int value) {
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
  public static ClientIdMask getByCode(int code) {
    return byCode.get(code);
  }
}
