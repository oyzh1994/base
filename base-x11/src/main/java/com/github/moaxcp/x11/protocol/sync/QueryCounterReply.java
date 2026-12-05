package com.github.moaxcp.x11.protocol.sync;

import com.github.moaxcp.x11.protocol.X11Input;
import com.github.moaxcp.x11.protocol.X11Output;
import com.github.moaxcp.x11.protocol.XReply;
import java.io.IOException;

public final class QueryCounterReply implements XReply {
  public static final String PLUGIN_NAME = "sync";
  private final short sequenceNumber;
  private final Int64 counterValue;

  /**
   * 读取查询计数器Reply
   *
   * @param pad1 pad1
   * @param sequenceNumber sequence数值
   * @param in in
   * @return 处理结果
   * @throws IOException 异常
   */
  public static QueryCounterReply readQueryCounterReply(byte pad1, short sequenceNumber, X11Input in) throws IOException {
    QueryCounterReply.QueryCounterReplyBuilder javaBuilder = QueryCounterReply.builder();
    int length = in.readCard32();
    Int64 counterValue = Int64.readInt64(in);
    in.readPad(16);
    javaBuilder.sequenceNumber(sequenceNumber);
    javaBuilder.counterValue(counterValue);
    return javaBuilder.build();
  }

  @Override
  public void write(X11Output out) throws IOException {
    out.writeCard8(getResponseCode());
    out.writePad(1);
    out.writeCard16(sequenceNumber);
    out.writeCard32(getLength());
    counterValue.write(out);
  }

  @Override
  public int getSize() {
    return 16;
  }

  /**
   * 获取Plugin名称
   *
   * @return 获取到的Plugin名称
   */
  public String getPluginName() {
    return PLUGIN_NAME;
  }


  public static class QueryCounterReplyBuilder {
    @java.lang.SuppressWarnings("all")
    private short sequenceNumber;
    @java.lang.SuppressWarnings("all")
    private Int64 counterValue;

    /**
     * 获取大小
     *
     * @return 获取到的大小
     */
    public int getSize() {
      return 16;
    }

    /**
     * 构造QueryCounterReplyBuilder实例
     */
    @java.lang.SuppressWarnings("all")
    QueryCounterReplyBuilder() {
    }

    /**
     *
     * @param sequenceNumber sequence数值
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public QueryCounterReply.QueryCounterReplyBuilder sequenceNumber(final short sequenceNumber) {
      this.sequenceNumber = sequenceNumber;
      return this;
    }

    /**
     *
     * @param counterValue 计数器值
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public QueryCounterReply.QueryCounterReplyBuilder counterValue(final Int64 counterValue) {
      if (counterValue == null) {
        throw new java.lang.NullPointerException("counterValue is marked non-null but is null");
      }
      this.counterValue = counterValue;
      return this;
    }

    /**
     * 构建
     *
     * @return 处理结果
     */
    @java.lang.SuppressWarnings("all")
    public QueryCounterReply build() {
      return new QueryCounterReply(this.sequenceNumber, this.counterValue);
    }

    @java.lang.Override
    @java.lang.SuppressWarnings("all")
    public java.lang.String toString() {
      return "QueryCounterReply.QueryCounterReplyBuilder(sequenceNumber=" + this.sequenceNumber + ", counterValue=" + this.counterValue + ")";
    }
  }

  /**
   * 构造QueryCounterReply实例
   *
   * @param sequenceNumber sequence数值
   * @param counterValue 计数器值
   */
  @java.lang.SuppressWarnings("all")
  QueryCounterReply(final short sequenceNumber, final Int64 counterValue) {
    if (counterValue == null) {
      throw new java.lang.NullPointerException("counterValue is marked non-null but is null");
    }
    this.sequenceNumber = sequenceNumber;
    this.counterValue = counterValue;
  }

  /**
   * 获取构建器
   *
   * @return 处理结果
   */
  @java.lang.SuppressWarnings("all")
  public static QueryCounterReply.QueryCounterReplyBuilder builder() {
    return new QueryCounterReply.QueryCounterReplyBuilder();
  }

  /**
   * 获取Sequence数值
   *
   * @return 获取到的Sequence数值
   */
  @java.lang.SuppressWarnings("all")
  public short getSequenceNumber() {
    return this.sequenceNumber;
  }

  /**
   * 获取计数器值
   *
   * @return 获取到的计数器值
   */
  @java.lang.SuppressWarnings("all")
  public Int64 getCounterValue() {
    return this.counterValue;
  }

  @java.lang.Override
  @java.lang.SuppressWarnings("all")
  public boolean equals(final java.lang.Object o) {
    if (o == this) return true;
    if (!(o instanceof QueryCounterReply)) return false;
    final QueryCounterReply other = (QueryCounterReply) o;
    if (this.getSequenceNumber() != other.getSequenceNumber()) return false;
    final java.lang.Object this$counterValue = this.getCounterValue();
    final java.lang.Object other$counterValue = other.getCounterValue();
    if (this$counterValue == null ? other$counterValue != null : !this$counterValue.equals(other$counterValue)) return false;
    return true;
  }

  @java.lang.Override
  @java.lang.SuppressWarnings("all")
  public int hashCode() {
    final int PRIME = 59;
    int result = 1;
    result = result * PRIME + this.getSequenceNumber();
    final java.lang.Object $counterValue = this.getCounterValue();
    result = result * PRIME + ($counterValue == null ? 43 : $counterValue.hashCode());
    return result;
  }

  @java.lang.Override
  @java.lang.SuppressWarnings("all")
  public java.lang.String toString() {
    return "QueryCounterReply(sequenceNumber=" + this.getSequenceNumber() + ", counterValue=" + this.getCounterValue() + ")";
  }
}
