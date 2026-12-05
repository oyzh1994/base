package com.github.moaxcp.x11.protocol.xproto;

import com.github.moaxcp.x11.protocol.TwoWayRequest;
import com.github.moaxcp.x11.protocol.X11Input;
import com.github.moaxcp.x11.protocol.X11Output;
import com.github.moaxcp.x11.protocol.XReplyFunction;
import java.io.IOException;

public final class ListExtensions implements TwoWayRequest<ListExtensionsReply> {
  public static final String PLUGIN_NAME = "xproto";
  public static final byte OPCODE = 99;

  /**
   * 获取ReplyFunction
   *
   * @return 获取到的ReplyFunction
   */
  public XReplyFunction<ListExtensionsReply> getReplyFunction() {
    return (field, sequenceNumber, in) -> ListExtensionsReply.readListExtensionsReply(field, sequenceNumber, in);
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
   * 读取列表Extensions
   *
   * @param in in
   * @return 结果集合
   * @throws IOException 异常
   */
  public static ListExtensions readListExtensions(X11Input in) throws IOException {
    ListExtensions.ListExtensionsBuilder javaBuilder = ListExtensions.builder();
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


  public static class ListExtensionsBuilder {
    /**
     * 获取大小
     *
     * @return 获取到的大小
     */
    public int getSize() {
      return 4;
    }

    /**
     * 构造ListExtensionsBuilder实例
     */
    @java.lang.SuppressWarnings("all")
    ListExtensionsBuilder() {
    }

    /**
     * 构建
     *
     * @return 结果集合
     */
    @java.lang.SuppressWarnings("all")
    public ListExtensions build() {
      return new ListExtensions();
    }

    @java.lang.Override
    @java.lang.SuppressWarnings("all")
    public java.lang.String toString() {
      return "ListExtensions.ListExtensionsBuilder()";
    }
  }

  /**
   * 构造ListExtensions实例
   */
  @java.lang.SuppressWarnings("all")
  ListExtensions() {
  }

  /**
   * 获取构建器
   *
   * @return 结果集合
   */
  @java.lang.SuppressWarnings("all")
  public static ListExtensions.ListExtensionsBuilder builder() {
    return new ListExtensions.ListExtensionsBuilder();
  }

  @java.lang.Override
  @java.lang.SuppressWarnings("all")
  public boolean equals(final java.lang.Object o) {
    if (o == this) return true;
    if (!(o instanceof ListExtensions)) return false;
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
    return "ListExtensions()";
  }
}
