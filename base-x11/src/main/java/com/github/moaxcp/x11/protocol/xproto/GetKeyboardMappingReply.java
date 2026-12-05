package com.github.moaxcp.x11.protocol.xproto;

import com.github.moaxcp.x11.protocol.X11Input;
import com.github.moaxcp.x11.protocol.X11Output;
import com.github.moaxcp.x11.protocol.XReply;
import java.io.IOException;

public final class GetKeyboardMappingReply implements XReply {
  public static final String PLUGIN_NAME = "xproto";
  private final byte keysymsPerKeycode;
  private final short sequenceNumber;
  private final int[] keysyms;

  /**
   * 读取GetKeyboardMappingReply
   *
   * @param keysymsPerKeycode keysymsPerKeycode
   * @param sequenceNumber sequence数值
   * @param in in
   * @return 结果集合
   * @throws IOException 异常
   */
  public static GetKeyboardMappingReply readGetKeyboardMappingReply(byte keysymsPerKeycode, short sequenceNumber, X11Input in) throws IOException {
    GetKeyboardMappingReply.GetKeyboardMappingReplyBuilder javaBuilder = GetKeyboardMappingReply.builder();
    int length = in.readCard32();
    byte[] pad4 = in.readPad(24);
    int[] keysyms = in.readCard32((int) (Integer.toUnsignedLong(length)));
    javaBuilder.keysymsPerKeycode(keysymsPerKeycode);
    javaBuilder.sequenceNumber(sequenceNumber);
    javaBuilder.keysyms(keysyms);
    if (javaBuilder.getSize() < 32) {
      in.readPad(32 - javaBuilder.getSize());
    }
    in.readPadAlign(javaBuilder.getSize());
    return javaBuilder.build();
  }

  @Override
  public void write(X11Output out) throws IOException {
    out.writeCard8(getResponseCode());
    out.writeByte(keysymsPerKeycode);
    out.writeCard16(sequenceNumber);
    int length = keysyms.length;
    out.writeCard32(getLength());
    out.writePad(24);
    out.writeCard32(keysyms);
    out.writePadAlign(getSize());
  }

  @Override
  public int getSize() {
    return 32 + 4 * keysyms.length;
  }

  /**
   * 获取Plugin名称
   *
   * @return 获取到的Plugin名称
   */
  public String getPluginName() {
    return PLUGIN_NAME;
  }


  public static class GetKeyboardMappingReplyBuilder {
    @java.lang.SuppressWarnings("all")
    private byte keysymsPerKeycode;
    @java.lang.SuppressWarnings("all")
    private short sequenceNumber;
    @java.lang.SuppressWarnings("all")
    private int[] keysyms;

    /**
     * 获取大小
     *
     * @return 获取到的大小
     */
    public int getSize() {
      return 32 + 4 * keysyms.length;
    }

    /**
     * 构造GetKeyboardMappingReplyBuilder实例
     */
    @java.lang.SuppressWarnings("all")
    GetKeyboardMappingReplyBuilder() {
    }

    /**
     *
     * @param keysymsPerKeycode keysymsPerKeycode
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public GetKeyboardMappingReply.GetKeyboardMappingReplyBuilder keysymsPerKeycode(final byte keysymsPerKeycode) {
      this.keysymsPerKeycode = keysymsPerKeycode;
      return this;
    }

    /**
     *
     * @param sequenceNumber sequence数值
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public GetKeyboardMappingReply.GetKeyboardMappingReplyBuilder sequenceNumber(final short sequenceNumber) {
      this.sequenceNumber = sequenceNumber;
      return this;
    }

    /**
     *
     * @param keysyms 参数
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public GetKeyboardMappingReply.GetKeyboardMappingReplyBuilder keysyms(final int[] keysyms) {
      if (keysyms == null) {
        throw new java.lang.NullPointerException("keysyms is marked non-null but is null");
      }
      this.keysyms = keysyms;
      return this;
    }

    /**
     * 构建
     *
     * @return 结果集合
     */
    @java.lang.SuppressWarnings("all")
    public GetKeyboardMappingReply build() {
      return new GetKeyboardMappingReply(this.keysymsPerKeycode, this.sequenceNumber, this.keysyms);
    }

    @java.lang.Override
    @java.lang.SuppressWarnings("all")
    public java.lang.String toString() {
      return "GetKeyboardMappingReply.GetKeyboardMappingReplyBuilder(keysymsPerKeycode=" + this.keysymsPerKeycode + ", sequenceNumber=" + this.sequenceNumber + ", keysyms=" + java.util.Arrays.toString(this.keysyms) + ")";
    }
  }

  /**
   * 构造GetKeyboardMappingReply实例
   *
   * @param keysymsPerKeycode keysymsPerKeycode
   * @param sequenceNumber sequence数值
   * @param keysyms keysyms
   */
  @java.lang.SuppressWarnings("all")
  GetKeyboardMappingReply(final byte keysymsPerKeycode, final short sequenceNumber, final int[] keysyms) {
    if (keysyms == null) {
      throw new java.lang.NullPointerException("keysyms is marked non-null but is null");
    }
    this.keysymsPerKeycode = keysymsPerKeycode;
    this.sequenceNumber = sequenceNumber;
    this.keysyms = keysyms;
  }

  /**
   * 获取构建器
   *
   * @return 结果集合
   */
  @java.lang.SuppressWarnings("all")
  public static GetKeyboardMappingReply.GetKeyboardMappingReplyBuilder builder() {
    return new GetKeyboardMappingReply.GetKeyboardMappingReplyBuilder();
  }

  /**
   * 获取KeysymsPerKeycode
   *
   * @return 获取到的KeysymsPerKeycode
   */
  @java.lang.SuppressWarnings("all")
  public byte getKeysymsPerKeycode() {
    return this.keysymsPerKeycode;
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
   * 获取Keysyms
   *
   * @return 获取到的Keysyms
   */
  @java.lang.SuppressWarnings("all")
  public int[] getKeysyms() {
    return this.keysyms;
  }

  @java.lang.Override
  @java.lang.SuppressWarnings("all")
  public boolean equals(final java.lang.Object o) {
    if (o == this) return true;
    if (!(o instanceof GetKeyboardMappingReply)) return false;
    final GetKeyboardMappingReply other = (GetKeyboardMappingReply) o;
    if (this.getKeysymsPerKeycode() != other.getKeysymsPerKeycode()) return false;
    if (this.getSequenceNumber() != other.getSequenceNumber()) return false;
    if (!java.util.Arrays.equals(this.getKeysyms(), other.getKeysyms())) return false;
    return true;
  }

  @java.lang.Override
  @java.lang.SuppressWarnings("all")
  public int hashCode() {
    final int PRIME = 59;
    int result = 1;
    result = result * PRIME + this.getKeysymsPerKeycode();
    result = result * PRIME + this.getSequenceNumber();
    result = result * PRIME + java.util.Arrays.hashCode(this.getKeysyms());
    return result;
  }

  @java.lang.Override
  @java.lang.SuppressWarnings("all")
  public java.lang.String toString() {
    return "GetKeyboardMappingReply(keysymsPerKeycode=" + this.getKeysymsPerKeycode() + ", sequenceNumber=" + this.getSequenceNumber() + ", keysyms=" + java.util.Arrays.toString(this.getKeysyms()) + ")";
  }
}
