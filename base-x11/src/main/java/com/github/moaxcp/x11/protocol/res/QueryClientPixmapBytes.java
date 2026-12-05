package com.github.moaxcp.x11.protocol.res;

import com.github.moaxcp.x11.protocol.TwoWayRequest;
import com.github.moaxcp.x11.protocol.X11Input;
import com.github.moaxcp.x11.protocol.X11Output;
import com.github.moaxcp.x11.protocol.XReplyFunction;
import java.io.IOException;

public final class QueryClientPixmapBytes implements TwoWayRequest<QueryClientPixmapBytesReply> {
  public static final String PLUGIN_NAME = "res";
  public static final byte OPCODE = 3;
  private final int xid;

  /**
   * 获取ReplyFunction
   *
   * @return 获取到的ReplyFunction
   */
  public XReplyFunction<QueryClientPixmapBytesReply> getReplyFunction() {
    return (field, sequenceNumber, in) -> QueryClientPixmapBytesReply.readQueryClientPixmapBytesReply(field, sequenceNumber, in);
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
   * 读取查询客户端Pixmap字节数组
   *
   * @param in in
   * @return 处理结果
   * @throws IOException 异常
   */
  public static QueryClientPixmapBytes readQueryClientPixmapBytes(X11Input in) throws IOException {
    QueryClientPixmapBytes.QueryClientPixmapBytesBuilder javaBuilder = QueryClientPixmapBytes.builder();
    byte majorOpcode = in.readCard8();
    short length = in.readCard16();
    int xid = in.readCard32();
    javaBuilder.xid(xid);
    return javaBuilder.build();
  }

  @Override
  public void write(byte majorOpcode, X11Output out) throws IOException {
    out.writeCard8(majorOpcode);
    out.writeCard8((byte) (Byte.toUnsignedInt(OPCODE)));
    out.writeCard16((short) getLength());
    out.writeCard32(xid);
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


  public static class QueryClientPixmapBytesBuilder {
    @java.lang.SuppressWarnings("all")
    private int xid;

    /**
     * 获取大小
     *
     * @return 获取到的大小
     */
    public int getSize() {
      return 8;
    }

    /**
     * 构造QueryClientPixmapBytesBuilder实例
     */
    @java.lang.SuppressWarnings("all")
    QueryClientPixmapBytesBuilder() {
    }

    /**
     *
     * @param xid 参数
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public QueryClientPixmapBytes.QueryClientPixmapBytesBuilder xid(final int xid) {
      this.xid = xid;
      return this;
    }

    /**
     * 构建
     *
     * @return 处理结果
     */
    @java.lang.SuppressWarnings("all")
    public QueryClientPixmapBytes build() {
      return new QueryClientPixmapBytes(this.xid);
    }

    @java.lang.Override
    @java.lang.SuppressWarnings("all")
    public java.lang.String toString() {
      return "QueryClientPixmapBytes.QueryClientPixmapBytesBuilder(xid=" + this.xid + ")";
    }
  }

  /**
   * 构造QueryClientPixmapBytes实例
   *
   * @param xid xid
   */
  @java.lang.SuppressWarnings("all")
  QueryClientPixmapBytes(final int xid) {
    this.xid = xid;
  }

  /**
   * 获取构建器
   *
   * @return 处理结果
   */
  @java.lang.SuppressWarnings("all")
  public static QueryClientPixmapBytes.QueryClientPixmapBytesBuilder builder() {
    return new QueryClientPixmapBytes.QueryClientPixmapBytesBuilder();
  }

  /**
   * 获取Xid
   *
   * @return 获取到的Xid
   */
  @java.lang.SuppressWarnings("all")
  public int getXid() {
    return this.xid;
  }

  @java.lang.Override
  @java.lang.SuppressWarnings("all")
  public boolean equals(final java.lang.Object o) {
    if (o == this) return true;
    if (!(o instanceof QueryClientPixmapBytes)) return false;
    final QueryClientPixmapBytes other = (QueryClientPixmapBytes) o;
    if (this.getXid() != other.getXid()) return false;
    return true;
  }

  @java.lang.Override
  @java.lang.SuppressWarnings("all")
  public int hashCode() {
    final int PRIME = 59;
    int result = 1;
    result = result * PRIME + this.getXid();
    return result;
  }

  @java.lang.Override
  @java.lang.SuppressWarnings("all")
  public java.lang.String toString() {
    return "QueryClientPixmapBytes(xid=" + this.getXid() + ")";
  }
}
