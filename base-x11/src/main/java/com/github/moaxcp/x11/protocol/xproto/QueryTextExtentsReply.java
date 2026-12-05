package com.github.moaxcp.x11.protocol.xproto;

import com.github.moaxcp.x11.protocol.X11Input;
import com.github.moaxcp.x11.protocol.X11Output;
import com.github.moaxcp.x11.protocol.XReply;
import java.io.IOException;

public final class QueryTextExtentsReply implements XReply {
  public static final String PLUGIN_NAME = "xproto";
  private final byte drawDirection;
  private final short sequenceNumber;
  private final short fontAscent;
  private final short fontDescent;
  private final short overallAscent;
  private final short overallDescent;
  private final int overallWidth;
  private final int overallLeft;
  private final int overallRight;

  /**
   * 读取查询文本ExtentsReply
   *
   * @param drawDirection drawDirection
   * @param sequenceNumber sequence数值
   * @param in in
   * @return 处理结果
   * @throws IOException 异常
   */
  public static QueryTextExtentsReply readQueryTextExtentsReply(byte drawDirection, short sequenceNumber, X11Input in) throws IOException {
    QueryTextExtentsReply.QueryTextExtentsReplyBuilder javaBuilder = QueryTextExtentsReply.builder();
    int length = in.readCard32();
    short fontAscent = in.readInt16();
    short fontDescent = in.readInt16();
    short overallAscent = in.readInt16();
    short overallDescent = in.readInt16();
    int overallWidth = in.readInt32();
    int overallLeft = in.readInt32();
    int overallRight = in.readInt32();
    in.readPad(4);
    javaBuilder.drawDirection(drawDirection);
    javaBuilder.sequenceNumber(sequenceNumber);
    javaBuilder.fontAscent(fontAscent);
    javaBuilder.fontDescent(fontDescent);
    javaBuilder.overallAscent(overallAscent);
    javaBuilder.overallDescent(overallDescent);
    javaBuilder.overallWidth(overallWidth);
    javaBuilder.overallLeft(overallLeft);
    javaBuilder.overallRight(overallRight);
    return javaBuilder.build();
  }

  @Override
  public void write(X11Output out) throws IOException {
    out.writeCard8(getResponseCode());
    out.writeByte(drawDirection);
    out.writeCard16(sequenceNumber);
    out.writeCard32(getLength());
    out.writeInt16(fontAscent);
    out.writeInt16(fontDescent);
    out.writeInt16(overallAscent);
    out.writeInt16(overallDescent);
    out.writeInt32(overallWidth);
    out.writeInt32(overallLeft);
    out.writeInt32(overallRight);
  }

  @Override
  public int getSize() {
    return 28;
  }

  /**
   * 获取Plugin名称
   *
   * @return 获取到的Plugin名称
   */
  public String getPluginName() {
    return PLUGIN_NAME;
  }


  public static class QueryTextExtentsReplyBuilder {
    @java.lang.SuppressWarnings("all")
    private byte drawDirection;
    @java.lang.SuppressWarnings("all")
    private short sequenceNumber;
    @java.lang.SuppressWarnings("all")
    private short fontAscent;
    @java.lang.SuppressWarnings("all")
    private short fontDescent;
    @java.lang.SuppressWarnings("all")
    private short overallAscent;
    @java.lang.SuppressWarnings("all")
    private short overallDescent;
    @java.lang.SuppressWarnings("all")
    private int overallWidth;
    @java.lang.SuppressWarnings("all")
    private int overallLeft;
    @java.lang.SuppressWarnings("all")
    private int overallRight;

    /**
     * 获取drawDirection
     *
     * @param drawDirection drawDirection
     * @return 处理结果
     */
    public QueryTextExtentsReply.QueryTextExtentsReplyBuilder drawDirection(FontDraw drawDirection) {
      this.drawDirection = (byte) drawDirection.getValue();
      return this;
    }

    /**
     * 获取drawDirection
     *
     * @param drawDirection drawDirection
     * @return 处理结果
     */
    public QueryTextExtentsReply.QueryTextExtentsReplyBuilder drawDirection(byte drawDirection) {
      this.drawDirection = drawDirection;
      return this;
    }

    /**
     * 获取大小
     *
     * @return 获取到的大小
     */
    public int getSize() {
      return 28;
    }

    /**
     * 构造QueryTextExtentsReplyBuilder实例
     */
    @java.lang.SuppressWarnings("all")
    QueryTextExtentsReplyBuilder() {
    }

    /**
     *
     * @param sequenceNumber sequence数值
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public QueryTextExtentsReply.QueryTextExtentsReplyBuilder sequenceNumber(final short sequenceNumber) {
      this.sequenceNumber = sequenceNumber;
      return this;
    }

    /**
     *
     * @param fontAscent 字体Ascent
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public QueryTextExtentsReply.QueryTextExtentsReplyBuilder fontAscent(final short fontAscent) {
      this.fontAscent = fontAscent;
      return this;
    }

    /**
     *
     * @param fontDescent 字体Descent
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public QueryTextExtentsReply.QueryTextExtentsReplyBuilder fontDescent(final short fontDescent) {
      this.fontDescent = fontDescent;
      return this;
    }

    /**
     *
     * @param overallAscent overallAscent
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public QueryTextExtentsReply.QueryTextExtentsReplyBuilder overallAscent(final short overallAscent) {
      this.overallAscent = overallAscent;
      return this;
    }

    /**
     *
     * @param overallDescent overallDescent
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public QueryTextExtentsReply.QueryTextExtentsReplyBuilder overallDescent(final short overallDescent) {
      this.overallDescent = overallDescent;
      return this;
    }

    /**
     *
     * @param overallWidth overall宽度
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public QueryTextExtentsReply.QueryTextExtentsReplyBuilder overallWidth(final int overallWidth) {
      this.overallWidth = overallWidth;
      return this;
    }

    /**
     *
     * @param overallLeft overallLeft
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public QueryTextExtentsReply.QueryTextExtentsReplyBuilder overallLeft(final int overallLeft) {
      this.overallLeft = overallLeft;
      return this;
    }

    /**
     *
     * @param overallRight overallRight
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public QueryTextExtentsReply.QueryTextExtentsReplyBuilder overallRight(final int overallRight) {
      this.overallRight = overallRight;
      return this;
    }

    /**
     * 构建
     *
     * @return 处理结果
     */
    @java.lang.SuppressWarnings("all")
    public QueryTextExtentsReply build() {
      return new QueryTextExtentsReply(this.drawDirection, this.sequenceNumber, this.fontAscent, this.fontDescent, this.overallAscent, this.overallDescent, this.overallWidth, this.overallLeft, this.overallRight);
    }

    @java.lang.Override
    @java.lang.SuppressWarnings("all")
    public java.lang.String toString() {
      return "QueryTextExtentsReply.QueryTextExtentsReplyBuilder(drawDirection=" + this.drawDirection + ", sequenceNumber=" + this.sequenceNumber + ", fontAscent=" + this.fontAscent + ", fontDescent=" + this.fontDescent + ", overallAscent=" + this.overallAscent + ", overallDescent=" + this.overallDescent + ", overallWidth=" + this.overallWidth + ", overallLeft=" + this.overallLeft + ", overallRight=" + this.overallRight + ")";
    }
  }

  /**
   * 构造QueryTextExtentsReply实例
   *
   * @param drawDirection drawDirection
   * @param sequenceNumber sequence数值
   * @param fontAscent 字体Ascent
   * @param fontDescent 字体Descent
   * @param overallAscent overallAscent
   * @param overallDescent overallDescent
   * @param overallWidth overall宽度
   * @param overallLeft overallLeft
   * @param overallRight overallRight
   */
  @java.lang.SuppressWarnings("all")
  QueryTextExtentsReply(final byte drawDirection, final short sequenceNumber, final short fontAscent, final short fontDescent, final short overallAscent, final short overallDescent, final int overallWidth, final int overallLeft, final int overallRight) {
    this.drawDirection = drawDirection;
    this.sequenceNumber = sequenceNumber;
    this.fontAscent = fontAscent;
    this.fontDescent = fontDescent;
    this.overallAscent = overallAscent;
    this.overallDescent = overallDescent;
    this.overallWidth = overallWidth;
    this.overallLeft = overallLeft;
    this.overallRight = overallRight;
  }

  /**
   * 获取构建器
   *
   * @return 处理结果
   */
  @java.lang.SuppressWarnings("all")
  public static QueryTextExtentsReply.QueryTextExtentsReplyBuilder builder() {
    return new QueryTextExtentsReply.QueryTextExtentsReplyBuilder();
  }

  /**
   * 获取DrawDirection
   *
   * @return 获取到的DrawDirection
   */
  @java.lang.SuppressWarnings("all")
  public byte getDrawDirection() {
    return this.drawDirection;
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
   * 获取字体Ascent
   *
   * @return 获取到的字体Ascent
   */
  @java.lang.SuppressWarnings("all")
  public short getFontAscent() {
    return this.fontAscent;
  }

  /**
   * 获取字体Descent
   *
   * @return 获取到的字体Descent
   */
  @java.lang.SuppressWarnings("all")
  public short getFontDescent() {
    return this.fontDescent;
  }

  /**
   * 获取OverallAscent
   *
   * @return 获取到的OverallAscent
   */
  @java.lang.SuppressWarnings("all")
  public short getOverallAscent() {
    return this.overallAscent;
  }

  /**
   * 获取OverallDescent
   *
   * @return 获取到的OverallDescent
   */
  @java.lang.SuppressWarnings("all")
  public short getOverallDescent() {
    return this.overallDescent;
  }

  /**
   * 获取Overall宽度
   *
   * @return 获取到的Overall宽度
   */
  @java.lang.SuppressWarnings("all")
  public int getOverallWidth() {
    return this.overallWidth;
  }

  /**
   * 获取OverallLeft
   *
   * @return 获取到的OverallLeft
   */
  @java.lang.SuppressWarnings("all")
  public int getOverallLeft() {
    return this.overallLeft;
  }

  /**
   * 获取OverallRight
   *
   * @return 获取到的OverallRight
   */
  @java.lang.SuppressWarnings("all")
  public int getOverallRight() {
    return this.overallRight;
  }

  @java.lang.Override
  @java.lang.SuppressWarnings("all")
  public boolean equals(final java.lang.Object o) {
    if (o == this) return true;
    if (!(o instanceof QueryTextExtentsReply)) return false;
    final QueryTextExtentsReply other = (QueryTextExtentsReply) o;
    if (this.getDrawDirection() != other.getDrawDirection()) return false;
    if (this.getSequenceNumber() != other.getSequenceNumber()) return false;
    if (this.getFontAscent() != other.getFontAscent()) return false;
    if (this.getFontDescent() != other.getFontDescent()) return false;
    if (this.getOverallAscent() != other.getOverallAscent()) return false;
    if (this.getOverallDescent() != other.getOverallDescent()) return false;
    if (this.getOverallWidth() != other.getOverallWidth()) return false;
    if (this.getOverallLeft() != other.getOverallLeft()) return false;
    if (this.getOverallRight() != other.getOverallRight()) return false;
    return true;
  }

  @java.lang.Override
  @java.lang.SuppressWarnings("all")
  public int hashCode() {
    final int PRIME = 59;
    int result = 1;
    result = result * PRIME + this.getDrawDirection();
    result = result * PRIME + this.getSequenceNumber();
    result = result * PRIME + this.getFontAscent();
    result = result * PRIME + this.getFontDescent();
    result = result * PRIME + this.getOverallAscent();
    result = result * PRIME + this.getOverallDescent();
    result = result * PRIME + this.getOverallWidth();
    result = result * PRIME + this.getOverallLeft();
    result = result * PRIME + this.getOverallRight();
    return result;
  }

  @java.lang.Override
  @java.lang.SuppressWarnings("all")
  public java.lang.String toString() {
    return "QueryTextExtentsReply(drawDirection=" + this.getDrawDirection() + ", sequenceNumber=" + this.getSequenceNumber() + ", fontAscent=" + this.getFontAscent() + ", fontDescent=" + this.getFontDescent() + ", overallAscent=" + this.getOverallAscent() + ", overallDescent=" + this.getOverallDescent() + ", overallWidth=" + this.getOverallWidth() + ", overallLeft=" + this.getOverallLeft() + ", overallRight=" + this.getOverallRight() + ")";
  }
}
