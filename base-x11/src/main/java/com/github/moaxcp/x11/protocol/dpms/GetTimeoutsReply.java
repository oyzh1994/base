package com.github.moaxcp.x11.protocol.dpms;

import com.github.moaxcp.x11.protocol.X11Input;
import com.github.moaxcp.x11.protocol.X11Output;
import com.github.moaxcp.x11.protocol.XReply;
import java.io.IOException;

public final class GetTimeoutsReply implements XReply {
  public static final String PLUGIN_NAME = "dpms";
  private final short sequenceNumber;
  private final short standbyTimeout;
  private final short suspendTimeout;
  private final short offTimeout;

  /**
   * 读取GetTimeoutsReply
   *
   * @param pad1 pad1
   * @param sequenceNumber sequence数值
   * @param in in
   * @return 处理结果
   * @throws IOException 异常
   */
  public static GetTimeoutsReply readGetTimeoutsReply(byte pad1, short sequenceNumber, X11Input in) throws IOException {
    GetTimeoutsReply.GetTimeoutsReplyBuilder javaBuilder = GetTimeoutsReply.builder();
    int length = in.readCard32();
    short standbyTimeout = in.readCard16();
    short suspendTimeout = in.readCard16();
    short offTimeout = in.readCard16();
    byte[] pad7 = in.readPad(18);
    javaBuilder.sequenceNumber(sequenceNumber);
    javaBuilder.standbyTimeout(standbyTimeout);
    javaBuilder.suspendTimeout(suspendTimeout);
    javaBuilder.offTimeout(offTimeout);
    return javaBuilder.build();
  }

  @Override
  public void write(X11Output out) throws IOException {
    out.writeCard8(getResponseCode());
    out.writePad(1);
    out.writeCard16(sequenceNumber);
    out.writeCard32(getLength());
    out.writeCard16(standbyTimeout);
    out.writeCard16(suspendTimeout);
    out.writeCard16(offTimeout);
    out.writePad(18);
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


  public static class GetTimeoutsReplyBuilder {
    @java.lang.SuppressWarnings("all")
    private short sequenceNumber;
    @java.lang.SuppressWarnings("all")
    private short standbyTimeout;
    @java.lang.SuppressWarnings("all")
    private short suspendTimeout;
    @java.lang.SuppressWarnings("all")
    private short offTimeout;

    /**
     * 获取大小
     *
     * @return 获取到的大小
     */
    public int getSize() {
      return 32;
    }

    /**
     * 构造GetTimeoutsReplyBuilder实例
     */
    @java.lang.SuppressWarnings("all")
    GetTimeoutsReplyBuilder() {
    }

    /**
     *
     * @param sequenceNumber sequence数值
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public GetTimeoutsReply.GetTimeoutsReplyBuilder sequenceNumber(final short sequenceNumber) {
      this.sequenceNumber = sequenceNumber;
      return this;
    }

    /**
     *
     * @param standbyTimeout standby超时时间
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public GetTimeoutsReply.GetTimeoutsReplyBuilder standbyTimeout(final short standbyTimeout) {
      this.standbyTimeout = standbyTimeout;
      return this;
    }

    /**
     *
     * @param suspendTimeout suspend超时时间
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public GetTimeoutsReply.GetTimeoutsReplyBuilder suspendTimeout(final short suspendTimeout) {
      this.suspendTimeout = suspendTimeout;
      return this;
    }

    /**
     *
     * @param offTimeout off超时时间
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public GetTimeoutsReply.GetTimeoutsReplyBuilder offTimeout(final short offTimeout) {
      this.offTimeout = offTimeout;
      return this;
    }

    /**
     * 构建
     *
     * @return 处理结果
     */
    @java.lang.SuppressWarnings("all")
    public GetTimeoutsReply build() {
      return new GetTimeoutsReply(this.sequenceNumber, this.standbyTimeout, this.suspendTimeout, this.offTimeout);
    }

    @java.lang.Override
    @java.lang.SuppressWarnings("all")
    public java.lang.String toString() {
      return "GetTimeoutsReply.GetTimeoutsReplyBuilder(sequenceNumber=" + this.sequenceNumber + ", standbyTimeout=" + this.standbyTimeout + ", suspendTimeout=" + this.suspendTimeout + ", offTimeout=" + this.offTimeout + ")";
    }
  }

  /**
   * 构造GetTimeoutsReply实例
   *
   * @param sequenceNumber sequence数值
   * @param standbyTimeout standby超时时间
   * @param suspendTimeout suspend超时时间
   * @param offTimeout off超时时间
   */
  @java.lang.SuppressWarnings("all")
  GetTimeoutsReply(final short sequenceNumber, final short standbyTimeout, final short suspendTimeout, final short offTimeout) {
    this.sequenceNumber = sequenceNumber;
    this.standbyTimeout = standbyTimeout;
    this.suspendTimeout = suspendTimeout;
    this.offTimeout = offTimeout;
  }

  /**
   * 获取构建器
   *
   * @return 处理结果
   */
  @java.lang.SuppressWarnings("all")
  public static GetTimeoutsReply.GetTimeoutsReplyBuilder builder() {
    return new GetTimeoutsReply.GetTimeoutsReplyBuilder();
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
   * 获取Standby超时时间
   *
   * @return 获取到的Standby超时时间
   */
  @java.lang.SuppressWarnings("all")
  public short getStandbyTimeout() {
    return this.standbyTimeout;
  }

  /**
   * 获取Suspend超时时间
   *
   * @return 获取到的Suspend超时时间
   */
  @java.lang.SuppressWarnings("all")
  public short getSuspendTimeout() {
    return this.suspendTimeout;
  }

  /**
   * 获取Off超时时间
   *
   * @return 获取到的Off超时时间
   */
  @java.lang.SuppressWarnings("all")
  public short getOffTimeout() {
    return this.offTimeout;
  }

  @java.lang.Override
  @java.lang.SuppressWarnings("all")
  public boolean equals(final java.lang.Object o) {
    if (o == this) return true;
    if (!(o instanceof GetTimeoutsReply)) return false;
    final GetTimeoutsReply other = (GetTimeoutsReply) o;
    if (this.getSequenceNumber() != other.getSequenceNumber()) return false;
    if (this.getStandbyTimeout() != other.getStandbyTimeout()) return false;
    if (this.getSuspendTimeout() != other.getSuspendTimeout()) return false;
    if (this.getOffTimeout() != other.getOffTimeout()) return false;
    return true;
  }

  @java.lang.Override
  @java.lang.SuppressWarnings("all")
  public int hashCode() {
    final int PRIME = 59;
    int result = 1;
    result = result * PRIME + this.getSequenceNumber();
    result = result * PRIME + this.getStandbyTimeout();
    result = result * PRIME + this.getSuspendTimeout();
    result = result * PRIME + this.getOffTimeout();
    return result;
  }

  @java.lang.Override
  @java.lang.SuppressWarnings("all")
  public java.lang.String toString() {
    return "GetTimeoutsReply(sequenceNumber=" + this.getSequenceNumber() + ", standbyTimeout=" + this.getStandbyTimeout() + ", suspendTimeout=" + this.getSuspendTimeout() + ", offTimeout=" + this.getOffTimeout() + ")";
  }
}
