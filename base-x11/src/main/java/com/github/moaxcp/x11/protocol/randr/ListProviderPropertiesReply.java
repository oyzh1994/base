package com.github.moaxcp.x11.protocol.randr;

import com.github.moaxcp.x11.protocol.X11Input;
import com.github.moaxcp.x11.protocol.X11Output;
import com.github.moaxcp.x11.protocol.XReply;
import java.io.IOException;

public final class ListProviderPropertiesReply implements XReply {
  public static final String PLUGIN_NAME = "randr";
  private final short sequenceNumber;
  private final int[] atoms;

  /**
   * 读取列表ProviderPropertiesReply
   *
   * @param pad1 pad1
   * @param sequenceNumber sequence数值
   * @param in in
   * @return 结果集合
   * @throws IOException 异常
   */
  public static ListProviderPropertiesReply readListProviderPropertiesReply(byte pad1, short sequenceNumber, X11Input in) throws IOException {
    ListProviderPropertiesReply.ListProviderPropertiesReplyBuilder javaBuilder = ListProviderPropertiesReply.builder();
    int length = in.readCard32();
    short numAtoms = in.readCard16();
    byte[] pad5 = in.readPad(22);
    int[] atoms = in.readCard32(Short.toUnsignedInt(numAtoms));
    javaBuilder.sequenceNumber(sequenceNumber);
    javaBuilder.atoms(atoms);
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
    short numAtoms = (short) atoms.length;
    out.writeCard16(numAtoms);
    out.writePad(22);
    out.writeCard32(atoms);
    out.writePadAlign(getSize());
  }

  @Override
  public int getSize() {
    return 32 + 4 * atoms.length;
  }

  /**
   * 获取Plugin名称
   *
   * @return 获取到的Plugin名称
   */
  public String getPluginName() {
    return PLUGIN_NAME;
  }


  public static class ListProviderPropertiesReplyBuilder {
    @java.lang.SuppressWarnings("all")
    private short sequenceNumber;
    @java.lang.SuppressWarnings("all")
    private int[] atoms;

    /**
     * 获取大小
     *
     * @return 获取到的大小
     */
    public int getSize() {
      return 32 + 4 * atoms.length;
    }

    /**
     * 构造ListProviderPropertiesReplyBuilder实例
     */
    @java.lang.SuppressWarnings("all")
    ListProviderPropertiesReplyBuilder() {
    }

    /**
     *
     * @param sequenceNumber sequence数值
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public ListProviderPropertiesReply.ListProviderPropertiesReplyBuilder sequenceNumber(final short sequenceNumber) {
      this.sequenceNumber = sequenceNumber;
      return this;
    }

    /**
     *
     * @param atoms 参数
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public ListProviderPropertiesReply.ListProviderPropertiesReplyBuilder atoms(final int[] atoms) {
      if (atoms == null) {
        throw new java.lang.NullPointerException("atoms is marked non-null but is null");
      }
      this.atoms = atoms;
      return this;
    }

    /**
     * 构建
     *
     * @return 结果集合
     */
    @java.lang.SuppressWarnings("all")
    public ListProviderPropertiesReply build() {
      return new ListProviderPropertiesReply(this.sequenceNumber, this.atoms);
    }

    @java.lang.Override
    @java.lang.SuppressWarnings("all")
    public java.lang.String toString() {
      return "ListProviderPropertiesReply.ListProviderPropertiesReplyBuilder(sequenceNumber=" + this.sequenceNumber + ", atoms=" + java.util.Arrays.toString(this.atoms) + ")";
    }
  }

  /**
   * 构造ListProviderPropertiesReply实例
   *
   * @param sequenceNumber sequence数值
   * @param atoms atoms
   */
  @java.lang.SuppressWarnings("all")
  ListProviderPropertiesReply(final short sequenceNumber, final int[] atoms) {
    if (atoms == null) {
      throw new java.lang.NullPointerException("atoms is marked non-null but is null");
    }
    this.sequenceNumber = sequenceNumber;
    this.atoms = atoms;
  }

  /**
   * 获取构建器
   *
   * @return 结果集合
   */
  @java.lang.SuppressWarnings("all")
  public static ListProviderPropertiesReply.ListProviderPropertiesReplyBuilder builder() {
    return new ListProviderPropertiesReply.ListProviderPropertiesReplyBuilder();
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
   * 获取Atoms
   *
   * @return 获取到的Atoms
   */
  @java.lang.SuppressWarnings("all")
  public int[] getAtoms() {
    return this.atoms;
  }

  @java.lang.Override
  @java.lang.SuppressWarnings("all")
  public boolean equals(final java.lang.Object o) {
    if (o == this) return true;
    if (!(o instanceof ListProviderPropertiesReply)) return false;
    final ListProviderPropertiesReply other = (ListProviderPropertiesReply) o;
    if (this.getSequenceNumber() != other.getSequenceNumber()) return false;
    if (!java.util.Arrays.equals(this.getAtoms(), other.getAtoms())) return false;
    return true;
  }

  @java.lang.Override
  @java.lang.SuppressWarnings("all")
  public int hashCode() {
    final int PRIME = 59;
    int result = 1;
    result = result * PRIME + this.getSequenceNumber();
    result = result * PRIME + java.util.Arrays.hashCode(this.getAtoms());
    return result;
  }

  @java.lang.Override
  @java.lang.SuppressWarnings("all")
  public java.lang.String toString() {
    return "ListProviderPropertiesReply(sequenceNumber=" + this.getSequenceNumber() + ", atoms=" + java.util.Arrays.toString(this.getAtoms()) + ")";
  }
}
