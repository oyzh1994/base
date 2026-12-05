package com.github.moaxcp.x11.protocol.res;

import com.github.moaxcp.x11.protocol.TwoWayRequest;
import com.github.moaxcp.x11.protocol.X11Input;
import com.github.moaxcp.x11.protocol.X11Output;
import com.github.moaxcp.x11.protocol.XReplyFunction;
import java.io.IOException;

public final class QueryClientResources implements TwoWayRequest<QueryClientResourcesReply> {
  public static final String PLUGIN_NAME = "res";
  public static final byte OPCODE = 2;
  private final int xid;

  /**
   * 获取ReplyFunction
   *
   * @return 获取到的ReplyFunction
   */
  public XReplyFunction<QueryClientResourcesReply> getReplyFunction() {
    return (field, sequenceNumber, in) -> QueryClientResourcesReply.readQueryClientResourcesReply(field, sequenceNumber, in);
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
   * 读取查询客户端Resources
   *
   * @param in in
   * @return 处理结果
   * @throws IOException 异常
   */
  public static QueryClientResources readQueryClientResources(X11Input in) throws IOException {
    QueryClientResources.QueryClientResourcesBuilder javaBuilder = QueryClientResources.builder();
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


  public static class QueryClientResourcesBuilder {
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
     * 构造QueryClientResourcesBuilder实例
     */
    @java.lang.SuppressWarnings("all")
    QueryClientResourcesBuilder() {
    }

    /**
     *
     * @param xid 参数
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public QueryClientResources.QueryClientResourcesBuilder xid(final int xid) {
      this.xid = xid;
      return this;
    }

    /**
     * 构建
     *
     * @return 处理结果
     */
    @java.lang.SuppressWarnings("all")
    public QueryClientResources build() {
      return new QueryClientResources(this.xid);
    }

    @java.lang.Override
    @java.lang.SuppressWarnings("all")
    public java.lang.String toString() {
      return "QueryClientResources.QueryClientResourcesBuilder(xid=" + this.xid + ")";
    }
  }

  /**
   * 构造QueryClientResources实例
   *
   * @param xid xid
   */
  @java.lang.SuppressWarnings("all")
  QueryClientResources(final int xid) {
    this.xid = xid;
  }

  /**
   * 获取构建器
   *
   * @return 处理结果
   */
  @java.lang.SuppressWarnings("all")
  public static QueryClientResources.QueryClientResourcesBuilder builder() {
    return new QueryClientResources.QueryClientResourcesBuilder();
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
    if (!(o instanceof QueryClientResources)) return false;
    final QueryClientResources other = (QueryClientResources) o;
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
    return "QueryClientResources(xid=" + this.getXid() + ")";
  }
}
