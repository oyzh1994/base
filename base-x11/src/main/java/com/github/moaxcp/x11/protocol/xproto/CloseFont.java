package com.github.moaxcp.x11.protocol.xproto;

import com.github.moaxcp.x11.protocol.OneWayRequest;
import com.github.moaxcp.x11.protocol.X11Input;
import com.github.moaxcp.x11.protocol.X11Output;
import java.io.IOException;

public final class CloseFont implements OneWayRequest {
  public static final String PLUGIN_NAME = "xproto";
  public static final byte OPCODE = 46;
  private final int font;

  /**
   * 获取操作代码
   *
   * @return 获取到的操作代码
   */
  public byte getOpCode() {
    return OPCODE;
  }

  /**
   * 读取Close字体
   *
   * @param in in
   * @return 处理结果
   * @throws IOException 异常
   */
  public static CloseFont readCloseFont(X11Input in) throws IOException {
    CloseFont.CloseFontBuilder javaBuilder = CloseFont.builder();
    byte[] pad1 = in.readPad(1);
    short length = in.readCard16();
    int font = in.readCard32();
    javaBuilder.font(font);
    return javaBuilder.build();
  }

  @Override
  public void write(byte majorOpcode, X11Output out) throws IOException {
    out.writeCard8((byte) (Byte.toUnsignedInt(OPCODE)));
    out.writePad(1);
    out.writeCard16((short) getLength());
    out.writeCard32(font);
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


  public static class CloseFontBuilder {
    @java.lang.SuppressWarnings("all")
    private int font;

    /**
     * 获取大小
     *
     * @return 获取到的大小
     */
    public int getSize() {
      return 8;
    }

    /**
     * 构造CloseFontBuilder实例
     */
    @java.lang.SuppressWarnings("all")
    CloseFontBuilder() {
    }

    /**
     *
     * @param font 字体
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public CloseFont.CloseFontBuilder font(final int font) {
      this.font = font;
      return this;
    }

    /**
     * 构建
     *
     * @return 处理结果
     */
    @java.lang.SuppressWarnings("all")
    public CloseFont build() {
      return new CloseFont(this.font);
    }

    @java.lang.Override
    @java.lang.SuppressWarnings("all")
    public java.lang.String toString() {
      return "CloseFont.CloseFontBuilder(font=" + this.font + ")";
    }
  }

  /**
   * 构造CloseFont实例
   *
   * @param font 字体
   */
  @java.lang.SuppressWarnings("all")
  CloseFont(final int font) {
    this.font = font;
  }

  /**
   * 获取构建器
   *
   * @return 处理结果
   */
  @java.lang.SuppressWarnings("all")
  public static CloseFont.CloseFontBuilder builder() {
    return new CloseFont.CloseFontBuilder();
  }

  /**
   * 获取字体
   *
   * @return 获取到的字体
   */
  @java.lang.SuppressWarnings("all")
  public int getFont() {
    return this.font;
  }

  @java.lang.Override
  @java.lang.SuppressWarnings("all")
  public boolean equals(final java.lang.Object o) {
    if (o == this) return true;
    if (!(o instanceof CloseFont)) return false;
    final CloseFont other = (CloseFont) o;
    if (this.getFont() != other.getFont()) return false;
    return true;
  }

  @java.lang.Override
  @java.lang.SuppressWarnings("all")
  public int hashCode() {
    final int PRIME = 59;
    int result = 1;
    result = result * PRIME + this.getFont();
    return result;
  }

  @java.lang.Override
  @java.lang.SuppressWarnings("all")
  public java.lang.String toString() {
    return "CloseFont(font=" + this.getFont() + ")";
  }
}
