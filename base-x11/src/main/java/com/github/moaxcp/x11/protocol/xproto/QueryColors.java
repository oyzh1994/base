package com.github.moaxcp.x11.protocol.xproto;

import com.github.moaxcp.x11.protocol.TwoWayRequest;
import com.github.moaxcp.x11.protocol.X11Input;
import com.github.moaxcp.x11.protocol.X11Output;
import com.github.moaxcp.x11.protocol.XReplyFunction;
import java.io.IOException;

public final class QueryColors implements TwoWayRequest<QueryColorsReply> {
  public static final String PLUGIN_NAME = "xproto";
  public static final byte OPCODE = 91;
  private final int cmap;
  private final int[] pixels;

  /**
   * 获取ReplyFunction
   *
   * @return 获取到的ReplyFunction
   */
  public XReplyFunction<QueryColorsReply> getReplyFunction() {
    return (field, sequenceNumber, in) -> QueryColorsReply.readQueryColorsReply(field, sequenceNumber, in);
  }

  /**
   * 获取操作代码
   *
   * @return 获取到的操作代码
   */
  public byte getOpCode() {
    return OPCODE;
  }

  /**
   * 读取查询Colors
   *
   * @param in in
   * @return 处理结果
   * @throws IOException 异常
   */
  public static QueryColors readQueryColors(X11Input in) throws IOException {
    QueryColors.QueryColorsBuilder javaBuilder = QueryColors.builder();
    int javaStart = 1;
    byte[] pad1 = in.readPad(1);
    javaStart += 1;
    short length = in.readCard16();
    javaStart += 2;
    int cmap = in.readCard32();
    javaStart += 4;
    int[] pixels = in.readCard32(Short.toUnsignedInt(length) - javaStart);
    javaBuilder.cmap(cmap);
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
    out.writeCard32(pixels);
    out.writePadAlign(getSize());
  }

  @Override
  public int getSize() {
    return 8 + 4 * pixels.length;
  }

  /**
   * 获取Plugin名称
   *
   * @return 获取到的Plugin名称
   */
  public String getPluginName() {
    return PLUGIN_NAME;
  }


  public static class QueryColorsBuilder {
    @java.lang.SuppressWarnings("all")
    private int cmap;
    @java.lang.SuppressWarnings("all")
    private int[] pixels;

    /**
     * 获取大小
     *
     * @return 获取到的大小
     */
    public int getSize() {
      return 8 + 4 * pixels.length;
    }

    /**
     * 构造QueryColorsBuilder实例
     */
    @java.lang.SuppressWarnings("all")
    QueryColorsBuilder() {
    }

    /**
     *
     * @param cmap 参数
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public QueryColors.QueryColorsBuilder cmap(final int cmap) {
      this.cmap = cmap;
      return this;
    }

    /**
     *
     * @param pixels 参数
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public QueryColors.QueryColorsBuilder pixels(final int[] pixels) {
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
    public QueryColors build() {
      return new QueryColors(this.cmap, this.pixels);
    }

    @java.lang.Override
    @java.lang.SuppressWarnings("all")
    public java.lang.String toString() {
      return "QueryColors.QueryColorsBuilder(cmap=" + this.cmap + ", pixels=" + java.util.Arrays.toString(this.pixels) + ")";
    }
  }

  /**
   * 构造QueryColors实例
   *
   * @param cmap cmap
   * @param pixels pixels
   */
  @java.lang.SuppressWarnings("all")
  QueryColors(final int cmap, final int[] pixels) {
    if (pixels == null) {
      throw new java.lang.NullPointerException("pixels is marked non-null but is null");
    }
    this.cmap = cmap;
    this.pixels = pixels;
  }

  /**
   * 获取构建器
   *
   * @return 处理结果
   */
  @java.lang.SuppressWarnings("all")
  public static QueryColors.QueryColorsBuilder builder() {
    return new QueryColors.QueryColorsBuilder();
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
    if (!(o instanceof QueryColors)) return false;
    final QueryColors other = (QueryColors) o;
    if (this.getCmap() != other.getCmap()) return false;
    if (!java.util.Arrays.equals(this.getPixels(), other.getPixels())) return false;
    return true;
  }

  @java.lang.Override
  @java.lang.SuppressWarnings("all")
  public int hashCode() {
    final int PRIME = 59;
    int result = 1;
    result = result * PRIME + this.getCmap();
    result = result * PRIME + java.util.Arrays.hashCode(this.getPixels());
    return result;
  }

  @java.lang.Override
  @java.lang.SuppressWarnings("all")
  public java.lang.String toString() {
    return "QueryColors(cmap=" + this.getCmap() + ", pixels=" + java.util.Arrays.toString(this.getPixels()) + ")";
  }
}
