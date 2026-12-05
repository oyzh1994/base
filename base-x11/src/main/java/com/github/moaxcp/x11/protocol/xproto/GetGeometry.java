package com.github.moaxcp.x11.protocol.xproto;

import com.github.moaxcp.x11.protocol.TwoWayRequest;
import com.github.moaxcp.x11.protocol.X11Input;
import com.github.moaxcp.x11.protocol.X11Output;
import com.github.moaxcp.x11.protocol.XReplyFunction;
import java.io.IOException;

public final class GetGeometry implements TwoWayRequest<GetGeometryReply> {
  public static final String PLUGIN_NAME = "xproto";
  public static final byte OPCODE = 14;
  private final int drawable;

  /**
   * 获取ReplyFunction
   *
   * @return 获取到的ReplyFunction
   */
  public XReplyFunction<GetGeometryReply> getReplyFunction() {
    return (field, sequenceNumber, in) -> GetGeometryReply.readGetGeometryReply(field, sequenceNumber, in);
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
   * 读取GetGeometry
   *
   * @param in in
   * @return 处理结果
   * @throws IOException 异常
   */
  public static GetGeometry readGetGeometry(X11Input in) throws IOException {
    GetGeometry.GetGeometryBuilder javaBuilder = GetGeometry.builder();
    byte[] pad1 = in.readPad(1);
    short length = in.readCard16();
    int drawable = in.readCard32();
    javaBuilder.drawable(drawable);
    return javaBuilder.build();
  }

  @Override
  public void write(byte majorOpcode, X11Output out) throws IOException {
    out.writeCard8((byte) (Byte.toUnsignedInt(OPCODE)));
    out.writePad(1);
    out.writeCard16((short) getLength());
    out.writeCard32(drawable);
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


  public static class GetGeometryBuilder {
    @java.lang.SuppressWarnings("all")
    private int drawable;

    /**
     * 获取大小
     *
     * @return 获取到的大小
     */
    public int getSize() {
      return 8;
    }

    /**
     * 构造GetGeometryBuilder实例
     */
    @java.lang.SuppressWarnings("all")
    GetGeometryBuilder() {
    }

    /**
     *
     * @param drawable 参数
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public GetGeometry.GetGeometryBuilder drawable(final int drawable) {
      this.drawable = drawable;
      return this;
    }

    /**
     * 构建
     *
     * @return 处理结果
     */
    @java.lang.SuppressWarnings("all")
    public GetGeometry build() {
      return new GetGeometry(this.drawable);
    }

    @java.lang.Override
    @java.lang.SuppressWarnings("all")
    public java.lang.String toString() {
      return "GetGeometry.GetGeometryBuilder(drawable=" + this.drawable + ")";
    }
  }

  /**
   * 构造GetGeometry实例
   *
   * @param drawable drawable
   */
  @java.lang.SuppressWarnings("all")
  GetGeometry(final int drawable) {
    this.drawable = drawable;
  }

  /**
   * 获取构建器
   *
   * @return 处理结果
   */
  @java.lang.SuppressWarnings("all")
  public static GetGeometry.GetGeometryBuilder builder() {
    return new GetGeometry.GetGeometryBuilder();
  }

  /**
   * 获取Drawable
   *
   * @return 获取到的Drawable
   */
  @java.lang.SuppressWarnings("all")
  public int getDrawable() {
    return this.drawable;
  }

  @java.lang.Override
  @java.lang.SuppressWarnings("all")
  public boolean equals(final java.lang.Object o) {
    if (o == this) return true;
    if (!(o instanceof GetGeometry)) return false;
    final GetGeometry other = (GetGeometry) o;
    if (this.getDrawable() != other.getDrawable()) return false;
    return true;
  }

  @java.lang.Override
  @java.lang.SuppressWarnings("all")
  public int hashCode() {
    final int PRIME = 59;
    int result = 1;
    result = result * PRIME + this.getDrawable();
    return result;
  }

  @java.lang.Override
  @java.lang.SuppressWarnings("all")
  public java.lang.String toString() {
    return "GetGeometry(drawable=" + this.getDrawable() + ")";
  }
}
