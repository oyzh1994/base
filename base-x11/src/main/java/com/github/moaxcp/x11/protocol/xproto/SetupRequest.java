package com.github.moaxcp.x11.protocol.xproto;

import com.github.moaxcp.x11.protocol.X11Input;
import com.github.moaxcp.x11.protocol.X11Output;
import com.github.moaxcp.x11.protocol.XObject;
import com.github.moaxcp.x11.protocol.XStruct;
import java.io.IOException;

public final class SetupRequest implements XStruct {
  public static final String PLUGIN_NAME = "xproto";
  private final byte byteOrder;
  private final short protocolMajorVersion;
  private final short protocolMinorVersion;
  private final byte[] authorizationProtocolName;
  private final byte[] authorizationProtocolData;

  /**
   * 读取Setup请求
   *
   * @param in in
   * @return 结果集合
   * @throws IOException 异常
   */
  public static SetupRequest readSetupRequest(X11Input in) throws IOException {
    SetupRequest.SetupRequestBuilder javaBuilder = SetupRequest.builder();
    byte byteOrder = in.readCard8();
    byte[] pad1 = in.readPad(1);
    short protocolMajorVersion = in.readCard16();
    short protocolMinorVersion = in.readCard16();
    short authorizationProtocolNameLen = in.readCard16();
    short authorizationProtocolDataLen = in.readCard16();
    byte[] pad6 = in.readPad(2);
    byte[] authorizationProtocolName = in.readChar(Short.toUnsignedInt(authorizationProtocolNameLen));
    in.readPadAlign(Short.toUnsignedInt(authorizationProtocolNameLen));
    byte[] authorizationProtocolData = in.readChar(Short.toUnsignedInt(authorizationProtocolDataLen));
    in.readPadAlign(Short.toUnsignedInt(authorizationProtocolDataLen));
    javaBuilder.byteOrder(byteOrder);
    javaBuilder.protocolMajorVersion(protocolMajorVersion);
    javaBuilder.protocolMinorVersion(protocolMinorVersion);
    javaBuilder.authorizationProtocolName(authorizationProtocolName);
    javaBuilder.authorizationProtocolData(authorizationProtocolData);
    return javaBuilder.build();
  }

  @Override
  public void write(X11Output out) throws IOException {
    out.writeCard8(byteOrder);
    out.writePad(1);
    out.writeCard16(protocolMajorVersion);
    out.writeCard16(protocolMinorVersion);
    short authorizationProtocolNameLen = (short) authorizationProtocolName.length;
    out.writeCard16(authorizationProtocolNameLen);
    short authorizationProtocolDataLen = (short) authorizationProtocolData.length;
    out.writeCard16(authorizationProtocolDataLen);
    out.writePad(2);
    out.writeChar(authorizationProtocolName);
    out.writePadAlign(Short.toUnsignedInt(authorizationProtocolNameLen));
    out.writeChar(authorizationProtocolData);
    out.writePadAlign(Short.toUnsignedInt(authorizationProtocolDataLen));
  }

  @Override
  public int getSize() {
    return 12 + 1 * authorizationProtocolName.length + XObject.getSizeForPadAlign(4, 1 * authorizationProtocolName.length) + 1 * authorizationProtocolData.length + XObject.getSizeForPadAlign(4, 1 * authorizationProtocolData.length);
  }

  /**
   * 获取Plugin名称
   *
   * @return 获取到的Plugin名称
   */
  public String getPluginName() {
    return PLUGIN_NAME;
  }


  public static class SetupRequestBuilder {
    @java.lang.SuppressWarnings("all")
    private byte byteOrder;
    @java.lang.SuppressWarnings("all")
    private short protocolMajorVersion;
    @java.lang.SuppressWarnings("all")
    private short protocolMinorVersion;
    @java.lang.SuppressWarnings("all")
    private byte[] authorizationProtocolName;
    @java.lang.SuppressWarnings("all")
    private byte[] authorizationProtocolData;

    /**
     * 获取大小
     *
     * @return 获取到的大小
     */
    public int getSize() {
      return 12 + 1 * authorizationProtocolName.length + XObject.getSizeForPadAlign(4, 1 * authorizationProtocolName.length) + 1 * authorizationProtocolData.length + XObject.getSizeForPadAlign(4, 1 * authorizationProtocolData.length);
    }

    /**
     * 构造SetupRequestBuilder实例
     */
    @java.lang.SuppressWarnings("all")
    SetupRequestBuilder() {
    }

    /**
     *
     * @param byteOrder 字节Order
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public SetupRequest.SetupRequestBuilder byteOrder(final byte byteOrder) {
      this.byteOrder = byteOrder;
      return this;
    }

    /**
     *
     * @param protocolMajorVersion protocolMajor版本
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public SetupRequest.SetupRequestBuilder protocolMajorVersion(final short protocolMajorVersion) {
      this.protocolMajorVersion = protocolMajorVersion;
      return this;
    }

    /**
     *
     * @param protocolMinorVersion protocolMinor版本
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public SetupRequest.SetupRequestBuilder protocolMinorVersion(final short protocolMinorVersion) {
      this.protocolMinorVersion = protocolMinorVersion;
      return this;
    }

    /**
     *
     * @param authorizationProtocolName authorizationProtocol名称
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public SetupRequest.SetupRequestBuilder authorizationProtocolName(final byte[] authorizationProtocolName) {
      if (authorizationProtocolName == null) {
        throw new java.lang.NullPointerException("authorizationProtocolName is marked non-null but is null");
      }
      this.authorizationProtocolName = authorizationProtocolName;
      return this;
    }

    /**
     *
     * @param authorizationProtocolData authorizationProtocol数据
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public SetupRequest.SetupRequestBuilder authorizationProtocolData(final byte[] authorizationProtocolData) {
      if (authorizationProtocolData == null) {
        throw new java.lang.NullPointerException("authorizationProtocolData is marked non-null but is null");
      }
      this.authorizationProtocolData = authorizationProtocolData;
      return this;
    }

    /**
     * 构建
     *
     * @return 结果集合
     */
    @java.lang.SuppressWarnings("all")
    public SetupRequest build() {
      return new SetupRequest(this.byteOrder, this.protocolMajorVersion, this.protocolMinorVersion, this.authorizationProtocolName, this.authorizationProtocolData);
    }

    @java.lang.Override
    @java.lang.SuppressWarnings("all")
    public java.lang.String toString() {
      return "SetupRequest.SetupRequestBuilder(byteOrder=" + this.byteOrder + ", protocolMajorVersion=" + this.protocolMajorVersion + ", protocolMinorVersion=" + this.protocolMinorVersion + ", authorizationProtocolName=" + java.util.Arrays.toString(this.authorizationProtocolName) + ", authorizationProtocolData=" + java.util.Arrays.toString(this.authorizationProtocolData) + ")";
    }
  }

  /**
   * 构造SetupRequest实例
   *
   * @param byteOrder 字节Order
   * @param protocolMajorVersion protocolMajor版本
   * @param protocolMinorVersion protocolMinor版本
   * @param authorizationProtocolName authorizationProtocol名称
   * @param authorizationProtocolData authorizationProtocol数据
   */
  @java.lang.SuppressWarnings("all")
  SetupRequest(final byte byteOrder, final short protocolMajorVersion, final short protocolMinorVersion, final byte[] authorizationProtocolName, final byte[] authorizationProtocolData) {
    if (authorizationProtocolName == null) {
      throw new java.lang.NullPointerException("authorizationProtocolName is marked non-null but is null");
    }
    if (authorizationProtocolData == null) {
      throw new java.lang.NullPointerException("authorizationProtocolData is marked non-null but is null");
    }
    this.byteOrder = byteOrder;
    this.protocolMajorVersion = protocolMajorVersion;
    this.protocolMinorVersion = protocolMinorVersion;
    this.authorizationProtocolName = authorizationProtocolName;
    this.authorizationProtocolData = authorizationProtocolData;
  }

  /**
   * 获取构建器
   *
   * @return 结果集合
   */
  @java.lang.SuppressWarnings("all")
  public static SetupRequest.SetupRequestBuilder builder() {
    return new SetupRequest.SetupRequestBuilder();
  }

  /**
   * 获取字节Order
   *
   * @return 获取到的字节Order
   */
  @java.lang.SuppressWarnings("all")
  public byte getByteOrder() {
    return this.byteOrder;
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
   * 获取AuthorizationProtocol名称
   *
   * @return 获取到的AuthorizationProtocol名称
   */
  @java.lang.SuppressWarnings("all")
  public byte[] getAuthorizationProtocolName() {
    return this.authorizationProtocolName;
  }

  /**
   * 获取AuthorizationProtocol数据
   *
   * @return 获取到的AuthorizationProtocol数据
   */
  @java.lang.SuppressWarnings("all")
  public byte[] getAuthorizationProtocolData() {
    return this.authorizationProtocolData;
  }

  @java.lang.Override
  @java.lang.SuppressWarnings("all")
  public boolean equals(final java.lang.Object o) {
    if (o == this) return true;
    if (!(o instanceof SetupRequest)) return false;
    final SetupRequest other = (SetupRequest) o;
    if (this.getByteOrder() != other.getByteOrder()) return false;
    if (this.getProtocolMajorVersion() != other.getProtocolMajorVersion()) return false;
    if (this.getProtocolMinorVersion() != other.getProtocolMinorVersion()) return false;
    if (!java.util.Arrays.equals(this.getAuthorizationProtocolName(), other.getAuthorizationProtocolName())) return false;
    if (!java.util.Arrays.equals(this.getAuthorizationProtocolData(), other.getAuthorizationProtocolData())) return false;
    return true;
  }

  @java.lang.Override
  @java.lang.SuppressWarnings("all")
  public int hashCode() {
    final int PRIME = 59;
    int result = 1;
    result = result * PRIME + this.getByteOrder();
    result = result * PRIME + this.getProtocolMajorVersion();
    result = result * PRIME + this.getProtocolMinorVersion();
    result = result * PRIME + java.util.Arrays.hashCode(this.getAuthorizationProtocolName());
    result = result * PRIME + java.util.Arrays.hashCode(this.getAuthorizationProtocolData());
    return result;
  }

  @java.lang.Override
  @java.lang.SuppressWarnings("all")
  public java.lang.String toString() {
    return "SetupRequest(byteOrder=" + this.getByteOrder() + ", protocolMajorVersion=" + this.getProtocolMajorVersion() + ", protocolMinorVersion=" + this.getProtocolMinorVersion() + ", authorizationProtocolName=" + java.util.Arrays.toString(this.getAuthorizationProtocolName()) + ", authorizationProtocolData=" + java.util.Arrays.toString(this.getAuthorizationProtocolData()) + ")";
  }
}
