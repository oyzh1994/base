package com.github.moaxcp.x11.protocol;

public final class Popcount {
  /**
   * 获取popcount
   *
   * @param value 值
   * @return 处理结果
   */
  public static int popcount(int value) {
    return Integer.bitCount(value);
  }

  /**
   * 获取popcount
   *
   * @param value 值
   * @return 处理结果
   */
  public static int popcount(long value) {
    return Long.bitCount(value);
  }

  /**
   * 构造Popcount实例
   */
  @java.lang.SuppressWarnings("all")
  private Popcount() {
    throw new java.lang.UnsupportedOperationException("This is a utility class and cannot be instantiated");
  }
}
