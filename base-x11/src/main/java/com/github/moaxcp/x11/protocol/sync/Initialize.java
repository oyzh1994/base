package com.github.moaxcp.x11.protocol.sync;

import com.github.moaxcp.x11.protocol.TwoWayRequest;
import com.github.moaxcp.x11.protocol.X11Input;
import com.github.moaxcp.x11.protocol.X11Output;
import com.github.moaxcp.x11.protocol.XReplyFunction;
import java.io.IOException;

public final class Initialize implements TwoWayRequest<InitializeReply> {
  public static final String PLUGIN_NAME = "sync";
  public static final byte OPCODE = 0;
  private final byte desiredMajorVersion;
  private final byte desiredMinorVersion;

  /**
   * 获取ReplyFunction
   *
   * @return 获取到的ReplyFunction
   */
  public XReplyFunction<InitializeReply> getReplyFunction() {
    return (field, sequenceNumber, in) -> InitializeReply.readInitializeReply(field, sequenceNumber, in);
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
   * 读取Initialize
   *
   * @param in in
   * @return 处理结果
   * @throws IOException 异常
   */
  public static Initialize readInitialize(X11Input in) throws IOException {
    Initialize.InitializeBuilder javaBuilder = Initialize.builder();
    byte majorOpcode = in.readCard8();
    short length = in.readCard16();
    byte desiredMajorVersion = in.readCard8();
    byte desiredMinorVersion = in.readCard8();
    javaBuilder.desiredMajorVersion(desiredMajorVersion);
    javaBuilder.desiredMinorVersion(desiredMinorVersion);
    in.readPadAlign(javaBuilder.getSize());
    return javaBuilder.build();
  }

  @Override
  public void write(byte majorOpcode, X11Output out) throws IOException {
    out.writeCard8(majorOpcode);
    out.writeCard8((byte) (Byte.toUnsignedInt(OPCODE)));
    out.writeCard16((short) getLength());
    out.writeCard8(desiredMajorVersion);
    out.writeCard8(desiredMinorVersion);
    out.writePadAlign(getSize());
  }

  @Override
  public int getSize() {
    return 6;
  }

  /**
   * 获取Plugin名称
   *
   * @return 获取到的Plugin名称
   */
  public String getPluginName() {
    return PLUGIN_NAME;
  }


  public static class InitializeBuilder {
    @java.lang.SuppressWarnings("all")
    private byte desiredMajorVersion;
    @java.lang.SuppressWarnings("all")
    private byte desiredMinorVersion;

    /**
     * 获取大小
     *
     * @return 获取到的大小
     */
    public int getSize() {
      return 6;
    }

    /**
     * 构造InitializeBuilder实例
     */
    @java.lang.SuppressWarnings("all")
    InitializeBuilder() {
    }

    /**
     *
     * @param desiredMajorVersion desiredMajor版本
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public Initialize.InitializeBuilder desiredMajorVersion(final byte desiredMajorVersion) {
      this.desiredMajorVersion = desiredMajorVersion;
      return this;
    }

    /**
     *
     * @param desiredMinorVersion desiredMinor版本
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public Initialize.InitializeBuilder desiredMinorVersion(final byte desiredMinorVersion) {
      this.desiredMinorVersion = desiredMinorVersion;
      return this;
    }

    /**
     * 构建
     *
     * @return 处理结果
     */
    @java.lang.SuppressWarnings("all")
    public Initialize build() {
      return new Initialize(this.desiredMajorVersion, this.desiredMinorVersion);
    }

    @java.lang.Override
    @java.lang.SuppressWarnings("all")
    public java.lang.String toString() {
      return "Initialize.InitializeBuilder(desiredMajorVersion=" + this.desiredMajorVersion + ", desiredMinorVersion=" + this.desiredMinorVersion + ")";
    }
  }

  /**
   * 构造Initialize实例
   *
   * @param desiredMajorVersion desiredMajor版本
   * @param desiredMinorVersion desiredMinor版本
   */
  @java.lang.SuppressWarnings("all")
  Initialize(final byte desiredMajorVersion, final byte desiredMinorVersion) {
    this.desiredMajorVersion = desiredMajorVersion;
    this.desiredMinorVersion = desiredMinorVersion;
  }

  /**
   * 获取构建器
   *
   * @return 处理结果
   */
  @java.lang.SuppressWarnings("all")
  public static Initialize.InitializeBuilder builder() {
    return new Initialize.InitializeBuilder();
  }

  /**
   * 获取DesiredMajor版本
   *
   * @return 获取到的DesiredMajor版本
   */
  @java.lang.SuppressWarnings("all")
  public byte getDesiredMajorVersion() {
    return this.desiredMajorVersion;
  }

  /**
   * 获取DesiredMinor版本
   *
   * @return 获取到的DesiredMinor版本
   */
  @java.lang.SuppressWarnings("all")
  public byte getDesiredMinorVersion() {
    return this.desiredMinorVersion;
  }

  @java.lang.Override
  @java.lang.SuppressWarnings("all")
  public boolean equals(final java.lang.Object o) {
    if (o == this) return true;
    if (!(o instanceof Initialize)) return false;
    final Initialize other = (Initialize) o;
    if (this.getDesiredMajorVersion() != other.getDesiredMajorVersion()) return false;
    if (this.getDesiredMinorVersion() != other.getDesiredMinorVersion()) return false;
    return true;
  }

  @java.lang.Override
  @java.lang.SuppressWarnings("all")
  public int hashCode() {
    final int PRIME = 59;
    int result = 1;
    result = result * PRIME + this.getDesiredMajorVersion();
    result = result * PRIME + this.getDesiredMinorVersion();
    return result;
  }

  @java.lang.Override
  @java.lang.SuppressWarnings("all")
  public java.lang.String toString() {
    return "Initialize(desiredMajorVersion=" + this.getDesiredMajorVersion() + ", desiredMinorVersion=" + this.getDesiredMinorVersion() + ")";
  }
}
