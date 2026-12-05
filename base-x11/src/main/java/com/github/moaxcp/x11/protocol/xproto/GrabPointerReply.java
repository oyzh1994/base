package com.github.moaxcp.x11.protocol.xproto;

import com.github.moaxcp.x11.protocol.X11Input;
import com.github.moaxcp.x11.protocol.X11Output;
import com.github.moaxcp.x11.protocol.XReply;
import java.io.IOException;

public final class GrabPointerReply implements XReply {
  public static final String PLUGIN_NAME = "xproto";
  private final byte status;
  private final short sequenceNumber;

  /**
   * 读取GrabPointerReply
   *
   * @param status 状态
   * @param sequenceNumber sequence数值
   * @param in in
   * @return 处理结果
   * @throws IOException 异常
   */
  public static GrabPointerReply readGrabPointerReply(byte status, short sequenceNumber, X11Input in) throws IOException {
    GrabPointerReply.GrabPointerReplyBuilder javaBuilder = GrabPointerReply.builder();
    int length = in.readCard32();
    in.readPad(24);
    javaBuilder.status(status);
    javaBuilder.sequenceNumber(sequenceNumber);
    return javaBuilder.build();
  }

  @Override
  public void write(X11Output out) throws IOException {
    out.writeCard8(getResponseCode());
    out.writeByte(status);
    out.writeCard16(sequenceNumber);
    out.writeCard32(getLength());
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


  public static class GrabPointerReplyBuilder {
    @java.lang.SuppressWarnings("all")
    private byte status;
    @java.lang.SuppressWarnings("all")
    private short sequenceNumber;

    /**
     * 获取状态
     *
     * @param status 状态
     * @return 处理结果
     */
    public GrabPointerReply.GrabPointerReplyBuilder status(GrabStatus status) {
      this.status = (byte) status.getValue();
      return this;
    }

    /**
     * 获取状态
     *
     * @param status 状态
     * @return 处理结果
     */
    public GrabPointerReply.GrabPointerReplyBuilder status(byte status) {
      this.status = status;
      return this;
    }

    /**
     * 获取大小
     *
     * @return 获取到的大小
     */
    public int getSize() {
      return 8;
    }

    /**
     * 构造GrabPointerReplyBuilder实例
     */
    @java.lang.SuppressWarnings("all")
    GrabPointerReplyBuilder() {
    }

    /**
     *
     * @param sequenceNumber sequence数值
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public GrabPointerReply.GrabPointerReplyBuilder sequenceNumber(final short sequenceNumber) {
      this.sequenceNumber = sequenceNumber;
      return this;
    }

    /**
     * 构建
     *
     * @return 处理结果
     */
    @java.lang.SuppressWarnings("all")
    public GrabPointerReply build() {
      return new GrabPointerReply(this.status, this.sequenceNumber);
    }

    @java.lang.Override
    @java.lang.SuppressWarnings("all")
    public java.lang.String toString() {
      return "GrabPointerReply.GrabPointerReplyBuilder(status=" + this.status + ", sequenceNumber=" + this.sequenceNumber + ")";
    }
  }

  /**
   * 构造GrabPointerReply实例
   *
   * @param status 状态
   * @param sequenceNumber sequence数值
   */
  @java.lang.SuppressWarnings("all")
  GrabPointerReply(final byte status, final short sequenceNumber) {
    this.status = status;
    this.sequenceNumber = sequenceNumber;
  }

  /**
   * 获取构建器
   *
   * @return 处理结果
   */
  @java.lang.SuppressWarnings("all")
  public static GrabPointerReply.GrabPointerReplyBuilder builder() {
    return new GrabPointerReply.GrabPointerReplyBuilder();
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

  @java.lang.Override
  @java.lang.SuppressWarnings("all")
  public boolean equals(final java.lang.Object o) {
    if (o == this) return true;
    if (!(o instanceof GrabPointerReply)) return false;
    final GrabPointerReply other = (GrabPointerReply) o;
    if (this.getStatus() != other.getStatus()) return false;
    if (this.getSequenceNumber() != other.getSequenceNumber()) return false;
    return true;
  }

  @java.lang.Override
  @java.lang.SuppressWarnings("all")
  public int hashCode() {
    final int PRIME = 59;
    int result = 1;
    result = result * PRIME + this.getStatus();
    result = result * PRIME + this.getSequenceNumber();
    return result;
  }

  @java.lang.Override
  @java.lang.SuppressWarnings("all")
  public java.lang.String toString() {
    return "GrabPointerReply(status=" + this.getStatus() + ", sequenceNumber=" + this.getSequenceNumber() + ")";
  }
}
