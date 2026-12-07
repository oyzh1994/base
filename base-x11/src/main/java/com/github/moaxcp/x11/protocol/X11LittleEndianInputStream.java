package com.github.moaxcp.x11.protocol;

import java.io.BufferedInputStream;
import java.io.EOFException;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;

import static com.github.moaxcp.x11.protocol.LittleEndian.*;

public class X11LittleEndianInputStream implements X11InputStream {
  private final InputStream in;

  private final byte[] buffer = new byte[8];

  /**
   * 构造X11LittleEndianInputStream实例
   *
   * @param inputStream 输入流
   */
  public X11LittleEndianInputStream(InputStream inputStream) {
    // peekByte/peekWith 依赖 mark/reset，socket 等流默认不支持；统一垫一层缓冲流保证可用
    in = inputStream.markSupported()
            ? inputStream
            : new BufferedInputStream(inputStream);
  }

  @Override
  public boolean readBool() throws IOException {
    return readByte() > 0;
  }

  @Override
  public byte readByte() throws IOException {
    var read = in.read();
    if (read == -1) {
      throw new EOFException();
    }
    return (byte) read;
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
    if (in.readNBytes(buffer, 0, 2) != 2) {
      throw new EOFException("could not read 2 bytes for int16");
    }
    return toShort(buffer);
  }

  @Override
  public int readInt32() throws IOException {
    if (in.readNBytes(buffer, 0, 4) != 4) {
      throw new EOFException("could not read 4 bytes for int32");
    }
    return toInt(buffer);
  }

  @Override
  public long readInt64() throws IOException {
    if (in.readNBytes(buffer, 0, 8) != 8) {
      throw new EOFException("could not read 8 bytes for int64");
    }
    return toLong(buffer);
  }

  @Override
  public byte readCard8() throws IOException {
    return readByte();
  }

  @Override
  public short readCard16() throws IOException {
    return readInt16();
  }

  @Override
  public int readCard32() throws IOException {
    return readInt32();
  }

  @Override
  public long readCard64() throws IOException {
    return readInt64();
  }

  @Override
  public float readFloat() throws IOException {
    if (in.readNBytes(buffer, 0, 4) != 4) {
      throw new EOFException("could not read 4 bytes for float");
    }
    return toFloat(buffer);
  }

  @Override
  public double readDouble() throws IOException {
    if (in.readNBytes(buffer, 0, 8) != 8) {
      throw new EOFException("could not read 8 bytes for double");
    }
    return toDouble(buffer);
  }

  @Override
  public String readString8(int length) throws IOException {
    byte[] bytes = new byte[length];
    if (in.readNBytes(bytes, 0, length) != length) {
      throw new EOFException("could not read " + length + " bytes for string8");
    }
    return new String(bytes, StandardCharsets.US_ASCII);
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
    if (in.readNBytes(bytes, 0, length) != length) {
      throw new EOFException("could not read " + length + " bytes for pad");
    }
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
