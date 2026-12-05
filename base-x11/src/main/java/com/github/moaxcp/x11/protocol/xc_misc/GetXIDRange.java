package com.github.moaxcp.x11.protocol.xc_misc;

import com.github.moaxcp.x11.protocol.TwoWayRequest;
import com.github.moaxcp.x11.protocol.X11Input;
import com.github.moaxcp.x11.protocol.X11Output;
import com.github.moaxcp.x11.protocol.XReplyFunction;
import java.io.IOException;

public final class GetXIDRange implements TwoWayRequest<GetXIDRangeReply> {
  public static final String PLUGIN_NAME = "xc_misc";
  public static final byte OPCODE = 1;

  /**
   * 获取ReplyFunction
   *
   * @return 获取到的ReplyFunction
   */
  public XReplyFunction<GetXIDRangeReply> getReplyFunction() {
    return (field, sequenceNumber, in) -> GetXIDRangeReply.readGetXIDRangeReply(field, sequenceNumber, in);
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
   * 读取GetXID范围
   *
   * @param in in
   * @return 处理结果
   * @throws IOException 异常
   */
  public static GetXIDRange readGetXIDRange(X11Input in) throws IOException {
    GetXIDRange.GetXIDRangeBuilder javaBuilder = GetXIDRange.builder();
    byte majorOpcode = in.readCard8();
    short length = in.readCard16();
    return javaBuilder.build();
  }

  @Override
  public void write(byte majorOpcode, X11Output out) throws IOException {
    out.writeCard8(majorOpcode);
    out.writeCard8((byte) (Byte.toUnsignedInt(OPCODE)));
    out.writeCard16((short) getLength());
  }

  @Override
  public int getSize() {
    return 4;
  }

  /**
   * 获取Plugin名称
   *
   * @return 获取到的Plugin名称
   */
  public String getPluginName() {
    return PLUGIN_NAME;
  }


  public static class GetXIDRangeBuilder {
    /**
     * 获取大小
     *
     * @return 获取到的大小
     */
    public int getSize() {
      return 4;
    }

    /**
     * 构造GetXIDRangeBuilder实例
     */
    @java.lang.SuppressWarnings("all")
    GetXIDRangeBuilder() {
    }

    /**
     * 构建
     *
     * @return 处理结果
     */
    @java.lang.SuppressWarnings("all")
    public GetXIDRange build() {
      return new GetXIDRange();
    }

    @java.lang.Override
    @java.lang.SuppressWarnings("all")
    public java.lang.String toString() {
      return "GetXIDRange.GetXIDRangeBuilder()";
    }
  }

  /**
   * 构造GetXIDRange实例
   */
  @java.lang.SuppressWarnings("all")
  GetXIDRange() {
  }

  /**
   * 获取构建器
   *
   * @return 处理结果
   */
  @java.lang.SuppressWarnings("all")
  public static GetXIDRange.GetXIDRangeBuilder builder() {
    return new GetXIDRange.GetXIDRangeBuilder();
  }

  @java.lang.Override
  @java.lang.SuppressWarnings("all")
  public boolean equals(final java.lang.Object o) {
    if (o == this) return true;
    if (!(o instanceof GetXIDRange)) return false;
    return true;
  }

  @java.lang.Override
  @java.lang.SuppressWarnings("all")
  public int hashCode() {
    final int result = 1;
    return result;
  }

  @java.lang.Override
  @java.lang.SuppressWarnings("all")
  public java.lang.String toString() {
    return "GetXIDRange()";
  }
}
