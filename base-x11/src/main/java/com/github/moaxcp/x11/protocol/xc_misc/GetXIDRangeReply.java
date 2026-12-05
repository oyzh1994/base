package com.github.moaxcp.x11.protocol.xc_misc;

import com.github.moaxcp.x11.protocol.X11Input;
import com.github.moaxcp.x11.protocol.X11Output;
import com.github.moaxcp.x11.protocol.XReply;
import java.io.IOException;

public final class GetXIDRangeReply implements XReply {
  public static final String PLUGIN_NAME = "xc_misc";
  private final short sequenceNumber;
  private final int startId;
  private final int count;

  /**
   * 读取GetXID范围Reply
   *
   * @param pad1 pad1
   * @param sequenceNumber sequence数值
   * @param in in
   * @return 处理结果
   * @throws IOException 异常
   */
  public static GetXIDRangeReply readGetXIDRangeReply(byte pad1, short sequenceNumber, X11Input in) throws IOException {
    GetXIDRangeReply.GetXIDRangeReplyBuilder javaBuilder = GetXIDRangeReply.builder();
    int length = in.readCard32();
    int startId = in.readCard32();
    int count = in.readCard32();
    in.readPad(16);
    javaBuilder.sequenceNumber(sequenceNumber);
    javaBuilder.startId(startId);
    javaBuilder.count(count);
    return javaBuilder.build();
  }

  @Override
  public void write(X11Output out) throws IOException {
    out.writeCard8(getResponseCode());
    out.writePad(1);
    out.writeCard16(sequenceNumber);
    out.writeCard32(getLength());
    out.writeCard32(startId);
    out.writeCard32(count);
  }

  @Override
  public int getSize() {
    return 16;
  }

  /**
   * 获取Plugin名称
   *
   * @return 获取到的Plugin名称
   */
  public String getPluginName() {
    return PLUGIN_NAME;
  }


  public static class GetXIDRangeReplyBuilder {
    @java.lang.SuppressWarnings("all")
    private short sequenceNumber;
    @java.lang.SuppressWarnings("all")
    private int startId;
    @java.lang.SuppressWarnings("all")
    private int count;

    /**
     * 获取大小
     *
     * @return 获取到的大小
     */
    public int getSize() {
      return 16;
    }

    /**
     * 构造GetXIDRangeReplyBuilder实例
     */
    @java.lang.SuppressWarnings("all")
    GetXIDRangeReplyBuilder() {
    }

    /**
     *
     * @param sequenceNumber sequence数值
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public GetXIDRangeReply.GetXIDRangeReplyBuilder sequenceNumber(final short sequenceNumber) {
      this.sequenceNumber = sequenceNumber;
      return this;
    }

    /**
     *
     * @param startId start标识
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public GetXIDRangeReply.GetXIDRangeReplyBuilder startId(final int startId) {
      this.startId = startId;
      return this;
    }

    /**
     *
     * @param count 数量
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public GetXIDRangeReply.GetXIDRangeReplyBuilder count(final int count) {
      this.count = count;
      return this;
    }

    /**
     * 构建
     *
     * @return 处理结果
     */
    @java.lang.SuppressWarnings("all")
    public GetXIDRangeReply build() {
      return new GetXIDRangeReply(this.sequenceNumber, this.startId, this.count);
    }

    @java.lang.Override
    @java.lang.SuppressWarnings("all")
    public java.lang.String toString() {
      return "GetXIDRangeReply.GetXIDRangeReplyBuilder(sequenceNumber=" + this.sequenceNumber + ", startId=" + this.startId + ", count=" + this.count + ")";
    }
  }

  /**
   * 构造GetXIDRangeReply实例
   *
   * @param sequenceNumber sequence数值
   * @param startId start标识
   * @param count 数量
   */
  @java.lang.SuppressWarnings("all")
  GetXIDRangeReply(final short sequenceNumber, final int startId, final int count) {
    this.sequenceNumber = sequenceNumber;
    this.startId = startId;
    this.count = count;
  }

  /**
   * 获取构建器
   *
   * @return 处理结果
   */
  @java.lang.SuppressWarnings("all")
  public static GetXIDRangeReply.GetXIDRangeReplyBuilder builder() {
    return new GetXIDRangeReply.GetXIDRangeReplyBuilder();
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
   * 获取Start标识
   *
   * @return 获取到的Start标识
   */
  @java.lang.SuppressWarnings("all")
  public int getStartId() {
    return this.startId;
  }

  /**
   * 获取数量
   *
   * @return 获取到的数量
   */
  @java.lang.SuppressWarnings("all")
  public int getCount() {
    return this.count;
  }

  @java.lang.Override
  @java.lang.SuppressWarnings("all")
  public boolean equals(final java.lang.Object o) {
    if (o == this) return true;
    if (!(o instanceof GetXIDRangeReply)) return false;
    final GetXIDRangeReply other = (GetXIDRangeReply) o;
    if (this.getSequenceNumber() != other.getSequenceNumber()) return false;
    if (this.getStartId() != other.getStartId()) return false;
    if (this.getCount() != other.getCount()) return false;
    return true;
  }

  @java.lang.Override
  @java.lang.SuppressWarnings("all")
  public int hashCode() {
    final int PRIME = 59;
    int result = 1;
    result = result * PRIME + this.getSequenceNumber();
    result = result * PRIME + this.getStartId();
    result = result * PRIME + this.getCount();
    return result;
  }

  @java.lang.Override
  @java.lang.SuppressWarnings("all")
  public java.lang.String toString() {
    return "GetXIDRangeReply(sequenceNumber=" + this.getSequenceNumber() + ", startId=" + this.getStartId() + ", count=" + this.getCount() + ")";
  }
}
