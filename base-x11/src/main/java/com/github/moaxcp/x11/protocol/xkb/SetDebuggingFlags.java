package com.github.moaxcp.x11.protocol.xkb;

import com.github.moaxcp.x11.protocol.TwoWayRequest;
import com.github.moaxcp.x11.protocol.X11Input;
import com.github.moaxcp.x11.protocol.X11Output;
import com.github.moaxcp.x11.protocol.XReplyFunction;
import java.io.IOException;

public final class SetDebuggingFlags implements TwoWayRequest<SetDebuggingFlagsReply> {
  public static final String PLUGIN_NAME = "xkb";
  public static final byte OPCODE = 101;
  private final int affectFlags;
  private final int flags;
  private final int affectCtrls;
  private final int ctrls;
  private final byte[] message;

  /**
   * 获取ReplyFunction
   *
   * @return 获取到的ReplyFunction
   */
  public XReplyFunction<SetDebuggingFlagsReply> getReplyFunction() {
    return (field, sequenceNumber, in) -> SetDebuggingFlagsReply.readSetDebuggingFlagsReply(field, sequenceNumber, in);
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
   * 读取SetDebuggingFlags
   *
   * @param in in
   * @return 结果集合
   * @throws IOException 异常
   */
  public static SetDebuggingFlags readSetDebuggingFlags(X11Input in) throws IOException {
    SetDebuggingFlags.SetDebuggingFlagsBuilder javaBuilder = SetDebuggingFlags.builder();
    byte majorOpcode = in.readCard8();
    short length = in.readCard16();
    short msgLength = in.readCard16();
    byte[] pad4 = in.readPad(2);
    int affectFlags = in.readCard32();
    int flags = in.readCard32();
    int affectCtrls = in.readCard32();
    int ctrls = in.readCard32();
    byte[] message = in.readChar(Short.toUnsignedInt(msgLength));
    javaBuilder.affectFlags(affectFlags);
    javaBuilder.flags(flags);
    javaBuilder.affectCtrls(affectCtrls);
    javaBuilder.ctrls(ctrls);
    javaBuilder.message(message);
    in.readPadAlign(javaBuilder.getSize());
    return javaBuilder.build();
  }

  @Override
  public void write(byte majorOpcode, X11Output out) throws IOException {
    out.writeCard8(majorOpcode);
    out.writeCard8((byte) (Byte.toUnsignedInt(OPCODE)));
    out.writeCard16((short) getLength());
    short msgLength = (short) message.length;
    out.writeCard16(msgLength);
    out.writePad(2);
    out.writeCard32(affectFlags);
    out.writeCard32(flags);
    out.writeCard32(affectCtrls);
    out.writeCard32(ctrls);
    out.writeChar(message);
    out.writePadAlign(getSize());
  }

  @Override
  public int getSize() {
    return 24 + 1 * message.length;
  }

  /**
   * 获取Plugin名称
   *
   * @return 获取到的Plugin名称
   */
  public String getPluginName() {
    return PLUGIN_NAME;
  }


  public static class SetDebuggingFlagsBuilder {
    @java.lang.SuppressWarnings("all")
    private int affectFlags;
    @java.lang.SuppressWarnings("all")
    private int flags;
    @java.lang.SuppressWarnings("all")
    private int affectCtrls;
    @java.lang.SuppressWarnings("all")
    private int ctrls;
    @java.lang.SuppressWarnings("all")
    private byte[] message;

    /**
     * 获取大小
     *
     * @return 获取到的大小
     */
    public int getSize() {
      return 24 + 1 * message.length;
    }

    /**
     * 构造SetDebuggingFlagsBuilder实例
     */
    @java.lang.SuppressWarnings("all")
    SetDebuggingFlagsBuilder() {
    }

    /**
     *
     * @param affectFlags affectFlags
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public SetDebuggingFlags.SetDebuggingFlagsBuilder affectFlags(final int affectFlags) {
      this.affectFlags = affectFlags;
      return this;
    }

    /**
     *
     * @param flags 参数
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public SetDebuggingFlags.SetDebuggingFlagsBuilder flags(final int flags) {
      this.flags = flags;
      return this;
    }

    /**
     *
     * @param affectCtrls affectCtrls
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public SetDebuggingFlags.SetDebuggingFlagsBuilder affectCtrls(final int affectCtrls) {
      this.affectCtrls = affectCtrls;
      return this;
    }

    /**
     *
     * @param ctrls 参数
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public SetDebuggingFlags.SetDebuggingFlagsBuilder ctrls(final int ctrls) {
      this.ctrls = ctrls;
      return this;
    }

    /**
     *
     * @param message 消息
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public SetDebuggingFlags.SetDebuggingFlagsBuilder message(final byte[] message) {
      if (message == null) {
        throw new java.lang.NullPointerException("message is marked non-null but is null");
      }
      this.message = message;
      return this;
    }

    /**
     * 构建
     *
     * @return 结果集合
     */
    @java.lang.SuppressWarnings("all")
    public SetDebuggingFlags build() {
      return new SetDebuggingFlags(this.affectFlags, this.flags, this.affectCtrls, this.ctrls, this.message);
    }

    @java.lang.Override
    @java.lang.SuppressWarnings("all")
    public java.lang.String toString() {
      return "SetDebuggingFlags.SetDebuggingFlagsBuilder(affectFlags=" + this.affectFlags + ", flags=" + this.flags + ", affectCtrls=" + this.affectCtrls + ", ctrls=" + this.ctrls + ", message=" + java.util.Arrays.toString(this.message) + ")";
    }
  }

  /**
   * 构造SetDebuggingFlags实例
   *
   * @param affectFlags affectFlags
   * @param flags flags
   * @param affectCtrls affectCtrls
   * @param ctrls ctrls
   * @param message 消息
   */
  @java.lang.SuppressWarnings("all")
  SetDebuggingFlags(final int affectFlags, final int flags, final int affectCtrls, final int ctrls, final byte[] message) {
    if (message == null) {
      throw new java.lang.NullPointerException("message is marked non-null but is null");
    }
    this.affectFlags = affectFlags;
    this.flags = flags;
    this.affectCtrls = affectCtrls;
    this.ctrls = ctrls;
    this.message = message;
  }

  /**
   * 获取构建器
   *
   * @return 结果集合
   */
  @java.lang.SuppressWarnings("all")
  public static SetDebuggingFlags.SetDebuggingFlagsBuilder builder() {
    return new SetDebuggingFlags.SetDebuggingFlagsBuilder();
  }

  /**
   * 获取AffectFlags
   *
   * @return 获取到的AffectFlags
   */
  @java.lang.SuppressWarnings("all")
  public int getAffectFlags() {
    return this.affectFlags;
  }

  /**
   * 获取Flags
   *
   * @return 获取到的Flags
   */
  @java.lang.SuppressWarnings("all")
  public int getFlags() {
    return this.flags;
  }

  /**
   * 获取AffectCtrls
   *
   * @return 获取到的AffectCtrls
   */
  @java.lang.SuppressWarnings("all")
  public int getAffectCtrls() {
    return this.affectCtrls;
  }

  /**
   * 获取Ctrls
   *
   * @return 获取到的Ctrls
   */
  @java.lang.SuppressWarnings("all")
  public int getCtrls() {
    return this.ctrls;
  }

  /**
   * 获取消息
   *
   * @return 获取到的消息
   */
  @java.lang.SuppressWarnings("all")
  public byte[] getMessage() {
    return this.message;
  }

  @java.lang.Override
  @java.lang.SuppressWarnings("all")
  public boolean equals(final java.lang.Object o) {
    if (o == this) return true;
    if (!(o instanceof SetDebuggingFlags)) return false;
    final SetDebuggingFlags other = (SetDebuggingFlags) o;
    if (this.getAffectFlags() != other.getAffectFlags()) return false;
    if (this.getFlags() != other.getFlags()) return false;
    if (this.getAffectCtrls() != other.getAffectCtrls()) return false;
    if (this.getCtrls() != other.getCtrls()) return false;
    if (!java.util.Arrays.equals(this.getMessage(), other.getMessage())) return false;
    return true;
  }

  @java.lang.Override
  @java.lang.SuppressWarnings("all")
  public int hashCode() {
    final int PRIME = 59;
    int result = 1;
    result = result * PRIME + this.getAffectFlags();
    result = result * PRIME + this.getFlags();
    result = result * PRIME + this.getAffectCtrls();
    result = result * PRIME + this.getCtrls();
    result = result * PRIME + java.util.Arrays.hashCode(this.getMessage());
    return result;
  }

  @java.lang.Override
  @java.lang.SuppressWarnings("all")
  public java.lang.String toString() {
    return "SetDebuggingFlags(affectFlags=" + this.getAffectFlags() + ", flags=" + this.getFlags() + ", affectCtrls=" + this.getAffectCtrls() + ", ctrls=" + this.getCtrls() + ", message=" + java.util.Arrays.toString(this.getMessage()) + ")";
  }
}
