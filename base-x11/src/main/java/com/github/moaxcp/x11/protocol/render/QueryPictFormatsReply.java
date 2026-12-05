package com.github.moaxcp.x11.protocol.render;

import java.util.ArrayList;
import java.util.List;
import com.github.moaxcp.x11.protocol.X11Input;
import com.github.moaxcp.x11.protocol.X11Output;
import com.github.moaxcp.x11.protocol.XObject;
import com.github.moaxcp.x11.protocol.XReply;
import java.io.IOException;

public final class QueryPictFormatsReply implements XReply {
  public static final String PLUGIN_NAME = "render";
  private final short sequenceNumber;
  private final int numDepths;
  private final int numVisuals;
  private final List<Pictforminfo> formats;
  private final List<Pictscreen> screens;
  private final int[] subpixels;

  /**
   * 读取查询PictFormatsReply
   *
   * @param pad1 pad1
   * @param sequenceNumber sequence数值
   * @param in in
   * @return 处理结果
   * @throws IOException 异常
   */
  public static QueryPictFormatsReply readQueryPictFormatsReply(byte pad1, short sequenceNumber, X11Input in) throws IOException {
    QueryPictFormatsReply.QueryPictFormatsReplyBuilder javaBuilder = QueryPictFormatsReply.builder();
    int length = in.readCard32();
    int numFormats = in.readCard32();
    int numScreens = in.readCard32();
    int numDepths = in.readCard32();
    int numVisuals = in.readCard32();
    int numSubpixel = in.readCard32();
    byte[] pad9 = in.readPad(4);
    List<Pictforminfo> formats = new ArrayList<>((int) (Integer.toUnsignedLong(numFormats)));
    for (int i = 0; i < Integer.toUnsignedLong(numFormats); i++) {
      formats.add(Pictforminfo.readPictforminfo(in));
    }
    List<Pictscreen> screens = new ArrayList<>((int) (Integer.toUnsignedLong(numScreens)));
    for (int i = 0; i < Integer.toUnsignedLong(numScreens); i++) {
      screens.add(Pictscreen.readPictscreen(in));
    }
    int[] subpixels = in.readCard32((int) (Integer.toUnsignedLong(numSubpixel)));
    javaBuilder.sequenceNumber(sequenceNumber);
    javaBuilder.numDepths(numDepths);
    javaBuilder.numVisuals(numVisuals);
    javaBuilder.formats(List.copyOf(formats));
    javaBuilder.screens(List.copyOf(screens));
    javaBuilder.subpixels(subpixels);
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
    int numFormats = formats.size();
    out.writeCard32(numFormats);
    int numScreens = screens.size();
    out.writeCard32(numScreens);
    out.writeCard32(numDepths);
    out.writeCard32(numVisuals);
    int numSubpixel = subpixels.length;
    out.writeCard32(numSubpixel);
    out.writePad(4);
    for (Pictforminfo t : formats) {
      t.write(out);
    }
    for (Pictscreen t : screens) {
      t.write(out);
    }
    out.writeCard32(subpixels);
    out.writePadAlign(getSize());
  }

  @Override
  public int getSize() {
    return 32 + XObject.sizeOf(formats) + XObject.sizeOf(screens) + 4 * subpixels.length;
  }

  /**
   * 获取Plugin名称
   *
   * @return 获取到的Plugin名称
   */
  public String getPluginName() {
    return PLUGIN_NAME;
  }


  public static class QueryPictFormatsReplyBuilder {
    @java.lang.SuppressWarnings("all")
    private short sequenceNumber;
    @java.lang.SuppressWarnings("all")
    private int numDepths;
    @java.lang.SuppressWarnings("all")
    private int numVisuals;
    @java.lang.SuppressWarnings("all")
    private List<Pictforminfo> formats;
    @java.lang.SuppressWarnings("all")
    private List<Pictscreen> screens;
    @java.lang.SuppressWarnings("all")
    private int[] subpixels;

    /**
     * 获取大小
     *
     * @return 获取到的大小
     */
    public int getSize() {
      return 32 + XObject.sizeOf(formats) + XObject.sizeOf(screens) + 4 * subpixels.length;
    }

    /**
     * 构造QueryPictFormatsReplyBuilder实例
     */
    @java.lang.SuppressWarnings("all")
    QueryPictFormatsReplyBuilder() {
    }

    /**
     *
     * @param sequenceNumber sequence数值
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public QueryPictFormatsReply.QueryPictFormatsReplyBuilder sequenceNumber(final short sequenceNumber) {
      this.sequenceNumber = sequenceNumber;
      return this;
    }

    /**
     *
     * @param numDepths 数值Depths
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public QueryPictFormatsReply.QueryPictFormatsReplyBuilder numDepths(final int numDepths) {
      this.numDepths = numDepths;
      return this;
    }

    /**
     *
     * @param numVisuals 数值Visuals
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public QueryPictFormatsReply.QueryPictFormatsReplyBuilder numVisuals(final int numVisuals) {
      this.numVisuals = numVisuals;
      return this;
    }

    /**
     *
     * @param formats 参数
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public QueryPictFormatsReply.QueryPictFormatsReplyBuilder formats(final List<Pictforminfo> formats) {
      if (formats == null) {
        throw new java.lang.NullPointerException("formats is marked non-null but is null");
      }
      this.formats = formats;
      return this;
    }

    /**
     *
     * @param screens 参数
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public QueryPictFormatsReply.QueryPictFormatsReplyBuilder screens(final List<Pictscreen> screens) {
      if (screens == null) {
        throw new java.lang.NullPointerException("screens is marked non-null but is null");
      }
      this.screens = screens;
      return this;
    }

    /**
     *
     * @param subpixels 参数
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public QueryPictFormatsReply.QueryPictFormatsReplyBuilder subpixels(final int[] subpixels) {
      if (subpixels == null) {
        throw new java.lang.NullPointerException("subpixels is marked non-null but is null");
      }
      this.subpixels = subpixels;
      return this;
    }

    /**
     * 构建
     *
     * @return 处理结果
     */
    @java.lang.SuppressWarnings("all")
    public QueryPictFormatsReply build() {
      return new QueryPictFormatsReply(this.sequenceNumber, this.numDepths, this.numVisuals, this.formats, this.screens, this.subpixels);
    }

    @java.lang.Override
    @java.lang.SuppressWarnings("all")
    public java.lang.String toString() {
      return "QueryPictFormatsReply.QueryPictFormatsReplyBuilder(sequenceNumber=" + this.sequenceNumber + ", numDepths=" + this.numDepths + ", numVisuals=" + this.numVisuals + ", formats=" + this.formats + ", screens=" + this.screens + ", subpixels=" + java.util.Arrays.toString(this.subpixels) + ")";
    }
  }

  /**
   * 构造QueryPictFormatsReply实例
   *
   * @param sequenceNumber sequence数值
   * @param numDepths 数值Depths
   * @param numVisuals 数值Visuals
   * @param formats formats
   * @param screens screens
   * @param subpixels subpixels
   */
  @java.lang.SuppressWarnings("all")
  QueryPictFormatsReply(final short sequenceNumber, final int numDepths, final int numVisuals, final List<Pictforminfo> formats, final List<Pictscreen> screens, final int[] subpixels) {
    if (formats == null) {
      throw new java.lang.NullPointerException("formats is marked non-null but is null");
    }
    if (screens == null) {
      throw new java.lang.NullPointerException("screens is marked non-null but is null");
    }
    if (subpixels == null) {
      throw new java.lang.NullPointerException("subpixels is marked non-null but is null");
    }
    this.sequenceNumber = sequenceNumber;
    this.numDepths = numDepths;
    this.numVisuals = numVisuals;
    this.formats = formats;
    this.screens = screens;
    this.subpixels = subpixels;
  }

  /**
   * 获取构建器
   *
   * @return 处理结果
   */
  @java.lang.SuppressWarnings("all")
  public static QueryPictFormatsReply.QueryPictFormatsReplyBuilder builder() {
    return new QueryPictFormatsReply.QueryPictFormatsReplyBuilder();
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
   * 获取数值Depths
   *
   * @return 获取到的数值Depths
   */
  @java.lang.SuppressWarnings("all")
  public int getNumDepths() {
    return this.numDepths;
  }

  /**
   * 获取数值Visuals
   *
   * @return 获取到的数值Visuals
   */
  @java.lang.SuppressWarnings("all")
  public int getNumVisuals() {
    return this.numVisuals;
  }

  /**
   * 获取Formats
   *
   * @return 获取到的Formats
   */
  @java.lang.SuppressWarnings("all")
  public List<Pictforminfo> getFormats() {
    return this.formats;
  }

  /**
   * 获取Screens
   *
   * @return 获取到的Screens
   */
  @java.lang.SuppressWarnings("all")
  public List<Pictscreen> getScreens() {
    return this.screens;
  }

  /**
   * 获取Subpixels
   *
   * @return 获取到的Subpixels
   */
  @java.lang.SuppressWarnings("all")
  public int[] getSubpixels() {
    return this.subpixels;
  }

  @java.lang.Override
  @java.lang.SuppressWarnings("all")
  public boolean equals(final java.lang.Object o) {
    if (o == this) return true;
    if (!(o instanceof QueryPictFormatsReply)) return false;
    final QueryPictFormatsReply other = (QueryPictFormatsReply) o;
    if (this.getSequenceNumber() != other.getSequenceNumber()) return false;
    if (this.getNumDepths() != other.getNumDepths()) return false;
    if (this.getNumVisuals() != other.getNumVisuals()) return false;
    final java.lang.Object this$formats = this.getFormats();
    final java.lang.Object other$formats = other.getFormats();
    if (this$formats == null ? other$formats != null : !this$formats.equals(other$formats)) return false;
    final java.lang.Object this$screens = this.getScreens();
    final java.lang.Object other$screens = other.getScreens();
    if (this$screens == null ? other$screens != null : !this$screens.equals(other$screens)) return false;
    if (!java.util.Arrays.equals(this.getSubpixels(), other.getSubpixels())) return false;
    return true;
  }

  @java.lang.Override
  @java.lang.SuppressWarnings("all")
  public int hashCode() {
    final int PRIME = 59;
    int result = 1;
    result = result * PRIME + this.getSequenceNumber();
    result = result * PRIME + this.getNumDepths();
    result = result * PRIME + this.getNumVisuals();
    final java.lang.Object $formats = this.getFormats();
    result = result * PRIME + ($formats == null ? 43 : $formats.hashCode());
    final java.lang.Object $screens = this.getScreens();
    result = result * PRIME + ($screens == null ? 43 : $screens.hashCode());
    result = result * PRIME + java.util.Arrays.hashCode(this.getSubpixels());
    return result;
  }

  @java.lang.Override
  @java.lang.SuppressWarnings("all")
  public java.lang.String toString() {
    return "QueryPictFormatsReply(sequenceNumber=" + this.getSequenceNumber() + ", numDepths=" + this.getNumDepths() + ", numVisuals=" + this.getNumVisuals() + ", formats=" + this.getFormats() + ", screens=" + this.getScreens() + ", subpixels=" + java.util.Arrays.toString(this.getSubpixels()) + ")";
  }
}
