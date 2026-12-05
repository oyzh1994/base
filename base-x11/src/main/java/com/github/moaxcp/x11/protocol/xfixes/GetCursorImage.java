package com.github.moaxcp.x11.protocol.xfixes;

import com.github.moaxcp.x11.protocol.TwoWayRequest;
import com.github.moaxcp.x11.protocol.X11Input;
import com.github.moaxcp.x11.protocol.X11Output;
import com.github.moaxcp.x11.protocol.XReplyFunction;
import java.io.IOException;

public final class GetCursorImage implements TwoWayRequest<GetCursorImageReply> {
  public static final String PLUGIN_NAME = "xfixes";
  public static final byte OPCODE = 4;

  /**
   * 获取ReplyFunction
   *
   * @return 获取到的ReplyFunction
   */
  public XReplyFunction<GetCursorImageReply> getReplyFunction() {
    return (field, sequenceNumber, in) -> GetCursorImageReply.readGetCursorImageReply(field, sequenceNumber, in);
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
   * 读取GetCursor图片
   *
   * @param in in
   * @return 处理结果
   * @throws IOException 异常
   */
  public static GetCursorImage readGetCursorImage(X11Input in) throws IOException {
    GetCursorImage.GetCursorImageBuilder javaBuilder = GetCursorImage.builder();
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


  public static class GetCursorImageBuilder {
    /**
     * 获取大小
     *
     * @return 获取到的大小
     */
    public int getSize() {
      return 4;
    }

    /**
     * 构造GetCursorImageBuilder实例
     */
    @java.lang.SuppressWarnings("all")
    GetCursorImageBuilder() {
    }

    /**
     * 构建
     *
     * @return 处理结果
     */
    @java.lang.SuppressWarnings("all")
    public GetCursorImage build() {
      return new GetCursorImage();
    }

    @java.lang.Override
    @java.lang.SuppressWarnings("all")
    public java.lang.String toString() {
      return "GetCursorImage.GetCursorImageBuilder()";
    }
  }

  /**
   * 构造GetCursorImage实例
   */
  @java.lang.SuppressWarnings("all")
  GetCursorImage() {
  }

  /**
   * 获取构建器
   *
   * @return 处理结果
   */
  @java.lang.SuppressWarnings("all")
  public static GetCursorImage.GetCursorImageBuilder builder() {
    return new GetCursorImage.GetCursorImageBuilder();
  }

  @java.lang.Override
  @java.lang.SuppressWarnings("all")
  public boolean equals(final java.lang.Object o) {
    if (o == this) return true;
    if (!(o instanceof GetCursorImage)) return false;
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
    return "GetCursorImage()";
  }
}
