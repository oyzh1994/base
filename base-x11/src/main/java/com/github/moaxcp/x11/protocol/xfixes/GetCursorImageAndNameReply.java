package com.github.moaxcp.x11.protocol.xfixes;

import com.github.moaxcp.x11.protocol.X11Input;
import com.github.moaxcp.x11.protocol.X11Output;
import com.github.moaxcp.x11.protocol.XReply;
import java.io.IOException;

public final class GetCursorImageAndNameReply implements XReply {
  public static final String PLUGIN_NAME = "xfixes";
  private final short sequenceNumber;
  private final short x;
  private final short y;
  private final short width;
  private final short height;
  private final short xhot;
  private final short yhot;
  private final int cursorSerial;
  private final int cursorAtom;
  private final int[] cursorImage;
  private final byte[] name;

  /**
   * 读取GetCursor图片名称Reply
   *
   * @param pad1 pad1
   * @param sequenceNumber sequence数值
   * @param in in
   * @return 处理结果
   * @throws IOException 异常
   */
  public static GetCursorImageAndNameReply readGetCursorImageAndNameReply(byte pad1, short sequenceNumber, X11Input in) throws IOException {
    GetCursorImageAndNameReply.GetCursorImageAndNameReplyBuilder javaBuilder = GetCursorImageAndNameReply.builder();
    int length = in.readCard32();
    short x = in.readInt16();
    short y = in.readInt16();
    short width = in.readCard16();
    short height = in.readCard16();
    short xhot = in.readCard16();
    short yhot = in.readCard16();
    int cursorSerial = in.readCard32();
    int cursorAtom = in.readCard32();
    short nbytes = in.readCard16();
    byte[] pad13 = in.readPad(2);
    int[] cursorImage = in.readCard32(Short.toUnsignedInt(width) * Short.toUnsignedInt(height));
    byte[] name = in.readChar(Short.toUnsignedInt(nbytes));
    javaBuilder.sequenceNumber(sequenceNumber);
    javaBuilder.x(x);
    javaBuilder.y(y);
    javaBuilder.width(width);
    javaBuilder.height(height);
    javaBuilder.xhot(xhot);
    javaBuilder.yhot(yhot);
    javaBuilder.cursorSerial(cursorSerial);
    javaBuilder.cursorAtom(cursorAtom);
    javaBuilder.cursorImage(cursorImage);
    javaBuilder.name(name);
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
    out.writeInt16(x);
    out.writeInt16(y);
    out.writeCard16(width);
    out.writeCard16(height);
    out.writeCard16(xhot);
    out.writeCard16(yhot);
    out.writeCard32(cursorSerial);
    out.writeCard32(cursorAtom);
    short nbytes = (short) name.length;
    out.writeCard16(nbytes);
    out.writePad(2);
    out.writeCard32(cursorImage);
    out.writeChar(name);
    out.writePadAlign(getSize());
  }

  @Override
  public int getSize() {
    return 32 + 4 * cursorImage.length + 1 * name.length;
  }

  /**
   * 获取Plugin名称
   *
   * @return 获取到的Plugin名称
   */
  public String getPluginName() {
    return PLUGIN_NAME;
  }


  public static class GetCursorImageAndNameReplyBuilder {
    @java.lang.SuppressWarnings("all")
    private short sequenceNumber;
    @java.lang.SuppressWarnings("all")
    private short x;
    @java.lang.SuppressWarnings("all")
    private short y;
    @java.lang.SuppressWarnings("all")
    private short width;
    @java.lang.SuppressWarnings("all")
    private short height;
    @java.lang.SuppressWarnings("all")
    private short xhot;
    @java.lang.SuppressWarnings("all")
    private short yhot;
    @java.lang.SuppressWarnings("all")
    private int cursorSerial;
    @java.lang.SuppressWarnings("all")
    private int cursorAtom;
    @java.lang.SuppressWarnings("all")
    private int[] cursorImage;
    @java.lang.SuppressWarnings("all")
    private byte[] name;

    /**
     * 获取大小
     *
     * @return 获取到的大小
     */
    public int getSize() {
      return 32 + 4 * cursorImage.length + 1 * name.length;
    }

    /**
     * 构造GetCursorImageAndNameReplyBuilder实例
     */
    @java.lang.SuppressWarnings("all")
    GetCursorImageAndNameReplyBuilder() {
    }

    /**
     *
     * @param sequenceNumber sequence数值
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public GetCursorImageAndNameReply.GetCursorImageAndNameReplyBuilder sequenceNumber(final short sequenceNumber) {
      this.sequenceNumber = sequenceNumber;
      return this;
    }

    /**
     *
     * @param x 参数
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public GetCursorImageAndNameReply.GetCursorImageAndNameReplyBuilder x(final short x) {
      this.x = x;
      return this;
    }

    /**
     *
     * @param y 参数
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public GetCursorImageAndNameReply.GetCursorImageAndNameReplyBuilder y(final short y) {
      this.y = y;
      return this;
    }

    /**
     *
     * @param width 宽度
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public GetCursorImageAndNameReply.GetCursorImageAndNameReplyBuilder width(final short width) {
      this.width = width;
      return this;
    }

    /**
     *
     * @param height 高度
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public GetCursorImageAndNameReply.GetCursorImageAndNameReplyBuilder height(final short height) {
      this.height = height;
      return this;
    }

    /**
     *
     * @param xhot 参数
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public GetCursorImageAndNameReply.GetCursorImageAndNameReplyBuilder xhot(final short xhot) {
      this.xhot = xhot;
      return this;
    }

    /**
     *
     * @param yhot 参数
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public GetCursorImageAndNameReply.GetCursorImageAndNameReplyBuilder yhot(final short yhot) {
      this.yhot = yhot;
      return this;
    }

    /**
     *
     * @param cursorSerial cursorSerial
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public GetCursorImageAndNameReply.GetCursorImageAndNameReplyBuilder cursorSerial(final int cursorSerial) {
      this.cursorSerial = cursorSerial;
      return this;
    }

    /**
     *
     * @param cursorAtom cursorAtom
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public GetCursorImageAndNameReply.GetCursorImageAndNameReplyBuilder cursorAtom(final int cursorAtom) {
      this.cursorAtom = cursorAtom;
      return this;
    }

    /**
     *
     * @param cursorImage cursor图片
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public GetCursorImageAndNameReply.GetCursorImageAndNameReplyBuilder cursorImage(final int[] cursorImage) {
      if (cursorImage == null) {
        throw new java.lang.NullPointerException("cursorImage is marked non-null but is null");
      }
      this.cursorImage = cursorImage;
      return this;
    }

    /**
     *
     * @param name 名称
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public GetCursorImageAndNameReply.GetCursorImageAndNameReplyBuilder name(final byte[] name) {
      if (name == null) {
        throw new java.lang.NullPointerException("name is marked non-null but is null");
      }
      this.name = name;
      return this;
    }

    /**
     * 构建
     *
     * @return 处理结果
     */
    @java.lang.SuppressWarnings("all")
    public GetCursorImageAndNameReply build() {
      return new GetCursorImageAndNameReply(this.sequenceNumber, this.x, this.y, this.width, this.height, this.xhot, this.yhot, this.cursorSerial, this.cursorAtom, this.cursorImage, this.name);
    }

    @java.lang.Override
    @java.lang.SuppressWarnings("all")
    public java.lang.String toString() {
      return "GetCursorImageAndNameReply.GetCursorImageAndNameReplyBuilder(sequenceNumber=" + this.sequenceNumber + ", x=" + this.x + ", y=" + this.y + ", width=" + this.width + ", height=" + this.height + ", xhot=" + this.xhot + ", yhot=" + this.yhot + ", cursorSerial=" + this.cursorSerial + ", cursorAtom=" + this.cursorAtom + ", cursorImage=" + java.util.Arrays.toString(this.cursorImage) + ", name=" + java.util.Arrays.toString(this.name) + ")";
    }
  }

  /**
   * 构造GetCursorImageAndNameReply实例
   *
   * @param sequenceNumber sequence数值
   * @param x 参数
   * @param y 参数
   * @param width 宽度
   * @param height 高度
   * @param xhot xhot
   * @param yhot yhot
   * @param cursorSerial cursorSerial
   * @param cursorAtom cursorAtom
   * @param cursorImage cursor图片
   * @param name 名称
   */
  @java.lang.SuppressWarnings("all")
  GetCursorImageAndNameReply(final short sequenceNumber, final short x, final short y, final short width, final short height, final short xhot, final short yhot, final int cursorSerial, final int cursorAtom, final int[] cursorImage, final byte[] name) {
    if (cursorImage == null) {
      throw new java.lang.NullPointerException("cursorImage is marked non-null but is null");
    }
    if (name == null) {
      throw new java.lang.NullPointerException("name is marked non-null but is null");
    }
    this.sequenceNumber = sequenceNumber;
    this.x = x;
    this.y = y;
    this.width = width;
    this.height = height;
    this.xhot = xhot;
    this.yhot = yhot;
    this.cursorSerial = cursorSerial;
    this.cursorAtom = cursorAtom;
    this.cursorImage = cursorImage;
    this.name = name;
  }

  /**
   * 获取构建器
   *
   * @return 处理结果
   */
  @java.lang.SuppressWarnings("all")
  public static GetCursorImageAndNameReply.GetCursorImageAndNameReplyBuilder builder() {
    return new GetCursorImageAndNameReply.GetCursorImageAndNameReplyBuilder();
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
   * 获取X
   *
   * @return 获取到的X
   */
  @java.lang.SuppressWarnings("all")
  public short getX() {
    return this.x;
  }

  /**
   * 获取Y
   *
   * @return 获取到的Y
   */
  @java.lang.SuppressWarnings("all")
  public short getY() {
    return this.y;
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
   * 获取Xhot
   *
   * @return 获取到的Xhot
   */
  @java.lang.SuppressWarnings("all")
  public short getXhot() {
    return this.xhot;
  }

  /**
   * 获取Yhot
   *
   * @return 获取到的Yhot
   */
  @java.lang.SuppressWarnings("all")
  public short getYhot() {
    return this.yhot;
  }

  /**
   * 获取CursorSerial
   *
   * @return 获取到的CursorSerial
   */
  @java.lang.SuppressWarnings("all")
  public int getCursorSerial() {
    return this.cursorSerial;
  }

  /**
   * 获取CursorAtom
   *
   * @return 获取到的CursorAtom
   */
  @java.lang.SuppressWarnings("all")
  public int getCursorAtom() {
    return this.cursorAtom;
  }

  /**
   * 获取Cursor图片
   *
   * @return 获取到的Cursor图片
   */
  @java.lang.SuppressWarnings("all")
  public int[] getCursorImage() {
    return this.cursorImage;
  }

  /**
   * 获取名称
   *
   * @return 获取到的名称
   */
  @java.lang.SuppressWarnings("all")
  public byte[] getName() {
    return this.name;
  }

  @java.lang.Override
  @java.lang.SuppressWarnings("all")
  public boolean equals(final java.lang.Object o) {
    if (o == this) return true;
    if (!(o instanceof GetCursorImageAndNameReply)) return false;
    final GetCursorImageAndNameReply other = (GetCursorImageAndNameReply) o;
    if (this.getSequenceNumber() != other.getSequenceNumber()) return false;
    if (this.getX() != other.getX()) return false;
    if (this.getY() != other.getY()) return false;
    if (this.getWidth() != other.getWidth()) return false;
    if (this.getHeight() != other.getHeight()) return false;
    if (this.getXhot() != other.getXhot()) return false;
    if (this.getYhot() != other.getYhot()) return false;
    if (this.getCursorSerial() != other.getCursorSerial()) return false;
    if (this.getCursorAtom() != other.getCursorAtom()) return false;
    if (!java.util.Arrays.equals(this.getCursorImage(), other.getCursorImage())) return false;
    if (!java.util.Arrays.equals(this.getName(), other.getName())) return false;
    return true;
  }

  @java.lang.Override
  @java.lang.SuppressWarnings("all")
  public int hashCode() {
    final int PRIME = 59;
    int result = 1;
    result = result * PRIME + this.getSequenceNumber();
    result = result * PRIME + this.getX();
    result = result * PRIME + this.getY();
    result = result * PRIME + this.getWidth();
    result = result * PRIME + this.getHeight();
    result = result * PRIME + this.getXhot();
    result = result * PRIME + this.getYhot();
    result = result * PRIME + this.getCursorSerial();
    result = result * PRIME + this.getCursorAtom();
    result = result * PRIME + java.util.Arrays.hashCode(this.getCursorImage());
    result = result * PRIME + java.util.Arrays.hashCode(this.getName());
    return result;
  }

  @java.lang.Override
  @java.lang.SuppressWarnings("all")
  public java.lang.String toString() {
    return "GetCursorImageAndNameReply(sequenceNumber=" + this.getSequenceNumber() + ", x=" + this.getX() + ", y=" + this.getY() + ", width=" + this.getWidth() + ", height=" + this.getHeight() + ", xhot=" + this.getXhot() + ", yhot=" + this.getYhot() + ", cursorSerial=" + this.getCursorSerial() + ", cursorAtom=" + this.getCursorAtom() + ", cursorImage=" + java.util.Arrays.toString(this.getCursorImage()) + ", name=" + java.util.Arrays.toString(this.getName()) + ")";
  }
}
