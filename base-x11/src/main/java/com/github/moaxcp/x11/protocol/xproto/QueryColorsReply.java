package com.github.moaxcp.x11.protocol.xproto;

import java.util.ArrayList;
import java.util.List;
import com.github.moaxcp.x11.protocol.X11Input;
import com.github.moaxcp.x11.protocol.X11Output;
import com.github.moaxcp.x11.protocol.XObject;
import com.github.moaxcp.x11.protocol.XReply;
import java.io.IOException;

public final class QueryColorsReply implements XReply {
  public static final String PLUGIN_NAME = "xproto";
  private final short sequenceNumber;
  private final List<Rgb> colors;

  /**
   * 读取查询ColorsReply
   *
   * @param pad1 pad1
   * @param sequenceNumber sequence数值
   * @param in in
   * @return 处理结果
   * @throws IOException 异常
   */
  public static QueryColorsReply readQueryColorsReply(byte pad1, short sequenceNumber, X11Input in) throws IOException {
    QueryColorsReply.QueryColorsReplyBuilder javaBuilder = QueryColorsReply.builder();
    int length = in.readCard32();
    short colorsLen = in.readCard16();
    byte[] pad5 = in.readPad(22);
    List<Rgb> colors = new ArrayList<>(Short.toUnsignedInt(colorsLen));
    for (int i = 0; i < Short.toUnsignedInt(colorsLen); i++) {
      colors.add(Rgb.readRgb(in));
    }
    javaBuilder.sequenceNumber(sequenceNumber);
    javaBuilder.colors(List.copyOf(colors));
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
    short colorsLen = (short) colors.size();
    out.writeCard16(colorsLen);
    out.writePad(22);
    for (Rgb t : colors) {
      t.write(out);
    }
    out.writePadAlign(getSize());
  }

  @Override
  public int getSize() {
    return 32 + XObject.sizeOf(colors);
  }

  /**
   * 获取Plugin名称
   *
   * @return 获取到的Plugin名称
   */
  public String getPluginName() {
    return PLUGIN_NAME;
  }


  public static class QueryColorsReplyBuilder {
    @java.lang.SuppressWarnings("all")
    private short sequenceNumber;
    @java.lang.SuppressWarnings("all")
    private List<Rgb> colors;

    /**
     * 获取大小
     *
     * @return 获取到的大小
     */
    public int getSize() {
      return 32 + XObject.sizeOf(colors);
    }

    /**
     * 构造QueryColorsReplyBuilder实例
     */
    @java.lang.SuppressWarnings("all")
    QueryColorsReplyBuilder() {
    }

    /**
     *
     * @param sequenceNumber sequence数值
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public QueryColorsReply.QueryColorsReplyBuilder sequenceNumber(final short sequenceNumber) {
      this.sequenceNumber = sequenceNumber;
      return this;
    }

    /**
     *
     * @param colors 参数
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public QueryColorsReply.QueryColorsReplyBuilder colors(final List<Rgb> colors) {
      if (colors == null) {
        throw new java.lang.NullPointerException("colors is marked non-null but is null");
      }
      this.colors = colors;
      return this;
    }

    /**
     * 构建
     *
     * @return 处理结果
     */
    @java.lang.SuppressWarnings("all")
    public QueryColorsReply build() {
      return new QueryColorsReply(this.sequenceNumber, this.colors);
    }

    @java.lang.Override
    @java.lang.SuppressWarnings("all")
    public java.lang.String toString() {
      return "QueryColorsReply.QueryColorsReplyBuilder(sequenceNumber=" + this.sequenceNumber + ", colors=" + this.colors + ")";
    }
  }

  /**
   * 构造QueryColorsReply实例
   *
   * @param sequenceNumber sequence数值
   * @param colors colors
   */
  @java.lang.SuppressWarnings("all")
  QueryColorsReply(final short sequenceNumber, final List<Rgb> colors) {
    if (colors == null) {
      throw new java.lang.NullPointerException("colors is marked non-null but is null");
    }
    this.sequenceNumber = sequenceNumber;
    this.colors = colors;
  }

  /**
   * 获取构建器
   *
   * @return 处理结果
   */
  @java.lang.SuppressWarnings("all")
  public static QueryColorsReply.QueryColorsReplyBuilder builder() {
    return new QueryColorsReply.QueryColorsReplyBuilder();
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
   * 获取Colors
   *
   * @return 获取到的Colors
   */
  @java.lang.SuppressWarnings("all")
  public List<Rgb> getColors() {
    return this.colors;
  }

  @java.lang.Override
  @java.lang.SuppressWarnings("all")
  public boolean equals(final java.lang.Object o) {
    if (o == this) return true;
    if (!(o instanceof QueryColorsReply)) return false;
    final QueryColorsReply other = (QueryColorsReply) o;
    if (this.getSequenceNumber() != other.getSequenceNumber()) return false;
    final java.lang.Object this$colors = this.getColors();
    final java.lang.Object other$colors = other.getColors();
    if (this$colors == null ? other$colors != null : !this$colors.equals(other$colors)) return false;
    return true;
  }

  @java.lang.Override
  @java.lang.SuppressWarnings("all")
  public int hashCode() {
    final int PRIME = 59;
    int result = 1;
    result = result * PRIME + this.getSequenceNumber();
    final java.lang.Object $colors = this.getColors();
    result = result * PRIME + ($colors == null ? 43 : $colors.hashCode());
    return result;
  }

  @java.lang.Override
  @java.lang.SuppressWarnings("all")
  public java.lang.String toString() {
    return "QueryColorsReply(sequenceNumber=" + this.getSequenceNumber() + ", colors=" + this.getColors() + ")";
  }
}
