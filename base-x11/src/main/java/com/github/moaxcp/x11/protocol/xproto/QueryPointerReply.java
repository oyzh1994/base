package com.github.moaxcp.x11.protocol.xproto;

import com.github.moaxcp.x11.protocol.X11Input;
import com.github.moaxcp.x11.protocol.X11Output;
import com.github.moaxcp.x11.protocol.XReply;
import java.io.IOException;

public final class QueryPointerReply implements XReply {
  public static final String PLUGIN_NAME = "xproto";
  private final boolean sameScreen;
  private final short sequenceNumber;
  private final int root;
  private final int child;
  private final short rootX;
  private final short rootY;
  private final short winX;
  private final short winY;
  private final short mask;

  /**
   * 读取查询PointerReply
   *
   * @param sameScreen sameScreen
   * @param sequenceNumber sequence数值
   * @param in in
   * @return 处理结果
   * @throws IOException 异常
   */
  public static QueryPointerReply readQueryPointerReply(byte sameScreen, short sequenceNumber, X11Input in) throws IOException {
    QueryPointerReply.QueryPointerReplyBuilder javaBuilder = QueryPointerReply.builder();
    int length = in.readCard32();
    int root = in.readCard32();
    int child = in.readCard32();
    short rootX = in.readInt16();
    short rootY = in.readInt16();
    short winX = in.readInt16();
    short winY = in.readInt16();
    short mask = in.readCard16();
    byte[] pad11 = in.readPad(2);
    in.readPad(4);
    javaBuilder.sameScreen(sameScreen > 0);
    javaBuilder.sequenceNumber(sequenceNumber);
    javaBuilder.root(root);
    javaBuilder.child(child);
    javaBuilder.rootX(rootX);
    javaBuilder.rootY(rootY);
    javaBuilder.winX(winX);
    javaBuilder.winY(winY);
    javaBuilder.mask(mask);
    return javaBuilder.build();
  }

  @Override
  public void write(X11Output out) throws IOException {
    out.writeCard8(getResponseCode());
    out.writeBool(sameScreen);
    out.writeCard16(sequenceNumber);
    out.writeCard32(getLength());
    out.writeCard32(root);
    out.writeCard32(child);
    out.writeInt16(rootX);
    out.writeInt16(rootY);
    out.writeInt16(winX);
    out.writeInt16(winY);
    out.writeCard16(mask);
    out.writePad(2);
  }

  /**
   * 判断是否为MaskEnabled
   *
   * @param maskEnums maskEnums
   * @return 是否满足条件
   */
  public boolean isMaskEnabled(KeyButMask... maskEnums) {
    if (maskEnums == null) {
      throw new java.lang.NullPointerException("maskEnums is marked non-null but is null");
    }
    for (KeyButMask m : maskEnums) {
      if (!m.isEnabled(mask)) {
        return false;
      }
    }
    return true;
  }

  @Override
  public int getSize() {
    return 28;
  }

  /**
   * 获取Plugin名称
   *
   * @return 获取到的Plugin名称
   */
  public String getPluginName() {
    return PLUGIN_NAME;
  }


  public static class QueryPointerReplyBuilder {
    @java.lang.SuppressWarnings("all")
    private boolean sameScreen;
    @java.lang.SuppressWarnings("all")
    private short sequenceNumber;
    @java.lang.SuppressWarnings("all")
    private int root;
    @java.lang.SuppressWarnings("all")
    private int child;
    @java.lang.SuppressWarnings("all")
    private short rootX;
    @java.lang.SuppressWarnings("all")
    private short rootY;
    @java.lang.SuppressWarnings("all")
    private short winX;
    @java.lang.SuppressWarnings("all")
    private short winY;
    @java.lang.SuppressWarnings("all")
    private short mask;

    /**
     * 判断是否为MaskEnabled
     *
     * @param maskEnums maskEnums
     * @return 是否满足条件
     */
    public boolean isMaskEnabled(KeyButMask... maskEnums) {
      if (maskEnums == null) {
        throw new java.lang.NullPointerException("maskEnums is marked non-null but is null");
      }
      for (KeyButMask m : maskEnums) {
        if (!m.isEnabled(mask)) {
          return false;
        }
      }
      return true;
    }

    /**
     * 获取maskEnable
     *
     * @param maskEnums maskEnums
     * @return 处理结果
     */
    public QueryPointerReply.QueryPointerReplyBuilder maskEnable(KeyButMask... maskEnums) {
      for (KeyButMask m : maskEnums) {
        mask((short) m.enableFor(mask));
      }
      return this;
    }

    /**
     * 获取maskDisable
     *
     * @param maskEnums maskEnums
     * @return 处理结果
     */
    public QueryPointerReply.QueryPointerReplyBuilder maskDisable(KeyButMask... maskEnums) {
      for (KeyButMask m : maskEnums) {
        mask((short) m.disableFor(mask));
      }
      return this;
    }

    /**
     * 获取大小
     *
     * @return 获取到的大小
     */
    public int getSize() {
      return 28;
    }

    /**
     * 构造QueryPointerReplyBuilder实例
     */
    @java.lang.SuppressWarnings("all")
    QueryPointerReplyBuilder() {
    }

    /**
     *
     * @param sameScreen sameScreen
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public QueryPointerReply.QueryPointerReplyBuilder sameScreen(final boolean sameScreen) {
      this.sameScreen = sameScreen;
      return this;
    }

    /**
     *
     * @param sequenceNumber sequence数值
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public QueryPointerReply.QueryPointerReplyBuilder sequenceNumber(final short sequenceNumber) {
      this.sequenceNumber = sequenceNumber;
      return this;
    }

    /**
     *
     * @param root 根
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public QueryPointerReply.QueryPointerReplyBuilder root(final int root) {
      this.root = root;
      return this;
    }

    /**
     *
     * @param child 子级
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public QueryPointerReply.QueryPointerReplyBuilder child(final int child) {
      this.child = child;
      return this;
    }

    /**
     *
     * @param rootX 根X
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public QueryPointerReply.QueryPointerReplyBuilder rootX(final short rootX) {
      this.rootX = rootX;
      return this;
    }

    /**
     *
     * @param rootY 根Y
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public QueryPointerReply.QueryPointerReplyBuilder rootY(final short rootY) {
      this.rootY = rootY;
      return this;
    }

    /**
     *
     * @param winX winX
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public QueryPointerReply.QueryPointerReplyBuilder winX(final short winX) {
      this.winX = winX;
      return this;
    }

    /**
     *
     * @param winY winY
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public QueryPointerReply.QueryPointerReplyBuilder winY(final short winY) {
      this.winY = winY;
      return this;
    }

    /**
     *
     * @param mask 参数
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public QueryPointerReply.QueryPointerReplyBuilder mask(final short mask) {
      this.mask = mask;
      return this;
    }

    /**
     * 构建
     *
     * @return 处理结果
     */
    @java.lang.SuppressWarnings("all")
    public QueryPointerReply build() {
      return new QueryPointerReply(this.sameScreen, this.sequenceNumber, this.root, this.child, this.rootX, this.rootY, this.winX, this.winY, this.mask);
    }

    @java.lang.Override
    @java.lang.SuppressWarnings("all")
    public java.lang.String toString() {
      return "QueryPointerReply.QueryPointerReplyBuilder(sameScreen=" + this.sameScreen + ", sequenceNumber=" + this.sequenceNumber + ", root=" + this.root + ", child=" + this.child + ", rootX=" + this.rootX + ", rootY=" + this.rootY + ", winX=" + this.winX + ", winY=" + this.winY + ", mask=" + this.mask + ")";
    }
  }

  /**
   * 构造QueryPointerReply实例
   *
   * @param sameScreen sameScreen
   * @param sequenceNumber sequence数值
   * @param root 根
   * @param child 子级
   * @param rootX 根X
   * @param rootY 根Y
   * @param winX winX
   * @param winY winY
   * @param mask mask
   */
  @java.lang.SuppressWarnings("all")
  QueryPointerReply(final boolean sameScreen, final short sequenceNumber, final int root, final int child, final short rootX, final short rootY, final short winX, final short winY, final short mask) {
    this.sameScreen = sameScreen;
    this.sequenceNumber = sequenceNumber;
    this.root = root;
    this.child = child;
    this.rootX = rootX;
    this.rootY = rootY;
    this.winX = winX;
    this.winY = winY;
    this.mask = mask;
  }

  /**
   * 获取构建器
   *
   * @return 处理结果
   */
  @java.lang.SuppressWarnings("all")
  public static QueryPointerReply.QueryPointerReplyBuilder builder() {
    return new QueryPointerReply.QueryPointerReplyBuilder();
  }

  /**
   * 判断是否为SameScreen
   *
   * @return 是否满足条件
   */
  @java.lang.SuppressWarnings("all")
  public boolean isSameScreen() {
    return this.sameScreen;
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
   * 获取子级
   *
   * @return 获取到的子级
   */
  @java.lang.SuppressWarnings("all")
  public int getChild() {
    return this.child;
  }

  /**
   * 获取根X
   *
   * @return 获取到的根X
   */
  @java.lang.SuppressWarnings("all")
  public short getRootX() {
    return this.rootX;
  }

  /**
   * 获取根Y
   *
   * @return 获取到的根Y
   */
  @java.lang.SuppressWarnings("all")
  public short getRootY() {
    return this.rootY;
  }

  /**
   * 获取WinX
   *
   * @return 获取到的WinX
   */
  @java.lang.SuppressWarnings("all")
  public short getWinX() {
    return this.winX;
  }

  /**
   * 获取WinY
   *
   * @return 获取到的WinY
   */
  @java.lang.SuppressWarnings("all")
  public short getWinY() {
    return this.winY;
  }

  /**
   * 获取Mask
   *
   * @return 获取到的Mask
   */
  @java.lang.SuppressWarnings("all")
  public short getMask() {
    return this.mask;
  }

  @java.lang.Override
  @java.lang.SuppressWarnings("all")
  public boolean equals(final java.lang.Object o) {
    if (o == this) return true;
    if (!(o instanceof QueryPointerReply)) return false;
    final QueryPointerReply other = (QueryPointerReply) o;
    if (this.isSameScreen() != other.isSameScreen()) return false;
    if (this.getSequenceNumber() != other.getSequenceNumber()) return false;
    if (this.getRoot() != other.getRoot()) return false;
    if (this.getChild() != other.getChild()) return false;
    if (this.getRootX() != other.getRootX()) return false;
    if (this.getRootY() != other.getRootY()) return false;
    if (this.getWinX() != other.getWinX()) return false;
    if (this.getWinY() != other.getWinY()) return false;
    if (this.getMask() != other.getMask()) return false;
    return true;
  }

  @java.lang.Override
  @java.lang.SuppressWarnings("all")
  public int hashCode() {
    final int PRIME = 59;
    int result = 1;
    result = result * PRIME + (this.isSameScreen() ? 79 : 97);
    result = result * PRIME + this.getSequenceNumber();
    result = result * PRIME + this.getRoot();
    result = result * PRIME + this.getChild();
    result = result * PRIME + this.getRootX();
    result = result * PRIME + this.getRootY();
    result = result * PRIME + this.getWinX();
    result = result * PRIME + this.getWinY();
    result = result * PRIME + this.getMask();
    return result;
  }

  @java.lang.Override
  @java.lang.SuppressWarnings("all")
  public java.lang.String toString() {
    return "QueryPointerReply(sameScreen=" + this.isSameScreen() + ", sequenceNumber=" + this.getSequenceNumber() + ", root=" + this.getRoot() + ", child=" + this.getChild() + ", rootX=" + this.getRootX() + ", rootY=" + this.getRootY() + ", winX=" + this.getWinX() + ", winY=" + this.getWinY() + ", mask=" + this.getMask() + ")";
  }
}
