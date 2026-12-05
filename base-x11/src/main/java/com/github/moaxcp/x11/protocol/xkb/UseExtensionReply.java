package com.github.moaxcp.x11.protocol.xkb;

import com.github.moaxcp.x11.protocol.X11Input;
import com.github.moaxcp.x11.protocol.X11Output;
import com.github.moaxcp.x11.protocol.XReply;
import java.io.IOException;

public final class UseExtensionReply implements XReply {
  public static final String PLUGIN_NAME = "xkb";
  private final boolean supported;
  private final short sequenceNumber;
  private final short serverMajor;
  private final short serverMinor;

  /**
   * 读取UseExtensionReply
   *
   * @param supported supported
   * @param sequenceNumber sequence数值
   * @param in in
   * @return 处理结果
   * @throws IOException 异常
   */
  public static UseExtensionReply readUseExtensionReply(byte supported, short sequenceNumber, X11Input in) throws IOException {
    UseExtensionReply.UseExtensionReplyBuilder javaBuilder = UseExtensionReply.builder();
    int length = in.readCard32();
    short serverMajor = in.readCard16();
    short serverMinor = in.readCard16();
    byte[] pad6 = in.readPad(20);
    javaBuilder.supported(supported > 0);
    javaBuilder.sequenceNumber(sequenceNumber);
    javaBuilder.serverMajor(serverMajor);
    javaBuilder.serverMinor(serverMinor);
    return javaBuilder.build();
  }

  @Override
  public void write(X11Output out) throws IOException {
    out.writeCard8(getResponseCode());
    out.writeBool(supported);
    out.writeCard16(sequenceNumber);
    out.writeCard32(getLength());
    out.writeCard16(serverMajor);
    out.writeCard16(serverMinor);
    out.writePad(20);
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


  public static class UseExtensionReplyBuilder {
    @java.lang.SuppressWarnings("all")
    private boolean supported;
    @java.lang.SuppressWarnings("all")
    private short sequenceNumber;
    @java.lang.SuppressWarnings("all")
    private short serverMajor;
    @java.lang.SuppressWarnings("all")
    private short serverMinor;

    /**
     * 获取大小
     *
     * @return 获取到的大小
     */
    public int getSize() {
      return 32;
    }

    /**
     * 构造UseExtensionReplyBuilder实例
     */
    @java.lang.SuppressWarnings("all")
    UseExtensionReplyBuilder() {
    }

    /**
     *
     * @param supported 参数
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public UseExtensionReply.UseExtensionReplyBuilder supported(final boolean supported) {
      this.supported = supported;
      return this;
    }

    /**
     *
     * @param sequenceNumber sequence数值
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public UseExtensionReply.UseExtensionReplyBuilder sequenceNumber(final short sequenceNumber) {
      this.sequenceNumber = sequenceNumber;
      return this;
    }

    /**
     *
     * @param serverMajor 服务端Major
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public UseExtensionReply.UseExtensionReplyBuilder serverMajor(final short serverMajor) {
      this.serverMajor = serverMajor;
      return this;
    }

    /**
     *
     * @param serverMinor 服务端Minor
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public UseExtensionReply.UseExtensionReplyBuilder serverMinor(final short serverMinor) {
      this.serverMinor = serverMinor;
      return this;
    }

    /**
     * 构建
     *
     * @return 处理结果
     */
    @java.lang.SuppressWarnings("all")
    public UseExtensionReply build() {
      return new UseExtensionReply(this.supported, this.sequenceNumber, this.serverMajor, this.serverMinor);
    }

    @java.lang.Override
    @java.lang.SuppressWarnings("all")
    public java.lang.String toString() {
      return "UseExtensionReply.UseExtensionReplyBuilder(supported=" + this.supported + ", sequenceNumber=" + this.sequenceNumber + ", serverMajor=" + this.serverMajor + ", serverMinor=" + this.serverMinor + ")";
    }
  }

  /**
   * 构造UseExtensionReply实例
   *
   * @param supported supported
   * @param sequenceNumber sequence数值
   * @param serverMajor 服务端Major
   * @param serverMinor 服务端Minor
   */
  @java.lang.SuppressWarnings("all")
  UseExtensionReply(final boolean supported, final short sequenceNumber, final short serverMajor, final short serverMinor) {
    this.supported = supported;
    this.sequenceNumber = sequenceNumber;
    this.serverMajor = serverMajor;
    this.serverMinor = serverMinor;
  }

  /**
   * 获取构建器
   *
   * @return 处理结果
   */
  @java.lang.SuppressWarnings("all")
  public static UseExtensionReply.UseExtensionReplyBuilder builder() {
    return new UseExtensionReply.UseExtensionReplyBuilder();
  }

  /**
   * 判断是否为Supported
   *
   * @return 是否满足条件
   */
  @java.lang.SuppressWarnings("all")
  public boolean isSupported() {
    return this.supported;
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
   * 获取服务端Major
   *
   * @return 获取到的服务端Major
   */
  @java.lang.SuppressWarnings("all")
  public short getServerMajor() {
    return this.serverMajor;
  }

  /**
   * 获取服务端Minor
   *
   * @return 获取到的服务端Minor
   */
  @java.lang.SuppressWarnings("all")
  public short getServerMinor() {
    return this.serverMinor;
  }

  @java.lang.Override
  @java.lang.SuppressWarnings("all")
  public boolean equals(final java.lang.Object o) {
    if (o == this) return true;
    if (!(o instanceof UseExtensionReply)) return false;
    final UseExtensionReply other = (UseExtensionReply) o;
    if (this.isSupported() != other.isSupported()) return false;
    if (this.getSequenceNumber() != other.getSequenceNumber()) return false;
    if (this.getServerMajor() != other.getServerMajor()) return false;
    if (this.getServerMinor() != other.getServerMinor()) return false;
    return true;
  }

  @java.lang.Override
  @java.lang.SuppressWarnings("all")
  public int hashCode() {
    final int PRIME = 59;
    int result = 1;
    result = result * PRIME + (this.isSupported() ? 79 : 97);
    result = result * PRIME + this.getSequenceNumber();
    result = result * PRIME + this.getServerMajor();
    result = result * PRIME + this.getServerMinor();
    return result;
  }

  @java.lang.Override
  @java.lang.SuppressWarnings("all")
  public java.lang.String toString() {
    return "UseExtensionReply(supported=" + this.isSupported() + ", sequenceNumber=" + this.getSequenceNumber() + ", serverMajor=" + this.getServerMajor() + ", serverMinor=" + this.getServerMinor() + ")";
  }
}
