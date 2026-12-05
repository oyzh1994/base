package com.github.moaxcp.x11.protocol.xproto;

import com.github.moaxcp.x11.protocol.X11Input;
import com.github.moaxcp.x11.protocol.X11Output;
import com.github.moaxcp.x11.protocol.XStruct;
import java.io.IOException;

public final class SetupFailed implements XStruct {
  public static final String PLUGIN_NAME = "xproto";
  private final byte status;
  private final short protocolMajorVersion;
  private final short protocolMinorVersion;
  private final short length;
  private final byte[] reason;

  /**
   * 读取SetupFailed
   *
   * @param in in
   * @return 结果集合
   * @throws IOException 异常
   */
  public static SetupFailed readSetupFailed(X11Input in) throws IOException {
    SetupFailed.SetupFailedBuilder javaBuilder = SetupFailed.builder();
    byte status = in.readCard8();
    byte reasonLen = in.readCard8();
    short protocolMajorVersion = in.readCard16();
    short protocolMinorVersion = in.readCard16();
    short length = in.readCard16();
    byte[] reason = in.readChar(Byte.toUnsignedInt(reasonLen));
    javaBuilder.status(status);
    javaBuilder.protocolMajorVersion(protocolMajorVersion);
    javaBuilder.protocolMinorVersion(protocolMinorVersion);
    javaBuilder.length(length);
    javaBuilder.reason(reason);
    return javaBuilder.build();
  }

  @Override
  public void write(X11Output out) throws IOException {
    out.writeCard8(status);
    byte reasonLen = (byte) reason.length;
    out.writeCard8(reasonLen);
    out.writeCard16(protocolMajorVersion);
    out.writeCard16(protocolMinorVersion);
    out.writeCard16(length);
    out.writeChar(reason);
  }

  @Override
  public int getSize() {
    return 8 + 1 * reason.length;
  }

  /**
   * 获取Plugin名称
   *
   * @return 获取到的Plugin名称
   */
  public String getPluginName() {
    return PLUGIN_NAME;
  }


  public static class SetupFailedBuilder {
    @java.lang.SuppressWarnings("all")
    private byte status;
    @java.lang.SuppressWarnings("all")
    private short protocolMajorVersion;
    @java.lang.SuppressWarnings("all")
    private short protocolMinorVersion;
    @java.lang.SuppressWarnings("all")
    private short length;
    @java.lang.SuppressWarnings("all")
    private byte[] reason;

    /**
     * 获取大小
     *
     * @return 获取到的大小
     */
    public int getSize() {
      return 8 + 1 * reason.length;
    }

    /**
     * 构造SetupFailedBuilder实例
     */
    @java.lang.SuppressWarnings("all")
    SetupFailedBuilder() {
    }

    /**
     *
     * @param status 状态
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public SetupFailed.SetupFailedBuilder status(final byte status) {
      this.status = status;
      return this;
    }

    /**
     *
     * @param protocolMajorVersion protocolMajor版本
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public SetupFailed.SetupFailedBuilder protocolMajorVersion(final short protocolMajorVersion) {
      this.protocolMajorVersion = protocolMajorVersion;
      return this;
    }

    /**
     *
     * @param protocolMinorVersion protocolMinor版本
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public SetupFailed.SetupFailedBuilder protocolMinorVersion(final short protocolMinorVersion) {
      this.protocolMinorVersion = protocolMinorVersion;
      return this;
    }

    /**
     *
     * @param length 长度
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public SetupFailed.SetupFailedBuilder length(final short length) {
      this.length = length;
      return this;
    }

    /**
     *
     * @param reason 参数
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public SetupFailed.SetupFailedBuilder reason(final byte[] reason) {
      if (reason == null) {
        throw new java.lang.NullPointerException("reason is marked non-null but is null");
      }
      this.reason = reason;
      return this;
    }

    /**
     * 构建
     *
     * @return 结果集合
     */
    @java.lang.SuppressWarnings("all")
    public SetupFailed build() {
      return new SetupFailed(this.status, this.protocolMajorVersion, this.protocolMinorVersion, this.length, this.reason);
    }

    @java.lang.Override
    @java.lang.SuppressWarnings("all")
    public java.lang.String toString() {
      return "SetupFailed.SetupFailedBuilder(status=" + this.status + ", protocolMajorVersion=" + this.protocolMajorVersion + ", protocolMinorVersion=" + this.protocolMinorVersion + ", length=" + this.length + ", reason=" + java.util.Arrays.toString(this.reason) + ")";
    }
  }

  /**
   * 构造SetupFailed实例
   *
   * @param status 状态
   * @param protocolMajorVersion protocolMajor版本
   * @param protocolMinorVersion protocolMinor版本
   * @param length 长度
   * @param reason reason
   */
  @java.lang.SuppressWarnings("all")
  SetupFailed(final byte status, final short protocolMajorVersion, final short protocolMinorVersion, final short length, final byte[] reason) {
    if (reason == null) {
      throw new java.lang.NullPointerException("reason is marked non-null but is null");
    }
    this.status = status;
    this.protocolMajorVersion = protocolMajorVersion;
    this.protocolMinorVersion = protocolMinorVersion;
    this.length = length;
    this.reason = reason;
  }

  /**
   * 获取构建器
   *
   * @return 结果集合
   */
  @java.lang.SuppressWarnings("all")
  public static SetupFailed.SetupFailedBuilder builder() {
    return new SetupFailed.SetupFailedBuilder();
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
   * 获取ProtocolMajor版本
   *
   * @return 获取到的ProtocolMajor版本
   */
  @java.lang.SuppressWarnings("all")
  public short getProtocolMajorVersion() {
    return this.protocolMajorVersion;
  }

  /**
   * 获取ProtocolMinor版本
   *
   * @return 获取到的ProtocolMinor版本
   */
  @java.lang.SuppressWarnings("all")
  public short getProtocolMinorVersion() {
    return this.protocolMinorVersion;
  }

  /**
   * 获取长度
   *
   * @return 获取到的长度
   */
  @java.lang.SuppressWarnings("all")
  public short getLength() {
    return this.length;
  }

  /**
   * 获取Reason
   *
   * @return 获取到的Reason
   */
  @java.lang.SuppressWarnings("all")
  public byte[] getReason() {
    return this.reason;
  }

  @java.lang.Override
  @java.lang.SuppressWarnings("all")
  public boolean equals(final java.lang.Object o) {
    if (o == this) return true;
    if (!(o instanceof SetupFailed)) return false;
    final SetupFailed other = (SetupFailed) o;
    if (this.getStatus() != other.getStatus()) return false;
    if (this.getProtocolMajorVersion() != other.getProtocolMajorVersion()) return false;
    if (this.getProtocolMinorVersion() != other.getProtocolMinorVersion()) return false;
    if (this.getLength() != other.getLength()) return false;
    if (!java.util.Arrays.equals(this.getReason(), other.getReason())) return false;
    return true;
  }

  @java.lang.Override
  @java.lang.SuppressWarnings("all")
  public int hashCode() {
    final int PRIME = 59;
    int result = 1;
    result = result * PRIME + this.getStatus();
    result = result * PRIME + this.getProtocolMajorVersion();
    result = result * PRIME + this.getProtocolMinorVersion();
    result = result * PRIME + this.getLength();
    result = result * PRIME + java.util.Arrays.hashCode(this.getReason());
    return result;
  }

  @java.lang.Override
  @java.lang.SuppressWarnings("all")
  public java.lang.String toString() {
    return "SetupFailed(status=" + this.getStatus() + ", protocolMajorVersion=" + this.getProtocolMajorVersion() + ", protocolMinorVersion=" + this.getProtocolMinorVersion() + ", length=" + this.getLength() + ", reason=" + java.util.Arrays.toString(this.getReason()) + ")";
  }
}
