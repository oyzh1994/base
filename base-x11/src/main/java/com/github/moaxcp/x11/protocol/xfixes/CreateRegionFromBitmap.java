package com.github.moaxcp.x11.protocol.xfixes;

import com.github.moaxcp.x11.protocol.OneWayRequest;
import com.github.moaxcp.x11.protocol.X11Input;
import com.github.moaxcp.x11.protocol.X11Output;
import java.io.IOException;

public final class CreateRegionFromBitmap implements OneWayRequest {
  public static final String PLUGIN_NAME = "xfixes";
  public static final byte OPCODE = 6;
  private final int region;
  private final int bitmap;

  /**
   * 获取操作代码
   *
   * @return 获取到的操作代码
   */
  public byte getOpCode() {
    return OPCODE;
  }

  /**
   * 读取创建RegionFromBitmap
   *
   * @param in in
   * @return 处理结果
   * @throws IOException 异常
   */
  public static CreateRegionFromBitmap readCreateRegionFromBitmap(X11Input in) throws IOException {
    CreateRegionFromBitmap.CreateRegionFromBitmapBuilder javaBuilder = CreateRegionFromBitmap.builder();
    byte majorOpcode = in.readCard8();
    short length = in.readCard16();
    int region = in.readCard32();
    int bitmap = in.readCard32();
    javaBuilder.region(region);
    javaBuilder.bitmap(bitmap);
    return javaBuilder.build();
  }

  @Override
  public void write(byte majorOpcode, X11Output out) throws IOException {
    out.writeCard8(majorOpcode);
    out.writeCard8((byte) (Byte.toUnsignedInt(OPCODE)));
    out.writeCard16((short) getLength());
    out.writeCard32(region);
    out.writeCard32(bitmap);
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


  public static class CreateRegionFromBitmapBuilder {
    @java.lang.SuppressWarnings("all")
    private int region;
    @java.lang.SuppressWarnings("all")
    private int bitmap;

    /**
     * 获取大小
     *
     * @return 获取到的大小
     */
    public int getSize() {
      return 12;
    }

    /**
     * 构造CreateRegionFromBitmapBuilder实例
     */
    @java.lang.SuppressWarnings("all")
    CreateRegionFromBitmapBuilder() {
    }

    /**
     *
     * @param region 参数
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public CreateRegionFromBitmap.CreateRegionFromBitmapBuilder region(final int region) {
      this.region = region;
      return this;
    }

    /**
     *
     * @param bitmap 参数
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public CreateRegionFromBitmap.CreateRegionFromBitmapBuilder bitmap(final int bitmap) {
      this.bitmap = bitmap;
      return this;
    }

    /**
     * 构建
     *
     * @return 处理结果
     */
    @java.lang.SuppressWarnings("all")
    public CreateRegionFromBitmap build() {
      return new CreateRegionFromBitmap(this.region, this.bitmap);
    }

    @java.lang.Override
    @java.lang.SuppressWarnings("all")
    public java.lang.String toString() {
      return "CreateRegionFromBitmap.CreateRegionFromBitmapBuilder(region=" + this.region + ", bitmap=" + this.bitmap + ")";
    }
  }

  /**
   * 构造CreateRegionFromBitmap实例
   *
   * @param region region
   * @param bitmap bitmap
   */
  @java.lang.SuppressWarnings("all")
  CreateRegionFromBitmap(final int region, final int bitmap) {
    this.region = region;
    this.bitmap = bitmap;
  }

  /**
   * 获取构建器
   *
   * @return 处理结果
   */
  @java.lang.SuppressWarnings("all")
  public static CreateRegionFromBitmap.CreateRegionFromBitmapBuilder builder() {
    return new CreateRegionFromBitmap.CreateRegionFromBitmapBuilder();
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
   * 获取Bitmap
   *
   * @return 获取到的Bitmap
   */
  @java.lang.SuppressWarnings("all")
  public int getBitmap() {
    return this.bitmap;
  }

  @java.lang.Override
  @java.lang.SuppressWarnings("all")
  public boolean equals(final java.lang.Object o) {
    if (o == this) return true;
    if (!(o instanceof CreateRegionFromBitmap)) return false;
    final CreateRegionFromBitmap other = (CreateRegionFromBitmap) o;
    if (this.getRegion() != other.getRegion()) return false;
    if (this.getBitmap() != other.getBitmap()) return false;
    return true;
  }

  @java.lang.Override
  @java.lang.SuppressWarnings("all")
  public int hashCode() {
    final int PRIME = 59;
    int result = 1;
    result = result * PRIME + this.getRegion();
    result = result * PRIME + this.getBitmap();
    return result;
  }

  @java.lang.Override
  @java.lang.SuppressWarnings("all")
  public java.lang.String toString() {
    return "CreateRegionFromBitmap(region=" + this.getRegion() + ", bitmap=" + this.getBitmap() + ")";
  }
}
