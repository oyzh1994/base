package com.github.moaxcp.x11.protocol.xproto;

import com.github.moaxcp.x11.protocol.X11Input;
import com.github.moaxcp.x11.protocol.X11Output;
import com.github.moaxcp.x11.protocol.XObject;
import com.github.moaxcp.x11.protocol.XStruct;
import java.io.IOException;

public final class Host implements XStruct {
  public static final String PLUGIN_NAME = "xproto";
  private final byte family;
  private final byte[] address;

  /**
   * 读取主机
   *
   * @param in in
   * @return 处理结果
   * @throws IOException 异常
   */
  public static Host readHost(X11Input in) throws IOException {
    Host.HostBuilder javaBuilder = Host.builder();
    byte family = in.readCard8();
    byte[] pad1 = in.readPad(1);
    short addressLen = in.readCard16();
    byte[] address = in.readByte(Short.toUnsignedInt(addressLen));
    in.readPadAlign(Short.toUnsignedInt(addressLen));
    javaBuilder.family(family);
    javaBuilder.address(address);
    return javaBuilder.build();
  }

  @Override
  public void write(X11Output out) throws IOException {
    out.writeCard8(family);
    out.writePad(1);
    short addressLen = (short) address.length;
    out.writeCard16(addressLen);
    out.writeByte(address);
    out.writePadAlign(Short.toUnsignedInt(addressLen));
  }

  @Override
  public int getSize() {
    return 4 + 1 * address.length + XObject.getSizeForPadAlign(4, 1 * address.length);
  }

  /**
   * 获取Plugin名称
   *
   * @return 获取到的Plugin名称
   */
  public String getPluginName() {
    return PLUGIN_NAME;
  }


  public static class HostBuilder {
    @java.lang.SuppressWarnings("all")
    private byte family;
    @java.lang.SuppressWarnings("all")
    private byte[] address;

    /**
     * 获取family
     *
     * @param family family
     * @return 处理结果
     */
    public Host.HostBuilder family(Family family) {
      this.family = (byte) family.getValue();
      return this;
    }

    /**
     * 获取family
     *
     * @param family family
     * @return 处理结果
     */
    public Host.HostBuilder family(byte family) {
      this.family = family;
      return this;
    }

    /**
     * 获取大小
     *
     * @return 获取到的大小
     */
    public int getSize() {
      return 4 + 1 * address.length + XObject.getSizeForPadAlign(4, 1 * address.length);
    }

    /**
     * 构造HostBuilder实例
     */
    @java.lang.SuppressWarnings("all")
    HostBuilder() {
    }

    /**
     *
     * @param address 地址
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public Host.HostBuilder address(final byte[] address) {
      if (address == null) {
        throw new java.lang.NullPointerException("address is marked non-null but is null");
      }
      this.address = address;
      return this;
    }

    /**
     * 构建
     *
     * @return 处理结果
     */
    @java.lang.SuppressWarnings("all")
    public Host build() {
      return new Host(this.family, this.address);
    }

    @java.lang.Override
    @java.lang.SuppressWarnings("all")
    public java.lang.String toString() {
      return "Host.HostBuilder(family=" + this.family + ", address=" + java.util.Arrays.toString(this.address) + ")";
    }
  }

  /**
   * 构造Host实例
   *
   * @param family family
   * @param address 地址
   */
  @java.lang.SuppressWarnings("all")
  Host(final byte family, final byte[] address) {
    if (address == null) {
      throw new java.lang.NullPointerException("address is marked non-null but is null");
    }
    this.family = family;
    this.address = address;
  }

  /**
   * 获取构建器
   *
   * @return 处理结果
   */
  @java.lang.SuppressWarnings("all")
  public static Host.HostBuilder builder() {
    return new Host.HostBuilder();
  }

  /**
   * 获取Family
   *
   * @return 获取到的Family
   */
  @java.lang.SuppressWarnings("all")
  public byte getFamily() {
    return this.family;
  }

  /**
   * 获取地址
   *
   * @return 获取到的地址
   */
  @java.lang.SuppressWarnings("all")
  public byte[] getAddress() {
    return this.address;
  }

  @java.lang.Override
  @java.lang.SuppressWarnings("all")
  public boolean equals(final java.lang.Object o) {
    if (o == this) return true;
    if (!(o instanceof Host)) return false;
    final Host other = (Host) o;
    if (this.getFamily() != other.getFamily()) return false;
    if (!java.util.Arrays.equals(this.getAddress(), other.getAddress())) return false;
    return true;
  }

  @java.lang.Override
  @java.lang.SuppressWarnings("all")
  public int hashCode() {
    final int PRIME = 59;
    int result = 1;
    result = result * PRIME + this.getFamily();
    result = result * PRIME + java.util.Arrays.hashCode(this.getAddress());
    return result;
  }

  @java.lang.Override
  @java.lang.SuppressWarnings("all")
  public java.lang.String toString() {
    return "Host(family=" + this.getFamily() + ", address=" + java.util.Arrays.toString(this.getAddress()) + ")";
  }
}
