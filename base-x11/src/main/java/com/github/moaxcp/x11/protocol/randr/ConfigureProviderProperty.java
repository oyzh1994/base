package com.github.moaxcp.x11.protocol.randr;

import com.github.moaxcp.x11.protocol.OneWayRequest;
import com.github.moaxcp.x11.protocol.X11Input;
import com.github.moaxcp.x11.protocol.X11Output;
import java.io.IOException;

public final class ConfigureProviderProperty implements OneWayRequest {
  public static final String PLUGIN_NAME = "randr";
  public static final byte OPCODE = 38;
  private final int provider;
  private final int property;
  private final boolean pending;
  private final boolean range;
  private final int[] values;

  /**
   * 获取操作代码
   *
   * @return 获取到的操作代码
   */
  public byte getOpCode() {
    return OPCODE;
  }

  /**
   * 读取ConfigureProvider属性
   *
   * @param in in
   * @return 处理结果
   * @throws IOException 异常
   */
  public static ConfigureProviderProperty readConfigureProviderProperty(X11Input in) throws IOException {
    ConfigureProviderProperty.ConfigureProviderPropertyBuilder javaBuilder = ConfigureProviderProperty.builder();
    int javaStart = 1;
    byte majorOpcode = in.readCard8();
    javaStart += 1;
    short length = in.readCard16();
    javaStart += 2;
    int provider = in.readCard32();
    javaStart += 4;
    int property = in.readCard32();
    javaStart += 4;
    boolean pending = in.readBool();
    javaStart += 1;
    boolean range = in.readBool();
    javaStart += 1;
    byte[] pad7 = in.readPad(2);
    javaStart += 2;
    int[] values = in.readInt32(Short.toUnsignedInt(length) - javaStart);
    javaBuilder.provider(provider);
    javaBuilder.property(property);
    javaBuilder.pending(pending);
    javaBuilder.range(range);
    javaBuilder.values(values);
    in.readPadAlign(javaBuilder.getSize());
    return javaBuilder.build();
  }

  @Override
  public void write(byte majorOpcode, X11Output out) throws IOException {
    out.writeCard8(majorOpcode);
    out.writeCard8((byte) (Byte.toUnsignedInt(OPCODE)));
    out.writeCard16((short) getLength());
    out.writeCard32(provider);
    out.writeCard32(property);
    out.writeBool(pending);
    out.writeBool(range);
    out.writePad(2);
    out.writeInt32(values);
    out.writePadAlign(getSize());
  }

  @Override
  public int getSize() {
    return 16 + 4 * values.length;
  }

  /**
   * 获取Plugin名称
   *
   * @return 获取到的Plugin名称
   */
  public String getPluginName() {
    return PLUGIN_NAME;
  }


  public static class ConfigureProviderPropertyBuilder {
    @java.lang.SuppressWarnings("all")
    private int provider;
    @java.lang.SuppressWarnings("all")
    private int property;
    @java.lang.SuppressWarnings("all")
    private boolean pending;
    @java.lang.SuppressWarnings("all")
    private boolean range;
    @java.lang.SuppressWarnings("all")
    private int[] values;

    /**
     * 获取大小
     *
     * @return 获取到的大小
     */
    public int getSize() {
      return 16 + 4 * values.length;
    }

    /**
     * 构造ConfigureProviderPropertyBuilder实例
     */
    @java.lang.SuppressWarnings("all")
    ConfigureProviderPropertyBuilder() {
    }

    /**
     *
     * @param provider 参数
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public ConfigureProviderProperty.ConfigureProviderPropertyBuilder provider(final int provider) {
      this.provider = provider;
      return this;
    }

    /**
     *
     * @param property 属性
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public ConfigureProviderProperty.ConfigureProviderPropertyBuilder property(final int property) {
      this.property = property;
      return this;
    }

    /**
     *
     * @param pending 参数
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public ConfigureProviderProperty.ConfigureProviderPropertyBuilder pending(final boolean pending) {
      this.pending = pending;
      return this;
    }

    /**
     *
     * @param range 范围
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public ConfigureProviderProperty.ConfigureProviderPropertyBuilder range(final boolean range) {
      this.range = range;
      return this;
    }

    /**
     *
     * @param values 值列表
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public ConfigureProviderProperty.ConfigureProviderPropertyBuilder values(final int[] values) {
      if (values == null) {
        throw new java.lang.NullPointerException("values is marked non-null but is null");
      }
      this.values = values;
      return this;
    }

    /**
     * 构建
     *
     * @return 处理结果
     */
    @java.lang.SuppressWarnings("all")
    public ConfigureProviderProperty build() {
      return new ConfigureProviderProperty(this.provider, this.property, this.pending, this.range, this.values);
    }

    @java.lang.Override
    @java.lang.SuppressWarnings("all")
    public java.lang.String toString() {
      return "ConfigureProviderProperty.ConfigureProviderPropertyBuilder(provider=" + this.provider + ", property=" + this.property + ", pending=" + this.pending + ", range=" + this.range + ", values=" + java.util.Arrays.toString(this.values) + ")";
    }
  }

  /**
   * 构造ConfigureProviderProperty实例
   *
   * @param provider provider
   * @param property 属性
   * @param pending pending
   * @param range 范围
   * @param values 值列表
   */
  @java.lang.SuppressWarnings("all")
  ConfigureProviderProperty(final int provider, final int property, final boolean pending, final boolean range, final int[] values) {
    if (values == null) {
      throw new java.lang.NullPointerException("values is marked non-null but is null");
    }
    this.provider = provider;
    this.property = property;
    this.pending = pending;
    this.range = range;
    this.values = values;
  }

  /**
   * 获取构建器
   *
   * @return 处理结果
   */
  @java.lang.SuppressWarnings("all")
  public static ConfigureProviderProperty.ConfigureProviderPropertyBuilder builder() {
    return new ConfigureProviderProperty.ConfigureProviderPropertyBuilder();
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

  /**
   * 判断是否为Pending
   *
   * @return 是否满足条件
   */
  @java.lang.SuppressWarnings("all")
  public boolean isPending() {
    return this.pending;
  }

  /**
   * 判断是否为范围
   *
   * @return 是否满足条件
   */
  @java.lang.SuppressWarnings("all")
  public boolean isRange() {
    return this.range;
  }

  /**
   * 获取值列表
   *
   * @return 获取到的值列表
   */
  @java.lang.SuppressWarnings("all")
  public int[] getValues() {
    return this.values;
  }

  @java.lang.Override
  @java.lang.SuppressWarnings("all")
  public boolean equals(final java.lang.Object o) {
    if (o == this) return true;
    if (!(o instanceof ConfigureProviderProperty)) return false;
    final ConfigureProviderProperty other = (ConfigureProviderProperty) o;
    if (this.getProvider() != other.getProvider()) return false;
    if (this.getProperty() != other.getProperty()) return false;
    if (this.isPending() != other.isPending()) return false;
    if (this.isRange() != other.isRange()) return false;
    if (!java.util.Arrays.equals(this.getValues(), other.getValues())) return false;
    return true;
  }

  @java.lang.Override
  @java.lang.SuppressWarnings("all")
  public int hashCode() {
    final int PRIME = 59;
    int result = 1;
    result = result * PRIME + this.getProvider();
    result = result * PRIME + this.getProperty();
    result = result * PRIME + (this.isPending() ? 79 : 97);
    result = result * PRIME + (this.isRange() ? 79 : 97);
    result = result * PRIME + java.util.Arrays.hashCode(this.getValues());
    return result;
  }

  @java.lang.Override
  @java.lang.SuppressWarnings("all")
  public java.lang.String toString() {
    return "ConfigureProviderProperty(provider=" + this.getProvider() + ", property=" + this.getProperty() + ", pending=" + this.isPending() + ", range=" + this.isRange() + ", values=" + java.util.Arrays.toString(this.getValues()) + ")";
  }
}
