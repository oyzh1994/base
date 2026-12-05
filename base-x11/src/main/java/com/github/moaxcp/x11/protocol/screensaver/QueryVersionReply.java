package com.github.moaxcp.x11.protocol.screensaver;

import com.github.moaxcp.x11.protocol.X11Input;
import com.github.moaxcp.x11.protocol.X11Output;
import com.github.moaxcp.x11.protocol.XReply;
import java.io.IOException;

public final class QueryVersionReply implements XReply {
  public static final String PLUGIN_NAME = "screensaver";
  private final short sequenceNumber;
  private final short serverMajorVersion;
  private final short serverMinorVersion;

  /**
   * 读取查询版本Reply
   *
   * @param pad1 pad1
   * @param sequenceNumber sequence数值
   * @param in in
   * @return 处理结果
   * @throws IOException 异常
   */
  public static QueryVersionReply readQueryVersionReply(byte pad1, short sequenceNumber, X11Input in) throws IOException {
    QueryVersionReply.QueryVersionReplyBuilder javaBuilder = QueryVersionReply.builder();
    int length = in.readCard32();
    short serverMajorVersion = in.readCard16();
    short serverMinorVersion = in.readCard16();
    byte[] pad6 = in.readPad(20);
    javaBuilder.sequenceNumber(sequenceNumber);
    javaBuilder.serverMajorVersion(serverMajorVersion);
    javaBuilder.serverMinorVersion(serverMinorVersion);
    return javaBuilder.build();
  }

  @Override
  public void write(X11Output out) throws IOException {
    out.writeCard8(getResponseCode());
    out.writePad(1);
    out.writeCard16(sequenceNumber);
    out.writeCard32(getLength());
    out.writeCard16(serverMajorVersion);
    out.writeCard16(serverMinorVersion);
    out.writePad(20);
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


  public static class QueryVersionReplyBuilder {
    @java.lang.SuppressWarnings("all")
    private short sequenceNumber;
    @java.lang.SuppressWarnings("all")
    private short serverMajorVersion;
    @java.lang.SuppressWarnings("all")
    private short serverMinorVersion;

    /**
     * 获取大小
     *
     * @return 获取到的大小
     */
    public int getSize() {
      return 32;
    }

    /**
     * 构造QueryVersionReplyBuilder实例
     */
    @java.lang.SuppressWarnings("all")
    QueryVersionReplyBuilder() {
    }

    /**
     *
     * @param sequenceNumber sequence数值
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public QueryVersionReply.QueryVersionReplyBuilder sequenceNumber(final short sequenceNumber) {
      this.sequenceNumber = sequenceNumber;
      return this;
    }

    /**
     *
     * @param serverMajorVersion 服务端Major版本
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public QueryVersionReply.QueryVersionReplyBuilder serverMajorVersion(final short serverMajorVersion) {
      this.serverMajorVersion = serverMajorVersion;
      return this;
    }

    /**
     *
     * @param serverMinorVersion 服务端Minor版本
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public QueryVersionReply.QueryVersionReplyBuilder serverMinorVersion(final short serverMinorVersion) {
      this.serverMinorVersion = serverMinorVersion;
      return this;
    }

    /**
     * 构建
     *
     * @return 处理结果
     */
    @java.lang.SuppressWarnings("all")
    public QueryVersionReply build() {
      return new QueryVersionReply(this.sequenceNumber, this.serverMajorVersion, this.serverMinorVersion);
    }

    @java.lang.Override
    @java.lang.SuppressWarnings("all")
    public java.lang.String toString() {
      return "QueryVersionReply.QueryVersionReplyBuilder(sequenceNumber=" + this.sequenceNumber + ", serverMajorVersion=" + this.serverMajorVersion + ", serverMinorVersion=" + this.serverMinorVersion + ")";
    }
  }

  /**
   * 构造QueryVersionReply实例
   *
   * @param sequenceNumber sequence数值
   * @param serverMajorVersion 服务端Major版本
   * @param serverMinorVersion 服务端Minor版本
   */
  @java.lang.SuppressWarnings("all")
  QueryVersionReply(final short sequenceNumber, final short serverMajorVersion, final short serverMinorVersion) {
    this.sequenceNumber = sequenceNumber;
    this.serverMajorVersion = serverMajorVersion;
    this.serverMinorVersion = serverMinorVersion;
  }

  /**
   * 获取构建器
   *
   * @return 处理结果
   */
  @java.lang.SuppressWarnings("all")
  public static QueryVersionReply.QueryVersionReplyBuilder builder() {
    return new QueryVersionReply.QueryVersionReplyBuilder();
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
   * 获取服务端Major版本
   *
   * @return 获取到的服务端Major版本
   */
  @java.lang.SuppressWarnings("all")
  public short getServerMajorVersion() {
    return this.serverMajorVersion;
  }

  /**
   * 获取服务端Minor版本
   *
   * @return 获取到的服务端Minor版本
   */
  @java.lang.SuppressWarnings("all")
  public short getServerMinorVersion() {
    return this.serverMinorVersion;
  }

  @java.lang.Override
  @java.lang.SuppressWarnings("all")
  public boolean equals(final java.lang.Object o) {
    if (o == this) return true;
    if (!(o instanceof QueryVersionReply)) return false;
    final QueryVersionReply other = (QueryVersionReply) o;
    if (this.getSequenceNumber() != other.getSequenceNumber()) return false;
    if (this.getServerMajorVersion() != other.getServerMajorVersion()) return false;
    if (this.getServerMinorVersion() != other.getServerMinorVersion()) return false;
    return true;
  }

  @java.lang.Override
  @java.lang.SuppressWarnings("all")
  public int hashCode() {
    final int PRIME = 59;
    int result = 1;
    result = result * PRIME + this.getSequenceNumber();
    result = result * PRIME + this.getServerMajorVersion();
    result = result * PRIME + this.getServerMinorVersion();
    return result;
  }

  @java.lang.Override
  @java.lang.SuppressWarnings("all")
  public java.lang.String toString() {
    return "QueryVersionReply(sequenceNumber=" + this.getSequenceNumber() + ", serverMajorVersion=" + this.getServerMajorVersion() + ", serverMinorVersion=" + this.getServerMinorVersion() + ")";
  }
}
