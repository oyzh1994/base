package com.github.moaxcp.x11.protocol.res;

import com.github.moaxcp.x11.protocol.X11Input;
import com.github.moaxcp.x11.protocol.X11Output;
import com.github.moaxcp.x11.protocol.XStruct;
import java.io.IOException;

public final class ClientIdValue implements XStruct {
  public static final String PLUGIN_NAME = "res";
  private final ClientIdSpec spec;
  private final int[] value;

  /**
   * 读取客户端标识值
   *
   * @param in in
   * @return 处理结果
   * @throws IOException 异常
   */
  public static ClientIdValue readClientIdValue(X11Input in) throws IOException {
    ClientIdValue.ClientIdValueBuilder javaBuilder = ClientIdValue.builder();
    ClientIdSpec spec = ClientIdSpec.readClientIdSpec(in);
    int length = in.readCard32();
    int[] value = in.readCard32((int) (Integer.toUnsignedLong(length) / 4));
    javaBuilder.spec(spec);
    javaBuilder.value(value);
    return javaBuilder.build();
  }

  @Override
  public void write(X11Output out) throws IOException {
    spec.write(out);
    int length = value.length;
    out.writeCard32(length);
    out.writeCard32(value);
  }

  @Override
  public int getSize() {
    return 12 + 4 * value.length;
  }

  /**
   * 获取Plugin名称
   *
   * @return 获取到的Plugin名称
   */
  public String getPluginName() {
    return PLUGIN_NAME;
  }


  public static class ClientIdValueBuilder {
    @java.lang.SuppressWarnings("all")
    private ClientIdSpec spec;
    @java.lang.SuppressWarnings("all")
    private int[] value;

    /**
     * 获取大小
     *
     * @return 获取到的大小
     */
    public int getSize() {
      return 12 + 4 * value.length;
    }

    /**
     * 构造ClientIdValueBuilder实例
     */
    @java.lang.SuppressWarnings("all")
    ClientIdValueBuilder() {
    }

    /**
     *
     * @param spec 参数
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public ClientIdValue.ClientIdValueBuilder spec(final ClientIdSpec spec) {
      if (spec == null) {
        throw new java.lang.NullPointerException("spec is marked non-null but is null");
      }
      this.spec = spec;
      return this;
    }

    /**
     *
     * @param value 值
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public ClientIdValue.ClientIdValueBuilder value(final int[] value) {
      if (value == null) {
        throw new java.lang.NullPointerException("value is marked non-null but is null");
      }
      this.value = value;
      return this;
    }

    /**
     * 构建
     *
     * @return 处理结果
     */
    @java.lang.SuppressWarnings("all")
    public ClientIdValue build() {
      return new ClientIdValue(this.spec, this.value);
    }

    @java.lang.Override
    @java.lang.SuppressWarnings("all")
    public java.lang.String toString() {
      return "ClientIdValue.ClientIdValueBuilder(spec=" + this.spec + ", value=" + java.util.Arrays.toString(this.value) + ")";
    }
  }

  /**
   * 构造ClientIdValue实例
   *
   * @param spec spec
   * @param value 值
   */
  @java.lang.SuppressWarnings("all")
  ClientIdValue(final ClientIdSpec spec, final int[] value) {
    if (spec == null) {
      throw new java.lang.NullPointerException("spec is marked non-null but is null");
    }
    if (value == null) {
      throw new java.lang.NullPointerException("value is marked non-null but is null");
    }
    this.spec = spec;
    this.value = value;
  }

  /**
   * 获取构建器
   *
   * @return 处理结果
   */
  @java.lang.SuppressWarnings("all")
  public static ClientIdValue.ClientIdValueBuilder builder() {
    return new ClientIdValue.ClientIdValueBuilder();
  }

  /**
   * 获取Spec
   *
   * @return 获取到的Spec
   */
  @java.lang.SuppressWarnings("all")
  public ClientIdSpec getSpec() {
    return this.spec;
  }

  /**
   * 获取值
   *
   * @return 获取到的值
   */
  @java.lang.SuppressWarnings("all")
  public int[] getValue() {
    return this.value;
  }

  @java.lang.Override
  @java.lang.SuppressWarnings("all")
  public boolean equals(final java.lang.Object o) {
    if (o == this) return true;
    if (!(o instanceof ClientIdValue)) return false;
    final ClientIdValue other = (ClientIdValue) o;
    final java.lang.Object this$spec = this.getSpec();
    final java.lang.Object other$spec = other.getSpec();
    if (this$spec == null ? other$spec != null : !this$spec.equals(other$spec)) return false;
    if (!java.util.Arrays.equals(this.getValue(), other.getValue())) return false;
    return true;
  }

  @java.lang.Override
  @java.lang.SuppressWarnings("all")
  public int hashCode() {
    final int PRIME = 59;
    int result = 1;
    final java.lang.Object $spec = this.getSpec();
    result = result * PRIME + ($spec == null ? 43 : $spec.hashCode());
    result = result * PRIME + java.util.Arrays.hashCode(this.getValue());
    return result;
  }

  @java.lang.Override
  @java.lang.SuppressWarnings("all")
  public java.lang.String toString() {
    return "ClientIdValue(spec=" + this.getSpec() + ", value=" + java.util.Arrays.toString(this.getValue()) + ")";
  }
}
