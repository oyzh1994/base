package com.github.moaxcp.x11.protocol.randr;

import com.github.moaxcp.x11.protocol.X11Input;
import com.github.moaxcp.x11.protocol.X11Output;
import com.github.moaxcp.x11.protocol.XReply;
import java.io.IOException;

public final class GetCrtcGammaSizeReply implements XReply {
  public static final String PLUGIN_NAME = "randr";
  private final short sequenceNumber;
  private final short size;

  /**
   * 读取GetCrtcGamma大小Reply
   *
   * @param pad1 pad1
   * @param sequenceNumber sequence数值
   * @param in in
   * @return 处理结果
   * @throws IOException 异常
   */
  public static GetCrtcGammaSizeReply readGetCrtcGammaSizeReply(byte pad1, short sequenceNumber, X11Input in) throws IOException {
    GetCrtcGammaSizeReply.GetCrtcGammaSizeReplyBuilder javaBuilder = GetCrtcGammaSizeReply.builder();
    int length = in.readCard32();
    short size = in.readCard16();
    byte[] pad5 = in.readPad(22);
    javaBuilder.sequenceNumber(sequenceNumber);
    javaBuilder.size(size);
    return javaBuilder.build();
  }

  @Override
  public void write(X11Output out) throws IOException {
    out.writeCard8(getResponseCode());
    out.writePad(1);
    out.writeCard16(sequenceNumber);
    out.writeCard32(getLength());
    out.writeCard16(size);
    out.writePad(22);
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


  public static class GetCrtcGammaSizeReplyBuilder {
    @java.lang.SuppressWarnings("all")
    private short sequenceNumber;
    @java.lang.SuppressWarnings("all")
    private short size;

    /**
     * 获取大小
     *
     * @return 获取到的大小
     */
    public int getSize() {
      return 32;
    }

    /**
     * 构造GetCrtcGammaSizeReplyBuilder实例
     */
    @java.lang.SuppressWarnings("all")
    GetCrtcGammaSizeReplyBuilder() {
    }

    /**
     *
     * @param sequenceNumber sequence数值
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public GetCrtcGammaSizeReply.GetCrtcGammaSizeReplyBuilder sequenceNumber(final short sequenceNumber) {
      this.sequenceNumber = sequenceNumber;
      return this;
    }

    /**
     *
     * @param size 大小
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public GetCrtcGammaSizeReply.GetCrtcGammaSizeReplyBuilder size(final short size) {
      this.size = size;
      return this;
    }

    /**
     * 构建
     *
     * @return 处理结果
     */
    @java.lang.SuppressWarnings("all")
    public GetCrtcGammaSizeReply build() {
      return new GetCrtcGammaSizeReply(this.sequenceNumber, this.size);
    }

    @java.lang.Override
    @java.lang.SuppressWarnings("all")
    public java.lang.String toString() {
      return "GetCrtcGammaSizeReply.GetCrtcGammaSizeReplyBuilder(sequenceNumber=" + this.sequenceNumber + ", size=" + this.size + ")";
    }
  }

  /**
   * 构造GetCrtcGammaSizeReply实例
   *
   * @param sequenceNumber sequence数值
   * @param size 大小
   */
  @java.lang.SuppressWarnings("all")
  GetCrtcGammaSizeReply(final short sequenceNumber, final short size) {
    this.sequenceNumber = sequenceNumber;
    this.size = size;
  }

  /**
   * 获取构建器
   *
   * @return 处理结果
   */
  @java.lang.SuppressWarnings("all")
  public static GetCrtcGammaSizeReply.GetCrtcGammaSizeReplyBuilder builder() {
    return new GetCrtcGammaSizeReply.GetCrtcGammaSizeReplyBuilder();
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
    if (!(o instanceof GetCrtcGammaSizeReply)) return false;
    final GetCrtcGammaSizeReply other = (GetCrtcGammaSizeReply) o;
    if (this.getSequenceNumber() != other.getSequenceNumber()) return false;
    if (this.getSize() != other.getSize()) return false;
    return true;
  }

  @java.lang.Override
  @java.lang.SuppressWarnings("all")
  public int hashCode() {
    final int PRIME = 59;
    int result = 1;
    result = result * PRIME + this.getSequenceNumber();
    result = result * PRIME + this.getSize();
    return result;
  }

  @java.lang.Override
  @java.lang.SuppressWarnings("all")
  public java.lang.String toString() {
    return "GetCrtcGammaSizeReply(sequenceNumber=" + this.getSequenceNumber() + ", size=" + this.getSize() + ")";
  }
}
