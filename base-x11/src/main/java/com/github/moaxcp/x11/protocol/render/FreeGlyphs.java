package com.github.moaxcp.x11.protocol.render;

import com.github.moaxcp.x11.protocol.OneWayRequest;
import com.github.moaxcp.x11.protocol.X11Input;
import com.github.moaxcp.x11.protocol.X11Output;
import java.io.IOException;

public final class FreeGlyphs implements OneWayRequest {
  public static final String PLUGIN_NAME = "render";
  public static final byte OPCODE = 22;
  private final int glyphset;
  private final int[] glyphs;

  /**
   * 获取操作代码
   *
   * @return 获取到的操作代码
   */
  public byte getOpCode() {
    return OPCODE;
  }

  /**
   * 读取FreeGlyphs
   *
   * @param in in
   * @return 处理结果
   * @throws IOException 异常
   */
  public static FreeGlyphs readFreeGlyphs(X11Input in) throws IOException {
    FreeGlyphs.FreeGlyphsBuilder javaBuilder = FreeGlyphs.builder();
    int javaStart = 1;
    byte majorOpcode = in.readCard8();
    javaStart += 1;
    short length = in.readCard16();
    javaStart += 2;
    int glyphset = in.readCard32();
    javaStart += 4;
    int[] glyphs = in.readCard32(Short.toUnsignedInt(length) - javaStart);
    javaBuilder.glyphset(glyphset);
    javaBuilder.glyphs(glyphs);
    in.readPadAlign(javaBuilder.getSize());
    return javaBuilder.build();
  }

  @Override
  public void write(byte majorOpcode, X11Output out) throws IOException {
    out.writeCard8(majorOpcode);
    out.writeCard8((byte) (Byte.toUnsignedInt(OPCODE)));
    out.writeCard16((short) getLength());
    out.writeCard32(glyphset);
    out.writeCard32(glyphs);
    out.writePadAlign(getSize());
  }

  @Override
  public int getSize() {
    return 8 + 4 * glyphs.length;
  }

  /**
   * 获取Plugin名称
   *
   * @return 获取到的Plugin名称
   */
  public String getPluginName() {
    return PLUGIN_NAME;
  }


  public static class FreeGlyphsBuilder {
    @java.lang.SuppressWarnings("all")
    private int glyphset;
    @java.lang.SuppressWarnings("all")
    private int[] glyphs;

    /**
     * 获取大小
     *
     * @return 获取到的大小
     */
    public int getSize() {
      return 8 + 4 * glyphs.length;
    }

    /**
     * 构造FreeGlyphsBuilder实例
     */
    @java.lang.SuppressWarnings("all")
    FreeGlyphsBuilder() {
    }

    /**
     *
     * @param glyphset 参数
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public FreeGlyphs.FreeGlyphsBuilder glyphset(final int glyphset) {
      this.glyphset = glyphset;
      return this;
    }

    /**
     *
     * @param glyphs 参数
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public FreeGlyphs.FreeGlyphsBuilder glyphs(final int[] glyphs) {
      if (glyphs == null) {
        throw new java.lang.NullPointerException("glyphs is marked non-null but is null");
      }
      this.glyphs = glyphs;
      return this;
    }

    /**
     * 构建
     *
     * @return 处理结果
     */
    @java.lang.SuppressWarnings("all")
    public FreeGlyphs build() {
      return new FreeGlyphs(this.glyphset, this.glyphs);
    }

    @java.lang.Override
    @java.lang.SuppressWarnings("all")
    public java.lang.String toString() {
      return "FreeGlyphs.FreeGlyphsBuilder(glyphset=" + this.glyphset + ", glyphs=" + java.util.Arrays.toString(this.glyphs) + ")";
    }
  }

  /**
   * 构造FreeGlyphs实例
   *
   * @param glyphset glyphset
   * @param glyphs glyphs
   */
  @java.lang.SuppressWarnings("all")
  FreeGlyphs(final int glyphset, final int[] glyphs) {
    if (glyphs == null) {
      throw new java.lang.NullPointerException("glyphs is marked non-null but is null");
    }
    this.glyphset = glyphset;
    this.glyphs = glyphs;
  }

  /**
   * 获取构建器
   *
   * @return 处理结果
   */
  @java.lang.SuppressWarnings("all")
  public static FreeGlyphs.FreeGlyphsBuilder builder() {
    return new FreeGlyphs.FreeGlyphsBuilder();
  }

  /**
   * 获取Glyphset
   *
   * @return 获取到的Glyphset
   */
  @java.lang.SuppressWarnings("all")
  public int getGlyphset() {
    return this.glyphset;
  }

  /**
   * 获取Glyphs
   *
   * @return 获取到的Glyphs
   */
  @java.lang.SuppressWarnings("all")
  public int[] getGlyphs() {
    return this.glyphs;
  }

  @java.lang.Override
  @java.lang.SuppressWarnings("all")
  public boolean equals(final java.lang.Object o) {
    if (o == this) return true;
    if (!(o instanceof FreeGlyphs)) return false;
    final FreeGlyphs other = (FreeGlyphs) o;
    if (this.getGlyphset() != other.getGlyphset()) return false;
    if (!java.util.Arrays.equals(this.getGlyphs(), other.getGlyphs())) return false;
    return true;
  }

  @java.lang.Override
  @java.lang.SuppressWarnings("all")
  public int hashCode() {
    final int PRIME = 59;
    int result = 1;
    result = result * PRIME + this.getGlyphset();
    result = result * PRIME + java.util.Arrays.hashCode(this.getGlyphs());
    return result;
  }

  @java.lang.Override
  @java.lang.SuppressWarnings("all")
  public java.lang.String toString() {
    return "FreeGlyphs(glyphset=" + this.getGlyphset() + ", glyphs=" + java.util.Arrays.toString(this.getGlyphs()) + ")";
  }
}
