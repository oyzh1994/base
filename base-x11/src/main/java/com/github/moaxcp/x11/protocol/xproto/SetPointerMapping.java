package com.github.moaxcp.x11.protocol.xproto;

import com.github.moaxcp.x11.protocol.TwoWayRequest;
import com.github.moaxcp.x11.protocol.X11Input;
import com.github.moaxcp.x11.protocol.X11Output;
import com.github.moaxcp.x11.protocol.XReplyFunction;
import java.io.IOException;

public final class SetPointerMapping implements TwoWayRequest<SetPointerMappingReply> {
  public static final String PLUGIN_NAME = "xproto";
  public static final byte OPCODE = 116;
  private final byte[] map;

  /**
   * 获取ReplyFunction
   *
   * @return 获取到的ReplyFunction
   */
  public XReplyFunction<SetPointerMappingReply> getReplyFunction() {
    return (field, sequenceNumber, in) -> SetPointerMappingReply.readSetPointerMappingReply(field, sequenceNumber, in);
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
   * 读取SetPointerMapping
   *
   * @param in in
   * @return 结果集合
   * @throws IOException 异常
   */
  public static SetPointerMapping readSetPointerMapping(X11Input in) throws IOException {
    SetPointerMapping.SetPointerMappingBuilder javaBuilder = SetPointerMapping.builder();
    byte mapLen = in.readCard8();
    short length = in.readCard16();
    byte[] map = in.readCard8(Byte.toUnsignedInt(mapLen));
    javaBuilder.map(map);
    in.readPadAlign(javaBuilder.getSize());
    return javaBuilder.build();
  }

  @Override
  public void write(byte majorOpcode, X11Output out) throws IOException {
    out.writeCard8((byte) (Byte.toUnsignedInt(OPCODE)));
    byte mapLen = (byte) map.length;
    out.writeCard8(mapLen);
    out.writeCard16((short) getLength());
    out.writeCard8(map);
    out.writePadAlign(getSize());
  }

  @Override
  public int getSize() {
    return 4 + 1 * map.length;
  }

  /**
   * 获取Plugin名称
   *
   * @return 获取到的Plugin名称
   */
  public String getPluginName() {
    return PLUGIN_NAME;
  }


  public static class SetPointerMappingBuilder {
    @java.lang.SuppressWarnings("all")
    private byte[] map;

    /**
     * 获取大小
     *
     * @return 获取到的大小
     */
    public int getSize() {
      return 4 + 1 * map.length;
    }

    /**
     * 构造SetPointerMappingBuilder实例
     */
    @java.lang.SuppressWarnings("all")
    SetPointerMappingBuilder() {
    }

    /**
     *
     * @param map 映射
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public SetPointerMapping.SetPointerMappingBuilder map(final byte[] map) {
      if (map == null) {
        throw new java.lang.NullPointerException("map is marked non-null but is null");
      }
      this.map = map;
      return this;
    }

    /**
     * 构建
     *
     * @return 结果集合
     */
    @java.lang.SuppressWarnings("all")
    public SetPointerMapping build() {
      return new SetPointerMapping(this.map);
    }

    @java.lang.Override
    @java.lang.SuppressWarnings("all")
    public java.lang.String toString() {
      return "SetPointerMapping.SetPointerMappingBuilder(map=" + java.util.Arrays.toString(this.map) + ")";
    }
  }

  /**
   * 构造SetPointerMapping实例
   *
   * @param map 映射
   */
  @java.lang.SuppressWarnings("all")
  SetPointerMapping(final byte[] map) {
    if (map == null) {
      throw new java.lang.NullPointerException("map is marked non-null but is null");
    }
    this.map = map;
  }

  /**
   * 获取构建器
   *
   * @return 结果集合
   */
  @java.lang.SuppressWarnings("all")
  public static SetPointerMapping.SetPointerMappingBuilder builder() {
    return new SetPointerMapping.SetPointerMappingBuilder();
  }

  /**
   * 获取映射
   *
   * @return 获取到的映射
   */
  @java.lang.SuppressWarnings("all")
  public byte[] getMap() {
    return this.map;
  }

  @java.lang.Override
  @java.lang.SuppressWarnings("all")
  public boolean equals(final java.lang.Object o) {
    if (o == this) return true;
    if (!(o instanceof SetPointerMapping)) return false;
    final SetPointerMapping other = (SetPointerMapping) o;
    if (!java.util.Arrays.equals(this.getMap(), other.getMap())) return false;
    return true;
  }

  @java.lang.Override
  @java.lang.SuppressWarnings("all")
  public int hashCode() {
    final int PRIME = 59;
    int result = 1;
    result = result * PRIME + java.util.Arrays.hashCode(this.getMap());
    return result;
  }

  @java.lang.Override
  @java.lang.SuppressWarnings("all")
  public java.lang.String toString() {
    return "SetPointerMapping(map=" + java.util.Arrays.toString(this.getMap()) + ")";
  }
}
