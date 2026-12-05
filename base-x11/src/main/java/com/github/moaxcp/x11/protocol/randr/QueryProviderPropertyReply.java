package com.github.moaxcp.x11.protocol.randr;

import com.github.moaxcp.x11.protocol.X11Input;
import com.github.moaxcp.x11.protocol.X11Output;
import com.github.moaxcp.x11.protocol.XReply;
import java.io.IOException;

public final class QueryProviderPropertyReply implements XReply {
  public static final String PLUGIN_NAME = "randr";
  private final short sequenceNumber;
  private final boolean pending;
  private final boolean range;
  private final boolean immutable;
  private final int[] validValues;

  /**
   * 读取查询Provider属性Reply
   *
   * @param pad1 pad1
   * @param sequenceNumber sequence数值
   * @param in in
   * @return 处理结果
   * @throws IOException 异常
   */
  public static QueryProviderPropertyReply readQueryProviderPropertyReply(byte pad1, short sequenceNumber, X11Input in) throws IOException {
    QueryProviderPropertyReply.QueryProviderPropertyReplyBuilder javaBuilder = QueryProviderPropertyReply.builder();
    int length = in.readCard32();
    boolean pending = in.readBool();
    boolean range = in.readBool();
    boolean immutable = in.readBool();
    byte[] pad7 = in.readPad(21);
    int[] validValues = in.readInt32((int) (Integer.toUnsignedLong(length)));
    javaBuilder.sequenceNumber(sequenceNumber);
    javaBuilder.pending(pending);
    javaBuilder.range(range);
    javaBuilder.immutable(immutable);
    javaBuilder.validValues(validValues);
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
    int length = validValues.length;
    out.writeCard32(getLength());
    out.writeBool(pending);
    out.writeBool(range);
    out.writeBool(immutable);
    out.writePad(21);
    out.writeInt32(validValues);
    out.writePadAlign(getSize());
  }

  @Override
  public int getSize() {
    return 32 + 4 * validValues.length;
  }

  /**
   * 获取Plugin名称
   *
   * @return 获取到的Plugin名称
   */
  public String getPluginName() {
    return PLUGIN_NAME;
  }


  public static class QueryProviderPropertyReplyBuilder {
    @java.lang.SuppressWarnings("all")
    private short sequenceNumber;
    @java.lang.SuppressWarnings("all")
    private boolean pending;
    @java.lang.SuppressWarnings("all")
    private boolean range;
    @java.lang.SuppressWarnings("all")
    private boolean immutable;
    @java.lang.SuppressWarnings("all")
    private int[] validValues;

    /**
     * 获取大小
     *
     * @return 获取到的大小
     */
    public int getSize() {
      return 32 + 4 * validValues.length;
    }

    /**
     * 构造QueryProviderPropertyReplyBuilder实例
     */
    @java.lang.SuppressWarnings("all")
    QueryProviderPropertyReplyBuilder() {
    }

    /**
     *
     * @param sequenceNumber sequence数值
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public QueryProviderPropertyReply.QueryProviderPropertyReplyBuilder sequenceNumber(final short sequenceNumber) {
      this.sequenceNumber = sequenceNumber;
      return this;
    }

    /**
     *
     * @param pending 参数
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public QueryProviderPropertyReply.QueryProviderPropertyReplyBuilder pending(final boolean pending) {
      this.pending = pending;
      return this;
    }

    /**
     *
     * @param range 范围
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public QueryProviderPropertyReply.QueryProviderPropertyReplyBuilder range(final boolean range) {
      this.range = range;
      return this;
    }

    /**
     *
     * @param immutable 参数
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public QueryProviderPropertyReply.QueryProviderPropertyReplyBuilder immutable(final boolean immutable) {
      this.immutable = immutable;
      return this;
    }

    /**
     *
     * @param validValues valid值列表
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public QueryProviderPropertyReply.QueryProviderPropertyReplyBuilder validValues(final int[] validValues) {
      if (validValues == null) {
        throw new java.lang.NullPointerException("validValues is marked non-null but is null");
      }
      this.validValues = validValues;
      return this;
    }

    /**
     * 构建
     *
     * @return 处理结果
     */
    @java.lang.SuppressWarnings("all")
    public QueryProviderPropertyReply build() {
      return new QueryProviderPropertyReply(this.sequenceNumber, this.pending, this.range, this.immutable, this.validValues);
    }

    @java.lang.Override
    @java.lang.SuppressWarnings("all")
    public java.lang.String toString() {
      return "QueryProviderPropertyReply.QueryProviderPropertyReplyBuilder(sequenceNumber=" + this.sequenceNumber + ", pending=" + this.pending + ", range=" + this.range + ", immutable=" + this.immutable + ", validValues=" + java.util.Arrays.toString(this.validValues) + ")";
    }
  }

  /**
   * 构造QueryProviderPropertyReply实例
   *
   * @param sequenceNumber sequence数值
   * @param pending pending
   * @param range 范围
   * @param immutable immutable
   * @param validValues valid值列表
   */
  @java.lang.SuppressWarnings("all")
  QueryProviderPropertyReply(final short sequenceNumber, final boolean pending, final boolean range, final boolean immutable, final int[] validValues) {
    if (validValues == null) {
      throw new java.lang.NullPointerException("validValues is marked non-null but is null");
    }
    this.sequenceNumber = sequenceNumber;
    this.pending = pending;
    this.range = range;
    this.immutable = immutable;
    this.validValues = validValues;
  }

  /**
   * 获取构建器
   *
   * @return 处理结果
   */
  @java.lang.SuppressWarnings("all")
  public static QueryProviderPropertyReply.QueryProviderPropertyReplyBuilder builder() {
    return new QueryProviderPropertyReply.QueryProviderPropertyReplyBuilder();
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
   * 判断是否为Pending
   *
   * @return 是否满足条件
   */
  @java.lang.SuppressWarnings("all")
  public boolean isPending() {
    return this.pending;
  }

  /**
   * 判断是否为范围
   *
   * @return 是否满足条件
   */
  @java.lang.SuppressWarnings("all")
  public boolean isRange() {
    return this.range;
  }

  /**
   * 判断是否为Immutable
   *
   * @return 是否满足条件
   */
  @java.lang.SuppressWarnings("all")
  public boolean isImmutable() {
    return this.immutable;
  }

  /**
   * 获取Valid值列表
   *
   * @return 获取到的Valid值列表
   */
  @java.lang.SuppressWarnings("all")
  public int[] getValidValues() {
    return this.validValues;
  }

  @java.lang.Override
  @java.lang.SuppressWarnings("all")
  public boolean equals(final java.lang.Object o) {
    if (o == this) return true;
    if (!(o instanceof QueryProviderPropertyReply)) return false;
    final QueryProviderPropertyReply other = (QueryProviderPropertyReply) o;
    if (this.getSequenceNumber() != other.getSequenceNumber()) return false;
    if (this.isPending() != other.isPending()) return false;
    if (this.isRange() != other.isRange()) return false;
    if (this.isImmutable() != other.isImmutable()) return false;
    if (!java.util.Arrays.equals(this.getValidValues(), other.getValidValues())) return false;
    return true;
  }

  @java.lang.Override
  @java.lang.SuppressWarnings("all")
  public int hashCode() {
    final int PRIME = 59;
    int result = 1;
    result = result * PRIME + this.getSequenceNumber();
    result = result * PRIME + (this.isPending() ? 79 : 97);
    result = result * PRIME + (this.isRange() ? 79 : 97);
    result = result * PRIME + (this.isImmutable() ? 79 : 97);
    result = result * PRIME + java.util.Arrays.hashCode(this.getValidValues());
    return result;
  }

  @java.lang.Override
  @java.lang.SuppressWarnings("all")
  public java.lang.String toString() {
    return "QueryProviderPropertyReply(sequenceNumber=" + this.getSequenceNumber() + ", pending=" + this.isPending() + ", range=" + this.isRange() + ", immutable=" + this.isImmutable() + ", validValues=" + java.util.Arrays.toString(this.getValidValues()) + ")";
  }
}
