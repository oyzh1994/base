package com.github.moaxcp.x11.protocol.xproto;

import com.github.moaxcp.x11.protocol.TwoWayRequest;
import com.github.moaxcp.x11.protocol.X11Input;
import com.github.moaxcp.x11.protocol.X11Output;
import com.github.moaxcp.x11.protocol.XReplyFunction;
import java.io.IOException;

public final class GetWindowAttributes implements TwoWayRequest<GetWindowAttributesReply> {
  public static final String PLUGIN_NAME = "xproto";
  public static final byte OPCODE = 3;
  private final int window;

  /**
   * 获取ReplyFunction
   *
   * @return 获取到的ReplyFunction
   */
  public XReplyFunction<GetWindowAttributesReply> getReplyFunction() {
    return (field, sequenceNumber, in) -> GetWindowAttributesReply.readGetWindowAttributesReply(field, sequenceNumber, in);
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
   * 读取Get窗口属性
   *
   * @param in in
   * @return 处理结果
   * @throws IOException 异常
   */
  public static GetWindowAttributes readGetWindowAttributes(X11Input in) throws IOException {
    GetWindowAttributes.GetWindowAttributesBuilder javaBuilder = GetWindowAttributes.builder();
    byte[] pad1 = in.readPad(1);
    short length = in.readCard16();
    int window = in.readCard32();
    javaBuilder.window(window);
    return javaBuilder.build();
  }

  @Override
  public void write(byte majorOpcode, X11Output out) throws IOException {
    out.writeCard8((byte) (Byte.toUnsignedInt(OPCODE)));
    out.writePad(1);
    out.writeCard16((short) getLength());
    out.writeCard32(window);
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


  public static class GetWindowAttributesBuilder {
    @java.lang.SuppressWarnings("all")
    private int window;

    /**
     * 获取大小
     *
     * @return 获取到的大小
     */
    public int getSize() {
      return 8;
    }

    /**
     * 构造GetWindowAttributesBuilder实例
     */
    @java.lang.SuppressWarnings("all")
    GetWindowAttributesBuilder() {
    }

    /**
     *
     * @param window 窗口
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public GetWindowAttributes.GetWindowAttributesBuilder window(final int window) {
      this.window = window;
      return this;
    }

    /**
     * 构建
     *
     * @return 处理结果
     */
    @java.lang.SuppressWarnings("all")
    public GetWindowAttributes build() {
      return new GetWindowAttributes(this.window);
    }

    @java.lang.Override
    @java.lang.SuppressWarnings("all")
    public java.lang.String toString() {
      return "GetWindowAttributes.GetWindowAttributesBuilder(window=" + this.window + ")";
    }
  }

  /**
   * 构造GetWindowAttributes实例
   *
   * @param window 窗口
   */
  @java.lang.SuppressWarnings("all")
  GetWindowAttributes(final int window) {
    this.window = window;
  }

  /**
   * 获取构建器
   *
   * @return 处理结果
   */
  @java.lang.SuppressWarnings("all")
  public static GetWindowAttributes.GetWindowAttributesBuilder builder() {
    return new GetWindowAttributes.GetWindowAttributesBuilder();
  }

  /**
   * 获取窗口
   *
   * @return 获取到的窗口
   */
  @java.lang.SuppressWarnings("all")
  public int getWindow() {
    return this.window;
  }

  @java.lang.Override
  @java.lang.SuppressWarnings("all")
  public boolean equals(final java.lang.Object o) {
    if (o == this) return true;
    if (!(o instanceof GetWindowAttributes)) return false;
    final GetWindowAttributes other = (GetWindowAttributes) o;
    if (this.getWindow() != other.getWindow()) return false;
    return true;
  }

  @java.lang.Override
  @java.lang.SuppressWarnings("all")
  public int hashCode() {
    final int PRIME = 59;
    int result = 1;
    result = result * PRIME + this.getWindow();
    return result;
  }

  @java.lang.Override
  @java.lang.SuppressWarnings("all")
  public java.lang.String toString() {
    return "GetWindowAttributes(window=" + this.getWindow() + ")";
  }
}
