package com.github.moaxcp.x11.protocol.randr;

import com.github.moaxcp.x11.protocol.TwoWayRequest;
import com.github.moaxcp.x11.protocol.X11Input;
import com.github.moaxcp.x11.protocol.X11Output;
import com.github.moaxcp.x11.protocol.XReplyFunction;
import java.io.IOException;

public final class QueryProviderProperty implements TwoWayRequest<QueryProviderPropertyReply> {
  public static final String PLUGIN_NAME = "randr";
  public static final byte OPCODE = 37;
  private final int provider;
  private final int property;

  /**
   * 获取ReplyFunction
   *
   * @return 获取到的ReplyFunction
   */
  public XReplyFunction<QueryProviderPropertyReply> getReplyFunction() {
    return (field, sequenceNumber, in) -> QueryProviderPropertyReply.readQueryProviderPropertyReply(field, sequenceNumber, in);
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
   * 读取查询Provider属性
   *
   * @param in in
   * @return 处理结果
   * @throws IOException 异常
   */
  public static QueryProviderProperty readQueryProviderProperty(X11Input in) throws IOException {
    QueryProviderProperty.QueryProviderPropertyBuilder javaBuilder = QueryProviderProperty.builder();
    byte majorOpcode = in.readCard8();
    short length = in.readCard16();
    int provider = in.readCard32();
    int property = in.readCard32();
    javaBuilder.provider(provider);
    javaBuilder.property(property);
    return javaBuilder.build();
  }

  @Override
  public void write(byte majorOpcode, X11Output out) throws IOException {
    out.writeCard8(majorOpcode);
    out.writeCard8((byte) (Byte.toUnsignedInt(OPCODE)));
    out.writeCard16((short) getLength());
    out.writeCard32(provider);
    out.writeCard32(property);
  }

  @Override
  public int getSize() {
    return 12;
  }

  /**
   * 获取Plugin名称
   *
   * @return 获取到的Plugin名称
   */
  public String getPluginName() {
    return PLUGIN_NAME;
  }


  public static class QueryProviderPropertyBuilder {
    @java.lang.SuppressWarnings("all")
    private int provider;
    @java.lang.SuppressWarnings("all")
    private int property;

    /**
     * 获取大小
     *
     * @return 获取到的大小
     */
    public int getSize() {
      return 12;
    }

    /**
     * 构造QueryProviderPropertyBuilder实例
     */
    @java.lang.SuppressWarnings("all")
    QueryProviderPropertyBuilder() {
    }

    /**
     *
     * @param provider 参数
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public QueryProviderProperty.QueryProviderPropertyBuilder provider(final int provider) {
      this.provider = provider;
      return this;
    }

    /**
     *
     * @param property 属性
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public QueryProviderProperty.QueryProviderPropertyBuilder property(final int property) {
      this.property = property;
      return this;
    }

    /**
     * 构建
     *
     * @return 处理结果
     */
    @java.lang.SuppressWarnings("all")
    public QueryProviderProperty build() {
      return new QueryProviderProperty(this.provider, this.property);
    }

    @java.lang.Override
    @java.lang.SuppressWarnings("all")
    public java.lang.String toString() {
      return "QueryProviderProperty.QueryProviderPropertyBuilder(provider=" + this.provider + ", property=" + this.property + ")";
    }
  }

  /**
   * 构造QueryProviderProperty实例
   *
   * @param provider provider
   * @param property 属性
   */
  @java.lang.SuppressWarnings("all")
  QueryProviderProperty(final int provider, final int property) {
    this.provider = provider;
    this.property = property;
  }

  /**
   * 获取构建器
   *
   * @return 处理结果
   */
  @java.lang.SuppressWarnings("all")
  public static QueryProviderProperty.QueryProviderPropertyBuilder builder() {
    return new QueryProviderProperty.QueryProviderPropertyBuilder();
  }

  /**
   * 获取Provider
   *
   * @return 获取到的Provider
   */
  @java.lang.SuppressWarnings("all")
  public int getProvider() {
    return this.provider;
  }

  /**
   * 获取属性
   *
   * @return 获取到的属性
   */
  @java.lang.SuppressWarnings("all")
  public int getProperty() {
    return this.property;
  }

  @java.lang.Override
  @java.lang.SuppressWarnings("all")
  public boolean equals(final java.lang.Object o) {
    if (o == this) return true;
    if (!(o instanceof QueryProviderProperty)) return false;
    final QueryProviderProperty other = (QueryProviderProperty) o;
    if (this.getProvider() != other.getProvider()) return false;
    if (this.getProperty() != other.getProperty()) return false;
    return true;
  }

  @java.lang.Override
  @java.lang.SuppressWarnings("all")
  public int hashCode() {
    final int PRIME = 59;
    int result = 1;
    result = result * PRIME + this.getProvider();
    result = result * PRIME + this.getProperty();
    return result;
  }

  @java.lang.Override
  @java.lang.SuppressWarnings("all")
  public java.lang.String toString() {
    return "QueryProviderProperty(provider=" + this.getProvider() + ", property=" + this.getProperty() + ")";
  }
}
