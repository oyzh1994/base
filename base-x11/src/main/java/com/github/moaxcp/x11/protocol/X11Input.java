package com.github.moaxcp.x11.protocol;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public interface X11Input {
  /**
   * 读取Bool
   *
   * @return 是否满足条件
   * @throws IOException 异常
   */
  boolean readBool() throws IOException;

  /**
   * 读取Bool
   *
   * @param length 长度
   * @return 是否满足条件
   * @throws IOException 异常
   */
  default boolean[] readBool(int length) throws IOException {
    boolean[] list = new boolean[length];
    for (int i = 0; i < length; i++) {
      list[i] = readBool();
    }
    return list;
  }

  /**
   * 读取字节
   *
   * @return 处理结果
   * @throws IOException 异常
   */
  byte readByte() throws IOException;

  /**
   * 查看字节
   *
   * @return 处理结果
   * @throws IOException 异常
   */
  byte peekByte() throws IOException;

  /**
   * 读取Int8
   *
   * @return 处理结果
   * @throws IOException 异常
   */
  byte readInt8() throws IOException;

  /**
   * 读取Int16
   *
   * @return 处理结果
   * @throws IOException 异常
   */
  short readInt16() throws IOException;

  /**
   * 读取Int32
   *
   * @return 处理结果
   * @throws IOException 异常
   */
  int readInt32() throws IOException;

  /**
   * 读取Int32
   *
   * @param length 长度
   * @return 结果集合
   * @throws IOException 异常
   */
  default int[] readInt32(int length) throws IOException {
    int[] list = new int[length];
    for (int i = 0; i < length; i++) {
      list[i] = readInt32();
    }
    return list;
  }

  /**
   * 读取Int64
   *
   * @return 处理结果
   * @throws IOException 异常
   */
  long readInt64() throws IOException;

  /**
   * 读取Card8
   *
   * @return 处理结果
   * @throws IOException 异常
   */
  byte readCard8() throws IOException;

  /**
   * 读取Card8
   *
   * @param length 长度
   * @return 结果集合
   * @throws IOException 异常
   */
  default byte[] readCard8(int length) throws IOException {
    byte[] list = new byte[length];
    for (int i = 0; i < length; i++) {
      list[i] = readCard8();
    }
    return list;
  }

  /**
   * 读取Card16
   *
   * @return 处理结果
   * @throws IOException 异常
   */
  short readCard16() throws IOException;

  /**
   * 读取Card16
   *
   * @param length 长度
   * @return 结果集合
   * @throws IOException 异常
   */
  default short[] readCard16(int length) throws IOException {
    short[] list = new short[length];
    for (int i = 0; i < length; i++) {
      list[i] = readCard16();
    }
    return list;
  }

  /**
   * 读取Card32
   *
   * @return 处理结果
   * @throws IOException 异常
   */
  int readCard32() throws IOException;

  /**
   * 读取Card32
   *
   * @param length 长度
   * @return 结果集合
   * @throws IOException 异常
   */
  default int[] readCard32(int length) throws IOException {
    int[] list = new int[length];
    for (int i = 0; i < length; i++) {
      list[i] = readCard32();
    }
    return list;
  }

  /**
   * 读取Card64
   *
   * @return 处理结果
   * @throws IOException 异常
   */
  long readCard64() throws IOException;

  /**
   * 读取Card64
   *
   * @param length 长度
   * @return 结果集合
   * @throws IOException 异常
   */
  default long[] readCard64(int length) throws IOException {
    long[] list = new long[length];
    for (int i = 0; i < length; i++) {
      list[i] = readCard64();
    }
    return list;
  }

  /**
   * 读取Float
   *
   * @return 处理结果
   * @throws IOException 异常
   */
  float readFloat() throws IOException;

  /**
   * 读取Float
   *
   * @param length 长度
   * @return 结果集合
   * @throws IOException 异常
   */
  default float[] readFloat(int length) throws IOException {
    float[] list = new float[length];
    for (int i = 0; i < length; i++) {
      list[i] = readFloat();
    }
    return list;
  }

  /**
   * 读取Double
   *
   * @return 处理结果
   * @throws IOException 异常
   */
  double readDouble() throws IOException;

  /**
   * 读取Double
   *
   * @param length 长度
   * @return 结果集合
   * @throws IOException 异常
   */
  default double[] readDouble(int length) throws IOException {
    double[] list = new double[length];
    for (int i = 0; i < length; i++) {
      list[i] = readDouble();
    }
    return list;
  }

  /**
   * 读取字符
   *
   * @param length 长度
   * @return 结果集合
   * @throws IOException 异常
   */
  default byte[] readChar(int length) throws IOException {
    byte[] list = new byte[length];
    for (int i = 0; i < length; i++) {
      list[i] = readByte();
    }
    return list;
  }

  /**
   * 读取String8
   *
   * @param length 长度
   * @return 结果字符串
   * @throws IOException 异常
   */
  String readString8(int length) throws IOException;

  /**
   * 读取字节
   *
   * @param length 长度
   * @return 结果集合
   * @throws IOException 异常
   */
  default byte[] readByte(int length) throws IOException {
    byte[] list = new byte[length];
    for (int i = 0; i < length; i++) {
      list[i] = readCard8();
    }
    return list;
  }

  /**
   * 读取Void
   *
   * @param length 长度
   * @return 结果集合
   * @throws IOException 异常
   */
  default byte[] readVoid(int length) throws IOException {
    return readByte(length);
  }

  /**
   * 读取Fd
   *
   * @return 处理结果
   * @throws IOException 异常
   */
  int readFd() throws IOException;

  /**
   * 读取Fd
   *
   * @param length 长度
   * @return 结果集合
   * @throws IOException 异常
   */
  default int[] readFd(int length) throws IOException {
    return readInt32(length);
  }

  /**
   * 读取Pad
   *
   * @param length 长度
   * @return 结果集合
   * @throws IOException 异常
   */
  byte[] readPad(int length) throws IOException;

  /**
   * 读取PadAlign
   *
   * @param forLength for长度
   * @throws IOException 异常
   */
  default void readPadAlign(int forLength) throws IOException {
    readPad(XObject.getSizeForPadAlign(forLength));
  }

  /**
   * 读取PadAlign
   *
   * @param align align
   * @param forLength for长度
   * @throws IOException 异常
   */
  default void readPadAlign(int align, int forLength) throws IOException {
    readPad(XObject.getSizeForPadAlign(align, forLength));
  }

  /**
   * 查看
   *
   * @param consumer consumer
   * @throws IOException 异常
   */
  void peekWith(X11InputConsumer consumer) throws IOException;

  /**
   * 获取available
   *
   * @return 处理结果
   * @throws IOException 异常
   */
  int available() throws IOException;

  /**
   * 读取对象
   *
   * @param reader 读取器
   * @param length 长度
   * @param <T> 泛型类型
   * @return 结果集合
   * @throws IOException 异常
   */
  default <T> List<T> readObject(XReadFunction<T> reader, int length) throws IOException {
    List<T> result = new ArrayList<>(length);
    for (int i = 0; i < length; i++) {
      T object = reader.read(this);
      result.add(object);
    }
    return List.copyOf(result);
  }
}
