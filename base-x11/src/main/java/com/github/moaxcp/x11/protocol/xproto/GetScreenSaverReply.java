package com.github.moaxcp.x11.protocol.xproto;

import com.github.moaxcp.x11.protocol.X11Input;
import com.github.moaxcp.x11.protocol.X11Output;
import com.github.moaxcp.x11.protocol.XReply;
import java.io.IOException;

public final class GetScreenSaverReply implements XReply {
  public static final String PLUGIN_NAME = "xproto";
  private final short sequenceNumber;
  private final short timeout;
  private final short interval;
  private final byte preferBlanking;
  private final byte allowExposures;

  /**
   * 读取GetScreenSaverReply
   *
   * @param pad1 pad1
   * @param sequenceNumber sequence数值
   * @param in in
   * @return 处理结果
   * @throws IOException 异常
   */
  public static GetScreenSaverReply readGetScreenSaverReply(byte pad1, short sequenceNumber, X11Input in) throws IOException {
    GetScreenSaverReply.GetScreenSaverReplyBuilder javaBuilder = GetScreenSaverReply.builder();
    int length = in.readCard32();
    short timeout = in.readCard16();
    short interval = in.readCard16();
    byte preferBlanking = in.readByte();
    byte allowExposures = in.readByte();
    byte[] pad8 = in.readPad(18);
    javaBuilder.sequenceNumber(sequenceNumber);
    javaBuilder.timeout(timeout);
    javaBuilder.interval(interval);
    javaBuilder.preferBlanking(preferBlanking);
    javaBuilder.allowExposures(allowExposures);
    return javaBuilder.build();
  }

  @Override
  public void write(X11Output out) throws IOException {
    out.writeCard8(getResponseCode());
    out.writePad(1);
    out.writeCard16(sequenceNumber);
    out.writeCard32(getLength());
    out.writeCard16(timeout);
    out.writeCard16(interval);
    out.writeByte(preferBlanking);
    out.writeByte(allowExposures);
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


  public static class GetScreenSaverReplyBuilder {
    @java.lang.SuppressWarnings("all")
    private short sequenceNumber;
    @java.lang.SuppressWarnings("all")
    private short timeout;
    @java.lang.SuppressWarnings("all")
    private short interval;
    @java.lang.SuppressWarnings("all")
    private byte preferBlanking;
    @java.lang.SuppressWarnings("all")
    private byte allowExposures;

    /**
     * 获取preferBlanking
     *
     * @param preferBlanking preferBlanking
     * @return 处理结果
     */
    public GetScreenSaverReply.GetScreenSaverReplyBuilder preferBlanking(Blanking preferBlanking) {
      this.preferBlanking = (byte) preferBlanking.getValue();
      return this;
    }

    /**
     * 获取preferBlanking
     *
     * @param preferBlanking preferBlanking
     * @return 处理结果
     */
    public GetScreenSaverReply.GetScreenSaverReplyBuilder preferBlanking(byte preferBlanking) {
      this.preferBlanking = preferBlanking;
      return this;
    }

    /**
     * 获取allowExposures
     *
     * @param allowExposures allowExposures
     * @return 处理结果
     */
    public GetScreenSaverReply.GetScreenSaverReplyBuilder allowExposures(Exposures allowExposures) {
      this.allowExposures = (byte) allowExposures.getValue();
      return this;
    }

    /**
     * 获取allowExposures
     *
     * @param allowExposures allowExposures
     * @return 处理结果
     */
    public GetScreenSaverReply.GetScreenSaverReplyBuilder allowExposures(byte allowExposures) {
      this.allowExposures = allowExposures;
      return this;
    }

    /**
     * 获取大小
     *
     * @return 获取到的大小
     */
    public int getSize() {
      return 32;
    }

    /**
     * 构造GetScreenSaverReplyBuilder实例
     */
    @java.lang.SuppressWarnings("all")
    GetScreenSaverReplyBuilder() {
    }

    /**
     *
     * @param sequenceNumber sequence数值
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public GetScreenSaverReply.GetScreenSaverReplyBuilder sequenceNumber(final short sequenceNumber) {
      this.sequenceNumber = sequenceNumber;
      return this;
    }

    /**
     *
     * @param timeout 超时时间
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public GetScreenSaverReply.GetScreenSaverReplyBuilder timeout(final short timeout) {
      this.timeout = timeout;
      return this;
    }

    /**
     *
     * @param interval 间隔
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public GetScreenSaverReply.GetScreenSaverReplyBuilder interval(final short interval) {
      this.interval = interval;
      return this;
    }

    /**
     * 构建
     *
     * @return 处理结果
     */
    @java.lang.SuppressWarnings("all")
    public GetScreenSaverReply build() {
      return new GetScreenSaverReply(this.sequenceNumber, this.timeout, this.interval, this.preferBlanking, this.allowExposures);
    }

    @java.lang.Override
    @java.lang.SuppressWarnings("all")
    public java.lang.String toString() {
      return "GetScreenSaverReply.GetScreenSaverReplyBuilder(sequenceNumber=" + this.sequenceNumber + ", timeout=" + this.timeout + ", interval=" + this.interval + ", preferBlanking=" + this.preferBlanking + ", allowExposures=" + this.allowExposures + ")";
    }
  }

  /**
   * 构造GetScreenSaverReply实例
   *
   * @param sequenceNumber sequence数值
   * @param timeout 超时时间
   * @param interval 间隔
   * @param preferBlanking preferBlanking
   * @param allowExposures allowExposures
   */
  @java.lang.SuppressWarnings("all")
  GetScreenSaverReply(final short sequenceNumber, final short timeout, final short interval, final byte preferBlanking, final byte allowExposures) {
    this.sequenceNumber = sequenceNumber;
    this.timeout = timeout;
    this.interval = interval;
    this.preferBlanking = preferBlanking;
    this.allowExposures = allowExposures;
  }

  /**
   * 获取构建器
   *
   * @return 处理结果
   */
  @java.lang.SuppressWarnings("all")
  public static GetScreenSaverReply.GetScreenSaverReplyBuilder builder() {
    return new GetScreenSaverReply.GetScreenSaverReplyBuilder();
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
   * 获取超时时间
   *
   * @return 获取到的超时时间
   */
  @java.lang.SuppressWarnings("all")
  public short getTimeout() {
    return this.timeout;
  }

  /**
   * 获取间隔
   *
   * @return 获取到的间隔
   */
  @java.lang.SuppressWarnings("all")
  public short getInterval() {
    return this.interval;
  }

  /**
   * 获取PreferBlanking
   *
   * @return 获取到的PreferBlanking
   */
  @java.lang.SuppressWarnings("all")
  public byte getPreferBlanking() {
    return this.preferBlanking;
  }

  /**
   * 获取AllowExposures
   *
   * @return 获取到的AllowExposures
   */
  @java.lang.SuppressWarnings("all")
  public byte getAllowExposures() {
    return this.allowExposures;
  }

  @java.lang.Override
  @java.lang.SuppressWarnings("all")
  public boolean equals(final java.lang.Object o) {
    if (o == this) return true;
    if (!(o instanceof GetScreenSaverReply)) return false;
    final GetScreenSaverReply other = (GetScreenSaverReply) o;
    if (this.getSequenceNumber() != other.getSequenceNumber()) return false;
    if (this.getTimeout() != other.getTimeout()) return false;
    if (this.getInterval() != other.getInterval()) return false;
    if (this.getPreferBlanking() != other.getPreferBlanking()) return false;
    if (this.getAllowExposures() != other.getAllowExposures()) return false;
    return true;
  }

  @java.lang.Override
  @java.lang.SuppressWarnings("all")
  public int hashCode() {
    final int PRIME = 59;
    int result = 1;
    result = result * PRIME + this.getSequenceNumber();
    result = result * PRIME + this.getTimeout();
    result = result * PRIME + this.getInterval();
    result = result * PRIME + this.getPreferBlanking();
    result = result * PRIME + this.getAllowExposures();
    return result;
  }

  @java.lang.Override
  @java.lang.SuppressWarnings("all")
  public java.lang.String toString() {
    return "GetScreenSaverReply(sequenceNumber=" + this.getSequenceNumber() + ", timeout=" + this.getTimeout() + ", interval=" + this.getInterval() + ", preferBlanking=" + this.getPreferBlanking() + ", allowExposures=" + this.getAllowExposures() + ")";
  }
}
