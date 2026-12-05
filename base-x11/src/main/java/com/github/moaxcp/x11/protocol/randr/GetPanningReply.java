package com.github.moaxcp.x11.protocol.randr;

import com.github.moaxcp.x11.protocol.X11Input;
import com.github.moaxcp.x11.protocol.X11Output;
import com.github.moaxcp.x11.protocol.XReply;
import java.io.IOException;

public final class GetPanningReply implements XReply {
  public static final String PLUGIN_NAME = "randr";
  private final byte status;
  private final short sequenceNumber;
  private final int timestamp;
  private final short left;
  private final short top;
  private final short width;
  private final short height;
  private final short trackLeft;
  private final short trackTop;
  private final short trackWidth;
  private final short trackHeight;
  private final short borderLeft;
  private final short borderTop;
  private final short borderRight;
  private final short borderBottom;

  /**
   * 读取GetPanningReply
   *
   * @param status 状态
   * @param sequenceNumber sequence数值
   * @param in in
   * @return 处理结果
   * @throws IOException 异常
   */
  public static GetPanningReply readGetPanningReply(byte status, short sequenceNumber, X11Input in) throws IOException {
    GetPanningReply.GetPanningReplyBuilder javaBuilder = GetPanningReply.builder();
    int length = in.readCard32();
    int timestamp = in.readCard32();
    short left = in.readCard16();
    short top = in.readCard16();
    short width = in.readCard16();
    short height = in.readCard16();
    short trackLeft = in.readCard16();
    short trackTop = in.readCard16();
    short trackWidth = in.readCard16();
    short trackHeight = in.readCard16();
    short borderLeft = in.readInt16();
    short borderTop = in.readInt16();
    short borderRight = in.readInt16();
    short borderBottom = in.readInt16();
    javaBuilder.status(status);
    javaBuilder.sequenceNumber(sequenceNumber);
    javaBuilder.timestamp(timestamp);
    javaBuilder.left(left);
    javaBuilder.top(top);
    javaBuilder.width(width);
    javaBuilder.height(height);
    javaBuilder.trackLeft(trackLeft);
    javaBuilder.trackTop(trackTop);
    javaBuilder.trackWidth(trackWidth);
    javaBuilder.trackHeight(trackHeight);
    javaBuilder.borderLeft(borderLeft);
    javaBuilder.borderTop(borderTop);
    javaBuilder.borderRight(borderRight);
    javaBuilder.borderBottom(borderBottom);
    return javaBuilder.build();
  }

  @Override
  public void write(X11Output out) throws IOException {
    out.writeCard8(getResponseCode());
    out.writeCard8(status);
    out.writeCard16(sequenceNumber);
    out.writeCard32(getLength());
    out.writeCard32(timestamp);
    out.writeCard16(left);
    out.writeCard16(top);
    out.writeCard16(width);
    out.writeCard16(height);
    out.writeCard16(trackLeft);
    out.writeCard16(trackTop);
    out.writeCard16(trackWidth);
    out.writeCard16(trackHeight);
    out.writeInt16(borderLeft);
    out.writeInt16(borderTop);
    out.writeInt16(borderRight);
    out.writeInt16(borderBottom);
  }

  @Override
  public int getSize() {
    return 36;
  }

  /**
   * 获取Plugin名称
   *
   * @return 获取到的Plugin名称
   */
  public String getPluginName() {
    return PLUGIN_NAME;
  }


  public static class GetPanningReplyBuilder {
    @java.lang.SuppressWarnings("all")
    private byte status;
    @java.lang.SuppressWarnings("all")
    private short sequenceNumber;
    @java.lang.SuppressWarnings("all")
    private int timestamp;
    @java.lang.SuppressWarnings("all")
    private short left;
    @java.lang.SuppressWarnings("all")
    private short top;
    @java.lang.SuppressWarnings("all")
    private short width;
    @java.lang.SuppressWarnings("all")
    private short height;
    @java.lang.SuppressWarnings("all")
    private short trackLeft;
    @java.lang.SuppressWarnings("all")
    private short trackTop;
    @java.lang.SuppressWarnings("all")
    private short trackWidth;
    @java.lang.SuppressWarnings("all")
    private short trackHeight;
    @java.lang.SuppressWarnings("all")
    private short borderLeft;
    @java.lang.SuppressWarnings("all")
    private short borderTop;
    @java.lang.SuppressWarnings("all")
    private short borderRight;
    @java.lang.SuppressWarnings("all")
    private short borderBottom;

    /**
     * 获取状态
     *
     * @param status 状态
     * @return 处理结果
     */
    public GetPanningReply.GetPanningReplyBuilder status(SetConfig status) {
      this.status = (byte) status.getValue();
      return this;
    }

    /**
     * 获取状态
     *
     * @param status 状态
     * @return 处理结果
     */
    public GetPanningReply.GetPanningReplyBuilder status(byte status) {
      this.status = status;
      return this;
    }

    /**
     * 获取大小
     *
     * @return 获取到的大小
     */
    public int getSize() {
      return 36;
    }

    /**
     * 构造GetPanningReplyBuilder实例
     */
    @java.lang.SuppressWarnings("all")
    GetPanningReplyBuilder() {
    }

    /**
     *
     * @param sequenceNumber sequence数值
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public GetPanningReply.GetPanningReplyBuilder sequenceNumber(final short sequenceNumber) {
      this.sequenceNumber = sequenceNumber;
      return this;
    }

    /**
     *
     * @param timestamp 参数
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public GetPanningReply.GetPanningReplyBuilder timestamp(final int timestamp) {
      this.timestamp = timestamp;
      return this;
    }

    /**
     *
     * @param left 参数
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public GetPanningReply.GetPanningReplyBuilder left(final short left) {
      this.left = left;
      return this;
    }

    /**
     *
     * @param top 参数
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public GetPanningReply.GetPanningReplyBuilder top(final short top) {
      this.top = top;
      return this;
    }

    /**
     *
     * @param width 宽度
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public GetPanningReply.GetPanningReplyBuilder width(final short width) {
      this.width = width;
      return this;
    }

    /**
     *
     * @param height 高度
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public GetPanningReply.GetPanningReplyBuilder height(final short height) {
      this.height = height;
      return this;
    }

    /**
     *
     * @param trackLeft trackLeft
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public GetPanningReply.GetPanningReplyBuilder trackLeft(final short trackLeft) {
      this.trackLeft = trackLeft;
      return this;
    }

    /**
     *
     * @param trackTop trackTop
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public GetPanningReply.GetPanningReplyBuilder trackTop(final short trackTop) {
      this.trackTop = trackTop;
      return this;
    }

    /**
     *
     * @param trackWidth track宽度
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public GetPanningReply.GetPanningReplyBuilder trackWidth(final short trackWidth) {
      this.trackWidth = trackWidth;
      return this;
    }

    /**
     *
     * @param trackHeight track高度
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public GetPanningReply.GetPanningReplyBuilder trackHeight(final short trackHeight) {
      this.trackHeight = trackHeight;
      return this;
    }

    /**
     *
     * @param borderLeft borderLeft
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public GetPanningReply.GetPanningReplyBuilder borderLeft(final short borderLeft) {
      this.borderLeft = borderLeft;
      return this;
    }

    /**
     *
     * @param borderTop borderTop
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public GetPanningReply.GetPanningReplyBuilder borderTop(final short borderTop) {
      this.borderTop = borderTop;
      return this;
    }

    /**
     *
     * @param borderRight borderRight
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public GetPanningReply.GetPanningReplyBuilder borderRight(final short borderRight) {
      this.borderRight = borderRight;
      return this;
    }

    /**
     *
     * @param borderBottom borderBottom
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public GetPanningReply.GetPanningReplyBuilder borderBottom(final short borderBottom) {
      this.borderBottom = borderBottom;
      return this;
    }

    /**
     * 构建
     *
     * @return 处理结果
     */
    @java.lang.SuppressWarnings("all")
    public GetPanningReply build() {
      return new GetPanningReply(this.status, this.sequenceNumber, this.timestamp, this.left, this.top, this.width, this.height, this.trackLeft, this.trackTop, this.trackWidth, this.trackHeight, this.borderLeft, this.borderTop, this.borderRight, this.borderBottom);
    }

    @java.lang.Override
    @java.lang.SuppressWarnings("all")
    public java.lang.String toString() {
      return "GetPanningReply.GetPanningReplyBuilder(status=" + this.status + ", sequenceNumber=" + this.sequenceNumber + ", timestamp=" + this.timestamp + ", left=" + this.left + ", top=" + this.top + ", width=" + this.width + ", height=" + this.height + ", trackLeft=" + this.trackLeft + ", trackTop=" + this.trackTop + ", trackWidth=" + this.trackWidth + ", trackHeight=" + this.trackHeight + ", borderLeft=" + this.borderLeft + ", borderTop=" + this.borderTop + ", borderRight=" + this.borderRight + ", borderBottom=" + this.borderBottom + ")";
    }
  }

  /**
   * 构造GetPanningReply实例
   *
   * @param status 状态
   * @param sequenceNumber sequence数值
   * @param timestamp timestamp
   * @param left left
   * @param top top
   * @param width 宽度
   * @param height 高度
   * @param trackLeft trackLeft
   * @param trackTop trackTop
   * @param trackWidth track宽度
   * @param trackHeight track高度
   * @param borderLeft borderLeft
   * @param borderTop borderTop
   * @param borderRight borderRight
   * @param borderBottom borderBottom
   */
  @java.lang.SuppressWarnings("all")
  GetPanningReply(final byte status, final short sequenceNumber, final int timestamp, final short left, final short top, final short width, final short height, final short trackLeft, final short trackTop, final short trackWidth, final short trackHeight, final short borderLeft, final short borderTop, final short borderRight, final short borderBottom) {
    this.status = status;
    this.sequenceNumber = sequenceNumber;
    this.timestamp = timestamp;
    this.left = left;
    this.top = top;
    this.width = width;
    this.height = height;
    this.trackLeft = trackLeft;
    this.trackTop = trackTop;
    this.trackWidth = trackWidth;
    this.trackHeight = trackHeight;
    this.borderLeft = borderLeft;
    this.borderTop = borderTop;
    this.borderRight = borderRight;
    this.borderBottom = borderBottom;
  }

  /**
   * 获取构建器
   *
   * @return 处理结果
   */
  @java.lang.SuppressWarnings("all")
  public static GetPanningReply.GetPanningReplyBuilder builder() {
    return new GetPanningReply.GetPanningReplyBuilder();
  }

  /**
   * 获取状态
   *
   * @return 获取到的状态
   */
  @java.lang.SuppressWarnings("all")
  public byte getStatus() {
    return this.status;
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
   * 获取Timestamp
   *
   * @return 获取到的Timestamp
   */
  @java.lang.SuppressWarnings("all")
  public int getTimestamp() {
    return this.timestamp;
  }

  /**
   * 获取Left
   *
   * @return 获取到的Left
   */
  @java.lang.SuppressWarnings("all")
  public short getLeft() {
    return this.left;
  }

  /**
   * 获取Top
   *
   * @return 获取到的Top
   */
  @java.lang.SuppressWarnings("all")
  public short getTop() {
    return this.top;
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
   * 获取TrackLeft
   *
   * @return 获取到的TrackLeft
   */
  @java.lang.SuppressWarnings("all")
  public short getTrackLeft() {
    return this.trackLeft;
  }

  /**
   * 获取TrackTop
   *
   * @return 获取到的TrackTop
   */
  @java.lang.SuppressWarnings("all")
  public short getTrackTop() {
    return this.trackTop;
  }

  /**
   * 获取Track宽度
   *
   * @return 获取到的Track宽度
   */
  @java.lang.SuppressWarnings("all")
  public short getTrackWidth() {
    return this.trackWidth;
  }

  /**
   * 获取Track高度
   *
   * @return 获取到的Track高度
   */
  @java.lang.SuppressWarnings("all")
  public short getTrackHeight() {
    return this.trackHeight;
  }

  /**
   * 获取BorderLeft
   *
   * @return 获取到的BorderLeft
   */
  @java.lang.SuppressWarnings("all")
  public short getBorderLeft() {
    return this.borderLeft;
  }

  /**
   * 获取BorderTop
   *
   * @return 获取到的BorderTop
   */
  @java.lang.SuppressWarnings("all")
  public short getBorderTop() {
    return this.borderTop;
  }

  /**
   * 获取BorderRight
   *
   * @return 获取到的BorderRight
   */
  @java.lang.SuppressWarnings("all")
  public short getBorderRight() {
    return this.borderRight;
  }

  /**
   * 获取BorderBottom
   *
   * @return 获取到的BorderBottom
   */
  @java.lang.SuppressWarnings("all")
  public short getBorderBottom() {
    return this.borderBottom;
  }

  @java.lang.Override
  @java.lang.SuppressWarnings("all")
  public boolean equals(final java.lang.Object o) {
    if (o == this) return true;
    if (!(o instanceof GetPanningReply)) return false;
    final GetPanningReply other = (GetPanningReply) o;
    if (this.getStatus() != other.getStatus()) return false;
    if (this.getSequenceNumber() != other.getSequenceNumber()) return false;
    if (this.getTimestamp() != other.getTimestamp()) return false;
    if (this.getLeft() != other.getLeft()) return false;
    if (this.getTop() != other.getTop()) return false;
    if (this.getWidth() != other.getWidth()) return false;
    if (this.getHeight() != other.getHeight()) return false;
    if (this.getTrackLeft() != other.getTrackLeft()) return false;
    if (this.getTrackTop() != other.getTrackTop()) return false;
    if (this.getTrackWidth() != other.getTrackWidth()) return false;
    if (this.getTrackHeight() != other.getTrackHeight()) return false;
    if (this.getBorderLeft() != other.getBorderLeft()) return false;
    if (this.getBorderTop() != other.getBorderTop()) return false;
    if (this.getBorderRight() != other.getBorderRight()) return false;
    if (this.getBorderBottom() != other.getBorderBottom()) return false;
    return true;
  }

  @java.lang.Override
  @java.lang.SuppressWarnings("all")
  public int hashCode() {
    final int PRIME = 59;
    int result = 1;
    result = result * PRIME + this.getStatus();
    result = result * PRIME + this.getSequenceNumber();
    result = result * PRIME + this.getTimestamp();
    result = result * PRIME + this.getLeft();
    result = result * PRIME + this.getTop();
    result = result * PRIME + this.getWidth();
    result = result * PRIME + this.getHeight();
    result = result * PRIME + this.getTrackLeft();
    result = result * PRIME + this.getTrackTop();
    result = result * PRIME + this.getTrackWidth();
    result = result * PRIME + this.getTrackHeight();
    result = result * PRIME + this.getBorderLeft();
    result = result * PRIME + this.getBorderTop();
    result = result * PRIME + this.getBorderRight();
    result = result * PRIME + this.getBorderBottom();
    return result;
  }

  @java.lang.Override
  @java.lang.SuppressWarnings("all")
  public java.lang.String toString() {
    return "GetPanningReply(status=" + this.getStatus() + ", sequenceNumber=" + this.getSequenceNumber() + ", timestamp=" + this.getTimestamp() + ", left=" + this.getLeft() + ", top=" + this.getTop() + ", width=" + this.getWidth() + ", height=" + this.getHeight() + ", trackLeft=" + this.getTrackLeft() + ", trackTop=" + this.getTrackTop() + ", trackWidth=" + this.getTrackWidth() + ", trackHeight=" + this.getTrackHeight() + ", borderLeft=" + this.getBorderLeft() + ", borderTop=" + this.getBorderTop() + ", borderRight=" + this.getBorderRight() + ", borderBottom=" + this.getBorderBottom() + ")";
  }
}
