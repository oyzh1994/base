package com.github.moaxcp.x11.protocol.xkb;

import com.github.moaxcp.x11.protocol.X11Input;
import com.github.moaxcp.x11.protocol.X11Output;
import com.github.moaxcp.x11.protocol.XStruct;
import java.io.IOException;

public final class KeySymMap implements XStruct {
  public static final String PLUGIN_NAME = "xkb";
  private final byte[] ktIndex;
  private final byte groupInfo;
  private final byte width;
  private final int[] syms;

  /**
   * 读取键Sym映射
   *
   * @param in in
   * @return 结果集合
   * @throws IOException 异常
   */
  public static KeySymMap readKeySymMap(X11Input in) throws IOException {
    KeySymMap.KeySymMapBuilder javaBuilder = KeySymMap.builder();
    byte[] ktIndex = in.readCard8(4);
    byte groupInfo = in.readCard8();
    byte width = in.readCard8();
    short nSyms = in.readCard16();
    int[] syms = in.readCard32(Short.toUnsignedInt(nSyms));
    javaBuilder.ktIndex(ktIndex);
    javaBuilder.groupInfo(groupInfo);
    javaBuilder.width(width);
    javaBuilder.syms(syms);
    return javaBuilder.build();
  }

  @Override
  public void write(X11Output out) throws IOException {
    out.writeCard8(ktIndex);
    out.writeCard8(groupInfo);
    out.writeCard8(width);
    short nSyms = (short) syms.length;
    out.writeCard16(nSyms);
    out.writeCard32(syms);
  }

  @Override
  public int getSize() {
    return 4 + 1 * ktIndex.length + 4 * syms.length;
  }

  /**
   * 获取Plugin名称
   *
   * @return 获取到的Plugin名称
   */
  public String getPluginName() {
    return PLUGIN_NAME;
  }


  public static class KeySymMapBuilder {
    @java.lang.SuppressWarnings("all")
    private byte[] ktIndex;
    @java.lang.SuppressWarnings("all")
    private byte groupInfo;
    @java.lang.SuppressWarnings("all")
    private byte width;
    @java.lang.SuppressWarnings("all")
    private int[] syms;

    /**
     * 获取大小
     *
     * @return 获取到的大小
     */
    public int getSize() {
      return 4 + 1 * ktIndex.length + 4 * syms.length;
    }

    /**
     * 构造KeySymMapBuilder实例
     */
    @java.lang.SuppressWarnings("all")
    KeySymMapBuilder() {
    }

    /**
     *
     * @param ktIndex kt索引
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public KeySymMap.KeySymMapBuilder ktIndex(final byte[] ktIndex) {
      if (ktIndex == null) {
        throw new java.lang.NullPointerException("ktIndex is marked non-null but is null");
      }
      this.ktIndex = ktIndex;
      return this;
    }

    /**
     *
     * @param groupInfo 组信息
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public KeySymMap.KeySymMapBuilder groupInfo(final byte groupInfo) {
      this.groupInfo = groupInfo;
      return this;
    }

    /**
     *
     * @param width 宽度
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public KeySymMap.KeySymMapBuilder width(final byte width) {
      this.width = width;
      return this;
    }

    /**
     *
     * @param syms 参数
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public KeySymMap.KeySymMapBuilder syms(final int[] syms) {
      if (syms == null) {
        throw new java.lang.NullPointerException("syms is marked non-null but is null");
      }
      this.syms = syms;
      return this;
    }

    /**
     * 构建
     *
     * @return 结果集合
     */
    @java.lang.SuppressWarnings("all")
    public KeySymMap build() {
      return new KeySymMap(this.ktIndex, this.groupInfo, this.width, this.syms);
    }

    @java.lang.Override
    @java.lang.SuppressWarnings("all")
    public java.lang.String toString() {
      return "KeySymMap.KeySymMapBuilder(ktIndex=" + java.util.Arrays.toString(this.ktIndex) + ", groupInfo=" + this.groupInfo + ", width=" + this.width + ", syms=" + java.util.Arrays.toString(this.syms) + ")";
    }
  }

  /**
   * 构造KeySymMap实例
   *
   * @param ktIndex kt索引
   * @param groupInfo 组信息
   * @param width 宽度
   * @param syms syms
   */
  @java.lang.SuppressWarnings("all")
  KeySymMap(final byte[] ktIndex, final byte groupInfo, final byte width, final int[] syms) {
    if (ktIndex == null) {
      throw new java.lang.NullPointerException("ktIndex is marked non-null but is null");
    }
    if (syms == null) {
      throw new java.lang.NullPointerException("syms is marked non-null but is null");
    }
    this.ktIndex = ktIndex;
    this.groupInfo = groupInfo;
    this.width = width;
    this.syms = syms;
  }

  /**
   * 获取构建器
   *
   * @return 结果集合
   */
  @java.lang.SuppressWarnings("all")
  public static KeySymMap.KeySymMapBuilder builder() {
    return new KeySymMap.KeySymMapBuilder();
  }

  /**
   * 获取Kt索引
   *
   * @return 获取到的Kt索引
   */
  @java.lang.SuppressWarnings("all")
  public byte[] getKtIndex() {
    return this.ktIndex;
  }

  /**
   * 获取组信息
   *
   * @return 获取到的组信息
   */
  @java.lang.SuppressWarnings("all")
  public byte getGroupInfo() {
    return this.groupInfo;
  }

  /**
   * 获取宽度
   *
   * @return 获取到的宽度
   */
  @java.lang.SuppressWarnings("all")
  public byte getWidth() {
    return this.width;
  }

  /**
   * 获取Syms
   *
   * @return 获取到的Syms
   */
  @java.lang.SuppressWarnings("all")
  public int[] getSyms() {
    return this.syms;
  }

  @java.lang.Override
  @java.lang.SuppressWarnings("all")
  public boolean equals(final java.lang.Object o) {
    if (o == this) return true;
    if (!(o instanceof KeySymMap)) return false;
    final KeySymMap other = (KeySymMap) o;
    if (this.getGroupInfo() != other.getGroupInfo()) return false;
    if (this.getWidth() != other.getWidth()) return false;
    if (!java.util.Arrays.equals(this.getKtIndex(), other.getKtIndex())) return false;
    if (!java.util.Arrays.equals(this.getSyms(), other.getSyms())) return false;
    return true;
  }

  @java.lang.Override
  @java.lang.SuppressWarnings("all")
  public int hashCode() {
    final int PRIME = 59;
    int result = 1;
    result = result * PRIME + this.getGroupInfo();
    result = result * PRIME + this.getWidth();
    result = result * PRIME + java.util.Arrays.hashCode(this.getKtIndex());
    result = result * PRIME + java.util.Arrays.hashCode(this.getSyms());
    return result;
  }

  @java.lang.Override
  @java.lang.SuppressWarnings("all")
  public java.lang.String toString() {
    return "KeySymMap(ktIndex=" + java.util.Arrays.toString(this.getKtIndex()) + ", groupInfo=" + this.getGroupInfo() + ", width=" + this.getWidth() + ", syms=" + java.util.Arrays.toString(this.getSyms()) + ")";
  }
}
