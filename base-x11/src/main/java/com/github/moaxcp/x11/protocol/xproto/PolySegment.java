package com.github.moaxcp.x11.protocol.xproto;

import java.util.ArrayList;
import java.util.List;
import com.github.moaxcp.x11.protocol.OneWayRequest;
import com.github.moaxcp.x11.protocol.X11Input;
import com.github.moaxcp.x11.protocol.X11Output;
import com.github.moaxcp.x11.protocol.XObject;
import java.io.IOException;

public final class PolySegment implements OneWayRequest {
  public static final String PLUGIN_NAME = "xproto";
  public static final byte OPCODE = 66;
  private final int drawable;
  private final int gc;
  private final List<Segment> segments;

  /**
   * 获取操作代码
   *
   * @return 获取到的操作代码
   */
  public byte getOpCode() {
    return OPCODE;
  }

  /**
   * 读取Poly片段
   *
   * @param in in
   * @return 处理结果
   * @throws IOException 异常
   */
  public static PolySegment readPolySegment(X11Input in) throws IOException {
    PolySegment.PolySegmentBuilder javaBuilder = PolySegment.builder();
    int javaStart = 1;
    byte[] pad1 = in.readPad(1);
    javaStart += 1;
    short length = in.readCard16();
    javaStart += 2;
    int drawable = in.readCard32();
    javaStart += 4;
    int gc = in.readCard32();
    javaStart += 4;
    List<Segment> segments = new ArrayList<>(Short.toUnsignedInt(length) - javaStart);
    while (javaStart < Short.toUnsignedInt(length) * 4) {
      Segment baseObject = Segment.readSegment(in);
      segments.add(baseObject);
      javaStart += baseObject.getSize();
    }
    javaBuilder.drawable(drawable);
    javaBuilder.gc(gc);
    javaBuilder.segments(List.copyOf(segments));
    in.readPadAlign(javaBuilder.getSize());
    return javaBuilder.build();
  }

  @Override
  public void write(byte majorOpcode, X11Output out) throws IOException {
    out.writeCard8((byte) (Byte.toUnsignedInt(OPCODE)));
    out.writePad(1);
    out.writeCard16((short) getLength());
    out.writeCard32(drawable);
    out.writeCard32(gc);
    for (Segment t : segments) {
      t.write(out);
    }
    out.writePadAlign(getSize());
  }

  @Override
  public int getSize() {
    return 12 + XObject.sizeOf(segments);
  }

  /**
   * 获取Plugin名称
   *
   * @return 获取到的Plugin名称
   */
  public String getPluginName() {
    return PLUGIN_NAME;
  }


  public static class PolySegmentBuilder {
    @java.lang.SuppressWarnings("all")
    private int drawable;
    @java.lang.SuppressWarnings("all")
    private int gc;
    @java.lang.SuppressWarnings("all")
    private List<Segment> segments;

    /**
     * 获取大小
     *
     * @return 获取到的大小
     */
    public int getSize() {
      return 12 + XObject.sizeOf(segments);
    }

    /**
     * 构造PolySegmentBuilder实例
     */
    @java.lang.SuppressWarnings("all")
    PolySegmentBuilder() {
    }

    /**
     *
     * @param drawable 参数
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public PolySegment.PolySegmentBuilder drawable(final int drawable) {
      this.drawable = drawable;
      return this;
    }

    /**
     *
     * @param gc 参数
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public PolySegment.PolySegmentBuilder gc(final int gc) {
      this.gc = gc;
      return this;
    }

    /**
     *
     * @param segments 参数
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public PolySegment.PolySegmentBuilder segments(final List<Segment> segments) {
      if (segments == null) {
        throw new java.lang.NullPointerException("segments is marked non-null but is null");
      }
      this.segments = segments;
      return this;
    }

    /**
     * 构建
     *
     * @return 处理结果
     */
    @java.lang.SuppressWarnings("all")
    public PolySegment build() {
      return new PolySegment(this.drawable, this.gc, this.segments);
    }

    @java.lang.Override
    @java.lang.SuppressWarnings("all")
    public java.lang.String toString() {
      return "PolySegment.PolySegmentBuilder(drawable=" + this.drawable + ", gc=" + this.gc + ", segments=" + this.segments + ")";
    }
  }

  /**
   * 构造PolySegment实例
   *
   * @param drawable drawable
   * @param gc gc
   * @param segments segments
   */
  @java.lang.SuppressWarnings("all")
  PolySegment(final int drawable, final int gc, final List<Segment> segments) {
    if (segments == null) {
      throw new java.lang.NullPointerException("segments is marked non-null but is null");
    }
    this.drawable = drawable;
    this.gc = gc;
    this.segments = segments;
  }

  /**
   * 获取构建器
   *
   * @return 处理结果
   */
  @java.lang.SuppressWarnings("all")
  public static PolySegment.PolySegmentBuilder builder() {
    return new PolySegment.PolySegmentBuilder();
  }

  /**
   * 获取Drawable
   *
   * @return 获取到的Drawable
   */
  @java.lang.SuppressWarnings("all")
  public int getDrawable() {
    return this.drawable;
  }

  /**
   * 获取Gc
   *
   * @return 获取到的Gc
   */
  @java.lang.SuppressWarnings("all")
  public int getGc() {
    return this.gc;
  }

  /**
   * 获取Segments
   *
   * @return 获取到的Segments
   */
  @java.lang.SuppressWarnings("all")
  public List<Segment> getSegments() {
    return this.segments;
  }

  @java.lang.Override
  @java.lang.SuppressWarnings("all")
  public boolean equals(final java.lang.Object o) {
    if (o == this) return true;
    if (!(o instanceof PolySegment)) return false;
    final PolySegment other = (PolySegment) o;
    if (this.getDrawable() != other.getDrawable()) return false;
    if (this.getGc() != other.getGc()) return false;
    final java.lang.Object this$segments = this.getSegments();
    final java.lang.Object other$segments = other.getSegments();
    if (this$segments == null ? other$segments != null : !this$segments.equals(other$segments)) return false;
    return true;
  }

  @java.lang.Override
  @java.lang.SuppressWarnings("all")
  public int hashCode() {
    final int PRIME = 59;
    int result = 1;
    result = result * PRIME + this.getDrawable();
    result = result * PRIME + this.getGc();
    final java.lang.Object $segments = this.getSegments();
    result = result * PRIME + ($segments == null ? 43 : $segments.hashCode());
    return result;
  }

  @java.lang.Override
  @java.lang.SuppressWarnings("all")
  public java.lang.String toString() {
    return "PolySegment(drawable=" + this.getDrawable() + ", gc=" + this.getGc() + ", segments=" + this.getSegments() + ")";
  }
}
