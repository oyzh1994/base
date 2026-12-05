package com.github.moaxcp.x11.protocol.randr;

import com.github.moaxcp.x11.protocol.TwoWayRequest;
import com.github.moaxcp.x11.protocol.X11Input;
import com.github.moaxcp.x11.protocol.X11Output;
import com.github.moaxcp.x11.protocol.XReplyFunction;
import java.io.IOException;

public final class GetPanning implements TwoWayRequest<GetPanningReply> {
  public static final String PLUGIN_NAME = "randr";
  public static final byte OPCODE = 28;
  private final int crtc;

  /**
   * 获取ReplyFunction
   *
   * @return 获取到的ReplyFunction
   */
  public XReplyFunction<GetPanningReply> getReplyFunction() {
    return (field, sequenceNumber, in) -> GetPanningReply.readGetPanningReply(field, sequenceNumber, in);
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
   * 读取GetPanning
   *
   * @param in in
   * @return 处理结果
   * @throws IOException 异常
   */
  public static GetPanning readGetPanning(X11Input in) throws IOException {
    GetPanning.GetPanningBuilder javaBuilder = GetPanning.builder();
    byte majorOpcode = in.readCard8();
    short length = in.readCard16();
    int crtc = in.readCard32();
    javaBuilder.crtc(crtc);
    return javaBuilder.build();
  }

  @Override
  public void write(byte majorOpcode, X11Output out) throws IOException {
    out.writeCard8(majorOpcode);
    out.writeCard8((byte) (Byte.toUnsignedInt(OPCODE)));
    out.writeCard16((short) getLength());
    out.writeCard32(crtc);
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


  public static class GetPanningBuilder {
    @java.lang.SuppressWarnings("all")
    private int crtc;

    /**
     * 获取大小
     *
     * @return 获取到的大小
     */
    public int getSize() {
      return 8;
    }

    /**
     * 构造GetPanningBuilder实例
     */
    @java.lang.SuppressWarnings("all")
    GetPanningBuilder() {
    }

    /**
     *
     * @param crtc 参数
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public GetPanning.GetPanningBuilder crtc(final int crtc) {
      this.crtc = crtc;
      return this;
    }

    /**
     * 构建
     *
     * @return 处理结果
     */
    @java.lang.SuppressWarnings("all")
    public GetPanning build() {
      return new GetPanning(this.crtc);
    }

    @java.lang.Override
    @java.lang.SuppressWarnings("all")
    public java.lang.String toString() {
      return "GetPanning.GetPanningBuilder(crtc=" + this.crtc + ")";
    }
  }

  /**
   * 构造GetPanning实例
   *
   * @param crtc crtc
   */
  @java.lang.SuppressWarnings("all")
  GetPanning(final int crtc) {
    this.crtc = crtc;
  }

  /**
   * 获取构建器
   *
   * @return 处理结果
   */
  @java.lang.SuppressWarnings("all")
  public static GetPanning.GetPanningBuilder builder() {
    return new GetPanning.GetPanningBuilder();
  }

  /**
   * 获取Crtc
   *
   * @return 获取到的Crtc
   */
  @java.lang.SuppressWarnings("all")
  public int getCrtc() {
    return this.crtc;
  }

  @java.lang.Override
  @java.lang.SuppressWarnings("all")
  public boolean equals(final java.lang.Object o) {
    if (o == this) return true;
    if (!(o instanceof GetPanning)) return false;
    final GetPanning other = (GetPanning) o;
    if (this.getCrtc() != other.getCrtc()) return false;
    return true;
  }

  @java.lang.Override
  @java.lang.SuppressWarnings("all")
  public int hashCode() {
    final int PRIME = 59;
    int result = 1;
    result = result * PRIME + this.getCrtc();
    return result;
  }

  @java.lang.Override
  @java.lang.SuppressWarnings("all")
  public java.lang.String toString() {
    return "GetPanning(crtc=" + this.getCrtc() + ")";
  }
}
