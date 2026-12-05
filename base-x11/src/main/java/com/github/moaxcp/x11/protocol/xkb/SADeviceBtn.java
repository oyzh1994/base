package com.github.moaxcp.x11.protocol.xkb;

import com.github.moaxcp.x11.protocol.X11Input;
import com.github.moaxcp.x11.protocol.X11Output;
import com.github.moaxcp.x11.protocol.XStruct;
import java.io.IOException;

public final class SADeviceBtn implements ActionUnion, XStruct {
  public static final String PLUGIN_NAME = "xkb";
  private final byte type;
  private final byte flags;
  private final byte count;
  private final byte button;
  private final byte device;

  /**
   * 读取SADeviceBtn
   *
   * @param in in
   * @return 处理结果
   * @throws IOException 异常
   */
  public static SADeviceBtn readSADeviceBtn(X11Input in) throws IOException {
    SADeviceBtn.SADeviceBtnBuilder javaBuilder = SADeviceBtn.builder();
    byte type = in.readCard8();
    byte flags = in.readCard8();
    byte count = in.readCard8();
    byte button = in.readCard8();
    byte device = in.readCard8();
    byte[] pad5 = in.readPad(3);
    javaBuilder.type(type);
    javaBuilder.flags(flags);
    javaBuilder.count(count);
    javaBuilder.button(button);
    javaBuilder.device(device);
    return javaBuilder.build();
  }

  @Override
  public void write(X11Output out) throws IOException {
    out.writeCard8(type);
    out.writeCard8(flags);
    out.writeCard8(count);
    out.writeCard8(button);
    out.writeCard8(device);
    out.writePad(3);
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


  public static class SADeviceBtnBuilder {
    @java.lang.SuppressWarnings("all")
    private byte type;
    @java.lang.SuppressWarnings("all")
    private byte flags;
    @java.lang.SuppressWarnings("all")
    private byte count;
    @java.lang.SuppressWarnings("all")
    private byte button;
    @java.lang.SuppressWarnings("all")
    private byte device;

    /**
     * 获取类型
     *
     * @param type 类型
     * @return 处理结果
     */
    public SADeviceBtn.SADeviceBtnBuilder type(SAType type) {
      this.type = (byte) type.getValue();
      return this;
    }

    /**
     * 获取类型
     *
     * @param type 类型
     * @return 处理结果
     */
    public SADeviceBtn.SADeviceBtnBuilder type(byte type) {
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
     * 构造SADeviceBtnBuilder实例
     */
    @java.lang.SuppressWarnings("all")
    SADeviceBtnBuilder() {
    }

    /**
     *
     * @param flags 参数
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public SADeviceBtn.SADeviceBtnBuilder flags(final byte flags) {
      this.flags = flags;
      return this;
    }

    /**
     *
     * @param count 数量
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public SADeviceBtn.SADeviceBtnBuilder count(final byte count) {
      this.count = count;
      return this;
    }

    /**
     *
     * @param button 参数
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public SADeviceBtn.SADeviceBtnBuilder button(final byte button) {
      this.button = button;
      return this;
    }

    /**
     *
     * @param device 参数
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public SADeviceBtn.SADeviceBtnBuilder device(final byte device) {
      this.device = device;
      return this;
    }

    /**
     * 构建
     *
     * @return 处理结果
     */
    @java.lang.SuppressWarnings("all")
    public SADeviceBtn build() {
      return new SADeviceBtn(this.type, this.flags, this.count, this.button, this.device);
    }

    @java.lang.Override
    @java.lang.SuppressWarnings("all")
    public java.lang.String toString() {
      return "SADeviceBtn.SADeviceBtnBuilder(type=" + this.type + ", flags=" + this.flags + ", count=" + this.count + ", button=" + this.button + ", device=" + this.device + ")";
    }
  }

  /**
   * 构造SADeviceBtn实例
   *
   * @param type 类型
   * @param flags flags
   * @param count 数量
   * @param button button
   * @param device device
   */
  @java.lang.SuppressWarnings("all")
  SADeviceBtn(final byte type, final byte flags, final byte count, final byte button, final byte device) {
    this.type = type;
    this.flags = flags;
    this.count = count;
    this.button = button;
    this.device = device;
  }

  /**
   * 获取构建器
   *
   * @return 处理结果
   */
  @java.lang.SuppressWarnings("all")
  public static SADeviceBtn.SADeviceBtnBuilder builder() {
    return new SADeviceBtn.SADeviceBtnBuilder();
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

  /**
   * 获取Device
   *
   * @return 获取到的Device
   */
  @java.lang.SuppressWarnings("all")
  public byte getDevice() {
    return this.device;
  }

  @java.lang.Override
  @java.lang.SuppressWarnings("all")
  public boolean equals(final java.lang.Object o) {
    if (o == this) return true;
    if (!(o instanceof SADeviceBtn)) return false;
    final SADeviceBtn other = (SADeviceBtn) o;
    if (this.getType() != other.getType()) return false;
    if (this.getFlags() != other.getFlags()) return false;
    if (this.getCount() != other.getCount()) return false;
    if (this.getButton() != other.getButton()) return false;
    if (this.getDevice() != other.getDevice()) return false;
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
    result = result * PRIME + this.getDevice();
    return result;
  }

  @java.lang.Override
  @java.lang.SuppressWarnings("all")
  public java.lang.String toString() {
    return "SADeviceBtn(type=" + this.getType() + ", flags=" + this.getFlags() + ", count=" + this.getCount() + ", button=" + this.getButton() + ", device=" + this.getDevice() + ")";
  }
}
