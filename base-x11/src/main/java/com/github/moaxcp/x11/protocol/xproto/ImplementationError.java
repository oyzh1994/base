package com.github.moaxcp.x11.protocol.xproto;

import com.github.moaxcp.x11.protocol.X11Input;
import com.github.moaxcp.x11.protocol.X11Output;
import com.github.moaxcp.x11.protocol.XError;
import java.io.IOException;

public final class ImplementationError implements XError {
  public static final String PLUGIN_NAME = "xproto";
  public static final byte CODE = 1;
  private final byte firstErrorOffset;
  private final short sequenceNumber;
  private final int badValue;
  private final short minorOpcode;
  private final byte majorOpcode;

  @Override
  public byte getCode() {
    return (byte) (firstErrorOffset + CODE);
  }

  /**
   * 读取Implementation错误
   *
   * @param firstErrorOffset first错误偏移量
   * @param in in
   * @return 处理结果
   * @throws IOException 异常
   */
  public static ImplementationError readImplementationError(byte firstErrorOffset, X11Input in) throws IOException {
    ImplementationError.ImplementationErrorBuilder javaBuilder = ImplementationError.builder();
    short sequenceNumber = in.readCard16();
    int badValue = in.readCard32();
    short minorOpcode = in.readCard16();
    byte majorOpcode = in.readCard8();
    byte[] pad6 = in.readPad(1);
    byte[] pad7 = in.readPad(20);
    javaBuilder.sequenceNumber(sequenceNumber);
    javaBuilder.badValue(badValue);
    javaBuilder.minorOpcode(minorOpcode);
    javaBuilder.majorOpcode(majorOpcode);
    javaBuilder.firstErrorOffset(firstErrorOffset);
    return javaBuilder.build();
  }

  @Override
  public void write(X11Output out) throws IOException {
    out.writeCard8(getResponseCode());
    out.writeCard8(getCode());
    out.writeCard16(sequenceNumber);
    out.writeCard32(badValue);
    out.writeCard16(minorOpcode);
    out.writeCard8(majorOpcode);
    out.writePad(1);
    out.writePad(20);
  }

  @Override
  public int getSize() {
    return 32;
  }

  /**
   * 获取Plugin名称
   *
   * @return 获取到的Plugin名称
   */
  public String getPluginName() {
    return PLUGIN_NAME;
  }


  public static class ImplementationErrorBuilder {
    @java.lang.SuppressWarnings("all")
    private byte firstErrorOffset;
    @java.lang.SuppressWarnings("all")
    private short sequenceNumber;
    @java.lang.SuppressWarnings("all")
    private int badValue;
    @java.lang.SuppressWarnings("all")
    private short minorOpcode;
    @java.lang.SuppressWarnings("all")
    private byte majorOpcode;

    /**
     * 获取大小
     *
     * @return 获取到的大小
     */
    public int getSize() {
      return 32;
    }

    /**
     * 构造ImplementationErrorBuilder实例
     */
    @java.lang.SuppressWarnings("all")
    ImplementationErrorBuilder() {
    }

    /**
     *
     * @param firstErrorOffset first错误偏移量
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public ImplementationError.ImplementationErrorBuilder firstErrorOffset(final byte firstErrorOffset) {
      this.firstErrorOffset = firstErrorOffset;
      return this;
    }

    /**
     *
     * @param sequenceNumber sequence数值
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public ImplementationError.ImplementationErrorBuilder sequenceNumber(final short sequenceNumber) {
      this.sequenceNumber = sequenceNumber;
      return this;
    }

    /**
     *
     * @param badValue bad值
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public ImplementationError.ImplementationErrorBuilder badValue(final int badValue) {
      this.badValue = badValue;
      return this;
    }

    /**
     *
     * @param minorOpcode minorOpcode
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public ImplementationError.ImplementationErrorBuilder minorOpcode(final short minorOpcode) {
      this.minorOpcode = minorOpcode;
      return this;
    }

    /**
     *
     * @param majorOpcode majorOpcode
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public ImplementationError.ImplementationErrorBuilder majorOpcode(final byte majorOpcode) {
      this.majorOpcode = majorOpcode;
      return this;
    }

    /**
     * 构建
     *
     * @return 处理结果
     */
    @java.lang.SuppressWarnings("all")
    public ImplementationError build() {
      return new ImplementationError(this.firstErrorOffset, this.sequenceNumber, this.badValue, this.minorOpcode, this.majorOpcode);
    }

    @java.lang.Override
    @java.lang.SuppressWarnings("all")
    public java.lang.String toString() {
      return "ImplementationError.ImplementationErrorBuilder(firstErrorOffset=" + this.firstErrorOffset + ", sequenceNumber=" + this.sequenceNumber + ", badValue=" + this.badValue + ", minorOpcode=" + this.minorOpcode + ", majorOpcode=" + this.majorOpcode + ")";
    }
  }

  /**
   * 构造ImplementationError实例
   *
   * @param firstErrorOffset first错误偏移量
   * @param sequenceNumber sequence数值
   * @param badValue bad值
   * @param minorOpcode minorOpcode
   * @param majorOpcode majorOpcode
   */
  @java.lang.SuppressWarnings("all")
  ImplementationError(final byte firstErrorOffset, final short sequenceNumber, final int badValue, final short minorOpcode, final byte majorOpcode) {
    this.firstErrorOffset = firstErrorOffset;
    this.sequenceNumber = sequenceNumber;
    this.badValue = badValue;
    this.minorOpcode = minorOpcode;
    this.majorOpcode = majorOpcode;
  }

  /**
   * 获取构建器
   *
   * @return 处理结果
   */
  @java.lang.SuppressWarnings("all")
  public static ImplementationError.ImplementationErrorBuilder builder() {
    return new ImplementationError.ImplementationErrorBuilder();
  }

  /**
   * 获取First错误偏移量
   *
   * @return 获取到的First错误偏移量
   */
  @java.lang.SuppressWarnings("all")
  public byte getFirstErrorOffset() {
    return this.firstErrorOffset;
  }

  /**
   * 获取Sequence数值
   *
   * @return 获取到的Sequence数值
   */
  @java.lang.SuppressWarnings("all")
  public short getSequenceNumber() {
    return this.sequenceNumber;
  }

  /**
   * 获取Bad值
   *
   * @return 获取到的Bad值
   */
  @java.lang.SuppressWarnings("all")
  public int getBadValue() {
    return this.badValue;
  }

  /**
   * 获取MinorOpcode
   *
   * @return 获取到的MinorOpcode
   */
  @java.lang.SuppressWarnings("all")
  public short getMinorOpcode() {
    return this.minorOpcode;
  }

  /**
   * 获取MajorOpcode
   *
   * @return 获取到的MajorOpcode
   */
  @java.lang.SuppressWarnings("all")
  public byte getMajorOpcode() {
    return this.majorOpcode;
  }

  @java.lang.Override
  @java.lang.SuppressWarnings("all")
  public boolean equals(final java.lang.Object o) {
    if (o == this) return true;
    if (!(o instanceof ImplementationError)) return false;
    final ImplementationError other = (ImplementationError) o;
    if (this.getFirstErrorOffset() != other.getFirstErrorOffset()) return false;
    if (this.getSequenceNumber() != other.getSequenceNumber()) return false;
    if (this.getBadValue() != other.getBadValue()) return false;
    if (this.getMinorOpcode() != other.getMinorOpcode()) return false;
    if (this.getMajorOpcode() != other.getMajorOpcode()) return false;
    return true;
  }

  @java.lang.Override
  @java.lang.SuppressWarnings("all")
  public int hashCode() {
    final int PRIME = 59;
    int result = 1;
    result = result * PRIME + this.getFirstErrorOffset();
    result = result * PRIME + this.getSequenceNumber();
    result = result * PRIME + this.getBadValue();
    result = result * PRIME + this.getMinorOpcode();
    result = result * PRIME + this.getMajorOpcode();
    return result;
  }

  @java.lang.Override
  @java.lang.SuppressWarnings("all")
  public java.lang.String toString() {
    return "ImplementationError(firstErrorOffset=" + this.getFirstErrorOffset() + ", sequenceNumber=" + this.getSequenceNumber() + ", badValue=" + this.getBadValue() + ", minorOpcode=" + this.getMinorOpcode() + ", majorOpcode=" + this.getMajorOpcode() + ")";
  }
}
