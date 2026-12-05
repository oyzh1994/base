package com.github.moaxcp.x11.protocol.xproto;

import com.github.moaxcp.x11.protocol.TwoWayRequest;
import com.github.moaxcp.x11.protocol.X11Input;
import com.github.moaxcp.x11.protocol.X11Output;
import com.github.moaxcp.x11.protocol.XReplyFunction;
import java.io.IOException;

public final class AllocNamedColor implements TwoWayRequest<AllocNamedColorReply> {
  public static final String PLUGIN_NAME = "xproto";
  public static final byte OPCODE = 85;
  private final int cmap;
  private final byte[] name;

  /**
   * 获取ReplyFunction
   *
   * @return 获取到的ReplyFunction
   */
  public XReplyFunction<AllocNamedColorReply> getReplyFunction() {
    return (field, sequenceNumber, in) -> AllocNamedColorReply.readAllocNamedColorReply(field, sequenceNumber, in);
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
   * 读取AllocNamed颜色
   *
   * @param in in
   * @return 处理结果
   * @throws IOException 异常
   */
  public static AllocNamedColor readAllocNamedColor(X11Input in) throws IOException {
    AllocNamedColor.AllocNamedColorBuilder javaBuilder = AllocNamedColor.builder();
    byte[] pad1 = in.readPad(1);
    short length = in.readCard16();
    int cmap = in.readCard32();
    short nameLen = in.readCard16();
    byte[] pad5 = in.readPad(2);
    byte[] name = in.readChar(Short.toUnsignedInt(nameLen));
    javaBuilder.cmap(cmap);
    javaBuilder.name(name);
    in.readPadAlign(javaBuilder.getSize());
    return javaBuilder.build();
  }

  @Override
  public void write(byte majorOpcode, X11Output out) throws IOException {
    out.writeCard8((byte) (Byte.toUnsignedInt(OPCODE)));
    out.writePad(1);
    out.writeCard16((short) getLength());
    out.writeCard32(cmap);
    short nameLen = (short) name.length;
    out.writeCard16(nameLen);
    out.writePad(2);
    out.writeChar(name);
    out.writePadAlign(getSize());
  }

  @Override
  public int getSize() {
    return 12 + 1 * name.length;
  }

  /**
   * 获取Plugin名称
   *
   * @return 获取到的Plugin名称
   */
  public String getPluginName() {
    return PLUGIN_NAME;
  }


  public static class AllocNamedColorBuilder {
    @java.lang.SuppressWarnings("all")
    private int cmap;
    @java.lang.SuppressWarnings("all")
    private byte[] name;

    /**
     * 获取大小
     *
     * @return 获取到的大小
     */
    public int getSize() {
      return 12 + 1 * name.length;
    }

    /**
     * 构造AllocNamedColorBuilder实例
     */
    @java.lang.SuppressWarnings("all")
    AllocNamedColorBuilder() {
    }

    /**
     *
     * @param cmap 参数
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public AllocNamedColor.AllocNamedColorBuilder cmap(final int cmap) {
      this.cmap = cmap;
      return this;
    }

    /**
     *
     * @param name 名称
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public AllocNamedColor.AllocNamedColorBuilder name(final byte[] name) {
      if (name == null) {
        throw new java.lang.NullPointerException("name is marked non-null but is null");
      }
      this.name = name;
      return this;
    }

    /**
     * 构建
     *
     * @return 处理结果
     */
    @java.lang.SuppressWarnings("all")
    public AllocNamedColor build() {
      return new AllocNamedColor(this.cmap, this.name);
    }

    @java.lang.Override
    @java.lang.SuppressWarnings("all")
    public java.lang.String toString() {
      return "AllocNamedColor.AllocNamedColorBuilder(cmap=" + this.cmap + ", name=" + java.util.Arrays.toString(this.name) + ")";
    }
  }

  /**
   * 构造AllocNamedColor实例
   *
   * @param cmap cmap
   * @param name 名称
   */
  @java.lang.SuppressWarnings("all")
  AllocNamedColor(final int cmap, final byte[] name) {
    if (name == null) {
      throw new java.lang.NullPointerException("name is marked non-null but is null");
    }
    this.cmap = cmap;
    this.name = name;
  }

  /**
   * 获取构建器
   *
   * @return 处理结果
   */
  @java.lang.SuppressWarnings("all")
  public static AllocNamedColor.AllocNamedColorBuilder builder() {
    return new AllocNamedColor.AllocNamedColorBuilder();
  }

  /**
   * 获取Cmap
   *
   * @return 获取到的Cmap
   */
  @java.lang.SuppressWarnings("all")
  public int getCmap() {
    return this.cmap;
  }

  /**
   * 获取名称
   *
   * @return 获取到的名称
   */
  @java.lang.SuppressWarnings("all")
  public byte[] getName() {
    return this.name;
  }

  @java.lang.Override
  @java.lang.SuppressWarnings("all")
  public boolean equals(final java.lang.Object o) {
    if (o == this) return true;
    if (!(o instanceof AllocNamedColor)) return false;
    final AllocNamedColor other = (AllocNamedColor) o;
    if (this.getCmap() != other.getCmap()) return false;
    if (!java.util.Arrays.equals(this.getName(), other.getName())) return false;
    return true;
  }

  @java.lang.Override
  @java.lang.SuppressWarnings("all")
  public int hashCode() {
    final int PRIME = 59;
    int result = 1;
    result = result * PRIME + this.getCmap();
    result = result * PRIME + java.util.Arrays.hashCode(this.getName());
    return result;
  }

  @java.lang.Override
  @java.lang.SuppressWarnings("all")
  public java.lang.String toString() {
    return "AllocNamedColor(cmap=" + this.getCmap() + ", name=" + java.util.Arrays.toString(this.getName()) + ")";
  }
}
