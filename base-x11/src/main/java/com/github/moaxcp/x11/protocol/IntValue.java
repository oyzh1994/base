package com.github.moaxcp.x11.protocol;

public interface IntValue {
  /**
   * 获取值
   *
   * @return 获取到的值
   */
  int getValue();

  /**
   * 判断是否为Enabled
   *
   * @param value 值
   * @return 是否满足条件
   */
  default boolean isEnabled(int value) {
    return (value & getValue()) > 0;
  }

  /**
   * 启用For
   *
   * @param value 值
   * @return 处理结果
   */
  default int enableFor(int value) {
    return value | getValue();
  }

  /**
   * 禁用For
   *
   * @param value 值
   * @return 处理结果
   */
  default int disableFor(int value) {
    return value & ~getValue();
  }
}
