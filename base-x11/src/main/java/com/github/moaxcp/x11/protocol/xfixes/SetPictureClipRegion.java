package com.github.moaxcp.x11.protocol.xfixes;

import com.github.moaxcp.x11.protocol.OneWayRequest;
import com.github.moaxcp.x11.protocol.X11Input;
import com.github.moaxcp.x11.protocol.X11Output;
import java.io.IOException;

public final class SetPictureClipRegion implements OneWayRequest {
  public static final String PLUGIN_NAME = "xfixes";
  public static final byte OPCODE = 22;
  private final int picture;
  private final int region;
  private final short xOrigin;
  private final short yOrigin;

  /**
   * 获取操作代码
   *
   * @return 获取到的操作代码
   */
  public byte getOpCode() {
    return OPCODE;
  }

  /**
   * 读取SetPictureClipRegion
   *
   * @param in in
   * @return 结果集合
   * @throws IOException 异常
   */
  public static SetPictureClipRegion readSetPictureClipRegion(X11Input in) throws IOException {
    SetPictureClipRegion.SetPictureClipRegionBuilder javaBuilder = SetPictureClipRegion.builder();
    byte majorOpcode = in.readCard8();
    short length = in.readCard16();
    int picture = in.readCard32();
    int region = in.readCard32();
    short xOrigin = in.readInt16();
    short yOrigin = in.readInt16();
    javaBuilder.picture(picture);
    javaBuilder.region(region);
    javaBuilder.xOrigin(xOrigin);
    javaBuilder.yOrigin(yOrigin);
    return javaBuilder.build();
  }

  @Override
  public void write(byte majorOpcode, X11Output out) throws IOException {
    out.writeCard8(majorOpcode);
    out.writeCard8((byte) (Byte.toUnsignedInt(OPCODE)));
    out.writeCard16((short) getLength());
    out.writeCard32(picture);
    out.writeCard32(region);
    out.writeInt16(xOrigin);
    out.writeInt16(yOrigin);
  }

  @Override
  public int getSize() {
    return 16;
  }

  /**
   * 获取Plugin名称
   *
   * @return 获取到的Plugin名称
   */
  public String getPluginName() {
    return PLUGIN_NAME;
  }


  public static class SetPictureClipRegionBuilder {
    @java.lang.SuppressWarnings("all")
    private int picture;
    @java.lang.SuppressWarnings("all")
    private int region;
    @java.lang.SuppressWarnings("all")
    private short xOrigin;
    @java.lang.SuppressWarnings("all")
    private short yOrigin;

    /**
     * 获取大小
     *
     * @return 获取到的大小
     */
    public int getSize() {
      return 16;
    }

    /**
     * 构造SetPictureClipRegionBuilder实例
     */
    @java.lang.SuppressWarnings("all")
    SetPictureClipRegionBuilder() {
    }

    /**
     *
     * @param picture 参数
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public SetPictureClipRegion.SetPictureClipRegionBuilder picture(final int picture) {
      this.picture = picture;
      return this;
    }

    /**
     *
     * @param region 参数
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public SetPictureClipRegion.SetPictureClipRegionBuilder region(final int region) {
      this.region = region;
      return this;
    }

    /**
     *
     * @param xOrigin x原始值
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public SetPictureClipRegion.SetPictureClipRegionBuilder xOrigin(final short xOrigin) {
      this.xOrigin = xOrigin;
      return this;
    }

    /**
     *
     * @param yOrigin y原始值
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public SetPictureClipRegion.SetPictureClipRegionBuilder yOrigin(final short yOrigin) {
      this.yOrigin = yOrigin;
      return this;
    }

    /**
     * 构建
     *
     * @return 结果集合
     */
    @java.lang.SuppressWarnings("all")
    public SetPictureClipRegion build() {
      return new SetPictureClipRegion(this.picture, this.region, this.xOrigin, this.yOrigin);
    }

    @java.lang.Override
    @java.lang.SuppressWarnings("all")
    public java.lang.String toString() {
      return "SetPictureClipRegion.SetPictureClipRegionBuilder(picture=" + this.picture + ", region=" + this.region + ", xOrigin=" + this.xOrigin + ", yOrigin=" + this.yOrigin + ")";
    }
  }

  /**
   * 构造SetPictureClipRegion实例
   *
   * @param picture picture
   * @param region region
   * @param xOrigin x原始值
   * @param yOrigin y原始值
   */
  @java.lang.SuppressWarnings("all")
  SetPictureClipRegion(final int picture, final int region, final short xOrigin, final short yOrigin) {
    this.picture = picture;
    this.region = region;
    this.xOrigin = xOrigin;
    this.yOrigin = yOrigin;
  }

  /**
   * 获取构建器
   *
   * @return 结果集合
   */
  @java.lang.SuppressWarnings("all")
  public static SetPictureClipRegion.SetPictureClipRegionBuilder builder() {
    return new SetPictureClipRegion.SetPictureClipRegionBuilder();
  }

  /**
   * 获取Picture
   *
   * @return 获取到的Picture
   */
  @java.lang.SuppressWarnings("all")
  public int getPicture() {
    return this.picture;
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
   * 获取X原始值
   *
   * @return 获取到的X原始值
   */
  @java.lang.SuppressWarnings("all")
  public short getXOrigin() {
    return this.xOrigin;
  }

  /**
   * 获取Y原始值
   *
   * @return 获取到的Y原始值
   */
  @java.lang.SuppressWarnings("all")
  public short getYOrigin() {
    return this.yOrigin;
  }

  @java.lang.Override
  @java.lang.SuppressWarnings("all")
  public boolean equals(final java.lang.Object o) {
    if (o == this) return true;
    if (!(o instanceof SetPictureClipRegion)) return false;
    final SetPictureClipRegion other = (SetPictureClipRegion) o;
    if (this.getPicture() != other.getPicture()) return false;
    if (this.getRegion() != other.getRegion()) return false;
    if (this.getXOrigin() != other.getXOrigin()) return false;
    if (this.getYOrigin() != other.getYOrigin()) return false;
    return true;
  }

  @java.lang.Override
  @java.lang.SuppressWarnings("all")
  public int hashCode() {
    final int PRIME = 59;
    int result = 1;
    result = result * PRIME + this.getPicture();
    result = result * PRIME + this.getRegion();
    result = result * PRIME + this.getXOrigin();
    result = result * PRIME + this.getYOrigin();
    return result;
  }

  @java.lang.Override
  @java.lang.SuppressWarnings("all")
  public java.lang.String toString() {
    return "SetPictureClipRegion(picture=" + this.getPicture() + ", region=" + this.getRegion() + ", xOrigin=" + this.getXOrigin() + ", yOrigin=" + this.getYOrigin() + ")";
  }
}
