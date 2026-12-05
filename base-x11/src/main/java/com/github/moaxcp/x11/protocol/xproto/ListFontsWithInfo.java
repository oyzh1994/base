package com.github.moaxcp.x11.protocol.xproto;

import com.github.moaxcp.x11.protocol.TwoWayRequest;
import com.github.moaxcp.x11.protocol.X11Input;
import com.github.moaxcp.x11.protocol.X11Output;
import com.github.moaxcp.x11.protocol.XReplyFunction;
import java.io.IOException;

public final class ListFontsWithInfo implements TwoWayRequest<ListFontsWithInfoReply> {
  public static final String PLUGIN_NAME = "xproto";
  public static final byte OPCODE = 50;
  private final short maxNames;
  private final byte[] pattern;

  /**
   * 获取ReplyFunction
   *
   * @return 获取到的ReplyFunction
   */
  public XReplyFunction<ListFontsWithInfoReply> getReplyFunction() {
    return (field, sequenceNumber, in) -> ListFontsWithInfoReply.readListFontsWithInfoReply(field, sequenceNumber, in);
  }

  /**
   * 获取操作代码
   *
   * @return 获取到的操作代码
   */
  public byte getOpCode() {
    return OPCODE;
  }

  /**
   * 读取列表Fonts信息
   *
   * @param in in
   * @return 结果集合
   * @throws IOException 异常
   */
  public static ListFontsWithInfo readListFontsWithInfo(X11Input in) throws IOException {
    ListFontsWithInfo.ListFontsWithInfoBuilder javaBuilder = ListFontsWithInfo.builder();
    byte[] pad1 = in.readPad(1);
    short length = in.readCard16();
    short maxNames = in.readCard16();
    short patternLen = in.readCard16();
    byte[] pattern = in.readChar(Short.toUnsignedInt(patternLen));
    javaBuilder.maxNames(maxNames);
    javaBuilder.pattern(pattern);
    in.readPadAlign(javaBuilder.getSize());
    return javaBuilder.build();
  }

  @Override
  public void write(byte majorOpcode, X11Output out) throws IOException {
    out.writeCard8((byte) (Byte.toUnsignedInt(OPCODE)));
    out.writePad(1);
    out.writeCard16((short) getLength());
    out.writeCard16(maxNames);
    short patternLen = (short) pattern.length;
    out.writeCard16(patternLen);
    out.writeChar(pattern);
    out.writePadAlign(getSize());
  }

  @Override
  public int getSize() {
    return 8 + 1 * pattern.length;
  }

  /**
   * 获取Plugin名称
   *
   * @return 获取到的Plugin名称
   */
  public String getPluginName() {
    return PLUGIN_NAME;
  }


  public static class ListFontsWithInfoBuilder {
    @java.lang.SuppressWarnings("all")
    private short maxNames;
    @java.lang.SuppressWarnings("all")
    private byte[] pattern;

    /**
     * 获取大小
     *
     * @return 获取到的大小
     */
    public int getSize() {
      return 8 + 1 * pattern.length;
    }

    /**
     * 构造ListFontsWithInfoBuilder实例
     */
    @java.lang.SuppressWarnings("all")
    ListFontsWithInfoBuilder() {
    }

    /**
     *
     * @param maxNames 最大值Names
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public ListFontsWithInfo.ListFontsWithInfoBuilder maxNames(final short maxNames) {
      this.maxNames = maxNames;
      return this;
    }

    /**
     *
     * @param pattern 模式
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public ListFontsWithInfo.ListFontsWithInfoBuilder pattern(final byte[] pattern) {
      if (pattern == null) {
        throw new java.lang.NullPointerException("pattern is marked non-null but is null");
      }
      this.pattern = pattern;
      return this;
    }

    /**
     * 构建
     *
     * @return 结果集合
     */
    @java.lang.SuppressWarnings("all")
    public ListFontsWithInfo build() {
      return new ListFontsWithInfo(this.maxNames, this.pattern);
    }

    @java.lang.Override
    @java.lang.SuppressWarnings("all")
    public java.lang.String toString() {
      return "ListFontsWithInfo.ListFontsWithInfoBuilder(maxNames=" + this.maxNames + ", pattern=" + java.util.Arrays.toString(this.pattern) + ")";
    }
  }

  /**
   * 构造ListFontsWithInfo实例
   *
   * @param maxNames 最大值Names
   * @param pattern 模式
   */
  @java.lang.SuppressWarnings("all")
  ListFontsWithInfo(final short maxNames, final byte[] pattern) {
    if (pattern == null) {
      throw new java.lang.NullPointerException("pattern is marked non-null but is null");
    }
    this.maxNames = maxNames;
    this.pattern = pattern;
  }

  /**
   * 获取构建器
   *
   * @return 结果集合
   */
  @java.lang.SuppressWarnings("all")
  public static ListFontsWithInfo.ListFontsWithInfoBuilder builder() {
    return new ListFontsWithInfo.ListFontsWithInfoBuilder();
  }

  /**
   * 获取最大值Names
   *
   * @return 获取到的最大值Names
   */
  @java.lang.SuppressWarnings("all")
  public short getMaxNames() {
    return this.maxNames;
  }

  /**
   * 获取模式
   *
   * @return 获取到的模式
   */
  @java.lang.SuppressWarnings("all")
  public byte[] getPattern() {
    return this.pattern;
  }

  @java.lang.Override
  @java.lang.SuppressWarnings("all")
  public boolean equals(final java.lang.Object o) {
    if (o == this) return true;
    if (!(o instanceof ListFontsWithInfo)) return false;
    final ListFontsWithInfo other = (ListFontsWithInfo) o;
    if (this.getMaxNames() != other.getMaxNames()) return false;
    if (!java.util.Arrays.equals(this.getPattern(), other.getPattern())) return false;
    return true;
  }

  @java.lang.Override
  @java.lang.SuppressWarnings("all")
  public int hashCode() {
    final int PRIME = 59;
    int result = 1;
    result = result * PRIME + this.getMaxNames();
    result = result * PRIME + java.util.Arrays.hashCode(this.getPattern());
    return result;
  }

  @java.lang.Override
  @java.lang.SuppressWarnings("all")
  public java.lang.String toString() {
    return "ListFontsWithInfo(maxNames=" + this.getMaxNames() + ", pattern=" + java.util.Arrays.toString(this.getPattern()) + ")";
  }
}
