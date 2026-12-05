package com.github.moaxcp.x11.protocol.xproto;

import com.github.moaxcp.x11.protocol.OneWayRequest;
import com.github.moaxcp.x11.protocol.X11Input;
import com.github.moaxcp.x11.protocol.X11Output;
import java.io.IOException;

public final class UngrabPointer implements OneWayRequest {
  public static final String PLUGIN_NAME = "xproto";
  public static final byte OPCODE = 27;
  private final int time;

  /**
   * 获取操作代码
   *
   * @return 获取到的操作代码
   */
  public byte getOpCode() {
    return OPCODE;
  }

  /**
   * 读取UngrabPointer
   *
   * @param in in
   * @return 处理结果
   * @throws IOException 异常
   */
  public static UngrabPointer readUngrabPointer(X11Input in) throws IOException {
    UngrabPointer.UngrabPointerBuilder javaBuilder = UngrabPointer.builder();
    byte[] pad1 = in.readPad(1);
    short length = in.readCard16();
    int time = in.readCard32();
    javaBuilder.time(time);
    return javaBuilder.build();
  }

  @Override
  public void write(byte majorOpcode, X11Output out) throws IOException {
    out.writeCard8((byte) (Byte.toUnsignedInt(OPCODE)));
    out.writePad(1);
    out.writeCard16((short) getLength());
    out.writeCard32(time);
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


  public static class UngrabPointerBuilder {
    @java.lang.SuppressWarnings("all")
    private int time;

    /**
     * 获取大小
     *
     * @return 获取到的大小
     */
    public int getSize() {
      return 8;
    }

    /**
     * 构造UngrabPointerBuilder实例
     */
    @java.lang.SuppressWarnings("all")
    UngrabPointerBuilder() {
    }

    /**
     *
     * @param time 时间
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public UngrabPointer.UngrabPointerBuilder time(final int time) {
      this.time = time;
      return this;
    }

    /**
     * 构建
     *
     * @return 处理结果
     */
    @java.lang.SuppressWarnings("all")
    public UngrabPointer build() {
      return new UngrabPointer(this.time);
    }

    @java.lang.Override
    @java.lang.SuppressWarnings("all")
    public java.lang.String toString() {
      return "UngrabPointer.UngrabPointerBuilder(time=" + this.time + ")";
    }
  }

  /**
   * 构造UngrabPointer实例
   *
   * @param time 时间
   */
  @java.lang.SuppressWarnings("all")
  UngrabPointer(final int time) {
    this.time = time;
  }

  /**
   * 获取构建器
   *
   * @return 处理结果
   */
  @java.lang.SuppressWarnings("all")
  public static UngrabPointer.UngrabPointerBuilder builder() {
    return new UngrabPointer.UngrabPointerBuilder();
  }

  /**
   * 获取时间
   *
   * @return 获取到的时间
   */
  @java.lang.SuppressWarnings("all")
  public int getTime() {
    return this.time;
  }

  @java.lang.Override
  @java.lang.SuppressWarnings("all")
  public boolean equals(final java.lang.Object o) {
    if (o == this) return true;
    if (!(o instanceof UngrabPointer)) return false;
    final UngrabPointer other = (UngrabPointer) o;
    if (this.getTime() != other.getTime()) return false;
    return true;
  }

  @java.lang.Override
  @java.lang.SuppressWarnings("all")
  public int hashCode() {
    final int PRIME = 59;
    int result = 1;
    result = result * PRIME + this.getTime();
    return result;
  }

  @java.lang.Override
  @java.lang.SuppressWarnings("all")
  public java.lang.String toString() {
    return "UngrabPointer(time=" + this.getTime() + ")";
  }
}
