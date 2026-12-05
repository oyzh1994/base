package com.github.moaxcp.x11.protocol.xkb;

import com.github.moaxcp.x11.protocol.X11Input;
import com.github.moaxcp.x11.protocol.X11Output;
import com.github.moaxcp.x11.protocol.XStruct;
import java.io.IOException;

public final class SAPtrBtn implements ActionUnion, XStruct {
  public static final String PLUGIN_NAME = "xkb";
  private final byte type;
  private final byte flags;
  private final byte count;
  private final byte button;

  /**
   * 读取SAPtrBtn
   *
   * @param in in
   * @return 处理结果
   * @throws IOException 异常
   */
  public static SAPtrBtn readSAPtrBtn(X11Input in) throws IOException {
    SAPtrBtn.SAPtrBtnBuilder javaBuilder = SAPtrBtn.builder();
    byte type = in.readCard8();
    byte flags = in.readCard8();
    byte count = in.readCard8();
    byte button = in.readCard8();
    byte[] pad4 = in.readPad(4);
    javaBuilder.type(type);
    javaBuilder.flags(flags);
    javaBuilder.count(count);
    javaBuilder.button(button);
    return javaBuilder.build();
  }

  @Override
  public void write(X11Output out) throws IOException {
    out.writeCard8(type);
    out.writeCard8(flags);
    out.writeCard8(count);
    out.writeCard8(button);
    out.writePad(4);
  }

  @Override
  public int getSize() {
    return 8;
  }

  /**
   * 获取Plugin名称
   *
   * @return 获取到的Plugin名称
   */
  public String getPluginName() {
    return PLUGIN_NAME;
  }


  public static class SAPtrBtnBuilder {
    @java.lang.SuppressWarnings("all")
    private byte type;
    @java.lang.SuppressWarnings("all")
    private byte flags;
    @java.lang.SuppressWarnings("all")
    private byte count;
    @java.lang.SuppressWarnings("all")
    private byte button;

    /**
     * 获取类型
     *
     * @param type 类型
     * @return 处理结果
     */
    public SAPtrBtn.SAPtrBtnBuilder type(SAType type) {
      this.type = (byte) type.getValue();
      return this;
    }

    /**
     * 获取类型
     *
     * @param type 类型
     * @return 处理结果
     */
    public SAPtrBtn.SAPtrBtnBuilder type(byte type) {
      this.type = type;
      return this;
    }

    /**
     * 获取大小
     *
     * @return 获取到的大小
     */
    public int getSize() {
      return 8;
    }

    /**
     * 构造SAPtrBtnBuilder实例
     */
    @java.lang.SuppressWarnings("all")
    SAPtrBtnBuilder() {
    }

    /**
     *
     * @param flags 参数
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public SAPtrBtn.SAPtrBtnBuilder flags(final byte flags) {
      this.flags = flags;
      return this;
    }

    /**
     *
     * @param count 数量
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public SAPtrBtn.SAPtrBtnBuilder count(final byte count) {
      this.count = count;
      return this;
    }

    /**
     *
     * @param button 参数
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public SAPtrBtn.SAPtrBtnBuilder button(final byte button) {
      this.button = button;
      return this;
    }

    /**
     * 构建
     *
     * @return 处理结果
     */
    @java.lang.SuppressWarnings("all")
    public SAPtrBtn build() {
      return new SAPtrBtn(this.type, this.flags, this.count, this.button);
    }

    @java.lang.Override
    @java.lang.SuppressWarnings("all")
    public java.lang.String toString() {
      return "SAPtrBtn.SAPtrBtnBuilder(type=" + this.type + ", flags=" + this.flags + ", count=" + this.count + ", button=" + this.button + ")";
    }
  }

  /**
   * 构造SAPtrBtn实例
   *
   * @param type 类型
   * @param flags flags
   * @param count 数量
   * @param button button
   */
  @java.lang.SuppressWarnings("all")
  SAPtrBtn(final byte type, final byte flags, final byte count, final byte button) {
    this.type = type;
    this.flags = flags;
    this.count = count;
    this.button = button;
  }

  /**
   * 获取构建器
   *
   * @return 处理结果
   */
  @java.lang.SuppressWarnings("all")
  public static SAPtrBtn.SAPtrBtnBuilder builder() {
    return new SAPtrBtn.SAPtrBtnBuilder();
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
   * 获取Flags
   *
   * @return 获取到的Flags
   */
  @java.lang.SuppressWarnings("all")
  public byte getFlags() {
    return this.flags;
  }

  /**
   * 获取数量
   *
   * @return 获取到的数量
   */
  @java.lang.SuppressWarnings("all")
  public byte getCount() {
    return this.count;
  }

  /**
   * 获取Button
   *
   * @return 获取到的Button
   */
  @java.lang.SuppressWarnings("all")
  public byte getButton() {
    return this.button;
  }

  @java.lang.Override
  @java.lang.SuppressWarnings("all")
  public boolean equals(final java.lang.Object o) {
    if (o == this) return true;
    if (!(o instanceof SAPtrBtn)) return false;
    final SAPtrBtn other = (SAPtrBtn) o;
    if (this.getType() != other.getType()) return false;
    if (this.getFlags() != other.getFlags()) return false;
    if (this.getCount() != other.getCount()) return false;
    if (this.getButton() != other.getButton()) return false;
    return true;
  }

  @java.lang.Override
  @java.lang.SuppressWarnings("all")
  public int hashCode() {
    final int PRIME = 59;
    int result = 1;
    result = result * PRIME + this.getType();
    result = result * PRIME + this.getFlags();
    result = result * PRIME + this.getCount();
    result = result * PRIME + this.getButton();
    return result;
  }

  @java.lang.Override
  @java.lang.SuppressWarnings("all")
  public java.lang.String toString() {
    return "SAPtrBtn(type=" + this.getType() + ", flags=" + this.getFlags() + ", count=" + this.getCount() + ", button=" + this.getButton() + ")";
  }
}
