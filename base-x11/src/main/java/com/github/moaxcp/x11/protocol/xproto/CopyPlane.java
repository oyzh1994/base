package com.github.moaxcp.x11.protocol.xproto;

import com.github.moaxcp.x11.protocol.OneWayRequest;
import com.github.moaxcp.x11.protocol.X11Input;
import com.github.moaxcp.x11.protocol.X11Output;
import java.io.IOException;

public final class CopyPlane implements OneWayRequest {
  public static final String PLUGIN_NAME = "xproto";
  public static final byte OPCODE = 63;
  private final int srcDrawable;
  private final int dstDrawable;
  private final int gc;
  private final short srcX;
  private final short srcY;
  private final short dstX;
  private final short dstY;
  private final short width;
  private final short height;
  private final int bitPlane;

  /**
   * 获取操作代码
   *
   * @return 获取到的操作代码
   */
  public byte getOpCode() {
    return OPCODE;
  }

  /**
   * 读取复制Plane
   *
   * @param in in
   * @return 处理结果
   * @throws IOException 异常
   */
  public static CopyPlane readCopyPlane(X11Input in) throws IOException {
    CopyPlane.CopyPlaneBuilder javaBuilder = CopyPlane.builder();
    byte[] pad1 = in.readPad(1);
    short length = in.readCard16();
    int srcDrawable = in.readCard32();
    int dstDrawable = in.readCard32();
    int gc = in.readCard32();
    short srcX = in.readInt16();
    short srcY = in.readInt16();
    short dstX = in.readInt16();
    short dstY = in.readInt16();
    short width = in.readCard16();
    short height = in.readCard16();
    int bitPlane = in.readCard32();
    javaBuilder.srcDrawable(srcDrawable);
    javaBuilder.dstDrawable(dstDrawable);
    javaBuilder.gc(gc);
    javaBuilder.srcX(srcX);
    javaBuilder.srcY(srcY);
    javaBuilder.dstX(dstX);
    javaBuilder.dstY(dstY);
    javaBuilder.width(width);
    javaBuilder.height(height);
    javaBuilder.bitPlane(bitPlane);
    return javaBuilder.build();
  }

  @Override
  public void write(byte majorOpcode, X11Output out) throws IOException {
    out.writeCard8((byte) (Byte.toUnsignedInt(OPCODE)));
    out.writePad(1);
    out.writeCard16((short) getLength());
    out.writeCard32(srcDrawable);
    out.writeCard32(dstDrawable);
    out.writeCard32(gc);
    out.writeInt16(srcX);
    out.writeInt16(srcY);
    out.writeInt16(dstX);
    out.writeInt16(dstY);
    out.writeCard16(width);
    out.writeCard16(height);
    out.writeCard32(bitPlane);
  }

  @Override
  public int getSize() {
    return 32;
  }

  /**
   * 获取Plugin名称
   *
   * @return 获取到的Plugin名称
   */
  public String getPluginName() {
    return PLUGIN_NAME;
  }


  public static class CopyPlaneBuilder {
    @java.lang.SuppressWarnings("all")
    private int srcDrawable;
    @java.lang.SuppressWarnings("all")
    private int dstDrawable;
    @java.lang.SuppressWarnings("all")
    private int gc;
    @java.lang.SuppressWarnings("all")
    private short srcX;
    @java.lang.SuppressWarnings("all")
    private short srcY;
    @java.lang.SuppressWarnings("all")
    private short dstX;
    @java.lang.SuppressWarnings("all")
    private short dstY;
    @java.lang.SuppressWarnings("all")
    private short width;
    @java.lang.SuppressWarnings("all")
    private short height;
    @java.lang.SuppressWarnings("all")
    private int bitPlane;

    /**
     * 获取大小
     *
     * @return 获取到的大小
     */
    public int getSize() {
      return 32;
    }

    /**
     * 构造CopyPlaneBuilder实例
     */
    @java.lang.SuppressWarnings("all")
    CopyPlaneBuilder() {
    }

    /**
     *
     * @param srcDrawable srcDrawable
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public CopyPlane.CopyPlaneBuilder srcDrawable(final int srcDrawable) {
      this.srcDrawable = srcDrawable;
      return this;
    }

    /**
     *
     * @param dstDrawable dstDrawable
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public CopyPlane.CopyPlaneBuilder dstDrawable(final int dstDrawable) {
      this.dstDrawable = dstDrawable;
      return this;
    }

    /**
     *
     * @param gc 参数
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public CopyPlane.CopyPlaneBuilder gc(final int gc) {
      this.gc = gc;
      return this;
    }

    /**
     *
     * @param srcX srcX
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public CopyPlane.CopyPlaneBuilder srcX(final short srcX) {
      this.srcX = srcX;
      return this;
    }

    /**
     *
     * @param srcY srcY
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public CopyPlane.CopyPlaneBuilder srcY(final short srcY) {
      this.srcY = srcY;
      return this;
    }

    /**
     *
     * @param dstX dstX
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public CopyPlane.CopyPlaneBuilder dstX(final short dstX) {
      this.dstX = dstX;
      return this;
    }

    /**
     *
     * @param dstY dstY
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public CopyPlane.CopyPlaneBuilder dstY(final short dstY) {
      this.dstY = dstY;
      return this;
    }

    /**
     *
     * @param width 宽度
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public CopyPlane.CopyPlaneBuilder width(final short width) {
      this.width = width;
      return this;
    }

    /**
     *
     * @param height 高度
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public CopyPlane.CopyPlaneBuilder height(final short height) {
      this.height = height;
      return this;
    }

    /**
     *
     * @param bitPlane bitPlane
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public CopyPlane.CopyPlaneBuilder bitPlane(final int bitPlane) {
      this.bitPlane = bitPlane;
      return this;
    }

    /**
     * 构建
     *
     * @return 处理结果
     */
    @java.lang.SuppressWarnings("all")
    public CopyPlane build() {
      return new CopyPlane(this.srcDrawable, this.dstDrawable, this.gc, this.srcX, this.srcY, this.dstX, this.dstY, this.width, this.height, this.bitPlane);
    }

    @java.lang.Override
    @java.lang.SuppressWarnings("all")
    public java.lang.String toString() {
      return "CopyPlane.CopyPlaneBuilder(srcDrawable=" + this.srcDrawable + ", dstDrawable=" + this.dstDrawable + ", gc=" + this.gc + ", srcX=" + this.srcX + ", srcY=" + this.srcY + ", dstX=" + this.dstX + ", dstY=" + this.dstY + ", width=" + this.width + ", height=" + this.height + ", bitPlane=" + this.bitPlane + ")";
    }
  }

  /**
   * 构造CopyPlane实例
   *
   * @param srcDrawable srcDrawable
   * @param dstDrawable dstDrawable
   * @param gc gc
   * @param srcX srcX
   * @param srcY srcY
   * @param dstX dstX
   * @param dstY dstY
   * @param width 宽度
   * @param height 高度
   * @param bitPlane bitPlane
   */
  @java.lang.SuppressWarnings("all")
  CopyPlane(final int srcDrawable, final int dstDrawable, final int gc, final short srcX, final short srcY, final short dstX, final short dstY, final short width, final short height, final int bitPlane) {
    this.srcDrawable = srcDrawable;
    this.dstDrawable = dstDrawable;
    this.gc = gc;
    this.srcX = srcX;
    this.srcY = srcY;
    this.dstX = dstX;
    this.dstY = dstY;
    this.width = width;
    this.height = height;
    this.bitPlane = bitPlane;
  }

  /**
   * 获取构建器
   *
   * @return 处理结果
   */
  @java.lang.SuppressWarnings("all")
  public static CopyPlane.CopyPlaneBuilder builder() {
    return new CopyPlane.CopyPlaneBuilder();
  }

  /**
   * 获取SrcDrawable
   *
   * @return 获取到的SrcDrawable
   */
  @java.lang.SuppressWarnings("all")
  public int getSrcDrawable() {
    return this.srcDrawable;
  }

  /**
   * 获取DstDrawable
   *
   * @return 获取到的DstDrawable
   */
  @java.lang.SuppressWarnings("all")
  public int getDstDrawable() {
    return this.dstDrawable;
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
   * 获取SrcX
   *
   * @return 获取到的SrcX
   */
  @java.lang.SuppressWarnings("all")
  public short getSrcX() {
    return this.srcX;
  }

  /**
   * 获取SrcY
   *
   * @return 获取到的SrcY
   */
  @java.lang.SuppressWarnings("all")
  public short getSrcY() {
    return this.srcY;
  }

  /**
   * 获取DstX
   *
   * @return 获取到的DstX
   */
  @java.lang.SuppressWarnings("all")
  public short getDstX() {
    return this.dstX;
  }

  /**
   * 获取DstY
   *
   * @return 获取到的DstY
   */
  @java.lang.SuppressWarnings("all")
  public short getDstY() {
    return this.dstY;
  }

  /**
   * 获取宽度
   *
   * @return 获取到的宽度
   */
  @java.lang.SuppressWarnings("all")
  public short getWidth() {
    return this.width;
  }

  /**
   * 获取高度
   *
   * @return 获取到的高度
   */
  @java.lang.SuppressWarnings("all")
  public short getHeight() {
    return this.height;
  }

  /**
   * 获取BitPlane
   *
   * @return 获取到的BitPlane
   */
  @java.lang.SuppressWarnings("all")
  public int getBitPlane() {
    return this.bitPlane;
  }

  @java.lang.Override
  @java.lang.SuppressWarnings("all")
  public boolean equals(final java.lang.Object o) {
    if (o == this) return true;
    if (!(o instanceof CopyPlane)) return false;
    final CopyPlane other = (CopyPlane) o;
    if (this.getSrcDrawable() != other.getSrcDrawable()) return false;
    if (this.getDstDrawable() != other.getDstDrawable()) return false;
    if (this.getGc() != other.getGc()) return false;
    if (this.getSrcX() != other.getSrcX()) return false;
    if (this.getSrcY() != other.getSrcY()) return false;
    if (this.getDstX() != other.getDstX()) return false;
    if (this.getDstY() != other.getDstY()) return false;
    if (this.getWidth() != other.getWidth()) return false;
    if (this.getHeight() != other.getHeight()) return false;
    if (this.getBitPlane() != other.getBitPlane()) return false;
    return true;
  }

  @java.lang.Override
  @java.lang.SuppressWarnings("all")
  public int hashCode() {
    final int PRIME = 59;
    int result = 1;
    result = result * PRIME + this.getSrcDrawable();
    result = result * PRIME + this.getDstDrawable();
    result = result * PRIME + this.getGc();
    result = result * PRIME + this.getSrcX();
    result = result * PRIME + this.getSrcY();
    result = result * PRIME + this.getDstX();
    result = result * PRIME + this.getDstY();
    result = result * PRIME + this.getWidth();
    result = result * PRIME + this.getHeight();
    result = result * PRIME + this.getBitPlane();
    return result;
  }

  @java.lang.Override
  @java.lang.SuppressWarnings("all")
  public java.lang.String toString() {
    return "CopyPlane(srcDrawable=" + this.getSrcDrawable() + ", dstDrawable=" + this.getDstDrawable() + ", gc=" + this.getGc() + ", srcX=" + this.getSrcX() + ", srcY=" + this.getSrcY() + ", dstX=" + this.getDstX() + ", dstY=" + this.getDstY() + ", width=" + this.getWidth() + ", height=" + this.getHeight() + ", bitPlane=" + this.getBitPlane() + ")";
  }
}
