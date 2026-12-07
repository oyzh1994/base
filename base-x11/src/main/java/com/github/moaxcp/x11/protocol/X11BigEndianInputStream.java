package com.github.moaxcp.x11.protocol;


import java.io.BufferedInputStream;
import java.io.DataInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;

public class X11BigEndianInputStream implements X11InputStream {
  private final DataInputStream in;

  /**
   * 构造X11BigEndianInputStream实例
   *
   * @param inputStream 输入流
   */
  public X11BigEndianInputStream(InputStream inputStream) {
    // peekByte/peekWith 依赖 mark/reset，socket 等流默认不支持；统一垫一层缓冲流保证可用
    InputStream markable = inputStream.markSupported()
            ? inputStream
            : new BufferedInputStream(inputStream);
    in = new DataInputStream(markable);
  }

  @Override
  public boolean readBool() throws IOException {
    return readByte() > 0;
  }

  @Override
  public byte readByte() throws IOException {
      return in.readByte();
  }

  @Override
  public byte peekByte() throws IOException {
    in.mark(1);
    try {
      return readByte();
    } finally {
      // 读取失败也要复位，避免 mark 状态污染后续读取
      in.reset();
    }
  }

  @Override
  public byte readInt8() throws IOException {
    return readByte();
  }

  @Override
  public short readInt16() throws IOException {
    return in.readShort();
  }

  @Override
  public int readInt32() throws IOException {
    return in.readInt();
  }

  @Override
  public long readInt64() throws IOException {
    return in.readLong();
  }

  @Override
  public byte readCard8() throws IOException {
    return (byte) in.readUnsignedByte();
  }

  @Override
  public short readCard16() throws IOException {
    return (short) in.readUnsignedShort();
  }

  @Override
  public int readCard32() throws IOException {
    return in.readInt();
  }

  @Override
  public long readCard64() throws IOException {
    return in.readLong();
  }

  @Override
  public float readFloat() throws IOException {
    return in.readFloat();
  }

  @Override
  public double readDouble() throws IOException {
    return in.readDouble();
  }

  @Override
  public String readString8(int length) throws IOException {
    byte[] bytes = new byte[length];
    // InputStream.read 允许短读（尤其是网络流），必须读满指定长度
    in.readFully(bytes);
    return new String(bytes, StandardCharsets.US_ASCII);
  }

  @Override
  public byte[] readVoid(int length) throws IOException {
    return readByte(length);
  }

  @Override
  public int readFd() throws IOException {
    return readInt32();
  }

  @Override
  public byte[] readPad(int length) throws IOException {
    byte[] bytes = new byte[length];
    if(length == 0) {
      return bytes;
    }
    // 复用 readFully，避免首次 read 返回 -1 时 sum=-1 导致数组越界/重复读
    in.readFully(bytes);
    return bytes;
  }

  @Override
  public void peekWith(X11InputConsumer consumer) throws IOException {
    in.mark(Integer.MAX_VALUE);
    try {
      consumer.accept(this);
    } finally {
      // consumer 抛异常时同样复位，避免流位置停留在 peek 消耗后的位置
      in.reset();
    }
  }

  @Override
  public int available() throws IOException {
    return in.available();
  }

  @Override
  public void close() throws IOException {
    in.close();
  }

  @Override
  public void mark(int readLimit) {
    in.mark(readLimit);
  }

  @Override
  public void reset() throws IOException {
    in.reset();
  }
}
