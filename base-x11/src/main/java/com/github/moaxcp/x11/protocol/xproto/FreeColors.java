package com.github.moaxcp.x11.protocol.xproto;

import com.github.moaxcp.x11.protocol.OneWayRequest;
import com.github.moaxcp.x11.protocol.X11Input;
import com.github.moaxcp.x11.protocol.X11Output;
import java.io.IOException;

public final class FreeColors implements OneWayRequest {
  public static final String PLUGIN_NAME = "xproto";
  public static final byte OPCODE = 88;
  private final int cmap;
  private final int planeMask;
  private final int[] pixels;

  /**
   * 获取操作代码
   *
   * @return 获取到的操作代码
   */
  public byte getOpCode() {
    return OPCODE;
  }

  /**
   * 读取FreeColors
   *
   * @param in in
   * @return 处理结果
   * @throws IOException 异常
   */
  public static FreeColors readFreeColors(X11Input in) throws IOException {
    FreeColors.FreeColorsBuilder javaBuilder = FreeColors.builder();
    int javaStart = 1;
    byte[] pad1 = in.readPad(1);
    javaStart += 1;
    short length = in.readCard16();
    javaStart += 2;
    int cmap = in.readCard32();
    javaStart += 4;
    int planeMask = in.readCard32();
    javaStart += 4;
    int[] pixels = in.readCard32(Short.toUnsignedInt(length) - javaStart);
    javaBuilder.cmap(cmap);
    javaBuilder.planeMask(planeMask);
    javaBuilder.pixels(pixels);
    in.readPadAlign(javaBuilder.getSize());
    return javaBuilder.build();
  }

  @Override
  public void write(byte majorOpcode, X11Output out) throws IOException {
    out.writeCard8((byte) (Byte.toUnsignedInt(OPCODE)));
    out.writePad(1);
    out.writeCard16((short) getLength());
    out.writeCard32(cmap);
    out.writeCard32(planeMask);
    out.writeCard32(pixels);
    out.writePadAlign(getSize());
  }

  @Override
  public int getSize() {
    return 12 + 4 * pixels.length;
  }

  /**
   * 获取Plugin名称
   *
   * @return 获取到的Plugin名称
   */
  public String getPluginName() {
    return PLUGIN_NAME;
  }


  public static class FreeColorsBuilder {
    @java.lang.SuppressWarnings("all")
    private int cmap;
    @java.lang.SuppressWarnings("all")
    private int planeMask;
    @java.lang.SuppressWarnings("all")
    private int[] pixels;

    /**
     * 获取大小
     *
     * @return 获取到的大小
     */
    public int getSize() {
      return 12 + 4 * pixels.length;
    }

    /**
     * 构造FreeColorsBuilder实例
     */
    @java.lang.SuppressWarnings("all")
    FreeColorsBuilder() {
    }

    /**
     *
     * @param cmap 参数
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public FreeColors.FreeColorsBuilder cmap(final int cmap) {
      this.cmap = cmap;
      return this;
    }

    /**
     *
     * @param planeMask planeMask
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public FreeColors.FreeColorsBuilder planeMask(final int planeMask) {
      this.planeMask = planeMask;
      return this;
    }

    /**
     *
     * @param pixels 参数
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public FreeColors.FreeColorsBuilder pixels(final int[] pixels) {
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
    public FreeColors build() {
      return new FreeColors(this.cmap, this.planeMask, this.pixels);
    }

    @java.lang.Override
    @java.lang.SuppressWarnings("all")
    public java.lang.String toString() {
      return "FreeColors.FreeColorsBuilder(cmap=" + this.cmap + ", planeMask=" + this.planeMask + ", pixels=" + java.util.Arrays.toString(this.pixels) + ")";
    }
  }

  /**
   * 构造FreeColors实例
   *
   * @param cmap cmap
   * @param planeMask planeMask
   * @param pixels pixels
   */
  @java.lang.SuppressWarnings("all")
  FreeColors(final int cmap, final int planeMask, final int[] pixels) {
    if (pixels == null) {
      throw new java.lang.NullPointerException("pixels is marked non-null but is null");
    }
    this.cmap = cmap;
    this.planeMask = planeMask;
    this.pixels = pixels;
  }

  /**
   * 获取构建器
   *
   * @return 处理结果
   */
  @java.lang.SuppressWarnings("all")
  public static FreeColors.FreeColorsBuilder builder() {
    return new FreeColors.FreeColorsBuilder();
  }

  /**
   * 获取Cmap
   *
   * @return 获取到的Cmap
   */
  @java.lang.SuppressWarnings("all")
  public int getCmap() {
    return this.cmap;
  }

  /**
   * 获取PlaneMask
   *
   * @return 获取到的PlaneMask
   */
  @java.lang.SuppressWarnings("all")
  public int getPlaneMask() {
    return this.planeMask;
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
    if (!(o instanceof FreeColors)) return false;
    final FreeColors other = (FreeColors) o;
    if (this.getCmap() != other.getCmap()) return false;
    if (this.getPlaneMask() != other.getPlaneMask()) return false;
    if (!java.util.Arrays.equals(this.getPixels(), other.getPixels())) return false;
    return true;
  }

  @java.lang.Override
  @java.lang.SuppressWarnings("all")
  public int hashCode() {
    final int PRIME = 59;
    int result = 1;
    result = result * PRIME + this.getCmap();
    result = result * PRIME + this.getPlaneMask();
    result = result * PRIME + java.util.Arrays.hashCode(this.getPixels());
    return result;
  }

  @java.lang.Override
  @java.lang.SuppressWarnings("all")
  public java.lang.String toString() {
    return "FreeColors(cmap=" + this.getCmap() + ", planeMask=" + this.getPlaneMask() + ", pixels=" + java.util.Arrays.toString(this.getPixels()) + ")";
  }
}
