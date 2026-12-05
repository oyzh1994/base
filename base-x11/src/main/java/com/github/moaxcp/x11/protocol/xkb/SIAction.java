package com.github.moaxcp.x11.protocol.xkb;

import com.github.moaxcp.x11.protocol.X11Input;
import com.github.moaxcp.x11.protocol.X11Output;
import com.github.moaxcp.x11.protocol.XStruct;
import java.io.IOException;

public final class SIAction implements XStruct {
  public static final String PLUGIN_NAME = "xkb";
  private final byte type;
  private final byte[] data;

  /**
   * 读取SIAction
   *
   * @param in in
   * @return 处理结果
   * @throws IOException 异常
   */
  public static SIAction readSIAction(X11Input in) throws IOException {
    SIAction.SIActionBuilder javaBuilder = SIAction.builder();
    byte type = in.readCard8();
    byte[] data = in.readCard8(7);
    javaBuilder.type(type);
    javaBuilder.data(data);
    return javaBuilder.build();
  }

  @Override
  public void write(X11Output out) throws IOException {
    out.writeCard8(type);
    out.writeCard8(data);
  }

  @Override
  public int getSize() {
    return 1 + 1 * data.length;
  }

  /**
   * 获取Plugin名称
   *
   * @return 获取到的Plugin名称
   */
  public String getPluginName() {
    return PLUGIN_NAME;
  }


  public static class SIActionBuilder {
    @java.lang.SuppressWarnings("all")
    private byte type;
    @java.lang.SuppressWarnings("all")
    private byte[] data;

    /**
     * 获取类型
     *
     * @param type 类型
     * @return 处理结果
     */
    public SIAction.SIActionBuilder type(SAType type) {
      this.type = (byte) type.getValue();
      return this;
    }

    /**
     * 获取类型
     *
     * @param type 类型
     * @return 处理结果
     */
    public SIAction.SIActionBuilder type(byte type) {
      this.type = type;
      return this;
    }

    /**
     * 获取大小
     *
     * @return 获取到的大小
     */
    public int getSize() {
      return 1 + 1 * data.length;
    }

    /**
     * 构造SIActionBuilder实例
     */
    @java.lang.SuppressWarnings("all")
    SIActionBuilder() {
    }

    /**
     *
     * @param data 数据
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public SIAction.SIActionBuilder data(final byte[] data) {
      if (data == null) {
        throw new java.lang.NullPointerException("data is marked non-null but is null");
      }
      this.data = data;
      return this;
    }

    /**
     * 构建
     *
     * @return 处理结果
     */
    @java.lang.SuppressWarnings("all")
    public SIAction build() {
      return new SIAction(this.type, this.data);
    }

    @java.lang.Override
    @java.lang.SuppressWarnings("all")
    public java.lang.String toString() {
      return "SIAction.SIActionBuilder(type=" + this.type + ", data=" + java.util.Arrays.toString(this.data) + ")";
    }
  }

  /**
   * 构造SIAction实例
   *
   * @param type 类型
   * @param data 数据
   */
  @java.lang.SuppressWarnings("all")
  SIAction(final byte type, final byte[] data) {
    if (data == null) {
      throw new java.lang.NullPointerException("data is marked non-null but is null");
    }
    this.type = type;
    this.data = data;
  }

  /**
   * 获取构建器
   *
   * @return 处理结果
   */
  @java.lang.SuppressWarnings("all")
  public static SIAction.SIActionBuilder builder() {
    return new SIAction.SIActionBuilder();
  }

  /**
   * 获取类型
   *
   * @return 获取到的类型
   */
  @java.lang.SuppressWarnings("all")
  public byte getType() {
    return this.type;
  }

  /**
   * 获取数据
   *
   * @return 获取到的数据
   */
  @java.lang.SuppressWarnings("all")
  public byte[] getData() {
    return this.data;
  }

  @java.lang.Override
  @java.lang.SuppressWarnings("all")
  public boolean equals(final java.lang.Object o) {
    if (o == this) return true;
    if (!(o instanceof SIAction)) return false;
    final SIAction other = (SIAction) o;
    if (this.getType() != other.getType()) return false;
    if (!java.util.Arrays.equals(this.getData(), other.getData())) return false;
    return true;
  }

  @java.lang.Override
  @java.lang.SuppressWarnings("all")
  public int hashCode() {
    final int PRIME = 59;
    int result = 1;
    result = result * PRIME + this.getType();
    result = result * PRIME + java.util.Arrays.hashCode(this.getData());
    return result;
  }

  @java.lang.Override
  @java.lang.SuppressWarnings("all")
  public java.lang.String toString() {
    return "SIAction(type=" + this.getType() + ", data=" + java.util.Arrays.toString(this.getData()) + ")";
  }
}
