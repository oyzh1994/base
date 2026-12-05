package com.github.moaxcp.x11.protocol.sync;

import com.github.moaxcp.x11.protocol.X11Input;
import com.github.moaxcp.x11.protocol.X11Output;
import com.github.moaxcp.x11.protocol.XReply;
import java.io.IOException;

public final class QueryFenceReply implements XReply {
  public static final String PLUGIN_NAME = "sync";
  private final short sequenceNumber;
  private final boolean triggered;

  /**
   * 读取查询FenceReply
   *
   * @param pad1 pad1
   * @param sequenceNumber sequence数值
   * @param in in
   * @return 处理结果
   * @throws IOException 异常
   */
  public static QueryFenceReply readQueryFenceReply(byte pad1, short sequenceNumber, X11Input in) throws IOException {
    QueryFenceReply.QueryFenceReplyBuilder javaBuilder = QueryFenceReply.builder();
    int length = in.readCard32();
    boolean triggered = in.readBool();
    byte[] pad5 = in.readPad(23);
    javaBuilder.sequenceNumber(sequenceNumber);
    javaBuilder.triggered(triggered);
    return javaBuilder.build();
  }

  @Override
  public void write(X11Output out) throws IOException {
    out.writeCard8(getResponseCode());
    out.writePad(1);
    out.writeCard16(sequenceNumber);
    out.writeCard32(getLength());
    out.writeBool(triggered);
    out.writePad(23);
  }

  @Override
  public int getSize() {
    return 32;
  }

  /**
   * 获取Plugin名称
   *
   * @return 获取到的Plugin名称
   */
  public String getPluginName() {
    return PLUGIN_NAME;
  }


  public static class QueryFenceReplyBuilder {
    @java.lang.SuppressWarnings("all")
    private short sequenceNumber;
    @java.lang.SuppressWarnings("all")
    private boolean triggered;

    /**
     * 获取大小
     *
     * @return 获取到的大小
     */
    public int getSize() {
      return 32;
    }

    /**
     * 构造QueryFenceReplyBuilder实例
     */
    @java.lang.SuppressWarnings("all")
    QueryFenceReplyBuilder() {
    }

    /**
     *
     * @param sequenceNumber sequence数值
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public QueryFenceReply.QueryFenceReplyBuilder sequenceNumber(final short sequenceNumber) {
      this.sequenceNumber = sequenceNumber;
      return this;
    }

    /**
     *
     * @param triggered 参数
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public QueryFenceReply.QueryFenceReplyBuilder triggered(final boolean triggered) {
      this.triggered = triggered;
      return this;
    }

    /**
     * 构建
     *
     * @return 处理结果
     */
    @java.lang.SuppressWarnings("all")
    public QueryFenceReply build() {
      return new QueryFenceReply(this.sequenceNumber, this.triggered);
    }

    @java.lang.Override
    @java.lang.SuppressWarnings("all")
    public java.lang.String toString() {
      return "QueryFenceReply.QueryFenceReplyBuilder(sequenceNumber=" + this.sequenceNumber + ", triggered=" + this.triggered + ")";
    }
  }

  /**
   * 构造QueryFenceReply实例
   *
   * @param sequenceNumber sequence数值
   * @param triggered triggered
   */
  @java.lang.SuppressWarnings("all")
  QueryFenceReply(final short sequenceNumber, final boolean triggered) {
    this.sequenceNumber = sequenceNumber;
    this.triggered = triggered;
  }

  /**
   * 获取构建器
   *
   * @return 处理结果
   */
  @java.lang.SuppressWarnings("all")
  public static QueryFenceReply.QueryFenceReplyBuilder builder() {
    return new QueryFenceReply.QueryFenceReplyBuilder();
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
   * 判断是否为Triggered
   *
   * @return 是否满足条件
   */
  @java.lang.SuppressWarnings("all")
  public boolean isTriggered() {
    return this.triggered;
  }

  @java.lang.Override
  @java.lang.SuppressWarnings("all")
  public boolean equals(final java.lang.Object o) {
    if (o == this) return true;
    if (!(o instanceof QueryFenceReply)) return false;
    final QueryFenceReply other = (QueryFenceReply) o;
    if (this.getSequenceNumber() != other.getSequenceNumber()) return false;
    if (this.isTriggered() != other.isTriggered()) return false;
    return true;
  }

  @java.lang.Override
  @java.lang.SuppressWarnings("all")
  public int hashCode() {
    final int PRIME = 59;
    int result = 1;
    result = result * PRIME + this.getSequenceNumber();
    result = result * PRIME + (this.isTriggered() ? 79 : 97);
    return result;
  }

  @java.lang.Override
  @java.lang.SuppressWarnings("all")
  public java.lang.String toString() {
    return "QueryFenceReply(sequenceNumber=" + this.getSequenceNumber() + ", triggered=" + this.isTriggered() + ")";
  }
}
