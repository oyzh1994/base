package com.github.moaxcp.x11.protocol.sync;

import com.github.moaxcp.x11.protocol.TwoWayRequest;
import com.github.moaxcp.x11.protocol.X11Input;
import com.github.moaxcp.x11.protocol.X11Output;
import com.github.moaxcp.x11.protocol.XReplyFunction;
import java.io.IOException;

public final class QueryCounter implements TwoWayRequest<QueryCounterReply> {
  public static final String PLUGIN_NAME = "sync";
  public static final byte OPCODE = 5;
  private final int counter;

  /**
   * 获取ReplyFunction
   *
   * @return 获取到的ReplyFunction
   */
  public XReplyFunction<QueryCounterReply> getReplyFunction() {
    return (field, sequenceNumber, in) -> QueryCounterReply.readQueryCounterReply(field, sequenceNumber, in);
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
   * 读取查询计数器
   *
   * @param in in
   * @return 处理结果
   * @throws IOException 异常
   */
  public static QueryCounter readQueryCounter(X11Input in) throws IOException {
    QueryCounter.QueryCounterBuilder javaBuilder = QueryCounter.builder();
    byte majorOpcode = in.readCard8();
    short length = in.readCard16();
    int counter = in.readCard32();
    javaBuilder.counter(counter);
    return javaBuilder.build();
  }

  @Override
  public void write(byte majorOpcode, X11Output out) throws IOException {
    out.writeCard8(majorOpcode);
    out.writeCard8((byte) (Byte.toUnsignedInt(OPCODE)));
    out.writeCard16((short) getLength());
    out.writeCard32(counter);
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


  public static class QueryCounterBuilder {
    @java.lang.SuppressWarnings("all")
    private int counter;

    /**
     * 获取大小
     *
     * @return 获取到的大小
     */
    public int getSize() {
      return 8;
    }

    /**
     * 构造QueryCounterBuilder实例
     */
    @java.lang.SuppressWarnings("all")
    QueryCounterBuilder() {
    }

    /**
     *
     * @param counter 计数器
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public QueryCounter.QueryCounterBuilder counter(final int counter) {
      this.counter = counter;
      return this;
    }

    /**
     * 构建
     *
     * @return 处理结果
     */
    @java.lang.SuppressWarnings("all")
    public QueryCounter build() {
      return new QueryCounter(this.counter);
    }

    @java.lang.Override
    @java.lang.SuppressWarnings("all")
    public java.lang.String toString() {
      return "QueryCounter.QueryCounterBuilder(counter=" + this.counter + ")";
    }
  }

  /**
   * 构造QueryCounter实例
   *
   * @param counter 计数器
   */
  @java.lang.SuppressWarnings("all")
  QueryCounter(final int counter) {
    this.counter = counter;
  }

  /**
   * 获取构建器
   *
   * @return 处理结果
   */
  @java.lang.SuppressWarnings("all")
  public static QueryCounter.QueryCounterBuilder builder() {
    return new QueryCounter.QueryCounterBuilder();
  }

  /**
   * 获取计数器
   *
   * @return 获取到的计数器
   */
  @java.lang.SuppressWarnings("all")
  public int getCounter() {
    return this.counter;
  }

  @java.lang.Override
  @java.lang.SuppressWarnings("all")
  public boolean equals(final java.lang.Object o) {
    if (o == this) return true;
    if (!(o instanceof QueryCounter)) return false;
    final QueryCounter other = (QueryCounter) o;
    if (this.getCounter() != other.getCounter()) return false;
    return true;
  }

  @java.lang.Override
  @java.lang.SuppressWarnings("all")
  public int hashCode() {
    final int PRIME = 59;
    int result = 1;
    result = result * PRIME + this.getCounter();
    return result;
  }

  @java.lang.Override
  @java.lang.SuppressWarnings("all")
  public java.lang.String toString() {
    return "QueryCounter(counter=" + this.getCounter() + ")";
  }
}
