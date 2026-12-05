package com.github.moaxcp.x11.protocol;

import java.io.*;
import java.nio.charset.Charset;
import java.util.List;

public final class Utilities {
  /**
   * 转换为列表
   *
   * @param bytes 字节数组
   * @return 结果集合
   */
  public static byte[] toList(byte[] bytes) {
    if (bytes == null) {
      throw new java.lang.NullPointerException("bytes is marked non-null but is null");
    }
    return bytes.clone();
  }

  /**
   * 转换为X11输入
   *
   * @param bytes 字节数组
   * @return 处理结果
   */
  public static X11Input toX11Input(byte[] bytes) {
    if (bytes == null) {
      throw new java.lang.NullPointerException("bytes is marked non-null but is null");
    }
    return toX11Input(false, bytes);
  }

  /**
   * 转换为X11输入
   *
   * @param bigEndian bigEndian
   * @param bytes 字节数组
   * @return 处理结果
   */
  public static X11Input toX11Input(boolean bigEndian, byte[] bytes) {
    if (bytes == null) {
      throw new java.lang.NullPointerException("bytes is marked non-null but is null");
    }
    InputStream input = new BufferedInputStream(new ByteArrayInputStream(bytes));
    if (bigEndian) {
      return new X11BigEndianInputStream(input);
    } else {
      return new X11LittleEndianInputStream(input);
    }
  }

  /**
   * 转换为字符串
   *
   * @param byteList 字节列表
   * @return 结果字符串
   */
  public static String toString(byte[] byteList) {
    if (byteList == null) {
      throw new java.lang.NullPointerException("byteList is marked non-null but is null");
    }
    return new String(byteList);
  }

  /**
   * 转换为字符串
   *
   * @param byteList 字节列表
   * @param charset 字符集
   * @return 结果字符串
   */
  public static String toString(byte[] byteList, Charset charset) {
    if (byteList == null) {
      throw new java.lang.NullPointerException("byteList is marked non-null but is null");
    }
    if (charset == null) {
      throw new java.lang.NullPointerException("charset is marked non-null but is null");
    }
    return new String(byteList, charset);
  }

  /**
   * 转换为字符串
   *
   * @param byteList 字节列表
   * @param charset 字符集
   * @return 结果字符串
   */
  public static String toString(List<Byte> byteList, Charset charset) {
    if (byteList == null) {
      throw new java.lang.NullPointerException("byteList is marked non-null but is null");
    }
    if (charset == null) {
      throw new java.lang.NullPointerException("charset is marked non-null but is null");
    }
    byte[] bytes = new byte[byteList.size()];
    for (int i = 0; i < bytes.length; i++) {
      bytes[i] = byteList.get(i);
    }
    return new String(bytes, charset);
  }

  /**
   * 转换为字节列表
   *
   * @param string 字符串
   * @return 结果集合
   */
  public static byte[] toByteList(String string) {
    if (string == null) {
      throw new java.lang.NullPointerException("string is marked non-null but is null");
    }
    return toList(string.getBytes());
  }

  /**
   * 转换为字节列表
   *
   * @param string 字符串
   * @param charset 字符集
   * @return 结果集合
   */
  public static byte[] toByteList(String string, Charset charset) {
    if (string == null) {
      throw new java.lang.NullPointerException("string is marked non-null but is null");
    }
    if (charset == null) {
      throw new java.lang.NullPointerException("charset is marked non-null but is null");
    }
    return toList(string.getBytes(charset));
  }

  /**
   * 转换为字节列表
   *
   * @param event 事件
   * @return 结果集合
   */
  public static byte[] toByteList(XEvent event) {
    ByteArrayOutputStream saved = new ByteArrayOutputStream();
    X11Output out = new X11BigEndianOutputStream(saved);
    try {
      event.write(out);
    } catch (IOException e) {
      throw new UncheckedIOException(e);
    }
    return saved.toByteArray();
  }

  /**
   * 转换为字节列表
   *
   * @param majorOpcode majorOpcode
   * @param request 请求
   * @return 结果集合
   */
  public static byte[] toByteList(byte majorOpcode, XRequest request) {
    ByteArrayOutputStream saved = new ByteArrayOutputStream();
    X11Output out = new X11BigEndianOutputStream(saved);
    try {
      request.write(majorOpcode, out);
    } catch (IOException e) {
      throw new UncheckedIOException(e);
    }
    return saved.toByteArray();
  }

  /**
   * 转换为Integers
   *
   * @param bytes 字节数组
   * @return 结果集合
   */
  public static int[] toIntegers(byte[] bytes) {
    if (bytes == null) {
      throw new java.lang.NullPointerException("bytes is marked non-null but is null");
    }
    if (bytes.length % 4 != 0) {
      throw new IllegalArgumentException("bytes must have size divisible by 4 to be converted to integers got: " + bytes.length);
    }
    int[] result = new int[bytes.length / 4];
    for (int i = 0; i < bytes.length; i += 4) {
      int first = bytes[i] << 24;
      int second = bytes[i + 1] << 24 >>> 8;
      int third = bytes[i + 2] << 24 >>> 16;
      int fourth = bytes[i + 3] << 24 >>> 24;
      result[i / 4] = first | second | third | fourth;
    }
    return result;
  }

  /**
   * 获取总和
   *
   * @param values 值列表
   * @return 处理结果
   */
  public static int sum(byte[] values) {
    int result = 0;
    for (byte value : values) {
      result += value;
    }
    return result;
  }

  /**
   * 获取总和
   *
   * @param values 值列表
   * @return 处理结果
   */
  public static int sum(short[] values) {
    int result = 0;
    for (short value : values) {
      result += value;
    }
    return result;
  }

  /**
   * 构造Utilities实例
   */
  @java.lang.SuppressWarnings("all")
  private Utilities() {
    throw new java.lang.UnsupportedOperationException("This is a utility class and cannot be instantiated");
  }
}
