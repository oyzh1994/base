package com.github.moaxcp.x11.protocol.xc_misc;

import com.github.moaxcp.x11.protocol.TwoWayRequest;
import com.github.moaxcp.x11.protocol.X11Input;
import com.github.moaxcp.x11.protocol.X11Output;
import com.github.moaxcp.x11.protocol.XReplyFunction;
import java.io.IOException;

public final class GetVersion implements TwoWayRequest<GetVersionReply> {
  public static final String PLUGIN_NAME = "xc_misc";
  public static final byte OPCODE = 0;
  private final short clientMajorVersion;
  private final short clientMinorVersion;

  /**
   * 获取ReplyFunction
   *
   * @return 获取到的ReplyFunction
   */
  public XReplyFunction<GetVersionReply> getReplyFunction() {
    return (field, sequenceNumber, in) -> GetVersionReply.readGetVersionReply(field, sequenceNumber, in);
  }

  /**
   * 获取操作代码
   *
   * @return 获取到的操作代码
   */
  public byte getOpCode() {
    return OPCODE;
  }

  /**
   * 读取Get版本
   *
   * @param in in
   * @return 处理结果
   * @throws IOException 异常
   */
  public static GetVersion readGetVersion(X11Input in) throws IOException {
    GetVersion.GetVersionBuilder javaBuilder = GetVersion.builder();
    byte majorOpcode = in.readCard8();
    short length = in.readCard16();
    short clientMajorVersion = in.readCard16();
    short clientMinorVersion = in.readCard16();
    javaBuilder.clientMajorVersion(clientMajorVersion);
    javaBuilder.clientMinorVersion(clientMinorVersion);
    return javaBuilder.build();
  }

  @Override
  public void write(byte majorOpcode, X11Output out) throws IOException {
    out.writeCard8(majorOpcode);
    out.writeCard8((byte) (Byte.toUnsignedInt(OPCODE)));
    out.writeCard16((short) getLength());
    out.writeCard16(clientMajorVersion);
    out.writeCard16(clientMinorVersion);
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


  public static class GetVersionBuilder {
    @java.lang.SuppressWarnings("all")
    private short clientMajorVersion;
    @java.lang.SuppressWarnings("all")
    private short clientMinorVersion;

    /**
     * 获取大小
     *
     * @return 获取到的大小
     */
    public int getSize() {
      return 8;
    }

    /**
     * 构造GetVersionBuilder实例
     */
    @java.lang.SuppressWarnings("all")
    GetVersionBuilder() {
    }

    /**
     *
     * @param clientMajorVersion 客户端Major版本
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public GetVersion.GetVersionBuilder clientMajorVersion(final short clientMajorVersion) {
      this.clientMajorVersion = clientMajorVersion;
      return this;
    }

    /**
     *
     * @param clientMinorVersion 客户端Minor版本
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public GetVersion.GetVersionBuilder clientMinorVersion(final short clientMinorVersion) {
      this.clientMinorVersion = clientMinorVersion;
      return this;
    }

    /**
     * 构建
     *
     * @return 处理结果
     */
    @java.lang.SuppressWarnings("all")
    public GetVersion build() {
      return new GetVersion(this.clientMajorVersion, this.clientMinorVersion);
    }

    @java.lang.Override
    @java.lang.SuppressWarnings("all")
    public java.lang.String toString() {
      return "GetVersion.GetVersionBuilder(clientMajorVersion=" + this.clientMajorVersion + ", clientMinorVersion=" + this.clientMinorVersion + ")";
    }
  }

  /**
   * 构造GetVersion实例
   *
   * @param clientMajorVersion 客户端Major版本
   * @param clientMinorVersion 客户端Minor版本
   */
  @java.lang.SuppressWarnings("all")
  GetVersion(final short clientMajorVersion, final short clientMinorVersion) {
    this.clientMajorVersion = clientMajorVersion;
    this.clientMinorVersion = clientMinorVersion;
  }

  /**
   * 获取构建器
   *
   * @return 处理结果
   */
  @java.lang.SuppressWarnings("all")
  public static GetVersion.GetVersionBuilder builder() {
    return new GetVersion.GetVersionBuilder();
  }

  /**
   * 获取客户端Major版本
   *
   * @return 获取到的客户端Major版本
   */
  @java.lang.SuppressWarnings("all")
  public short getClientMajorVersion() {
    return this.clientMajorVersion;
  }

  /**
   * 获取客户端Minor版本
   *
   * @return 获取到的客户端Minor版本
   */
  @java.lang.SuppressWarnings("all")
  public short getClientMinorVersion() {
    return this.clientMinorVersion;
  }

  @java.lang.Override
  @java.lang.SuppressWarnings("all")
  public boolean equals(final java.lang.Object o) {
    if (o == this) return true;
    if (!(o instanceof GetVersion)) return false;
    final GetVersion other = (GetVersion) o;
    if (this.getClientMajorVersion() != other.getClientMajorVersion()) return false;
    if (this.getClientMinorVersion() != other.getClientMinorVersion()) return false;
    return true;
  }

  @java.lang.Override
  @java.lang.SuppressWarnings("all")
  public int hashCode() {
    final int PRIME = 59;
    int result = 1;
    result = result * PRIME + this.getClientMajorVersion();
    result = result * PRIME + this.getClientMinorVersion();
    return result;
  }

  @java.lang.Override
  @java.lang.SuppressWarnings("all")
  public java.lang.String toString() {
    return "GetVersion(clientMajorVersion=" + this.getClientMajorVersion() + ", clientMinorVersion=" + this.getClientMinorVersion() + ")";
  }
}
