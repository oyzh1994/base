package com.github.moaxcp.x11.protocol.randr;

import com.github.moaxcp.x11.protocol.TwoWayRequest;
import com.github.moaxcp.x11.protocol.X11Input;
import com.github.moaxcp.x11.protocol.X11Output;
import com.github.moaxcp.x11.protocol.XReplyFunction;
import java.io.IOException;

public final class GetScreenResourcesCurrent implements TwoWayRequest<GetScreenResourcesCurrentReply> {
  public static final String PLUGIN_NAME = "randr";
  public static final byte OPCODE = 25;
  private final int window;

  /**
   * 获取ReplyFunction
   *
   * @return 获取到的ReplyFunction
   */
  public XReplyFunction<GetScreenResourcesCurrentReply> getReplyFunction() {
    return (field, sequenceNumber, in) -> GetScreenResourcesCurrentReply.readGetScreenResourcesCurrentReply(field, sequenceNumber, in);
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
   * 读取GetScreenResources当前
   *
   * @param in in
   * @return 处理结果
   * @throws IOException 异常
   */
  public static GetScreenResourcesCurrent readGetScreenResourcesCurrent(X11Input in) throws IOException {
    GetScreenResourcesCurrent.GetScreenResourcesCurrentBuilder javaBuilder = GetScreenResourcesCurrent.builder();
    byte majorOpcode = in.readCard8();
    short length = in.readCard16();
    int window = in.readCard32();
    javaBuilder.window(window);
    return javaBuilder.build();
  }

  @Override
  public void write(byte majorOpcode, X11Output out) throws IOException {
    out.writeCard8(majorOpcode);
    out.writeCard8((byte) (Byte.toUnsignedInt(OPCODE)));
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


  public static class GetScreenResourcesCurrentBuilder {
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
     * 构造GetScreenResourcesCurrentBuilder实例
     */
    @java.lang.SuppressWarnings("all")
    GetScreenResourcesCurrentBuilder() {
    }

    /**
     *
     * @param window 窗口
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public GetScreenResourcesCurrent.GetScreenResourcesCurrentBuilder window(final int window) {
      this.window = window;
      return this;
    }

    /**
     * 构建
     *
     * @return 处理结果
     */
    @java.lang.SuppressWarnings("all")
    public GetScreenResourcesCurrent build() {
      return new GetScreenResourcesCurrent(this.window);
    }

    @java.lang.Override
    @java.lang.SuppressWarnings("all")
    public java.lang.String toString() {
      return "GetScreenResourcesCurrent.GetScreenResourcesCurrentBuilder(window=" + this.window + ")";
    }
  }

  /**
   * 构造GetScreenResourcesCurrent实例
   *
   * @param window 窗口
   */
  @java.lang.SuppressWarnings("all")
  GetScreenResourcesCurrent(final int window) {
    this.window = window;
  }

  /**
   * 获取构建器
   *
   * @return 处理结果
   */
  @java.lang.SuppressWarnings("all")
  public static GetScreenResourcesCurrent.GetScreenResourcesCurrentBuilder builder() {
    return new GetScreenResourcesCurrent.GetScreenResourcesCurrentBuilder();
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
    if (!(o instanceof GetScreenResourcesCurrent)) return false;
    final GetScreenResourcesCurrent other = (GetScreenResourcesCurrent) o;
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
    return "GetScreenResourcesCurrent(window=" + this.getWindow() + ")";
  }
}
