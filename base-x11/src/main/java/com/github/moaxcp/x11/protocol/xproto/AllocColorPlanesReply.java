package com.github.moaxcp.x11.protocol.xproto;

import com.github.moaxcp.x11.protocol.X11Input;
import com.github.moaxcp.x11.protocol.X11Output;
import com.github.moaxcp.x11.protocol.XReply;
import java.io.IOException;

public final class AllocColorPlanesReply implements XReply {
  public static final String PLUGIN_NAME = "xproto";
  private final short sequenceNumber;
  private final int redMask;
  private final int greenMask;
  private final int blueMask;
  private final int[] pixels;

  /**
   * 读取Alloc颜色PlanesReply
   *
   * @param pad1 pad1
   * @param sequenceNumber sequence数值
   * @param in in
   * @return 处理结果
   * @throws IOException 异常
   */
  public static AllocColorPlanesReply readAllocColorPlanesReply(byte pad1, short sequenceNumber, X11Input in) throws IOException {
    AllocColorPlanesReply.AllocColorPlanesReplyBuilder javaBuilder = AllocColorPlanesReply.builder();
    int length = in.readCard32();
    short pixelsLen = in.readCard16();
    byte[] pad5 = in.readPad(2);
    int redMask = in.readCard32();
    int greenMask = in.readCard32();
    int blueMask = in.readCard32();
    byte[] pad9 = in.readPad(8);
    int[] pixels = in.readCard32(Short.toUnsignedInt(pixelsLen));
    javaBuilder.sequenceNumber(sequenceNumber);
    javaBuilder.redMask(redMask);
    javaBuilder.greenMask(greenMask);
    javaBuilder.blueMask(blueMask);
    javaBuilder.pixels(pixels);
    if (javaBuilder.getSize() < 32) {
      in.readPad(32 - javaBuilder.getSize());
    }
    in.readPadAlign(javaBuilder.getSize());
    return javaBuilder.build();
  }

  @Override
  public void write(X11Output out) throws IOException {
    out.writeCard8(getResponseCode());
    out.writePad(1);
    out.writeCard16(sequenceNumber);
    out.writeCard32(getLength());
    short pixelsLen = (short) pixels.length;
    out.writeCard16(pixelsLen);
    out.writePad(2);
    out.writeCard32(redMask);
    out.writeCard32(greenMask);
    out.writeCard32(blueMask);
    out.writePad(8);
    out.writeCard32(pixels);
    out.writePadAlign(getSize());
  }

  @Override
  public int getSize() {
    return 32 + 4 * pixels.length;
  }

  /**
   * 获取Plugin名称
   *
   * @return 获取到的Plugin名称
   */
  public String getPluginName() {
    return PLUGIN_NAME;
  }


  public static class AllocColorPlanesReplyBuilder {
    @java.lang.SuppressWarnings("all")
    private short sequenceNumber;
    @java.lang.SuppressWarnings("all")
    private int redMask;
    @java.lang.SuppressWarnings("all")
    private int greenMask;
    @java.lang.SuppressWarnings("all")
    private int blueMask;
    @java.lang.SuppressWarnings("all")
    private int[] pixels;

    /**
     * 获取大小
     *
     * @return 获取到的大小
     */
    public int getSize() {
      return 32 + 4 * pixels.length;
    }

    /**
     * 构造AllocColorPlanesReplyBuilder实例
     */
    @java.lang.SuppressWarnings("all")
    AllocColorPlanesReplyBuilder() {
    }

    /**
     *
     * @param sequenceNumber sequence数值
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public AllocColorPlanesReply.AllocColorPlanesReplyBuilder sequenceNumber(final short sequenceNumber) {
      this.sequenceNumber = sequenceNumber;
      return this;
    }

    /**
     *
     * @param redMask redMask
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public AllocColorPlanesReply.AllocColorPlanesReplyBuilder redMask(final int redMask) {
      this.redMask = redMask;
      return this;
    }

    /**
     *
     * @param greenMask greenMask
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public AllocColorPlanesReply.AllocColorPlanesReplyBuilder greenMask(final int greenMask) {
      this.greenMask = greenMask;
      return this;
    }

    /**
     *
     * @param blueMask blueMask
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public AllocColorPlanesReply.AllocColorPlanesReplyBuilder blueMask(final int blueMask) {
      this.blueMask = blueMask;
      return this;
    }

    /**
     *
     * @param pixels 参数
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public AllocColorPlanesReply.AllocColorPlanesReplyBuilder pixels(final int[] pixels) {
      if (pixels == null) {
        throw new java.lang.NullPointerException("pixels is marked non-null but is null");
      }
      this.pixels = pixels;
      return this;
    }

    /**
     * 构建
     *
     * @return 处理结果
     */
    @java.lang.SuppressWarnings("all")
    public AllocColorPlanesReply build() {
      return new AllocColorPlanesReply(this.sequenceNumber, this.redMask, this.greenMask, this.blueMask, this.pixels);
    }

    @java.lang.Override
    @java.lang.SuppressWarnings("all")
    public java.lang.String toString() {
      return "AllocColorPlanesReply.AllocColorPlanesReplyBuilder(sequenceNumber=" + this.sequenceNumber + ", redMask=" + this.redMask + ", greenMask=" + this.greenMask + ", blueMask=" + this.blueMask + ", pixels=" + java.util.Arrays.toString(this.pixels) + ")";
    }
  }

  /**
   * 构造AllocColorPlanesReply实例
   *
   * @param sequenceNumber sequence数值
   * @param redMask redMask
   * @param greenMask greenMask
   * @param blueMask blueMask
   * @param pixels pixels
   */
  @java.lang.SuppressWarnings("all")
  AllocColorPlanesReply(final short sequenceNumber, final int redMask, final int greenMask, final int blueMask, final int[] pixels) {
    if (pixels == null) {
      throw new java.lang.NullPointerException("pixels is marked non-null but is null");
    }
    this.sequenceNumber = sequenceNumber;
    this.redMask = redMask;
    this.greenMask = greenMask;
    this.blueMask = blueMask;
    this.pixels = pixels;
  }

  /**
   * 获取构建器
   *
   * @return 处理结果
   */
  @java.lang.SuppressWarnings("all")
  public static AllocColorPlanesReply.AllocColorPlanesReplyBuilder builder() {
    return new AllocColorPlanesReply.AllocColorPlanesReplyBuilder();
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
   * 获取RedMask
   *
   * @return 获取到的RedMask
   */
  @java.lang.SuppressWarnings("all")
  public int getRedMask() {
    return this.redMask;
  }

  /**
   * 获取GreenMask
   *
   * @return 获取到的GreenMask
   */
  @java.lang.SuppressWarnings("all")
  public int getGreenMask() {
    return this.greenMask;
  }

  /**
   * 获取BlueMask
   *
   * @return 获取到的BlueMask
   */
  @java.lang.SuppressWarnings("all")
  public int getBlueMask() {
    return this.blueMask;
  }

  /**
   * 获取Pixels
   *
   * @return 获取到的Pixels
   */
  @java.lang.SuppressWarnings("all")
  public int[] getPixels() {
    return this.pixels;
  }

  @java.lang.Override
  @java.lang.SuppressWarnings("all")
  public boolean equals(final java.lang.Object o) {
    if (o == this) return true;
    if (!(o instanceof AllocColorPlanesReply)) return false;
    final AllocColorPlanesReply other = (AllocColorPlanesReply) o;
    if (this.getSequenceNumber() != other.getSequenceNumber()) return false;
    if (this.getRedMask() != other.getRedMask()) return false;
    if (this.getGreenMask() != other.getGreenMask()) return false;
    if (this.getBlueMask() != other.getBlueMask()) return false;
    if (!java.util.Arrays.equals(this.getPixels(), other.getPixels())) return false;
    return true;
  }

  @java.lang.Override
  @java.lang.SuppressWarnings("all")
  public int hashCode() {
    final int PRIME = 59;
    int result = 1;
    result = result * PRIME + this.getSequenceNumber();
    result = result * PRIME + this.getRedMask();
    result = result * PRIME + this.getGreenMask();
    result = result * PRIME + this.getBlueMask();
    result = result * PRIME + java.util.Arrays.hashCode(this.getPixels());
    return result;
  }

  @java.lang.Override
  @java.lang.SuppressWarnings("all")
  public java.lang.String toString() {
    return "AllocColorPlanesReply(sequenceNumber=" + this.getSequenceNumber() + ", redMask=" + this.getRedMask() + ", greenMask=" + this.getGreenMask() + ", blueMask=" + this.getBlueMask() + ", pixels=" + java.util.Arrays.toString(this.getPixels()) + ")";
  }
}
