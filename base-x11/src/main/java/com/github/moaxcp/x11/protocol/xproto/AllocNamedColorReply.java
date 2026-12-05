package com.github.moaxcp.x11.protocol.xproto;

import com.github.moaxcp.x11.protocol.X11Input;
import com.github.moaxcp.x11.protocol.X11Output;
import com.github.moaxcp.x11.protocol.XReply;
import java.io.IOException;

public final class AllocNamedColorReply implements XReply {
  public static final String PLUGIN_NAME = "xproto";
  private final short sequenceNumber;
  private final int pixel;
  private final short exactRed;
  private final short exactGreen;
  private final short exactBlue;
  private final short visualRed;
  private final short visualGreen;
  private final short visualBlue;

  /**
   * 读取AllocNamed颜色Reply
   *
   * @param pad1 pad1
   * @param sequenceNumber sequence数值
   * @param in in
   * @return 处理结果
   * @throws IOException 异常
   */
  public static AllocNamedColorReply readAllocNamedColorReply(byte pad1, short sequenceNumber, X11Input in) throws IOException {
    AllocNamedColorReply.AllocNamedColorReplyBuilder javaBuilder = AllocNamedColorReply.builder();
    int length = in.readCard32();
    int pixel = in.readCard32();
    short exactRed = in.readCard16();
    short exactGreen = in.readCard16();
    short exactBlue = in.readCard16();
    short visualRed = in.readCard16();
    short visualGreen = in.readCard16();
    short visualBlue = in.readCard16();
    in.readPad(8);
    javaBuilder.sequenceNumber(sequenceNumber);
    javaBuilder.pixel(pixel);
    javaBuilder.exactRed(exactRed);
    javaBuilder.exactGreen(exactGreen);
    javaBuilder.exactBlue(exactBlue);
    javaBuilder.visualRed(visualRed);
    javaBuilder.visualGreen(visualGreen);
    javaBuilder.visualBlue(visualBlue);
    return javaBuilder.build();
  }

  @Override
  public void write(X11Output out) throws IOException {
    out.writeCard8(getResponseCode());
    out.writePad(1);
    out.writeCard16(sequenceNumber);
    out.writeCard32(getLength());
    out.writeCard32(pixel);
    out.writeCard16(exactRed);
    out.writeCard16(exactGreen);
    out.writeCard16(exactBlue);
    out.writeCard16(visualRed);
    out.writeCard16(visualGreen);
    out.writeCard16(visualBlue);
  }

  @Override
  public int getSize() {
    return 24;
  }

  /**
   * 获取Plugin名称
   *
   * @return 获取到的Plugin名称
   */
  public String getPluginName() {
    return PLUGIN_NAME;
  }


  public static class AllocNamedColorReplyBuilder {
    @java.lang.SuppressWarnings("all")
    private short sequenceNumber;
    @java.lang.SuppressWarnings("all")
    private int pixel;
    @java.lang.SuppressWarnings("all")
    private short exactRed;
    @java.lang.SuppressWarnings("all")
    private short exactGreen;
    @java.lang.SuppressWarnings("all")
    private short exactBlue;
    @java.lang.SuppressWarnings("all")
    private short visualRed;
    @java.lang.SuppressWarnings("all")
    private short visualGreen;
    @java.lang.SuppressWarnings("all")
    private short visualBlue;

    /**
     * 获取大小
     *
     * @return 获取到的大小
     */
    public int getSize() {
      return 24;
    }

    /**
     * 构造AllocNamedColorReplyBuilder实例
     */
    @java.lang.SuppressWarnings("all")
    AllocNamedColorReplyBuilder() {
    }

    /**
     *
     * @param sequenceNumber sequence数值
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public AllocNamedColorReply.AllocNamedColorReplyBuilder sequenceNumber(final short sequenceNumber) {
      this.sequenceNumber = sequenceNumber;
      return this;
    }

    /**
     *
     * @param pixel 参数
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public AllocNamedColorReply.AllocNamedColorReplyBuilder pixel(final int pixel) {
      this.pixel = pixel;
      return this;
    }

    /**
     *
     * @param exactRed exactRed
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public AllocNamedColorReply.AllocNamedColorReplyBuilder exactRed(final short exactRed) {
      this.exactRed = exactRed;
      return this;
    }

    /**
     *
     * @param exactGreen exactGreen
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public AllocNamedColorReply.AllocNamedColorReplyBuilder exactGreen(final short exactGreen) {
      this.exactGreen = exactGreen;
      return this;
    }

    /**
     *
     * @param exactBlue exactBlue
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public AllocNamedColorReply.AllocNamedColorReplyBuilder exactBlue(final short exactBlue) {
      this.exactBlue = exactBlue;
      return this;
    }

    /**
     *
     * @param visualRed visualRed
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public AllocNamedColorReply.AllocNamedColorReplyBuilder visualRed(final short visualRed) {
      this.visualRed = visualRed;
      return this;
    }

    /**
     *
     * @param visualGreen visualGreen
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public AllocNamedColorReply.AllocNamedColorReplyBuilder visualGreen(final short visualGreen) {
      this.visualGreen = visualGreen;
      return this;
    }

    /**
     *
     * @param visualBlue visualBlue
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public AllocNamedColorReply.AllocNamedColorReplyBuilder visualBlue(final short visualBlue) {
      this.visualBlue = visualBlue;
      return this;
    }

    /**
     * 构建
     *
     * @return 处理结果
     */
    @java.lang.SuppressWarnings("all")
    public AllocNamedColorReply build() {
      return new AllocNamedColorReply(this.sequenceNumber, this.pixel, this.exactRed, this.exactGreen, this.exactBlue, this.visualRed, this.visualGreen, this.visualBlue);
    }

    @java.lang.Override
    @java.lang.SuppressWarnings("all")
    public java.lang.String toString() {
      return "AllocNamedColorReply.AllocNamedColorReplyBuilder(sequenceNumber=" + this.sequenceNumber + ", pixel=" + this.pixel + ", exactRed=" + this.exactRed + ", exactGreen=" + this.exactGreen + ", exactBlue=" + this.exactBlue + ", visualRed=" + this.visualRed + ", visualGreen=" + this.visualGreen + ", visualBlue=" + this.visualBlue + ")";
    }
  }

  /**
   * 构造AllocNamedColorReply实例
   *
   * @param sequenceNumber sequence数值
   * @param pixel pixel
   * @param exactRed exactRed
   * @param exactGreen exactGreen
   * @param exactBlue exactBlue
   * @param visualRed visualRed
   * @param visualGreen visualGreen
   * @param visualBlue visualBlue
   */
  @java.lang.SuppressWarnings("all")
  AllocNamedColorReply(final short sequenceNumber, final int pixel, final short exactRed, final short exactGreen, final short exactBlue, final short visualRed, final short visualGreen, final short visualBlue) {
    this.sequenceNumber = sequenceNumber;
    this.pixel = pixel;
    this.exactRed = exactRed;
    this.exactGreen = exactGreen;
    this.exactBlue = exactBlue;
    this.visualRed = visualRed;
    this.visualGreen = visualGreen;
    this.visualBlue = visualBlue;
  }

  /**
   * 获取构建器
   *
   * @return 处理结果
   */
  @java.lang.SuppressWarnings("all")
  public static AllocNamedColorReply.AllocNamedColorReplyBuilder builder() {
    return new AllocNamedColorReply.AllocNamedColorReplyBuilder();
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
   * 获取Pixel
   *
   * @return 获取到的Pixel
   */
  @java.lang.SuppressWarnings("all")
  public int getPixel() {
    return this.pixel;
  }

  /**
   * 获取ExactRed
   *
   * @return 获取到的ExactRed
   */
  @java.lang.SuppressWarnings("all")
  public short getExactRed() {
    return this.exactRed;
  }

  /**
   * 获取ExactGreen
   *
   * @return 获取到的ExactGreen
   */
  @java.lang.SuppressWarnings("all")
  public short getExactGreen() {
    return this.exactGreen;
  }

  /**
   * 获取ExactBlue
   *
   * @return 获取到的ExactBlue
   */
  @java.lang.SuppressWarnings("all")
  public short getExactBlue() {
    return this.exactBlue;
  }

  /**
   * 获取VisualRed
   *
   * @return 获取到的VisualRed
   */
  @java.lang.SuppressWarnings("all")
  public short getVisualRed() {
    return this.visualRed;
  }

  /**
   * 获取VisualGreen
   *
   * @return 获取到的VisualGreen
   */
  @java.lang.SuppressWarnings("all")
  public short getVisualGreen() {
    return this.visualGreen;
  }

  /**
   * 获取VisualBlue
   *
   * @return 获取到的VisualBlue
   */
  @java.lang.SuppressWarnings("all")
  public short getVisualBlue() {
    return this.visualBlue;
  }

  @java.lang.Override
  @java.lang.SuppressWarnings("all")
  public boolean equals(final java.lang.Object o) {
    if (o == this) return true;
    if (!(o instanceof AllocNamedColorReply)) return false;
    final AllocNamedColorReply other = (AllocNamedColorReply) o;
    if (this.getSequenceNumber() != other.getSequenceNumber()) return false;
    if (this.getPixel() != other.getPixel()) return false;
    if (this.getExactRed() != other.getExactRed()) return false;
    if (this.getExactGreen() != other.getExactGreen()) return false;
    if (this.getExactBlue() != other.getExactBlue()) return false;
    if (this.getVisualRed() != other.getVisualRed()) return false;
    if (this.getVisualGreen() != other.getVisualGreen()) return false;
    if (this.getVisualBlue() != other.getVisualBlue()) return false;
    return true;
  }

  @java.lang.Override
  @java.lang.SuppressWarnings("all")
  public int hashCode() {
    final int PRIME = 59;
    int result = 1;
    result = result * PRIME + this.getSequenceNumber();
    result = result * PRIME + this.getPixel();
    result = result * PRIME + this.getExactRed();
    result = result * PRIME + this.getExactGreen();
    result = result * PRIME + this.getExactBlue();
    result = result * PRIME + this.getVisualRed();
    result = result * PRIME + this.getVisualGreen();
    result = result * PRIME + this.getVisualBlue();
    return result;
  }

  @java.lang.Override
  @java.lang.SuppressWarnings("all")
  public java.lang.String toString() {
    return "AllocNamedColorReply(sequenceNumber=" + this.getSequenceNumber() + ", pixel=" + this.getPixel() + ", exactRed=" + this.getExactRed() + ", exactGreen=" + this.getExactGreen() + ", exactBlue=" + this.getExactBlue() + ", visualRed=" + this.getVisualRed() + ", visualGreen=" + this.getVisualGreen() + ", visualBlue=" + this.getVisualBlue() + ")";
  }
}
