package com.github.moaxcp.x11.protocol.render;

import com.github.moaxcp.x11.protocol.X11Input;
import com.github.moaxcp.x11.protocol.X11Output;
import com.github.moaxcp.x11.protocol.XStruct;
import java.io.IOException;

public final class Pictvisual implements XStruct {
  public static final String PLUGIN_NAME = "render";
  private final int visual;
  private final int format;

  /**
   * 读取Pictvisual
   *
   * @param in in
   * @return 处理结果
   * @throws IOException 异常
   */
  public static Pictvisual readPictvisual(X11Input in) throws IOException {
    Pictvisual.PictvisualBuilder javaBuilder = Pictvisual.builder();
    int visual = in.readCard32();
    int format = in.readCard32();
    javaBuilder.visual(visual);
    javaBuilder.format(format);
    return javaBuilder.build();
  }

  @Override
  public void write(X11Output out) throws IOException {
    out.writeCard32(visual);
    out.writeCard32(format);
  }

  @Override
  public int getSize() {
    return 8;
  }

  /**
   * 获取Plugin名称
   *
   * @return 获取到的Plugin名称
   */
  public String getPluginName() {
    return PLUGIN_NAME;
  }


  public static class PictvisualBuilder {
    @java.lang.SuppressWarnings("all")
    private int visual;
    @java.lang.SuppressWarnings("all")
    private int format;

    /**
     * 获取大小
     *
     * @return 获取到的大小
     */
    public int getSize() {
      return 8;
    }

    /**
     * 构造PictvisualBuilder实例
     */
    @java.lang.SuppressWarnings("all")
    PictvisualBuilder() {
    }

    /**
     *
     * @param visual 参数
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public Pictvisual.PictvisualBuilder visual(final int visual) {
      this.visual = visual;
      return this;
    }

    /**
     *
     * @param format 格式
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public Pictvisual.PictvisualBuilder format(final int format) {
      this.format = format;
      return this;
    }

    /**
     * 构建
     *
     * @return 处理结果
     */
    @java.lang.SuppressWarnings("all")
    public Pictvisual build() {
      return new Pictvisual(this.visual, this.format);
    }

    @java.lang.Override
    @java.lang.SuppressWarnings("all")
    public java.lang.String toString() {
      return "Pictvisual.PictvisualBuilder(visual=" + this.visual + ", format=" + this.format + ")";
    }
  }

  /**
   * 构造Pictvisual实例
   *
   * @param visual visual
   * @param format 格式
   */
  @java.lang.SuppressWarnings("all")
  Pictvisual(final int visual, final int format) {
    this.visual = visual;
    this.format = format;
  }

  /**
   * 获取构建器
   *
   * @return 处理结果
   */
  @java.lang.SuppressWarnings("all")
  public static Pictvisual.PictvisualBuilder builder() {
    return new Pictvisual.PictvisualBuilder();
  }

  /**
   * 获取Visual
   *
   * @return 获取到的Visual
   */
  @java.lang.SuppressWarnings("all")
  public int getVisual() {
    return this.visual;
  }

  /**
   * 获取格式
   *
   * @return 获取到的格式
   */
  @java.lang.SuppressWarnings("all")
  public int getFormat() {
    return this.format;
  }

  @java.lang.Override
  @java.lang.SuppressWarnings("all")
  public boolean equals(final java.lang.Object o) {
    if (o == this) return true;
    if (!(o instanceof Pictvisual)) return false;
    final Pictvisual other = (Pictvisual) o;
    if (this.getVisual() != other.getVisual()) return false;
    if (this.getFormat() != other.getFormat()) return false;
    return true;
  }

  @java.lang.Override
  @java.lang.SuppressWarnings("all")
  public int hashCode() {
    final int PRIME = 59;
    int result = 1;
    result = result * PRIME + this.getVisual();
    result = result * PRIME + this.getFormat();
    return result;
  }

  @java.lang.Override
  @java.lang.SuppressWarnings("all")
  public java.lang.String toString() {
    return "Pictvisual(visual=" + this.getVisual() + ", format=" + this.getFormat() + ")";
  }
}
