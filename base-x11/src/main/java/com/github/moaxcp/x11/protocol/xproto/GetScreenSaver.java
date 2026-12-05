package com.github.moaxcp.x11.protocol.xproto;

import com.github.moaxcp.x11.protocol.TwoWayRequest;
import com.github.moaxcp.x11.protocol.X11Input;
import com.github.moaxcp.x11.protocol.X11Output;
import com.github.moaxcp.x11.protocol.XReplyFunction;
import java.io.IOException;

public final class GetScreenSaver implements TwoWayRequest<GetScreenSaverReply> {
  public static final String PLUGIN_NAME = "xproto";
  public static final byte OPCODE = 108;

  /**
   * 获取ReplyFunction
   *
   * @return 获取到的ReplyFunction
   */
  public XReplyFunction<GetScreenSaverReply> getReplyFunction() {
    return (field, sequenceNumber, in) -> GetScreenSaverReply.readGetScreenSaverReply(field, sequenceNumber, in);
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
   * 读取GetScreenSaver
   *
   * @param in in
   * @return 处理结果
   * @throws IOException 异常
   */
  public static GetScreenSaver readGetScreenSaver(X11Input in) throws IOException {
    GetScreenSaver.GetScreenSaverBuilder javaBuilder = GetScreenSaver.builder();
    byte[] pad1 = in.readPad(1);
    short length = in.readCard16();
    return javaBuilder.build();
  }

  @Override
  public void write(byte majorOpcode, X11Output out) throws IOException {
    out.writeCard8((byte) (Byte.toUnsignedInt(OPCODE)));
    out.writePad(1);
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


  public static class GetScreenSaverBuilder {
    /**
     * 获取大小
     *
     * @return 获取到的大小
     */
    public int getSize() {
      return 4;
    }

    /**
     * 构造GetScreenSaverBuilder实例
     */
    @java.lang.SuppressWarnings("all")
    GetScreenSaverBuilder() {
    }

    /**
     * 构建
     *
     * @return 处理结果
     */
    @java.lang.SuppressWarnings("all")
    public GetScreenSaver build() {
      return new GetScreenSaver();
    }

    @java.lang.Override
    @java.lang.SuppressWarnings("all")
    public java.lang.String toString() {
      return "GetScreenSaver.GetScreenSaverBuilder()";
    }
  }

  /**
   * 构造GetScreenSaver实例
   */
  @java.lang.SuppressWarnings("all")
  GetScreenSaver() {
  }

  /**
   * 获取构建器
   *
   * @return 处理结果
   */
  @java.lang.SuppressWarnings("all")
  public static GetScreenSaver.GetScreenSaverBuilder builder() {
    return new GetScreenSaver.GetScreenSaverBuilder();
  }

  @java.lang.Override
  @java.lang.SuppressWarnings("all")
  public boolean equals(final java.lang.Object o) {
    if (o == this) return true;
    if (!(o instanceof GetScreenSaver)) return false;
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
    return "GetScreenSaver()";
  }
}
