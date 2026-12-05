package com.github.moaxcp.x11.protocol.xkb;

import java.util.ArrayList;
import java.util.List;
import com.github.moaxcp.x11.protocol.X11Input;
import com.github.moaxcp.x11.protocol.X11Output;
import com.github.moaxcp.x11.protocol.XObject;
import com.github.moaxcp.x11.protocol.XStruct;
import com.github.moaxcp.x11.protocol.xproto.Point;
import java.io.IOException;

public final class Outline implements XStruct {
  public static final String PLUGIN_NAME = "xkb";
  private final byte cornerRadius;
  private final List<Point> points;

  /**
   * 读取Outline
   *
   * @param in in
   * @return 处理结果
   * @throws IOException 异常
   */
  public static Outline readOutline(X11Input in) throws IOException {
    Outline.OutlineBuilder javaBuilder = Outline.builder();
    byte nPoints = in.readCard8();
    byte cornerRadius = in.readCard8();
    byte[] pad2 = in.readPad(2);
    List<Point> points = new ArrayList<>(Byte.toUnsignedInt(nPoints));
    for (int i = 0; i < Byte.toUnsignedInt(nPoints); i++) {
      points.add(Point.readPoint(in));
    }
    javaBuilder.cornerRadius(cornerRadius);
    javaBuilder.points(List.copyOf(points));
    return javaBuilder.build();
  }

  @Override
  public void write(X11Output out) throws IOException {
    byte nPoints = (byte) points.size();
    out.writeCard8(nPoints);
    out.writeCard8(cornerRadius);
    out.writePad(2);
    for (Point t : points) {
      t.write(out);
    }
  }

  @Override
  public int getSize() {
    return 4 + XObject.sizeOf(points);
  }

  /**
   * 获取Plugin名称
   *
   * @return 获取到的Plugin名称
   */
  public String getPluginName() {
    return PLUGIN_NAME;
  }


  public static class OutlineBuilder {
    @java.lang.SuppressWarnings("all")
    private byte cornerRadius;
    @java.lang.SuppressWarnings("all")
    private List<Point> points;

    /**
     * 获取大小
     *
     * @return 获取到的大小
     */
    public int getSize() {
      return 4 + XObject.sizeOf(points);
    }

    /**
     * 构造OutlineBuilder实例
     */
    @java.lang.SuppressWarnings("all")
    OutlineBuilder() {
    }

    /**
     *
     * @param cornerRadius cornerRadius
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public Outline.OutlineBuilder cornerRadius(final byte cornerRadius) {
      this.cornerRadius = cornerRadius;
      return this;
    }

    /**
     *
     * @param points 参数
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public Outline.OutlineBuilder points(final List<Point> points) {
      if (points == null) {
        throw new java.lang.NullPointerException("points is marked non-null but is null");
      }
      this.points = points;
      return this;
    }

    /**
     * 构建
     *
     * @return 处理结果
     */
    @java.lang.SuppressWarnings("all")
    public Outline build() {
      return new Outline(this.cornerRadius, this.points);
    }

    @java.lang.Override
    @java.lang.SuppressWarnings("all")
    public java.lang.String toString() {
      return "Outline.OutlineBuilder(cornerRadius=" + this.cornerRadius + ", points=" + this.points + ")";
    }
  }

  /**
   * 构造Outline实例
   *
   * @param cornerRadius cornerRadius
   * @param points points
   */
  @java.lang.SuppressWarnings("all")
  Outline(final byte cornerRadius, final List<Point> points) {
    if (points == null) {
      throw new java.lang.NullPointerException("points is marked non-null but is null");
    }
    this.cornerRadius = cornerRadius;
    this.points = points;
  }

  /**
   * 获取构建器
   *
   * @return 处理结果
   */
  @java.lang.SuppressWarnings("all")
  public static Outline.OutlineBuilder builder() {
    return new Outline.OutlineBuilder();
  }

  /**
   * 获取CornerRadius
   *
   * @return 获取到的CornerRadius
   */
  @java.lang.SuppressWarnings("all")
  public byte getCornerRadius() {
    return this.cornerRadius;
  }

  /**
   * 获取Points
   *
   * @return 获取到的Points
   */
  @java.lang.SuppressWarnings("all")
  public List<Point> getPoints() {
    return this.points;
  }

  @java.lang.Override
  @java.lang.SuppressWarnings("all")
  public boolean equals(final java.lang.Object o) {
    if (o == this) return true;
    if (!(o instanceof Outline)) return false;
    final Outline other = (Outline) o;
    if (this.getCornerRadius() != other.getCornerRadius()) return false;
    final java.lang.Object this$points = this.getPoints();
    final java.lang.Object other$points = other.getPoints();
    if (this$points == null ? other$points != null : !this$points.equals(other$points)) return false;
    return true;
  }

  @java.lang.Override
  @java.lang.SuppressWarnings("all")
  public int hashCode() {
    final int PRIME = 59;
    int result = 1;
    result = result * PRIME + this.getCornerRadius();
    final java.lang.Object $points = this.getPoints();
    result = result * PRIME + ($points == null ? 43 : $points.hashCode());
    return result;
  }

  @java.lang.Override
  @java.lang.SuppressWarnings("all")
  public java.lang.String toString() {
    return "Outline(cornerRadius=" + this.getCornerRadius() + ", points=" + this.getPoints() + ")";
  }
}
