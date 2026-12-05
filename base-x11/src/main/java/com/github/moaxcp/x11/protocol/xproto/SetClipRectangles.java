package com.github.moaxcp.x11.protocol.xproto;

import java.util.ArrayList;
import java.util.List;
import com.github.moaxcp.x11.protocol.OneWayRequest;
import com.github.moaxcp.x11.protocol.X11Input;
import com.github.moaxcp.x11.protocol.X11Output;
import com.github.moaxcp.x11.protocol.XObject;
import java.io.IOException;

public final class SetClipRectangles implements OneWayRequest {
  public static final String PLUGIN_NAME = "xproto";
  public static final byte OPCODE = 59;
  private final byte ordering;
  private final int gc;
  private final short clipXOrigin;
  private final short clipYOrigin;
  private final List<Rectangle> rectangles;

  /**
   * 获取操作代码
   *
   * @return 获取到的操作代码
   */
  public byte getOpCode() {
    return OPCODE;
  }

  /**
   * 读取SetClipRectangles
   *
   * @param in in
   * @return 结果集合
   * @throws IOException 异常
   */
  public static SetClipRectangles readSetClipRectangles(X11Input in) throws IOException {
    SetClipRectangles.SetClipRectanglesBuilder javaBuilder = SetClipRectangles.builder();
    int javaStart = 1;
    byte ordering = in.readByte();
    javaStart += 1;
    short length = in.readCard16();
    javaStart += 2;
    int gc = in.readCard32();
    javaStart += 4;
    short clipXOrigin = in.readInt16();
    javaStart += 2;
    short clipYOrigin = in.readInt16();
    javaStart += 2;
    List<Rectangle> rectangles = new ArrayList<>(Short.toUnsignedInt(length) - javaStart);
    while (javaStart < Short.toUnsignedInt(length) * 4) {
      Rectangle baseObject = Rectangle.readRectangle(in);
      rectangles.add(baseObject);
      javaStart += baseObject.getSize();
    }
    javaBuilder.ordering(ordering);
    javaBuilder.gc(gc);
    javaBuilder.clipXOrigin(clipXOrigin);
    javaBuilder.clipYOrigin(clipYOrigin);
    javaBuilder.rectangles(List.copyOf(rectangles));
    in.readPadAlign(javaBuilder.getSize());
    return javaBuilder.build();
  }

  @Override
  public void write(byte majorOpcode, X11Output out) throws IOException {
    out.writeCard8((byte) (Byte.toUnsignedInt(OPCODE)));
    out.writeByte(ordering);
    out.writeCard16((short) getLength());
    out.writeCard32(gc);
    out.writeInt16(clipXOrigin);
    out.writeInt16(clipYOrigin);
    for (Rectangle t : rectangles) {
      t.write(out);
    }
    out.writePadAlign(getSize());
  }

  @Override
  public int getSize() {
    return 12 + XObject.sizeOf(rectangles);
  }

  /**
   * 获取Plugin名称
   *
   * @return 获取到的Plugin名称
   */
  public String getPluginName() {
    return PLUGIN_NAME;
  }


  public static class SetClipRectanglesBuilder {
    @java.lang.SuppressWarnings("all")
    private byte ordering;
    @java.lang.SuppressWarnings("all")
    private int gc;
    @java.lang.SuppressWarnings("all")
    private short clipXOrigin;
    @java.lang.SuppressWarnings("all")
    private short clipYOrigin;
    @java.lang.SuppressWarnings("all")
    private List<Rectangle> rectangles;

    /**
     * 获取ordering
     *
     * @param ordering ordering
     * @return 结果集合
     */
    public SetClipRectangles.SetClipRectanglesBuilder ordering(ClipOrdering ordering) {
      this.ordering = (byte) ordering.getValue();
      return this;
    }

    /**
     * 获取ordering
     *
     * @param ordering ordering
     * @return 结果集合
     */
    public SetClipRectangles.SetClipRectanglesBuilder ordering(byte ordering) {
      this.ordering = ordering;
      return this;
    }

    /**
     * 获取大小
     *
     * @return 获取到的大小
     */
    public int getSize() {
      return 12 + XObject.sizeOf(rectangles);
    }

    /**
     * 构造SetClipRectanglesBuilder实例
     */
    @java.lang.SuppressWarnings("all")
    SetClipRectanglesBuilder() {
    }

    /**
     *
     * @param gc 参数
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public SetClipRectangles.SetClipRectanglesBuilder gc(final int gc) {
      this.gc = gc;
      return this;
    }

    /**
     *
     * @param clipXOrigin clipX原始值
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public SetClipRectangles.SetClipRectanglesBuilder clipXOrigin(final short clipXOrigin) {
      this.clipXOrigin = clipXOrigin;
      return this;
    }

    /**
     *
     * @param clipYOrigin clipY原始值
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public SetClipRectangles.SetClipRectanglesBuilder clipYOrigin(final short clipYOrigin) {
      this.clipYOrigin = clipYOrigin;
      return this;
    }

    /**
     *
     * @param rectangles 参数
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public SetClipRectangles.SetClipRectanglesBuilder rectangles(final List<Rectangle> rectangles) {
      if (rectangles == null) {
        throw new java.lang.NullPointerException("rectangles is marked non-null but is null");
      }
      this.rectangles = rectangles;
      return this;
    }

    /**
     * 构建
     *
     * @return 结果集合
     */
    @java.lang.SuppressWarnings("all")
    public SetClipRectangles build() {
      return new SetClipRectangles(this.ordering, this.gc, this.clipXOrigin, this.clipYOrigin, this.rectangles);
    }

    @java.lang.Override
    @java.lang.SuppressWarnings("all")
    public java.lang.String toString() {
      return "SetClipRectangles.SetClipRectanglesBuilder(ordering=" + this.ordering + ", gc=" + this.gc + ", clipXOrigin=" + this.clipXOrigin + ", clipYOrigin=" + this.clipYOrigin + ", rectangles=" + this.rectangles + ")";
    }
  }

  /**
   * 构造SetClipRectangles实例
   *
   * @param ordering ordering
   * @param gc gc
   * @param clipXOrigin clipX原始值
   * @param clipYOrigin clipY原始值
   * @param rectangles rectangles
   */
  @java.lang.SuppressWarnings("all")
  SetClipRectangles(final byte ordering, final int gc, final short clipXOrigin, final short clipYOrigin, final List<Rectangle> rectangles) {
    if (rectangles == null) {
      throw new java.lang.NullPointerException("rectangles is marked non-null but is null");
    }
    this.ordering = ordering;
    this.gc = gc;
    this.clipXOrigin = clipXOrigin;
    this.clipYOrigin = clipYOrigin;
    this.rectangles = rectangles;
  }

  /**
   * 获取构建器
   *
   * @return 结果集合
   */
  @java.lang.SuppressWarnings("all")
  public static SetClipRectangles.SetClipRectanglesBuilder builder() {
    return new SetClipRectangles.SetClipRectanglesBuilder();
  }

  /**
   * 获取Ordering
   *
   * @return 获取到的Ordering
   */
  @java.lang.SuppressWarnings("all")
  public byte getOrdering() {
    return this.ordering;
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
   * 获取ClipX原始值
   *
   * @return 获取到的ClipX原始值
   */
  @java.lang.SuppressWarnings("all")
  public short getClipXOrigin() {
    return this.clipXOrigin;
  }

  /**
   * 获取ClipY原始值
   *
   * @return 获取到的ClipY原始值
   */
  @java.lang.SuppressWarnings("all")
  public short getClipYOrigin() {
    return this.clipYOrigin;
  }

  /**
   * 获取Rectangles
   *
   * @return 获取到的Rectangles
   */
  @java.lang.SuppressWarnings("all")
  public List<Rectangle> getRectangles() {
    return this.rectangles;
  }

  @java.lang.Override
  @java.lang.SuppressWarnings("all")
  public boolean equals(final java.lang.Object o) {
    if (o == this) return true;
    if (!(o instanceof SetClipRectangles)) return false;
    final SetClipRectangles other = (SetClipRectangles) o;
    if (this.getOrdering() != other.getOrdering()) return false;
    if (this.getGc() != other.getGc()) return false;
    if (this.getClipXOrigin() != other.getClipXOrigin()) return false;
    if (this.getClipYOrigin() != other.getClipYOrigin()) return false;
    final java.lang.Object this$rectangles = this.getRectangles();
    final java.lang.Object other$rectangles = other.getRectangles();
    if (this$rectangles == null ? other$rectangles != null : !this$rectangles.equals(other$rectangles)) return false;
    return true;
  }

  @java.lang.Override
  @java.lang.SuppressWarnings("all")
  public int hashCode() {
    final int PRIME = 59;
    int result = 1;
    result = result * PRIME + this.getOrdering();
    result = result * PRIME + this.getGc();
    result = result * PRIME + this.getClipXOrigin();
    result = result * PRIME + this.getClipYOrigin();
    final java.lang.Object $rectangles = this.getRectangles();
    result = result * PRIME + ($rectangles == null ? 43 : $rectangles.hashCode());
    return result;
  }

  @java.lang.Override
  @java.lang.SuppressWarnings("all")
  public java.lang.String toString() {
    return "SetClipRectangles(ordering=" + this.getOrdering() + ", gc=" + this.getGc() + ", clipXOrigin=" + this.getClipXOrigin() + ", clipYOrigin=" + this.getClipYOrigin() + ", rectangles=" + this.getRectangles() + ")";
  }
}
