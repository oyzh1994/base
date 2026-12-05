package com.github.moaxcp.x11.protocol.randr;

import com.github.moaxcp.x11.protocol.IntValue;
import java.util.HashMap;
import java.util.Map;

public enum Connection implements IntValue {
  CONNECTED(0),

  DISCONNECTED(1),

  UNKNOWN(2);

  static final Map<Integer, Connection> byCode = new HashMap<>();

  static {
        for(Connection e : values()) {
            byCode.put(e.value, e);
        }
  }

  private int value;

  /**
   * 构造Connection实例
   *
   * @param value 值
   */
  Connection(int value) {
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
  public static Connection getByCode(int code) {
    return byCode.get(code);
  }
}
