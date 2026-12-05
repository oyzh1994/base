package com.github.moaxcp.x11.protocol.randr;

import com.github.moaxcp.x11.protocol.OneWayRequest;
import com.github.moaxcp.x11.protocol.X11Input;
import com.github.moaxcp.x11.protocol.X11Output;
import java.io.IOException;

public final class DeleteProviderProperty implements OneWayRequest {
  public static final String PLUGIN_NAME = "randr";
  public static final byte OPCODE = 40;
  private final int provider;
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
   * 读取删除Provider属性
   *
   * @param in in
   * @return 处理结果
   * @throws IOException 异常
   */
  public static DeleteProviderProperty readDeleteProviderProperty(X11Input in) throws IOException {
    DeleteProviderProperty.DeleteProviderPropertyBuilder javaBuilder = DeleteProviderProperty.builder();
    byte majorOpcode = in.readCard8();
    short length = in.readCard16();
    int provider = in.readCard32();
    int property = in.readCard32();
    javaBuilder.provider(provider);
    javaBuilder.property(property);
    return javaBuilder.build();
  }

  @Override
  public void write(byte majorOpcode, X11Output out) throws IOException {
    out.writeCard8(majorOpcode);
    out.writeCard8((byte) (Byte.toUnsignedInt(OPCODE)));
    out.writeCard16((short) getLength());
    out.writeCard32(provider);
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


  public static class DeleteProviderPropertyBuilder {
    @java.lang.SuppressWarnings("all")
    private int provider;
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
     * 构造DeleteProviderPropertyBuilder实例
     */
    @java.lang.SuppressWarnings("all")
    DeleteProviderPropertyBuilder() {
    }

    /**
     *
     * @param provider 参数
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public DeleteProviderProperty.DeleteProviderPropertyBuilder provider(final int provider) {
      this.provider = provider;
      return this;
    }

    /**
     *
     * @param property 属性
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public DeleteProviderProperty.DeleteProviderPropertyBuilder property(final int property) {
      this.property = property;
      return this;
    }

    /**
     * 构建
     *
     * @return 处理结果
     */
    @java.lang.SuppressWarnings("all")
    public DeleteProviderProperty build() {
      return new DeleteProviderProperty(this.provider, this.property);
    }

    @java.lang.Override
    @java.lang.SuppressWarnings("all")
    public java.lang.String toString() {
      return "DeleteProviderProperty.DeleteProviderPropertyBuilder(provider=" + this.provider + ", property=" + this.property + ")";
    }
  }

  /**
   * 构造DeleteProviderProperty实例
   *
   * @param provider provider
   * @param property 属性
   */
  @java.lang.SuppressWarnings("all")
  DeleteProviderProperty(final int provider, final int property) {
    this.provider = provider;
    this.property = property;
  }

  /**
   * 获取构建器
   *
   * @return 处理结果
   */
  @java.lang.SuppressWarnings("all")
  public static DeleteProviderProperty.DeleteProviderPropertyBuilder builder() {
    return new DeleteProviderProperty.DeleteProviderPropertyBuilder();
  }

  /**
   * 获取Provider
   *
   * @return 获取到的Provider
   */
  @java.lang.SuppressWarnings("all")
  public int getProvider() {
    return this.provider;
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
    if (!(o instanceof DeleteProviderProperty)) return false;
    final DeleteProviderProperty other = (DeleteProviderProperty) o;
    if (this.getProvider() != other.getProvider()) return false;
    if (this.getProperty() != other.getProperty()) return false;
    return true;
  }

  @java.lang.Override
  @java.lang.SuppressWarnings("all")
  public int hashCode() {
    final int PRIME = 59;
    int result = 1;
    result = result * PRIME + this.getProvider();
    result = result * PRIME + this.getProperty();
    return result;
  }

  @java.lang.Override
  @java.lang.SuppressWarnings("all")
  public java.lang.String toString() {
    return "DeleteProviderProperty(provider=" + this.getProvider() + ", property=" + this.getProperty() + ")";
  }
}
