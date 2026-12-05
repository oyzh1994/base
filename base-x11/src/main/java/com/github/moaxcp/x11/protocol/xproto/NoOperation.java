package com.github.moaxcp.x11.protocol.xproto;

import com.github.moaxcp.x11.protocol.OneWayRequest;
import com.github.moaxcp.x11.protocol.X11Input;
import com.github.moaxcp.x11.protocol.X11Output;
import java.io.IOException;

public final class NoOperation implements OneWayRequest {
  public static final String PLUGIN_NAME = "xproto";
  public static final byte OPCODE = 127;

  /**
   * 获取操作代码
   *
   * @return 获取到的操作代码
   */
  public byte getOpCode() {
    return OPCODE;
  }

  /**
   * 读取NoOperation
   *
   * @param in in
   * @return 处理结果
   * @throws IOException 异常
   */
  public static NoOperation readNoOperation(X11Input in) throws IOException {
    NoOperation.NoOperationBuilder javaBuilder = NoOperation.builder();
    byte[] pad1 = in.readPad(1);
    short length = in.readCard16();
    return javaBuilder.build();
  }

  @Override
  public void write(byte majorOpcode, X11Output out) throws IOException {
    out.writeCard8((byte) (Byte.toUnsignedInt(OPCODE)));
    out.writePad(1);
    out.writeCard16((short) getLength());
  }

  @Override
  public int getSize() {
    return 4;
  }

  /**
   * 获取Plugin名称
   *
   * @return 获取到的Plugin名称
   */
  public String getPluginName() {
    return PLUGIN_NAME;
  }


  public static class NoOperationBuilder {
    /**
     * 获取大小
     *
     * @return 获取到的大小
     */
    public int getSize() {
      return 4;
    }

    /**
     * 构造NoOperationBuilder实例
     */
    @java.lang.SuppressWarnings("all")
    NoOperationBuilder() {
    }

    /**
     * 构建
     *
     * @return 处理结果
     */
    @java.lang.SuppressWarnings("all")
    public NoOperation build() {
      return new NoOperation();
    }

    @java.lang.Override
    @java.lang.SuppressWarnings("all")
    public java.lang.String toString() {
      return "NoOperation.NoOperationBuilder()";
    }
  }

  /**
   * 构造NoOperation实例
   */
  @java.lang.SuppressWarnings("all")
  NoOperation() {
  }

  /**
   * 获取构建器
   *
   * @return 处理结果
   */
  @java.lang.SuppressWarnings("all")
  public static NoOperation.NoOperationBuilder builder() {
    return new NoOperation.NoOperationBuilder();
  }

  @java.lang.Override
  @java.lang.SuppressWarnings("all")
  public boolean equals(final java.lang.Object o) {
    if (o == this) return true;
    if (!(o instanceof NoOperation)) return false;
    return true;
  }

  @java.lang.Override
  @java.lang.SuppressWarnings("all")
  public int hashCode() {
    final int result = 1;
    return result;
  }

  @java.lang.Override
  @java.lang.SuppressWarnings("all")
  public java.lang.String toString() {
    return "NoOperation()";
  }
}
