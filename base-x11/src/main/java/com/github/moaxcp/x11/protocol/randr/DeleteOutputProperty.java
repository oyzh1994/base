package com.github.moaxcp.x11.protocol.randr;

import com.github.moaxcp.x11.protocol.OneWayRequest;
import com.github.moaxcp.x11.protocol.X11Input;
import com.github.moaxcp.x11.protocol.X11Output;
import java.io.IOException;

public final class DeleteOutputProperty implements OneWayRequest {
  public static final String PLUGIN_NAME = "randr";
  public static final byte OPCODE = 14;
  private final int output;
  private final int property;

  /**
   * 获取操作代码
   *
   * @return 获取到的操作代码
   */
  public byte getOpCode() {
    return OPCODE;
  }

  /**
   * 读取删除输出属性
   *
   * @param in in
   * @return 处理结果
   * @throws IOException 异常
   */
  public static DeleteOutputProperty readDeleteOutputProperty(X11Input in) throws IOException {
    DeleteOutputProperty.DeleteOutputPropertyBuilder javaBuilder = DeleteOutputProperty.builder();
    byte majorOpcode = in.readCard8();
    short length = in.readCard16();
    int output = in.readCard32();
    int property = in.readCard32();
    javaBuilder.output(output);
    javaBuilder.property(property);
    return javaBuilder.build();
  }

  @Override
  public void write(byte majorOpcode, X11Output out) throws IOException {
    out.writeCard8(majorOpcode);
    out.writeCard8((byte) (Byte.toUnsignedInt(OPCODE)));
    out.writeCard16((short) getLength());
    out.writeCard32(output);
    out.writeCard32(property);
  }

  @Override
  public int getSize() {
    return 12;
  }

  /**
   * 获取Plugin名称
   *
   * @return 获取到的Plugin名称
   */
  public String getPluginName() {
    return PLUGIN_NAME;
  }


  public static class DeleteOutputPropertyBuilder {
    @java.lang.SuppressWarnings("all")
    private int output;
    @java.lang.SuppressWarnings("all")
    private int property;

    /**
     * 获取大小
     *
     * @return 获取到的大小
     */
    public int getSize() {
      return 12;
    }

    /**
     * 构造DeleteOutputPropertyBuilder实例
     */
    @java.lang.SuppressWarnings("all")
    DeleteOutputPropertyBuilder() {
    }

    /**
     *
     * @param output 输出
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public DeleteOutputProperty.DeleteOutputPropertyBuilder output(final int output) {
      this.output = output;
      return this;
    }

    /**
     *
     * @param property 属性
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public DeleteOutputProperty.DeleteOutputPropertyBuilder property(final int property) {
      this.property = property;
      return this;
    }

    /**
     * 构建
     *
     * @return 处理结果
     */
    @java.lang.SuppressWarnings("all")
    public DeleteOutputProperty build() {
      return new DeleteOutputProperty(this.output, this.property);
    }

    @java.lang.Override
    @java.lang.SuppressWarnings("all")
    public java.lang.String toString() {
      return "DeleteOutputProperty.DeleteOutputPropertyBuilder(output=" + this.output + ", property=" + this.property + ")";
    }
  }

  /**
   * 构造DeleteOutputProperty实例
   *
   * @param output 输出
   * @param property 属性
   */
  @java.lang.SuppressWarnings("all")
  DeleteOutputProperty(final int output, final int property) {
    this.output = output;
    this.property = property;
  }

  /**
   * 获取构建器
   *
   * @return 处理结果
   */
  @java.lang.SuppressWarnings("all")
  public static DeleteOutputProperty.DeleteOutputPropertyBuilder builder() {
    return new DeleteOutputProperty.DeleteOutputPropertyBuilder();
  }

  /**
   * 获取输出
   *
   * @return 获取到的输出
   */
  @java.lang.SuppressWarnings("all")
  public int getOutput() {
    return this.output;
  }

  /**
   * 获取属性
   *
   * @return 获取到的属性
   */
  @java.lang.SuppressWarnings("all")
  public int getProperty() {
    return this.property;
  }

  @java.lang.Override
  @java.lang.SuppressWarnings("all")
  public boolean equals(final java.lang.Object o) {
    if (o == this) return true;
    if (!(o instanceof DeleteOutputProperty)) return false;
    final DeleteOutputProperty other = (DeleteOutputProperty) o;
    if (this.getOutput() != other.getOutput()) return false;
    if (this.getProperty() != other.getProperty()) return false;
    return true;
  }

  @java.lang.Override
  @java.lang.SuppressWarnings("all")
  public int hashCode() {
    final int PRIME = 59;
    int result = 1;
    result = result * PRIME + this.getOutput();
    result = result * PRIME + this.getProperty();
    return result;
  }

  @java.lang.Override
  @java.lang.SuppressWarnings("all")
  public java.lang.String toString() {
    return "DeleteOutputProperty(output=" + this.getOutput() + ", property=" + this.getProperty() + ")";
  }
}
