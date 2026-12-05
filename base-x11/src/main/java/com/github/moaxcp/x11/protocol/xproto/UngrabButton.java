package com.github.moaxcp.x11.protocol.xproto;

import com.github.moaxcp.x11.protocol.OneWayRequest;
import com.github.moaxcp.x11.protocol.X11Input;
import com.github.moaxcp.x11.protocol.X11Output;
import java.io.IOException;

public final class UngrabButton implements OneWayRequest {
  public static final String PLUGIN_NAME = "xproto";
  public static final byte OPCODE = 29;
  private final byte button;
  private final int grabWindow;
  private final short modifiers;

  /**
   * 获取操作代码
   *
   * @return 获取到的操作代码
   */
  public byte getOpCode() {
    return OPCODE;
  }

  /**
   * 读取UngrabButton
   *
   * @param in in
   * @return 处理结果
   * @throws IOException 异常
   */
  public static UngrabButton readUngrabButton(X11Input in) throws IOException {
    UngrabButton.UngrabButtonBuilder javaBuilder = UngrabButton.builder();
    byte button = in.readCard8();
    short length = in.readCard16();
    int grabWindow = in.readCard32();
    short modifiers = in.readCard16();
    byte[] pad5 = in.readPad(2);
    javaBuilder.button(button);
    javaBuilder.grabWindow(grabWindow);
    javaBuilder.modifiers(modifiers);
    return javaBuilder.build();
  }

  @Override
  public void write(byte majorOpcode, X11Output out) throws IOException {
    out.writeCard8((byte) (Byte.toUnsignedInt(OPCODE)));
    out.writeCard8(button);
    out.writeCard16((short) getLength());
    out.writeCard32(grabWindow);
    out.writeCard16(modifiers);
    out.writePad(2);
  }

  /**
   * 判断是否为ModifiersEnabled
   *
   * @param maskEnums maskEnums
   * @return 是否满足条件
   */
  public boolean isModifiersEnabled(ModMask... maskEnums) {
    if (maskEnums == null) {
      throw new java.lang.NullPointerException("maskEnums is marked non-null but is null");
    }
    for (ModMask m : maskEnums) {
      if (!m.isEnabled(modifiers)) {
        return false;
      }
    }
    return true;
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


  public static class UngrabButtonBuilder {
    @java.lang.SuppressWarnings("all")
    private byte button;
    @java.lang.SuppressWarnings("all")
    private int grabWindow;
    @java.lang.SuppressWarnings("all")
    private short modifiers;

    /**
     * 获取button
     *
     * @param button button
     * @return 处理结果
     */
    public UngrabButton.UngrabButtonBuilder button(ButtonIndex button) {
      this.button = (byte) button.getValue();
      return this;
    }

    /**
     * 获取button
     *
     * @param button button
     * @return 处理结果
     */
    public UngrabButton.UngrabButtonBuilder button(byte button) {
      this.button = button;
      return this;
    }

    /**
     * 判断是否为ModifiersEnabled
     *
     * @param maskEnums maskEnums
     * @return 是否满足条件
     */
    public boolean isModifiersEnabled(ModMask... maskEnums) {
      if (maskEnums == null) {
        throw new java.lang.NullPointerException("maskEnums is marked non-null but is null");
      }
      for (ModMask m : maskEnums) {
        if (!m.isEnabled(modifiers)) {
          return false;
        }
      }
      return true;
    }

    /**
     * 获取modifiersEnable
     *
     * @param maskEnums maskEnums
     * @return 处理结果
     */
    public UngrabButton.UngrabButtonBuilder modifiersEnable(ModMask... maskEnums) {
      for (ModMask m : maskEnums) {
        modifiers((short) m.enableFor(modifiers));
      }
      return this;
    }

    /**
     * 获取modifiersDisable
     *
     * @param maskEnums maskEnums
     * @return 处理结果
     */
    public UngrabButton.UngrabButtonBuilder modifiersDisable(ModMask... maskEnums) {
      for (ModMask m : maskEnums) {
        modifiers((short) m.disableFor(modifiers));
      }
      return this;
    }

    /**
     * 获取大小
     *
     * @return 获取到的大小
     */
    public int getSize() {
      return 12;
    }

    /**
     * 构造UngrabButtonBuilder实例
     */
    @java.lang.SuppressWarnings("all")
    UngrabButtonBuilder() {
    }

    /**
     *
     * @param grabWindow grab窗口
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public UngrabButton.UngrabButtonBuilder grabWindow(final int grabWindow) {
      this.grabWindow = grabWindow;
      return this;
    }

    /**
     *
     * @param modifiers 参数
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public UngrabButton.UngrabButtonBuilder modifiers(final short modifiers) {
      this.modifiers = modifiers;
      return this;
    }

    /**
     * 构建
     *
     * @return 处理结果
     */
    @java.lang.SuppressWarnings("all")
    public UngrabButton build() {
      return new UngrabButton(this.button, this.grabWindow, this.modifiers);
    }

    @java.lang.Override
    @java.lang.SuppressWarnings("all")
    public java.lang.String toString() {
      return "UngrabButton.UngrabButtonBuilder(button=" + this.button + ", grabWindow=" + this.grabWindow + ", modifiers=" + this.modifiers + ")";
    }
  }

  /**
   * 构造UngrabButton实例
   *
   * @param button button
   * @param grabWindow grab窗口
   * @param modifiers modifiers
   */
  @java.lang.SuppressWarnings("all")
  UngrabButton(final byte button, final int grabWindow, final short modifiers) {
    this.button = button;
    this.grabWindow = grabWindow;
    this.modifiers = modifiers;
  }

  /**
   * 获取构建器
   *
   * @return 处理结果
   */
  @java.lang.SuppressWarnings("all")
  public static UngrabButton.UngrabButtonBuilder builder() {
    return new UngrabButton.UngrabButtonBuilder();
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
   * 获取Grab窗口
   *
   * @return 获取到的Grab窗口
   */
  @java.lang.SuppressWarnings("all")
  public int getGrabWindow() {
    return this.grabWindow;
  }

  /**
   * 获取Modifiers
   *
   * @return 获取到的Modifiers
   */
  @java.lang.SuppressWarnings("all")
  public short getModifiers() {
    return this.modifiers;
  }

  @java.lang.Override
  @java.lang.SuppressWarnings("all")
  public boolean equals(final java.lang.Object o) {
    if (o == this) return true;
    if (!(o instanceof UngrabButton)) return false;
    final UngrabButton other = (UngrabButton) o;
    if (this.getButton() != other.getButton()) return false;
    if (this.getGrabWindow() != other.getGrabWindow()) return false;
    if (this.getModifiers() != other.getModifiers()) return false;
    return true;
  }

  @java.lang.Override
  @java.lang.SuppressWarnings("all")
  public int hashCode() {
    final int PRIME = 59;
    int result = 1;
    result = result * PRIME + this.getButton();
    result = result * PRIME + this.getGrabWindow();
    result = result * PRIME + this.getModifiers();
    return result;
  }

  @java.lang.Override
  @java.lang.SuppressWarnings("all")
  public java.lang.String toString() {
    return "UngrabButton(button=" + this.getButton() + ", grabWindow=" + this.getGrabWindow() + ", modifiers=" + this.getModifiers() + ")";
  }
}
