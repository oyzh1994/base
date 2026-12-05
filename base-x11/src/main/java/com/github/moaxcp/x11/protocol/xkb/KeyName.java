package com.github.moaxcp.x11.protocol.xkb;

import com.github.moaxcp.x11.protocol.X11Input;
import com.github.moaxcp.x11.protocol.X11Output;
import com.github.moaxcp.x11.protocol.XStruct;
import java.io.IOException;

public final class KeyName implements XStruct {
  public static final String PLUGIN_NAME = "xkb";
  private final byte[] name;

  /**
   * 读取键名称
   *
   * @param in in
   * @return 处理结果
   * @throws IOException 异常
   */
  public static KeyName readKeyName(X11Input in) throws IOException {
    KeyName.KeyNameBuilder javaBuilder = KeyName.builder();
    byte[] name = in.readChar(4);
    javaBuilder.name(name);
    return javaBuilder.build();
  }

  @Override
  public void write(X11Output out) throws IOException {
    out.writeChar(name);
  }

  @Override
  public int getSize() {
    return 0 + 1 * name.length;
  }

  /**
   * 获取Plugin名称
   *
   * @return 获取到的Plugin名称
   */
  public String getPluginName() {
    return PLUGIN_NAME;
  }


  public static class KeyNameBuilder {
    @java.lang.SuppressWarnings("all")
    private byte[] name;

    /**
     * 获取大小
     *
     * @return 获取到的大小
     */
    public int getSize() {
      return 0 + 1 * name.length;
    }

    /**
     * 构造KeyNameBuilder实例
     */
    @java.lang.SuppressWarnings("all")
    KeyNameBuilder() {
    }

    /**
     *
     * @param name 名称
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public KeyName.KeyNameBuilder name(final byte[] name) {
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
    public KeyName build() {
      return new KeyName(this.name);
    }

    @java.lang.Override
    @java.lang.SuppressWarnings("all")
    public java.lang.String toString() {
      return "KeyName.KeyNameBuilder(name=" + java.util.Arrays.toString(this.name) + ")";
    }
  }

  /**
   * 构造KeyName实例
   *
   * @param name 名称
   */
  @java.lang.SuppressWarnings("all")
  KeyName(final byte[] name) {
    if (name == null) {
      throw new java.lang.NullPointerException("name is marked non-null but is null");
    }
    this.name = name;
  }

  /**
   * 获取构建器
   *
   * @return 处理结果
   */
  @java.lang.SuppressWarnings("all")
  public static KeyName.KeyNameBuilder builder() {
    return new KeyName.KeyNameBuilder();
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
    if (!(o instanceof KeyName)) return false;
    final KeyName other = (KeyName) o;
    if (!java.util.Arrays.equals(this.getName(), other.getName())) return false;
    return true;
  }

  @java.lang.Override
  @java.lang.SuppressWarnings("all")
  public int hashCode() {
    final int PRIME = 59;
    int result = 1;
    result = result * PRIME + java.util.Arrays.hashCode(this.getName());
    return result;
  }

  @java.lang.Override
  @java.lang.SuppressWarnings("all")
  public java.lang.String toString() {
    return "KeyName(name=" + java.util.Arrays.toString(this.getName()) + ")";
  }
}
