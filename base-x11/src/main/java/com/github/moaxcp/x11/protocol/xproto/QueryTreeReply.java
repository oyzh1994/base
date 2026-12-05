package com.github.moaxcp.x11.protocol.xproto;

import com.github.moaxcp.x11.protocol.X11Input;
import com.github.moaxcp.x11.protocol.X11Output;
import com.github.moaxcp.x11.protocol.XReply;
import java.io.IOException;

public final class QueryTreeReply implements XReply {
  public static final String PLUGIN_NAME = "xproto";
  private final short sequenceNumber;
  private final int root;
  private final int parent;
  private final int[] children;

  /**
   * 读取查询树Reply
   *
   * @param pad1 pad1
   * @param sequenceNumber sequence数值
   * @param in in
   * @return 处理结果
   * @throws IOException 异常
   */
  public static QueryTreeReply readQueryTreeReply(byte pad1, short sequenceNumber, X11Input in) throws IOException {
    QueryTreeReply.QueryTreeReplyBuilder javaBuilder = QueryTreeReply.builder();
    int length = in.readCard32();
    int root = in.readCard32();
    int parent = in.readCard32();
    short childrenLen = in.readCard16();
    byte[] pad7 = in.readPad(14);
    int[] children = in.readCard32(Short.toUnsignedInt(childrenLen));
    javaBuilder.sequenceNumber(sequenceNumber);
    javaBuilder.root(root);
    javaBuilder.parent(parent);
    javaBuilder.children(children);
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
    out.writeCard32(root);
    out.writeCard32(parent);
    short childrenLen = (short) children.length;
    out.writeCard16(childrenLen);
    out.writePad(14);
    out.writeCard32(children);
    out.writePadAlign(getSize());
  }

  @Override
  public int getSize() {
    return 32 + 4 * children.length;
  }

  /**
   * 获取Plugin名称
   *
   * @return 获取到的Plugin名称
   */
  public String getPluginName() {
    return PLUGIN_NAME;
  }


  public static class QueryTreeReplyBuilder {
    @java.lang.SuppressWarnings("all")
    private short sequenceNumber;
    @java.lang.SuppressWarnings("all")
    private int root;
    @java.lang.SuppressWarnings("all")
    private int parent;
    @java.lang.SuppressWarnings("all")
    private int[] children;

    /**
     * 获取大小
     *
     * @return 获取到的大小
     */
    public int getSize() {
      return 32 + 4 * children.length;
    }

    /**
     * 构造QueryTreeReplyBuilder实例
     */
    @java.lang.SuppressWarnings("all")
    QueryTreeReplyBuilder() {
    }

    /**
     *
     * @param sequenceNumber sequence数值
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public QueryTreeReply.QueryTreeReplyBuilder sequenceNumber(final short sequenceNumber) {
      this.sequenceNumber = sequenceNumber;
      return this;
    }

    /**
     *
     * @param root 根
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public QueryTreeReply.QueryTreeReplyBuilder root(final int root) {
      this.root = root;
      return this;
    }

    /**
     *
     * @param parent 父级
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public QueryTreeReply.QueryTreeReplyBuilder parent(final int parent) {
      this.parent = parent;
      return this;
    }

    /**
     *
     * @param children 子级
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public QueryTreeReply.QueryTreeReplyBuilder children(final int[] children) {
      if (children == null) {
        throw new java.lang.NullPointerException("children is marked non-null but is null");
      }
      this.children = children;
      return this;
    }

    /**
     * 构建
     *
     * @return 处理结果
     */
    @java.lang.SuppressWarnings("all")
    public QueryTreeReply build() {
      return new QueryTreeReply(this.sequenceNumber, this.root, this.parent, this.children);
    }

    @java.lang.Override
    @java.lang.SuppressWarnings("all")
    public java.lang.String toString() {
      return "QueryTreeReply.QueryTreeReplyBuilder(sequenceNumber=" + this.sequenceNumber + ", root=" + this.root + ", parent=" + this.parent + ", children=" + java.util.Arrays.toString(this.children) + ")";
    }
  }

  /**
   * 构造QueryTreeReply实例
   *
   * @param sequenceNumber sequence数值
   * @param root 根
   * @param parent 父级
   * @param children 子级
   */
  @java.lang.SuppressWarnings("all")
  QueryTreeReply(final short sequenceNumber, final int root, final int parent, final int[] children) {
    if (children == null) {
      throw new java.lang.NullPointerException("children is marked non-null but is null");
    }
    this.sequenceNumber = sequenceNumber;
    this.root = root;
    this.parent = parent;
    this.children = children;
  }

  /**
   * 获取构建器
   *
   * @return 处理结果
   */
  @java.lang.SuppressWarnings("all")
  public static QueryTreeReply.QueryTreeReplyBuilder builder() {
    return new QueryTreeReply.QueryTreeReplyBuilder();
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
   * 获取根
   *
   * @return 获取到的根
   */
  @java.lang.SuppressWarnings("all")
  public int getRoot() {
    return this.root;
  }

  /**
   * 获取父级
   *
   * @return 获取到的父级
   */
  @java.lang.SuppressWarnings("all")
  public int getParent() {
    return this.parent;
  }

  /**
   * 获取子级
   *
   * @return 获取到的子级
   */
  @java.lang.SuppressWarnings("all")
  public int[] getChildren() {
    return this.children;
  }

  @java.lang.Override
  @java.lang.SuppressWarnings("all")
  public boolean equals(final java.lang.Object o) {
    if (o == this) return true;
    if (!(o instanceof QueryTreeReply)) return false;
    final QueryTreeReply other = (QueryTreeReply) o;
    if (this.getSequenceNumber() != other.getSequenceNumber()) return false;
    if (this.getRoot() != other.getRoot()) return false;
    if (this.getParent() != other.getParent()) return false;
    if (!java.util.Arrays.equals(this.getChildren(), other.getChildren())) return false;
    return true;
  }

  @java.lang.Override
  @java.lang.SuppressWarnings("all")
  public int hashCode() {
    final int PRIME = 59;
    int result = 1;
    result = result * PRIME + this.getSequenceNumber();
    result = result * PRIME + this.getRoot();
    result = result * PRIME + this.getParent();
    result = result * PRIME + java.util.Arrays.hashCode(this.getChildren());
    return result;
  }

  @java.lang.Override
  @java.lang.SuppressWarnings("all")
  public java.lang.String toString() {
    return "QueryTreeReply(sequenceNumber=" + this.getSequenceNumber() + ", root=" + this.getRoot() + ", parent=" + this.getParent() + ", children=" + java.util.Arrays.toString(this.getChildren()) + ")";
  }
}
