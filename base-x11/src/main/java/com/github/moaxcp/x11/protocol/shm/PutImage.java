package com.github.moaxcp.x11.protocol.shm;

import com.github.moaxcp.x11.protocol.OneWayRequest;
import com.github.moaxcp.x11.protocol.X11Input;
import com.github.moaxcp.x11.protocol.X11Output;
import java.io.IOException;

public final class PutImage implements OneWayRequest {
  public static final String PLUGIN_NAME = "shm";
  public static final byte OPCODE = 3;
  private final int drawable;
  private final int gc;
  private final short totalWidth;
  private final short totalHeight;
  private final short srcX;
  private final short srcY;
  private final short srcWidth;
  private final short srcHeight;
  private final short dstX;
  private final short dstY;
  private final byte depth;
  private final byte format;
  private final boolean sendEvent;
  private final int shmseg;
  private final int offset;

  /**
   * 获取操作代码
   *
   * @return 获取到的操作代码
   */
  public byte getOpCode() {
    return OPCODE;
  }

  /**
   * 读取Put图片
   *
   * @param in in
   * @return 处理结果
   * @throws IOException 异常
   */
  public static PutImage readPutImage(X11Input in) throws IOException {
    PutImage.PutImageBuilder javaBuilder = PutImage.builder();
    byte majorOpcode = in.readCard8();
    short length = in.readCard16();
    int drawable = in.readCard32();
    int gc = in.readCard32();
    short totalWidth = in.readCard16();
    short totalHeight = in.readCard16();
    short srcX = in.readCard16();
    short srcY = in.readCard16();
    short srcWidth = in.readCard16();
    short srcHeight = in.readCard16();
    short dstX = in.readInt16();
    short dstY = in.readInt16();
    byte depth = in.readCard8();
    byte format = in.readCard8();
    boolean sendEvent = in.readBool();
    byte[] pad16 = in.readPad(1);
    int shmseg = in.readCard32();
    int offset = in.readCard32();
    javaBuilder.drawable(drawable);
    javaBuilder.gc(gc);
    javaBuilder.totalWidth(totalWidth);
    javaBuilder.totalHeight(totalHeight);
    javaBuilder.srcX(srcX);
    javaBuilder.srcY(srcY);
    javaBuilder.srcWidth(srcWidth);
    javaBuilder.srcHeight(srcHeight);
    javaBuilder.dstX(dstX);
    javaBuilder.dstY(dstY);
    javaBuilder.depth(depth);
    javaBuilder.format(format);
    javaBuilder.sendEvent(sendEvent);
    javaBuilder.shmseg(shmseg);
    javaBuilder.offset(offset);
    return javaBuilder.build();
  }

  @Override
  public void write(byte majorOpcode, X11Output out) throws IOException {
    out.writeCard8(majorOpcode);
    out.writeCard8((byte) (Byte.toUnsignedInt(OPCODE)));
    out.writeCard16((short) getLength());
    out.writeCard32(drawable);
    out.writeCard32(gc);
    out.writeCard16(totalWidth);
    out.writeCard16(totalHeight);
    out.writeCard16(srcX);
    out.writeCard16(srcY);
    out.writeCard16(srcWidth);
    out.writeCard16(srcHeight);
    out.writeInt16(dstX);
    out.writeInt16(dstY);
    out.writeCard8(depth);
    out.writeCard8(format);
    out.writeBool(sendEvent);
    out.writePad(1);
    out.writeCard32(shmseg);
    out.writeCard32(offset);
  }

  @Override
  public int getSize() {
    return 40;
  }

  /**
   * 获取Plugin名称
   *
   * @return 获取到的Plugin名称
   */
  public String getPluginName() {
    return PLUGIN_NAME;
  }


  public static class PutImageBuilder {
    @java.lang.SuppressWarnings("all")
    private int drawable;
    @java.lang.SuppressWarnings("all")
    private int gc;
    @java.lang.SuppressWarnings("all")
    private short totalWidth;
    @java.lang.SuppressWarnings("all")
    private short totalHeight;
    @java.lang.SuppressWarnings("all")
    private short srcX;
    @java.lang.SuppressWarnings("all")
    private short srcY;
    @java.lang.SuppressWarnings("all")
    private short srcWidth;
    @java.lang.SuppressWarnings("all")
    private short srcHeight;
    @java.lang.SuppressWarnings("all")
    private short dstX;
    @java.lang.SuppressWarnings("all")
    private short dstY;
    @java.lang.SuppressWarnings("all")
    private byte depth;
    @java.lang.SuppressWarnings("all")
    private byte format;
    @java.lang.SuppressWarnings("all")
    private boolean sendEvent;
    @java.lang.SuppressWarnings("all")
    private int shmseg;
    @java.lang.SuppressWarnings("all")
    private int offset;

    /**
     * 获取大小
     *
     * @return 获取到的大小
     */
    public int getSize() {
      return 40;
    }

    /**
     * 构造PutImageBuilder实例
     */
    @java.lang.SuppressWarnings("all")
    PutImageBuilder() {
    }

    /**
     *
     * @param drawable 参数
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public PutImage.PutImageBuilder drawable(final int drawable) {
      this.drawable = drawable;
      return this;
    }

    /**
     *
     * @param gc 参数
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public PutImage.PutImageBuilder gc(final int gc) {
      this.gc = gc;
      return this;
    }

    /**
     *
     * @param totalWidth 总数宽度
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public PutImage.PutImageBuilder totalWidth(final short totalWidth) {
      this.totalWidth = totalWidth;
      return this;
    }

    /**
     *
     * @param totalHeight 总数高度
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public PutImage.PutImageBuilder totalHeight(final short totalHeight) {
      this.totalHeight = totalHeight;
      return this;
    }

    /**
     *
     * @param srcX srcX
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public PutImage.PutImageBuilder srcX(final short srcX) {
      this.srcX = srcX;
      return this;
    }

    /**
     *
     * @param srcY srcY
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public PutImage.PutImageBuilder srcY(final short srcY) {
      this.srcY = srcY;
      return this;
    }

    /**
     *
     * @param srcWidth src宽度
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public PutImage.PutImageBuilder srcWidth(final short srcWidth) {
      this.srcWidth = srcWidth;
      return this;
    }

    /**
     *
     * @param srcHeight src高度
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public PutImage.PutImageBuilder srcHeight(final short srcHeight) {
      this.srcHeight = srcHeight;
      return this;
    }

    /**
     *
     * @param dstX dstX
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public PutImage.PutImageBuilder dstX(final short dstX) {
      this.dstX = dstX;
      return this;
    }

    /**
     *
     * @param dstY dstY
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public PutImage.PutImageBuilder dstY(final short dstY) {
      this.dstY = dstY;
      return this;
    }

    /**
     *
     * @param depth 参数
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public PutImage.PutImageBuilder depth(final byte depth) {
      this.depth = depth;
      return this;
    }

    /**
     *
     * @param format 格式
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public PutImage.PutImageBuilder format(final byte format) {
      this.format = format;
      return this;
    }

    /**
     *
     * @param sendEvent send事件
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public PutImage.PutImageBuilder sendEvent(final boolean sendEvent) {
      this.sendEvent = sendEvent;
      return this;
    }

    /**
     *
     * @param shmseg 参数
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public PutImage.PutImageBuilder shmseg(final int shmseg) {
      this.shmseg = shmseg;
      return this;
    }

    /**
     *
     * @param offset 偏移量
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public PutImage.PutImageBuilder offset(final int offset) {
      this.offset = offset;
      return this;
    }

    /**
     * 构建
     *
     * @return 处理结果
     */
    @java.lang.SuppressWarnings("all")
    public PutImage build() {
      return new PutImage(this.drawable, this.gc, this.totalWidth, this.totalHeight, this.srcX, this.srcY, this.srcWidth, this.srcHeight, this.dstX, this.dstY, this.depth, this.format, this.sendEvent, this.shmseg, this.offset);
    }

    @java.lang.Override
    @java.lang.SuppressWarnings("all")
    public java.lang.String toString() {
      return "PutImage.PutImageBuilder(drawable=" + this.drawable + ", gc=" + this.gc + ", totalWidth=" + this.totalWidth + ", totalHeight=" + this.totalHeight + ", srcX=" + this.srcX + ", srcY=" + this.srcY + ", srcWidth=" + this.srcWidth + ", srcHeight=" + this.srcHeight + ", dstX=" + this.dstX + ", dstY=" + this.dstY + ", depth=" + this.depth + ", format=" + this.format + ", sendEvent=" + this.sendEvent + ", shmseg=" + this.shmseg + ", offset=" + this.offset + ")";
    }
  }

  /**
   * 构造PutImage实例
   *
   * @param drawable drawable
   * @param gc gc
   * @param totalWidth 总数宽度
   * @param totalHeight 总数高度
   * @param srcX srcX
   * @param srcY srcY
   * @param srcWidth src宽度
   * @param srcHeight src高度
   * @param dstX dstX
   * @param dstY dstY
   * @param depth depth
   * @param format 格式
   * @param sendEvent send事件
   * @param shmseg shmseg
   * @param offset 偏移量
   */
  @java.lang.SuppressWarnings("all")
  PutImage(final int drawable, final int gc, final short totalWidth, final short totalHeight, final short srcX, final short srcY, final short srcWidth, final short srcHeight, final short dstX, final short dstY, final byte depth, final byte format, final boolean sendEvent, final int shmseg, final int offset) {
    this.drawable = drawable;
    this.gc = gc;
    this.totalWidth = totalWidth;
    this.totalHeight = totalHeight;
    this.srcX = srcX;
    this.srcY = srcY;
    this.srcWidth = srcWidth;
    this.srcHeight = srcHeight;
    this.dstX = dstX;
    this.dstY = dstY;
    this.depth = depth;
    this.format = format;
    this.sendEvent = sendEvent;
    this.shmseg = shmseg;
    this.offset = offset;
  }

  /**
   * 获取构建器
   *
   * @return 处理结果
   */
  @java.lang.SuppressWarnings("all")
  public static PutImage.PutImageBuilder builder() {
    return new PutImage.PutImageBuilder();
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
   * 获取总数宽度
   *
   * @return 获取到的总数宽度
   */
  @java.lang.SuppressWarnings("all")
  public short getTotalWidth() {
    return this.totalWidth;
  }

  /**
   * 获取总数高度
   *
   * @return 获取到的总数高度
   */
  @java.lang.SuppressWarnings("all")
  public short getTotalHeight() {
    return this.totalHeight;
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
   * 获取Src宽度
   *
   * @return 获取到的Src宽度
   */
  @java.lang.SuppressWarnings("all")
  public short getSrcWidth() {
    return this.srcWidth;
  }

  /**
   * 获取Src高度
   *
   * @return 获取到的Src高度
   */
  @java.lang.SuppressWarnings("all")
  public short getSrcHeight() {
    return this.srcHeight;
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
   * 获取Depth
   *
   * @return 获取到的Depth
   */
  @java.lang.SuppressWarnings("all")
  public byte getDepth() {
    return this.depth;
  }

  /**
   * 获取格式
   *
   * @return 获取到的格式
   */
  @java.lang.SuppressWarnings("all")
  public byte getFormat() {
    return this.format;
  }

  /**
   * 判断是否为Send事件
   *
   * @return 是否满足条件
   */
  @java.lang.SuppressWarnings("all")
  public boolean isSendEvent() {
    return this.sendEvent;
  }

  /**
   * 获取Shmseg
   *
   * @return 获取到的Shmseg
   */
  @java.lang.SuppressWarnings("all")
  public int getShmseg() {
    return this.shmseg;
  }

  /**
   * 获取偏移量
   *
   * @return 获取到的偏移量
   */
  @java.lang.SuppressWarnings("all")
  public int getOffset() {
    return this.offset;
  }

  @java.lang.Override
  @java.lang.SuppressWarnings("all")
  public boolean equals(final java.lang.Object o) {
    if (o == this) return true;
    if (!(o instanceof PutImage)) return false;
    final PutImage other = (PutImage) o;
    if (this.getDrawable() != other.getDrawable()) return false;
    if (this.getGc() != other.getGc()) return false;
    if (this.getTotalWidth() != other.getTotalWidth()) return false;
    if (this.getTotalHeight() != other.getTotalHeight()) return false;
    if (this.getSrcX() != other.getSrcX()) return false;
    if (this.getSrcY() != other.getSrcY()) return false;
    if (this.getSrcWidth() != other.getSrcWidth()) return false;
    if (this.getSrcHeight() != other.getSrcHeight()) return false;
    if (this.getDstX() != other.getDstX()) return false;
    if (this.getDstY() != other.getDstY()) return false;
    if (this.getDepth() != other.getDepth()) return false;
    if (this.getFormat() != other.getFormat()) return false;
    if (this.isSendEvent() != other.isSendEvent()) return false;
    if (this.getShmseg() != other.getShmseg()) return false;
    if (this.getOffset() != other.getOffset()) return false;
    return true;
  }

  @java.lang.Override
  @java.lang.SuppressWarnings("all")
  public int hashCode() {
    final int PRIME = 59;
    int result = 1;
    result = result * PRIME + this.getDrawable();
    result = result * PRIME + this.getGc();
    result = result * PRIME + this.getTotalWidth();
    result = result * PRIME + this.getTotalHeight();
    result = result * PRIME + this.getSrcX();
    result = result * PRIME + this.getSrcY();
    result = result * PRIME + this.getSrcWidth();
    result = result * PRIME + this.getSrcHeight();
    result = result * PRIME + this.getDstX();
    result = result * PRIME + this.getDstY();
    result = result * PRIME + this.getDepth();
    result = result * PRIME + this.getFormat();
    result = result * PRIME + (this.isSendEvent() ? 79 : 97);
    result = result * PRIME + this.getShmseg();
    result = result * PRIME + this.getOffset();
    return result;
  }

  @java.lang.Override
  @java.lang.SuppressWarnings("all")
  public java.lang.String toString() {
    return "PutImage(drawable=" + this.getDrawable() + ", gc=" + this.getGc() + ", totalWidth=" + this.getTotalWidth() + ", totalHeight=" + this.getTotalHeight() + ", srcX=" + this.getSrcX() + ", srcY=" + this.getSrcY() + ", srcWidth=" + this.getSrcWidth() + ", srcHeight=" + this.getSrcHeight() + ", dstX=" + this.getDstX() + ", dstY=" + this.getDstY() + ", depth=" + this.getDepth() + ", format=" + this.getFormat() + ", sendEvent=" + this.isSendEvent() + ", shmseg=" + this.getShmseg() + ", offset=" + this.getOffset() + ")";
  }
}
