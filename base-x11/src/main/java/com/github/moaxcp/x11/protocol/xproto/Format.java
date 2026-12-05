package com.github.moaxcp.x11.protocol.xproto;

import com.github.moaxcp.x11.protocol.X11Input;
import com.github.moaxcp.x11.protocol.X11Output;
import com.github.moaxcp.x11.protocol.XStruct;
import java.io.IOException;

public final class Format implements XStruct {
  public static final String PLUGIN_NAME = "xproto";
  private final byte depth;
  private final byte bitsPerPixel;
  private final byte scanlinePad;

  /**
   * 读取格式
   *
   * @param in in
   * @return 处理结果
   * @throws IOException 异常
   */
  public static Format readFormat(X11Input in) throws IOException {
    Format.FormatBuilder javaBuilder = Format.builder();
    byte depth = in.readCard8();
    byte bitsPerPixel = in.readCard8();
    byte scanlinePad = in.readCard8();
    byte[] pad3 = in.readPad(5);
    javaBuilder.depth(depth);
    javaBuilder.bitsPerPixel(bitsPerPixel);
    javaBuilder.scanlinePad(scanlinePad);
    return javaBuilder.build();
  }

  @Override
  public void write(X11Output out) throws IOException {
    out.writeCard8(depth);
    out.writeCard8(bitsPerPixel);
    out.writeCard8(scanlinePad);
    out.writePad(5);
  }

  @Override
  public int getSize() {
    return 8;
  }

  /**
   * 获取Plugin名称
   *
   * @return 获取到的Plugin名称
   */
  public String getPluginName() {
    return PLUGIN_NAME;
  }


  public static class FormatBuilder {
    @java.lang.SuppressWarnings("all")
    private byte depth;
    @java.lang.SuppressWarnings("all")
    private byte bitsPerPixel;
    @java.lang.SuppressWarnings("all")
    private byte scanlinePad;

    /**
     * 获取大小
     *
     * @return 获取到的大小
     */
    public int getSize() {
      return 8;
    }

    /**
     * 构造FormatBuilder实例
     */
    @java.lang.SuppressWarnings("all")
    FormatBuilder() {
    }

    /**
     *
     * @param depth 参数
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public Format.FormatBuilder depth(final byte depth) {
      this.depth = depth;
      return this;
    }

    /**
     *
     * @param bitsPerPixel bitsPerPixel
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public Format.FormatBuilder bitsPerPixel(final byte bitsPerPixel) {
      this.bitsPerPixel = bitsPerPixel;
      return this;
    }

    /**
     *
     * @param scanlinePad scanlinePad
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public Format.FormatBuilder scanlinePad(final byte scanlinePad) {
      this.scanlinePad = scanlinePad;
      return this;
    }

    /**
     * 构建
     *
     * @return 处理结果
     */
    @java.lang.SuppressWarnings("all")
    public Format build() {
      return new Format(this.depth, this.bitsPerPixel, this.scanlinePad);
    }

    @java.lang.Override
    @java.lang.SuppressWarnings("all")
    public java.lang.String toString() {
      return "Format.FormatBuilder(depth=" + this.depth + ", bitsPerPixel=" + this.bitsPerPixel + ", scanlinePad=" + this.scanlinePad + ")";
    }
  }

  /**
   * 构造Format实例
   *
   * @param depth depth
   * @param bitsPerPixel bitsPerPixel
   * @param scanlinePad scanlinePad
   */
  @java.lang.SuppressWarnings("all")
  Format(final byte depth, final byte bitsPerPixel, final byte scanlinePad) {
    this.depth = depth;
    this.bitsPerPixel = bitsPerPixel;
    this.scanlinePad = scanlinePad;
  }

  /**
   * 获取构建器
   *
   * @return 处理结果
   */
  @java.lang.SuppressWarnings("all")
  public static Format.FormatBuilder builder() {
    return new Format.FormatBuilder();
  }

  /**
   * 获取Depth
   *
   * @return 获取到的Depth
   */
  @java.lang.SuppressWarnings("all")
  public byte getDepth() {
    return this.depth;
  }

  /**
   * 获取BitsPerPixel
   *
   * @return 获取到的BitsPerPixel
   */
  @java.lang.SuppressWarnings("all")
  public byte getBitsPerPixel() {
    return this.bitsPerPixel;
  }

  /**
   * 获取ScanlinePad
   *
   * @return 获取到的ScanlinePad
   */
  @java.lang.SuppressWarnings("all")
  public byte getScanlinePad() {
    return this.scanlinePad;
  }

  @java.lang.Override
  @java.lang.SuppressWarnings("all")
  public boolean equals(final java.lang.Object o) {
    if (o == this) return true;
    if (!(o instanceof Format)) return false;
    final Format other = (Format) o;
    if (this.getDepth() != other.getDepth()) return false;
    if (this.getBitsPerPixel() != other.getBitsPerPixel()) return false;
    if (this.getScanlinePad() != other.getScanlinePad()) return false;
    return true;
  }

  @java.lang.Override
  @java.lang.SuppressWarnings("all")
  public int hashCode() {
    final int PRIME = 59;
    int result = 1;
    result = result * PRIME + this.getDepth();
    result = result * PRIME + this.getBitsPerPixel();
    result = result * PRIME + this.getScanlinePad();
    return result;
  }

  @java.lang.Override
  @java.lang.SuppressWarnings("all")
  public java.lang.String toString() {
    return "Format(depth=" + this.getDepth() + ", bitsPerPixel=" + this.getBitsPerPixel() + ", scanlinePad=" + this.getScanlinePad() + ")";
  }
}
