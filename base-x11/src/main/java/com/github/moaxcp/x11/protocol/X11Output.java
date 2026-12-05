package com.github.moaxcp.x11.protocol;

import java.io.IOException;

public interface X11Output {
  /**
   * 写入Bool
   *
   * @param bool bool
   * @throws IOException 异常
   */
  void writeBool(boolean bool) throws IOException;

  /**
   * 写入Bool
   *
   * @param bool bool
   * @throws IOException 异常
   */
  default void writeBool(boolean[] bool) throws IOException {
    for (boolean value : bool) {
      writeBool(value);
    }
  }

  /**
   * 写入字节
   *
   * @param b 参数
   * @throws IOException 异常
   */
  void writeByte(byte b) throws IOException;

  /**
   * 写入Int8
   *
   * @param int8 int8
   * @throws IOException 异常
   */
  void writeInt8(byte int8) throws IOException;

  /**
   * 写入Int16
   *
   * @param int16 int16
   * @throws IOException 异常
   */
  void writeInt16(short int16) throws IOException;

  /**
   * 写入Int32
   *
   * @param int32 int32
   * @throws IOException 异常
   */
  void writeInt32(int int32) throws IOException;

  /**
   * 写入Int32
   *
   * @param int32 int32
   * @throws IOException 异常
   */
  default void writeInt32(int[] int32) throws IOException {
    for (int value : int32) {
      writeInt32(value);
    }
  }

  /**
   * 写入Int64
   *
   * @param int64 int64
   * @throws IOException 异常
   */
  void writeInt64(long int64) throws IOException;

  /**
   * 写入Card8
   *
   * @param card8 card8
   * @throws IOException 异常
   */
  void writeCard8(byte card8) throws IOException;

  /**
   * 写入Card8
   *
   * @param card8 card8
   * @throws IOException 异常
   */
  default void writeCard8(byte[] card8) throws IOException {
    for (byte value : card8) {
      writeCard8(value);
    }
  }

  /**
   * 写入Card16
   *
   * @param card16 card16
   * @throws IOException 异常
   */
  void writeCard16(short card16) throws IOException;

  /**
   * 写入Card16
   *
   * @param card16 card16
   * @throws IOException 异常
   */
  default void writeCard16(short[] card16) throws IOException {
    for (short value : card16) {
      writeCard16(value);
    }
  }

  /**
   * 写入Card32
   *
   * @param card32 card32
   * @throws IOException 异常
   */
  void writeCard32(int card32) throws IOException;

  /**
   * 写入Card32
   *
   * @param card32 card32
   * @throws IOException 异常
   */
  default void writeCard32(int[] card32) throws IOException {
    for (int value : card32) {
      writeCard32(value);
    }
  }

  /**
   * 写入Card64
   *
   * @param card64 card64
   * @throws IOException 异常
   */
  void writeCard64(long card64) throws IOException;

  /**
   * 写入Card64
   *
   * @param card64 card64
   * @throws IOException 异常
   */
  default void writeCard64(long[] card64) throws IOException {
    for (long value : card64) {
      writeCard64(value);
    }
  }

  /**
   * 写入Float
   *
   * @param f f
   * @throws IOException 异常
   */
  void writeFloat(float f) throws IOException;

  /**
   * 写入Float
   *
   * @param f f
   * @throws IOException 异常
   */
  default void writeFloat(float[] f) throws IOException {
    for (float value : f) {
      writeFloat(value);
    }
  }

  /**
   * 写入Double
   *
   * @param d d
   * @throws IOException 异常
   */
  void writeDouble(double d) throws IOException;

  /**
   * 写入Double
   *
   * @param d d
   * @throws IOException 异常
   */
  default void writeDouble(double[] d) throws IOException {
    for (double value : d) {
      writeDouble(value);
    }
  }

  /**
   * 写入字符
   *
   * @param string 字符串
   * @throws IOException 异常
   */
  default void writeChar(byte[] string) throws IOException {
    writeByte(string);
  }

  /**
   * 写入String8
   *
   * @param string 字符串
   * @throws IOException 异常
   */
  void writeString8(String string) throws IOException;

  /**
   * 写入字节
   *
   * @param bytes 字节数组
   * @throws IOException 异常
   */
  default void writeByte(byte[] bytes) throws IOException {
    for (byte value : bytes) {
      writeByte(value);
    }
  }

  /**
   * 写入Void
   *
   * @param bytes 字节数组
   * @throws IOException 异常
   */
  default void writeVoid(byte[] bytes) throws IOException {
    writeByte(bytes);
  }

  /**
   * 写入Fd
   *
   * @param fd fd
   * @throws IOException 异常
   */
  void writeFd(int fd) throws IOException;

  /**
   * 写入Fd
   *
   * @param fd fd
   * @throws IOException 异常
   */
  default void writeFd(int[] fd) throws IOException {
    writeInt32(fd);
  }

  /**
   * 写入Pad
   *
   * @param length 长度
   * @throws IOException 异常
   */
  default void writePad(int length) throws IOException {
    writeByte(new byte[length]);
  }

  /**
   * 写入PadAlign
   *
   * @param forLength for长度
   * @throws IOException 异常
   */
  default void writePadAlign(int forLength) throws IOException {
    writePad(XObject.getSizeForPadAlign(forLength));
  }

  /**
   * 写入PadAlign
   *
   * @param pad pad
   * @param forLength for长度
   * @throws IOException 异常
   */
  default void writePadAlign(int pad, int forLength) throws IOException {
    writePad(XObject.getSizeForPadAlign(pad, forLength));
  }
}
