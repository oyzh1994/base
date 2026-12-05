package com.github.moaxcp.x11.protocol.render;

import com.github.moaxcp.x11.protocol.TwoWayRequest;
import com.github.moaxcp.x11.protocol.X11Input;
import com.github.moaxcp.x11.protocol.X11Output;
import com.github.moaxcp.x11.protocol.XReplyFunction;
import java.io.IOException;

public final class QueryPictFormats implements TwoWayRequest<QueryPictFormatsReply> {
  public static final String PLUGIN_NAME = "render";
  public static final byte OPCODE = 1;

  /**
   * 获取ReplyFunction
   *
   * @return 获取到的ReplyFunction
   */
  public XReplyFunction<QueryPictFormatsReply> getReplyFunction() {
    return (field, sequenceNumber, in) -> QueryPictFormatsReply.readQueryPictFormatsReply(field, sequenceNumber, in);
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
   * 读取查询PictFormats
   *
   * @param in in
   * @return 处理结果
   * @throws IOException 异常
   */
  public static QueryPictFormats readQueryPictFormats(X11Input in) throws IOException {
    QueryPictFormats.QueryPictFormatsBuilder javaBuilder = QueryPictFormats.builder();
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


  public static class QueryPictFormatsBuilder {
    /**
     * 获取大小
     *
     * @return 获取到的大小
     */
    public int getSize() {
      return 4;
    }

    /**
     * 构造QueryPictFormatsBuilder实例
     */
    @java.lang.SuppressWarnings("all")
    QueryPictFormatsBuilder() {
    }

    /**
     * 构建
     *
     * @return 处理结果
     */
    @java.lang.SuppressWarnings("all")
    public QueryPictFormats build() {
      return new QueryPictFormats();
    }

    @java.lang.Override
    @java.lang.SuppressWarnings("all")
    public java.lang.String toString() {
      return "QueryPictFormats.QueryPictFormatsBuilder()";
    }
  }

  /**
   * 构造QueryPictFormats实例
   */
  @java.lang.SuppressWarnings("all")
  QueryPictFormats() {
  }

  /**
   * 获取构建器
   *
   * @return 处理结果
   */
  @java.lang.SuppressWarnings("all")
  public static QueryPictFormats.QueryPictFormatsBuilder builder() {
    return new QueryPictFormats.QueryPictFormatsBuilder();
  }

  @java.lang.Override
  @java.lang.SuppressWarnings("all")
  public boolean equals(final java.lang.Object o) {
    if (o == this) return true;
    if (!(o instanceof QueryPictFormats)) return false;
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
    return "QueryPictFormats()";
  }
}
