package com.github.moaxcp.x11.protocol.res;

import java.util.ArrayList;
import java.util.List;
import com.github.moaxcp.x11.protocol.TwoWayRequest;
import com.github.moaxcp.x11.protocol.X11Input;
import com.github.moaxcp.x11.protocol.X11Output;
import com.github.moaxcp.x11.protocol.XObject;
import com.github.moaxcp.x11.protocol.XReplyFunction;
import java.io.IOException;

public final class QueryResourceBytes implements TwoWayRequest<QueryResourceBytesReply> {
  public static final String PLUGIN_NAME = "res";
  public static final byte OPCODE = 5;
  private final int client;
  private final List<ResourceIdSpec> specs;

  /**
   * 获取ReplyFunction
   *
   * @return 获取到的ReplyFunction
   */
  public XReplyFunction<QueryResourceBytesReply> getReplyFunction() {
    return (field, sequenceNumber, in) -> QueryResourceBytesReply.readQueryResourceBytesReply(field, sequenceNumber, in);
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
   * 读取查询Resource字节数组
   *
   * @param in in
   * @return 处理结果
   * @throws IOException 异常
   */
  public static QueryResourceBytes readQueryResourceBytes(X11Input in) throws IOException {
    QueryResourceBytes.QueryResourceBytesBuilder javaBuilder = QueryResourceBytes.builder();
    byte majorOpcode = in.readCard8();
    short length = in.readCard16();
    int client = in.readCard32();
    int numSpecs = in.readCard32();
    List<ResourceIdSpec> specs = new ArrayList<>((int) (Integer.toUnsignedLong(numSpecs)));
    for (int i = 0; i < Integer.toUnsignedLong(numSpecs); i++) {
      specs.add(ResourceIdSpec.readResourceIdSpec(in));
    }
    javaBuilder.client(client);
    javaBuilder.specs(List.copyOf(specs));
    in.readPadAlign(javaBuilder.getSize());
    return javaBuilder.build();
  }

  @Override
  public void write(byte majorOpcode, X11Output out) throws IOException {
    out.writeCard8(majorOpcode);
    out.writeCard8((byte) (Byte.toUnsignedInt(OPCODE)));
    out.writeCard16((short) getLength());
    out.writeCard32(client);
    int numSpecs = specs.size();
    out.writeCard32(numSpecs);
    for (ResourceIdSpec t : specs) {
      t.write(out);
    }
    out.writePadAlign(getSize());
  }

  @Override
  public int getSize() {
    return 12 + XObject.sizeOf(specs);
  }

  /**
   * 获取Plugin名称
   *
   * @return 获取到的Plugin名称
   */
  public String getPluginName() {
    return PLUGIN_NAME;
  }


  public static class QueryResourceBytesBuilder {
    @java.lang.SuppressWarnings("all")
    private int client;
    @java.lang.SuppressWarnings("all")
    private List<ResourceIdSpec> specs;

    /**
     * 获取大小
     *
     * @return 获取到的大小
     */
    public int getSize() {
      return 12 + XObject.sizeOf(specs);
    }

    /**
     * 构造QueryResourceBytesBuilder实例
     */
    @java.lang.SuppressWarnings("all")
    QueryResourceBytesBuilder() {
    }

    /**
     *
     * @param client 客户端
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public QueryResourceBytes.QueryResourceBytesBuilder client(final int client) {
      this.client = client;
      return this;
    }

    /**
     *
     * @param specs 参数
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public QueryResourceBytes.QueryResourceBytesBuilder specs(final List<ResourceIdSpec> specs) {
      if (specs == null) {
        throw new java.lang.NullPointerException("specs is marked non-null but is null");
      }
      this.specs = specs;
      return this;
    }

    /**
     * 构建
     *
     * @return 处理结果
     */
    @java.lang.SuppressWarnings("all")
    public QueryResourceBytes build() {
      return new QueryResourceBytes(this.client, this.specs);
    }

    @java.lang.Override
    @java.lang.SuppressWarnings("all")
    public java.lang.String toString() {
      return "QueryResourceBytes.QueryResourceBytesBuilder(client=" + this.client + ", specs=" + this.specs + ")";
    }
  }

  /**
   * 构造QueryResourceBytes实例
   *
   * @param client 客户端
   * @param specs specs
   */
  @java.lang.SuppressWarnings("all")
  QueryResourceBytes(final int client, final List<ResourceIdSpec> specs) {
    if (specs == null) {
      throw new java.lang.NullPointerException("specs is marked non-null but is null");
    }
    this.client = client;
    this.specs = specs;
  }

  /**
   * 获取构建器
   *
   * @return 处理结果
   */
  @java.lang.SuppressWarnings("all")
  public static QueryResourceBytes.QueryResourceBytesBuilder builder() {
    return new QueryResourceBytes.QueryResourceBytesBuilder();
  }

  /**
   * 获取客户端
   *
   * @return 获取到的客户端
   */
  @java.lang.SuppressWarnings("all")
  public int getClient() {
    return this.client;
  }

  /**
   * 获取Specs
   *
   * @return 获取到的Specs
   */
  @java.lang.SuppressWarnings("all")
  public List<ResourceIdSpec> getSpecs() {
    return this.specs;
  }

  @java.lang.Override
  @java.lang.SuppressWarnings("all")
  public boolean equals(final java.lang.Object o) {
    if (o == this) return true;
    if (!(o instanceof QueryResourceBytes)) return false;
    final QueryResourceBytes other = (QueryResourceBytes) o;
    if (this.getClient() != other.getClient()) return false;
    final java.lang.Object this$specs = this.getSpecs();
    final java.lang.Object other$specs = other.getSpecs();
    if (this$specs == null ? other$specs != null : !this$specs.equals(other$specs)) return false;
    return true;
  }

  @java.lang.Override
  @java.lang.SuppressWarnings("all")
  public int hashCode() {
    final int PRIME = 59;
    int result = 1;
    result = result * PRIME + this.getClient();
    final java.lang.Object $specs = this.getSpecs();
    result = result * PRIME + ($specs == null ? 43 : $specs.hashCode());
    return result;
  }

  @java.lang.Override
  @java.lang.SuppressWarnings("all")
  public java.lang.String toString() {
    return "QueryResourceBytes(client=" + this.getClient() + ", specs=" + this.getSpecs() + ")";
  }
}
