package com.github.moaxcp.x11.protocol;

import java.util.List;

public interface XObject {
  /**
   * 获取大小
   *
   * @param objects objects
   * @param <T> 泛型类型
   * @return 处理结果
   */
  static <T extends XObject> int sizeOf(List<T> objects) {
    return objects.stream()
      .mapToInt(XObject::getSize)
      .sum();
  }

  /**
   * 获取大小ForPadAlign
   *
   * @param size 大小
   * @return 获取到的大小ForPadAlign
   */
  static int getSizeForPadAlign(int size) {
    return getSizeForPadAlign(4, size);
  }

  /**
   * 获取大小ForPadAlign
   *
   * @param align align
   * @param size 大小
   * @return 获取到的大小ForPadAlign
   */
  static int getSizeForPadAlign(int align, int size) {
    return (align - size % align) % align;
  }

  /**
   * length of object expressed in units of 4 bytes
   *
   * @return
   */
  int getSize();

  /**
   * 获取Plugin名称
   *
   * @return 获取到的Plugin名称
   */
  String getPluginName();
}
