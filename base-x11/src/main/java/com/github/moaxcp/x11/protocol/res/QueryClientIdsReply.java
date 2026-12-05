package com.github.moaxcp.x11.protocol.res;

import java.util.ArrayList;
import java.util.List;
import com.github.moaxcp.x11.protocol.X11Input;
import com.github.moaxcp.x11.protocol.X11Output;
import com.github.moaxcp.x11.protocol.XObject;
import com.github.moaxcp.x11.protocol.XReply;
import java.io.IOException;

public final class QueryClientIdsReply implements XReply {
  public static final String PLUGIN_NAME = "res";
  private final short sequenceNumber;
  private final List<ClientIdValue> ids;

  /**
   * 读取查询客户端IdsReply
   *
   * @param pad1 pad1
   * @param sequenceNumber sequence数值
   * @param in in
   * @return 处理结果
   * @throws IOException 异常
   */
  public static QueryClientIdsReply readQueryClientIdsReply(byte pad1, short sequenceNumber, X11Input in) throws IOException {
    QueryClientIdsReply.QueryClientIdsReplyBuilder javaBuilder = QueryClientIdsReply.builder();
    int length = in.readCard32();
    int numIds = in.readCard32();
    byte[] pad5 = in.readPad(20);
    List<ClientIdValue> ids = new ArrayList<>((int) (Integer.toUnsignedLong(numIds)));
    for (int i = 0; i < Integer.toUnsignedLong(numIds); i++) {
      ids.add(ClientIdValue.readClientIdValue(in));
    }
    javaBuilder.sequenceNumber(sequenceNumber);
    javaBuilder.ids(List.copyOf(ids));
    if (javaBuilder.getSize() < 32) {
      in.readPad(32 - javaBuilder.getSize());
    }
    in.readPadAlign(javaBuilder.getSize());
    return javaBuilder.build();
  }

  @Override
  public void write(X11Output out) throws IOException {
    out.writeCard8(getResponseCode());
    out.writePad(1);
    out.writeCard16(sequenceNumber);
    out.writeCard32(getLength());
    int numIds = ids.size();
    out.writeCard32(numIds);
    out.writePad(20);
    for (ClientIdValue t : ids) {
      t.write(out);
    }
    out.writePadAlign(getSize());
  }

  @Override
  public int getSize() {
    return 32 + XObject.sizeOf(ids);
  }

  /**
   * 获取Plugin名称
   *
   * @return 获取到的Plugin名称
   */
  public String getPluginName() {
    return PLUGIN_NAME;
  }


  public static class QueryClientIdsReplyBuilder {
    @java.lang.SuppressWarnings("all")
    private short sequenceNumber;
    @java.lang.SuppressWarnings("all")
    private List<ClientIdValue> ids;

    /**
     * 获取大小
     *
     * @return 获取到的大小
     */
    public int getSize() {
      return 32 + XObject.sizeOf(ids);
    }

    /**
     * 构造QueryClientIdsReplyBuilder实例
     */
    @java.lang.SuppressWarnings("all")
    QueryClientIdsReplyBuilder() {
    }

    /**
     *
     * @param sequenceNumber sequence数值
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public QueryClientIdsReply.QueryClientIdsReplyBuilder sequenceNumber(final short sequenceNumber) {
      this.sequenceNumber = sequenceNumber;
      return this;
    }

    /**
     *
     * @param ids 参数
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public QueryClientIdsReply.QueryClientIdsReplyBuilder ids(final List<ClientIdValue> ids) {
      if (ids == null) {
        throw new java.lang.NullPointerException("ids is marked non-null but is null");
      }
      this.ids = ids;
      return this;
    }

    /**
     * 构建
     *
     * @return 处理结果
     */
    @java.lang.SuppressWarnings("all")
    public QueryClientIdsReply build() {
      return new QueryClientIdsReply(this.sequenceNumber, this.ids);
    }

    @java.lang.Override
    @java.lang.SuppressWarnings("all")
    public java.lang.String toString() {
      return "QueryClientIdsReply.QueryClientIdsReplyBuilder(sequenceNumber=" + this.sequenceNumber + ", ids=" + this.ids + ")";
    }
  }

  /**
   * 构造QueryClientIdsReply实例
   *
   * @param sequenceNumber sequence数值
   * @param ids ids
   */
  @java.lang.SuppressWarnings("all")
  QueryClientIdsReply(final short sequenceNumber, final List<ClientIdValue> ids) {
    if (ids == null) {
      throw new java.lang.NullPointerException("ids is marked non-null but is null");
    }
    this.sequenceNumber = sequenceNumber;
    this.ids = ids;
  }

  /**
   * 获取构建器
   *
   * @return 处理结果
   */
  @java.lang.SuppressWarnings("all")
  public static QueryClientIdsReply.QueryClientIdsReplyBuilder builder() {
    return new QueryClientIdsReply.QueryClientIdsReplyBuilder();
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
   * 获取Ids
   *
   * @return 获取到的Ids
   */
  @java.lang.SuppressWarnings("all")
  public List<ClientIdValue> getIds() {
    return this.ids;
  }

  @java.lang.Override
  @java.lang.SuppressWarnings("all")
  public boolean equals(final java.lang.Object o) {
    if (o == this) return true;
    if (!(o instanceof QueryClientIdsReply)) return false;
    final QueryClientIdsReply other = (QueryClientIdsReply) o;
    if (this.getSequenceNumber() != other.getSequenceNumber()) return false;
    final java.lang.Object this$ids = this.getIds();
    final java.lang.Object other$ids = other.getIds();
    if (this$ids == null ? other$ids != null : !this$ids.equals(other$ids)) return false;
    return true;
  }

  @java.lang.Override
  @java.lang.SuppressWarnings("all")
  public int hashCode() {
    final int PRIME = 59;
    int result = 1;
    result = result * PRIME + this.getSequenceNumber();
    final java.lang.Object $ids = this.getIds();
    result = result * PRIME + ($ids == null ? 43 : $ids.hashCode());
    return result;
  }

  @java.lang.Override
  @java.lang.SuppressWarnings("all")
  public java.lang.String toString() {
    return "QueryClientIdsReply(sequenceNumber=" + this.getSequenceNumber() + ", ids=" + this.getIds() + ")";
  }
}
