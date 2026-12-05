package com.github.moaxcp.x11.protocol.xfixes;

import com.github.moaxcp.x11.protocol.OneWayRequest;
import com.github.moaxcp.x11.protocol.X11Input;
import com.github.moaxcp.x11.protocol.X11Output;
import java.io.IOException;

public final class TranslateRegion implements OneWayRequest {
  public static final String PLUGIN_NAME = "xfixes";
  public static final byte OPCODE = 17;
  private final int region;
  private final short dx;
  private final short dy;

  /**
   * 获取操作代码
   *
   * @return 获取到的操作代码
   */
  public byte getOpCode() {
    return OPCODE;
  }

  /**
   * 读取TranslateRegion
   *
   * @param in in
   * @return 处理结果
   * @throws IOException 异常
   */
  public static TranslateRegion readTranslateRegion(X11Input in) throws IOException {
    TranslateRegion.TranslateRegionBuilder javaBuilder = TranslateRegion.builder();
    byte majorOpcode = in.readCard8();
    short length = in.readCard16();
    int region = in.readCard32();
    short dx = in.readInt16();
    short dy = in.readInt16();
    javaBuilder.region(region);
    javaBuilder.dx(dx);
    javaBuilder.dy(dy);
    return javaBuilder.build();
  }

  @Override
  public void write(byte majorOpcode, X11Output out) throws IOException {
    out.writeCard8(majorOpcode);
    out.writeCard8((byte) (Byte.toUnsignedInt(OPCODE)));
    out.writeCard16((short) getLength());
    out.writeCard32(region);
    out.writeInt16(dx);
    out.writeInt16(dy);
  }

  @Override
  public int getSize() {
    return 12;
  }

  /**
   * 获取Plugin名称
   *
   * @return 获取到的Plugin名称
   */
  public String getPluginName() {
    return PLUGIN_NAME;
  }


  public static class TranslateRegionBuilder {
    @java.lang.SuppressWarnings("all")
    private int region;
    @java.lang.SuppressWarnings("all")
    private short dx;
    @java.lang.SuppressWarnings("all")
    private short dy;

    /**
     * 获取大小
     *
     * @return 获取到的大小
     */
    public int getSize() {
      return 12;
    }

    /**
     * 构造TranslateRegionBuilder实例
     */
    @java.lang.SuppressWarnings("all")
    TranslateRegionBuilder() {
    }

    /**
     *
     * @param region 参数
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public TranslateRegion.TranslateRegionBuilder region(final int region) {
      this.region = region;
      return this;
    }

    /**
     *
     * @param dx 参数
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public TranslateRegion.TranslateRegionBuilder dx(final short dx) {
      this.dx = dx;
      return this;
    }

    /**
     *
     * @param dy 参数
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public TranslateRegion.TranslateRegionBuilder dy(final short dy) {
      this.dy = dy;
      return this;
    }

    /**
     * 构建
     *
     * @return 处理结果
     */
    @java.lang.SuppressWarnings("all")
    public TranslateRegion build() {
      return new TranslateRegion(this.region, this.dx, this.dy);
    }

    @java.lang.Override
    @java.lang.SuppressWarnings("all")
    public java.lang.String toString() {
      return "TranslateRegion.TranslateRegionBuilder(region=" + this.region + ", dx=" + this.dx + ", dy=" + this.dy + ")";
    }
  }

  /**
   * 构造TranslateRegion实例
   *
   * @param region region
   * @param dx dx
   * @param dy dy
   */
  @java.lang.SuppressWarnings("all")
  TranslateRegion(final int region, final short dx, final short dy) {
    this.region = region;
    this.dx = dx;
    this.dy = dy;
  }

  /**
   * 获取构建器
   *
   * @return 处理结果
   */
  @java.lang.SuppressWarnings("all")
  public static TranslateRegion.TranslateRegionBuilder builder() {
    return new TranslateRegion.TranslateRegionBuilder();
  }

  /**
   * 获取Region
   *
   * @return 获取到的Region
   */
  @java.lang.SuppressWarnings("all")
  public int getRegion() {
    return this.region;
  }

  /**
   * 获取Dx
   *
   * @return 获取到的Dx
   */
  @java.lang.SuppressWarnings("all")
  public short getDx() {
    return this.dx;
  }

  /**
   * 获取Dy
   *
   * @return 获取到的Dy
   */
  @java.lang.SuppressWarnings("all")
  public short getDy() {
    return this.dy;
  }

  @java.lang.Override
  @java.lang.SuppressWarnings("all")
  public boolean equals(final java.lang.Object o) {
    if (o == this) return true;
    if (!(o instanceof TranslateRegion)) return false;
    final TranslateRegion other = (TranslateRegion) o;
    if (this.getRegion() != other.getRegion()) return false;
    if (this.getDx() != other.getDx()) return false;
    if (this.getDy() != other.getDy()) return false;
    return true;
  }

  @java.lang.Override
  @java.lang.SuppressWarnings("all")
  public int hashCode() {
    final int PRIME = 59;
    int result = 1;
    result = result * PRIME + this.getRegion();
    result = result * PRIME + this.getDx();
    result = result * PRIME + this.getDy();
    return result;
  }

  @java.lang.Override
  @java.lang.SuppressWarnings("all")
  public java.lang.String toString() {
    return "TranslateRegion(region=" + this.getRegion() + ", dx=" + this.getDx() + ", dy=" + this.getDy() + ")";
  }
}
