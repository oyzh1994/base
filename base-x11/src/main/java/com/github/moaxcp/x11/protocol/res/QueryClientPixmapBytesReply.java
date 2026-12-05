package com.github.moaxcp.x11.protocol.res;

import com.github.moaxcp.x11.protocol.X11Input;
import com.github.moaxcp.x11.protocol.X11Output;
import com.github.moaxcp.x11.protocol.XReply;
import java.io.IOException;

public final class QueryClientPixmapBytesReply implements XReply {
  public static final String PLUGIN_NAME = "res";
  private final short sequenceNumber;
  private final int bytes;
  private final int bytesOverflow;

  /**
   * 读取查询客户端Pixmap字节数组Reply
   *
   * @param pad1 pad1
   * @param sequenceNumber sequence数值
   * @param in in
   * @return 处理结果
   * @throws IOException 异常
   */
  public static QueryClientPixmapBytesReply readQueryClientPixmapBytesReply(byte pad1, short sequenceNumber, X11Input in) throws IOException {
    QueryClientPixmapBytesReply.QueryClientPixmapBytesReplyBuilder javaBuilder = QueryClientPixmapBytesReply.builder();
    int length = in.readCard32();
    int bytes = in.readCard32();
    int bytesOverflow = in.readCard32();
    in.readPad(16);
    javaBuilder.sequenceNumber(sequenceNumber);
    javaBuilder.bytes(bytes);
    javaBuilder.bytesOverflow(bytesOverflow);
    return javaBuilder.build();
  }

  @Override
  public void write(X11Output out) throws IOException {
    out.writeCard8(getResponseCode());
    out.writePad(1);
    out.writeCard16(sequenceNumber);
    out.writeCard32(getLength());
    out.writeCard32(bytes);
    out.writeCard32(bytesOverflow);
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


  public static class QueryClientPixmapBytesReplyBuilder {
    @java.lang.SuppressWarnings("all")
    private short sequenceNumber;
    @java.lang.SuppressWarnings("all")
    private int bytes;
    @java.lang.SuppressWarnings("all")
    private int bytesOverflow;

    /**
     * 获取大小
     *
     * @return 获取到的大小
     */
    public int getSize() {
      return 16;
    }

    /**
     * 构造QueryClientPixmapBytesReplyBuilder实例
     */
    @java.lang.SuppressWarnings("all")
    QueryClientPixmapBytesReplyBuilder() {
    }

    /**
     *
     * @param sequenceNumber sequence数值
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public QueryClientPixmapBytesReply.QueryClientPixmapBytesReplyBuilder sequenceNumber(final short sequenceNumber) {
      this.sequenceNumber = sequenceNumber;
      return this;
    }

    /**
     *
     * @param bytes 字节数组
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public QueryClientPixmapBytesReply.QueryClientPixmapBytesReplyBuilder bytes(final int bytes) {
      this.bytes = bytes;
      return this;
    }

    /**
     *
     * @param bytesOverflow 字节数组Overflow
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public QueryClientPixmapBytesReply.QueryClientPixmapBytesReplyBuilder bytesOverflow(final int bytesOverflow) {
      this.bytesOverflow = bytesOverflow;
      return this;
    }

    /**
     * 构建
     *
     * @return 处理结果
     */
    @java.lang.SuppressWarnings("all")
    public QueryClientPixmapBytesReply build() {
      return new QueryClientPixmapBytesReply(this.sequenceNumber, this.bytes, this.bytesOverflow);
    }

    @java.lang.Override
    @java.lang.SuppressWarnings("all")
    public java.lang.String toString() {
      return "QueryClientPixmapBytesReply.QueryClientPixmapBytesReplyBuilder(sequenceNumber=" + this.sequenceNumber + ", bytes=" + this.bytes + ", bytesOverflow=" + this.bytesOverflow + ")";
    }
  }

  /**
   * 构造QueryClientPixmapBytesReply实例
   *
   * @param sequenceNumber sequence数值
   * @param bytes 字节数组
   * @param bytesOverflow 字节数组Overflow
   */
  @java.lang.SuppressWarnings("all")
  QueryClientPixmapBytesReply(final short sequenceNumber, final int bytes, final int bytesOverflow) {
    this.sequenceNumber = sequenceNumber;
    this.bytes = bytes;
    this.bytesOverflow = bytesOverflow;
  }

  /**
   * 获取构建器
   *
   * @return 处理结果
   */
  @java.lang.SuppressWarnings("all")
  public static QueryClientPixmapBytesReply.QueryClientPixmapBytesReplyBuilder builder() {
    return new QueryClientPixmapBytesReply.QueryClientPixmapBytesReplyBuilder();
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
   * 获取字节数组
   *
   * @return 获取到的字节数组
   */
  @java.lang.SuppressWarnings("all")
  public int getBytes() {
    return this.bytes;
  }

  /**
   * 获取字节数组Overflow
   *
   * @return 获取到的字节数组Overflow
   */
  @java.lang.SuppressWarnings("all")
  public int getBytesOverflow() {
    return this.bytesOverflow;
  }

  @java.lang.Override
  @java.lang.SuppressWarnings("all")
  public boolean equals(final java.lang.Object o) {
    if (o == this) return true;
    if (!(o instanceof QueryClientPixmapBytesReply)) return false;
    final QueryClientPixmapBytesReply other = (QueryClientPixmapBytesReply) o;
    if (this.getSequenceNumber() != other.getSequenceNumber()) return false;
    if (this.getBytes() != other.getBytes()) return false;
    if (this.getBytesOverflow() != other.getBytesOverflow()) return false;
    return true;
  }

  @java.lang.Override
  @java.lang.SuppressWarnings("all")
  public int hashCode() {
    final int PRIME = 59;
    int result = 1;
    result = result * PRIME + this.getSequenceNumber();
    result = result * PRIME + this.getBytes();
    result = result * PRIME + this.getBytesOverflow();
    return result;
  }

  @java.lang.Override
  @java.lang.SuppressWarnings("all")
  public java.lang.String toString() {
    return "QueryClientPixmapBytesReply(sequenceNumber=" + this.getSequenceNumber() + ", bytes=" + this.getBytes() + ", bytesOverflow=" + this.getBytesOverflow() + ")";
  }
}
