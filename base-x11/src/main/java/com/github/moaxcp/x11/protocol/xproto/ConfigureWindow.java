package com.github.moaxcp.x11.protocol.xproto;

import com.github.moaxcp.x11.protocol.OneWayRequest;
import com.github.moaxcp.x11.protocol.X11Input;
import com.github.moaxcp.x11.protocol.X11Output;
import java.io.IOException;

public final class ConfigureWindow implements OneWayRequest {
  public static final String PLUGIN_NAME = "xproto";
  public static final byte OPCODE = 12;
  private final int window;
  private final short valueMask;
  private final int x;
  private final int y;
  private final int width;
  private final int height;
  private final int borderWidth;
  private final int sibling;
  private final int stackMode;

  /**
   * 获取操作代码
   *
   * @return 获取到的操作代码
   */
  public byte getOpCode() {
    return OPCODE;
  }

  /**
   * 读取Configure窗口
   *
   * @param in in
   * @return 处理结果
   * @throws IOException 异常
   */
  public static ConfigureWindow readConfigureWindow(X11Input in) throws IOException {
    ConfigureWindow.ConfigureWindowBuilder javaBuilder = ConfigureWindow.builder();
    byte[] pad1 = in.readPad(1);
    short length = in.readCard16();
    int window = in.readCard32();
    short valueMask = in.readCard16();
    byte[] pad5 = in.readPad(2);
    int x = 0;
    int y = 0;
    int width = 0;
    int height = 0;
    int borderWidth = 0;
    int sibling = 0;
    int stackMode = 0;
    javaBuilder.window(window);
    javaBuilder.valueMask(valueMask);
    if (ConfigWindow.X.isEnabled(Short.toUnsignedInt(valueMask))) {
      x = in.readInt32();
      javaBuilder.x(x);
    }
    if (ConfigWindow.Y.isEnabled(Short.toUnsignedInt(valueMask))) {
      y = in.readInt32();
      javaBuilder.y(y);
    }
    if (ConfigWindow.WIDTH.isEnabled(Short.toUnsignedInt(valueMask))) {
      width = in.readCard32();
      javaBuilder.width(width);
    }
    if (ConfigWindow.HEIGHT.isEnabled(Short.toUnsignedInt(valueMask))) {
      height = in.readCard32();
      javaBuilder.height(height);
    }
    if (ConfigWindow.BORDER_WIDTH.isEnabled(Short.toUnsignedInt(valueMask))) {
      borderWidth = in.readCard32();
      javaBuilder.borderWidth(borderWidth);
    }
    if (ConfigWindow.SIBLING.isEnabled(Short.toUnsignedInt(valueMask))) {
      sibling = in.readCard32();
      javaBuilder.sibling(sibling);
    }
    if (ConfigWindow.STACK_MODE.isEnabled(Short.toUnsignedInt(valueMask))) {
      stackMode = in.readCard32();
      javaBuilder.stackMode(stackMode);
    }
    in.readPadAlign(javaBuilder.getSize());
    return javaBuilder.build();
  }

  @Override
  public void write(byte majorOpcode, X11Output out) throws IOException {
    out.writeCard8((byte) (Byte.toUnsignedInt(OPCODE)));
    out.writePad(1);
    out.writeCard16((short) getLength());
    out.writeCard32(window);
    out.writeCard16(valueMask);
    out.writePad(2);
    if (ConfigWindow.X.isEnabled(Short.toUnsignedInt(valueMask))) {
      out.writeInt32(x);
    }
    if (ConfigWindow.Y.isEnabled(Short.toUnsignedInt(valueMask))) {
      out.writeInt32(y);
    }
    if (ConfigWindow.WIDTH.isEnabled(Short.toUnsignedInt(valueMask))) {
      out.writeCard32(width);
    }
    if (ConfigWindow.HEIGHT.isEnabled(Short.toUnsignedInt(valueMask))) {
      out.writeCard32(height);
    }
    if (ConfigWindow.BORDER_WIDTH.isEnabled(Short.toUnsignedInt(valueMask))) {
      out.writeCard32(borderWidth);
    }
    if (ConfigWindow.SIBLING.isEnabled(Short.toUnsignedInt(valueMask))) {
      out.writeCard32(sibling);
    }
    if (ConfigWindow.STACK_MODE.isEnabled(Short.toUnsignedInt(valueMask))) {
      out.writeCard32(stackMode);
    }
    out.writePadAlign(getSize());
  }

  /**
   * 判断是否为值MaskEnabled
   *
   * @param maskEnums maskEnums
   * @return 是否满足条件
   */
  public boolean isValueMaskEnabled(ConfigWindow... maskEnums) {
    if (maskEnums == null) {
      throw new java.lang.NullPointerException("maskEnums is marked non-null but is null");
    }
    for (ConfigWindow m : maskEnums) {
      if (!m.isEnabled(valueMask)) {
        return false;
      }
    }
    return true;
  }

  @Override
  public int getSize() {
    return 12 + (ConfigWindow.X.isEnabled(Short.toUnsignedInt(valueMask)) ? 4 : 0) + (ConfigWindow.Y.isEnabled(Short.toUnsignedInt(valueMask)) ? 4 : 0) + (ConfigWindow.WIDTH.isEnabled(Short.toUnsignedInt(valueMask)) ? 4 : 0) + (ConfigWindow.HEIGHT.isEnabled(Short.toUnsignedInt(valueMask)) ? 4 : 0) + (ConfigWindow.BORDER_WIDTH.isEnabled(Short.toUnsignedInt(valueMask)) ? 4 : 0) + (ConfigWindow.SIBLING.isEnabled(Short.toUnsignedInt(valueMask)) ? 4 : 0) + (ConfigWindow.STACK_MODE.isEnabled(Short.toUnsignedInt(valueMask)) ? 4 : 0);
  }

  /**
   * 获取Plugin名称
   *
   * @return 获取到的Plugin名称
   */
  public String getPluginName() {
    return PLUGIN_NAME;
  }


  public static class ConfigureWindowBuilder {
    @java.lang.SuppressWarnings("all")
    private int window;
    @java.lang.SuppressWarnings("all")
    private short valueMask;
    @java.lang.SuppressWarnings("all")
    private int x;
    @java.lang.SuppressWarnings("all")
    private int y;
    @java.lang.SuppressWarnings("all")
    private int width;
    @java.lang.SuppressWarnings("all")
    private int height;
    @java.lang.SuppressWarnings("all")
    private int borderWidth;
    @java.lang.SuppressWarnings("all")
    private int sibling;
    @java.lang.SuppressWarnings("all")
    private int stackMode;

    /**
     * 获取值Mask
     *
     * @param valueMask 值Mask
     * @return 处理结果
     */
    private ConfigureWindow.ConfigureWindowBuilder valueMask(short valueMask) {
      this.valueMask = valueMask;
      return this;
    }

    /**
     * 判断是否为值MaskEnabled
     *
     * @param maskEnums maskEnums
     * @return 是否满足条件
     */
    public boolean isValueMaskEnabled(ConfigWindow... maskEnums) {
      if (maskEnums == null) {
        throw new java.lang.NullPointerException("maskEnums is marked non-null but is null");
      }
      for (ConfigWindow m : maskEnums) {
        if (!m.isEnabled(valueMask)) {
          return false;
        }
      }
      return true;
    }

    /**
     * 获取值MaskEnable
     *
     * @param maskEnums maskEnums
     * @return 处理结果
     */
    private ConfigureWindow.ConfigureWindowBuilder valueMaskEnable(ConfigWindow... maskEnums) {
      for (ConfigWindow m : maskEnums) {
        valueMask((short) m.enableFor(valueMask));
      }
      return this;
    }

    /**
     * 获取值MaskDisable
     *
     * @param maskEnums maskEnums
     * @return 处理结果
     */
    private ConfigureWindow.ConfigureWindowBuilder valueMaskDisable(ConfigWindow... maskEnums) {
      for (ConfigWindow m : maskEnums) {
        valueMask((short) m.disableFor(valueMask));
      }
      return this;
    }

    /**
     * 获取x
     *
     * @param x 参数
     * @return 处理结果
     */
    public ConfigureWindow.ConfigureWindowBuilder x(int x) {
      this.x = x;
      valueMaskEnable(ConfigWindow.X);
      return this;
    }

    /**
     * 获取y
     *
     * @param y 参数
     * @return 处理结果
     */
    public ConfigureWindow.ConfigureWindowBuilder y(int y) {
      this.y = y;
      valueMaskEnable(ConfigWindow.Y);
      return this;
    }

    /**
     * 获取宽度
     *
     * @param width 宽度
     * @return 处理结果
     */
    public ConfigureWindow.ConfigureWindowBuilder width(int width) {
      this.width = width;
      valueMaskEnable(ConfigWindow.WIDTH);
      return this;
    }

    /**
     * 获取高度
     *
     * @param height 高度
     * @return 处理结果
     */
    public ConfigureWindow.ConfigureWindowBuilder height(int height) {
      this.height = height;
      valueMaskEnable(ConfigWindow.HEIGHT);
      return this;
    }

    /**
     * 获取border宽度
     *
     * @param borderWidth border宽度
     * @return 处理结果
     */
    public ConfigureWindow.ConfigureWindowBuilder borderWidth(int borderWidth) {
      this.borderWidth = borderWidth;
      valueMaskEnable(ConfigWindow.BORDER_WIDTH);
      return this;
    }

    /**
     * 获取sibling
     *
     * @param sibling sibling
     * @return 处理结果
     */
    public ConfigureWindow.ConfigureWindowBuilder sibling(int sibling) {
      this.sibling = sibling;
      valueMaskEnable(ConfigWindow.SIBLING);
      return this;
    }

    /**
     * 获取stack模式
     *
     * @param stackMode stack模式
     * @return 处理结果
     */
    public ConfigureWindow.ConfigureWindowBuilder stackMode(int stackMode) {
      this.stackMode = stackMode;
      valueMaskEnable(ConfigWindow.STACK_MODE);
      return this;
    }

    /**
     * 获取stack模式
     *
     * @param stackMode stack模式
     * @return 处理结果
     */
    public ConfigureWindow.ConfigureWindowBuilder stackMode(StackMode stackMode) {
      this.stackMode = (int) stackMode.getValue();
      valueMaskEnable(ConfigWindow.STACK_MODE);
      return this;
    }

    /**
     * 获取大小
     *
     * @return 获取到的大小
     */
    public int getSize() {
      return 12 + (ConfigWindow.X.isEnabled(Short.toUnsignedInt(valueMask)) ? 4 : 0) + (ConfigWindow.Y.isEnabled(Short.toUnsignedInt(valueMask)) ? 4 : 0) + (ConfigWindow.WIDTH.isEnabled(Short.toUnsignedInt(valueMask)) ? 4 : 0) + (ConfigWindow.HEIGHT.isEnabled(Short.toUnsignedInt(valueMask)) ? 4 : 0) + (ConfigWindow.BORDER_WIDTH.isEnabled(Short.toUnsignedInt(valueMask)) ? 4 : 0) + (ConfigWindow.SIBLING.isEnabled(Short.toUnsignedInt(valueMask)) ? 4 : 0) + (ConfigWindow.STACK_MODE.isEnabled(Short.toUnsignedInt(valueMask)) ? 4 : 0);
    }

    /**
     * 构造ConfigureWindowBuilder实例
     */
    @java.lang.SuppressWarnings("all")
    ConfigureWindowBuilder() {
    }

    /**
     *
     * @param window 窗口
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public ConfigureWindow.ConfigureWindowBuilder window(final int window) {
      this.window = window;
      return this;
    }

    /**
     * 构建
     *
     * @return 处理结果
     */
    @java.lang.SuppressWarnings("all")
    public ConfigureWindow build() {
      return new ConfigureWindow(this.window, this.valueMask, this.x, this.y, this.width, this.height, this.borderWidth, this.sibling, this.stackMode);
    }

    @java.lang.Override
    @java.lang.SuppressWarnings("all")
    public java.lang.String toString() {
      return "ConfigureWindow.ConfigureWindowBuilder(window=" + this.window + ", valueMask=" + this.valueMask + ", x=" + this.x + ", y=" + this.y + ", width=" + this.width + ", height=" + this.height + ", borderWidth=" + this.borderWidth + ", sibling=" + this.sibling + ", stackMode=" + this.stackMode + ")";
    }
  }

  /**
   * 构造ConfigureWindow实例
   *
   * @param window 窗口
   * @param valueMask 值Mask
   * @param x 参数
   * @param y 参数
   * @param width 宽度
   * @param height 高度
   * @param borderWidth border宽度
   * @param sibling sibling
   * @param stackMode stack模式
   */
  @java.lang.SuppressWarnings("all")
  ConfigureWindow(final int window, final short valueMask, final int x, final int y, final int width, final int height, final int borderWidth, final int sibling, final int stackMode) {
    this.window = window;
    this.valueMask = valueMask;
    this.x = x;
    this.y = y;
    this.width = width;
    this.height = height;
    this.borderWidth = borderWidth;
    this.sibling = sibling;
    this.stackMode = stackMode;
  }

  /**
   * 获取构建器
   *
   * @return 处理结果
   */
  @java.lang.SuppressWarnings("all")
  public static ConfigureWindow.ConfigureWindowBuilder builder() {
    return new ConfigureWindow.ConfigureWindowBuilder();
  }

  /**
   * 获取窗口
   *
   * @return 获取到的窗口
   */
  @java.lang.SuppressWarnings("all")
  public int getWindow() {
    return this.window;
  }

  /**
   * 获取值Mask
   *
   * @return 获取到的值Mask
   */
  @java.lang.SuppressWarnings("all")
  public short getValueMask() {
    return this.valueMask;
  }

  /**
   * 获取X
   *
   * @return 获取到的X
   */
  @java.lang.SuppressWarnings("all")
  public int getX() {
    return this.x;
  }

  /**
   * 获取Y
   *
   * @return 获取到的Y
   */
  @java.lang.SuppressWarnings("all")
  public int getY() {
    return this.y;
  }

  /**
   * 获取宽度
   *
   * @return 获取到的宽度
   */
  @java.lang.SuppressWarnings("all")
  public int getWidth() {
    return this.width;
  }

  /**
   * 获取高度
   *
   * @return 获取到的高度
   */
  @java.lang.SuppressWarnings("all")
  public int getHeight() {
    return this.height;
  }

  /**
   * 获取Border宽度
   *
   * @return 获取到的Border宽度
   */
  @java.lang.SuppressWarnings("all")
  public int getBorderWidth() {
    return this.borderWidth;
  }

  /**
   * 获取Sibling
   *
   * @return 获取到的Sibling
   */
  @java.lang.SuppressWarnings("all")
  public int getSibling() {
    return this.sibling;
  }

  /**
   * 获取Stack模式
   *
   * @return 获取到的Stack模式
   */
  @java.lang.SuppressWarnings("all")
  public int getStackMode() {
    return this.stackMode;
  }

  @java.lang.Override
  @java.lang.SuppressWarnings("all")
  public boolean equals(final java.lang.Object o) {
    if (o == this) return true;
    if (!(o instanceof ConfigureWindow)) return false;
    final ConfigureWindow other = (ConfigureWindow) o;
    if (this.getWindow() != other.getWindow()) return false;
    if (this.getValueMask() != other.getValueMask()) return false;
    if (this.getX() != other.getX()) return false;
    if (this.getY() != other.getY()) return false;
    if (this.getWidth() != other.getWidth()) return false;
    if (this.getHeight() != other.getHeight()) return false;
    if (this.getBorderWidth() != other.getBorderWidth()) return false;
    if (this.getSibling() != other.getSibling()) return false;
    if (this.getStackMode() != other.getStackMode()) return false;
    return true;
  }

  @java.lang.Override
  @java.lang.SuppressWarnings("all")
  public int hashCode() {
    final int PRIME = 59;
    int result = 1;
    result = result * PRIME + this.getWindow();
    result = result * PRIME + this.getValueMask();
    result = result * PRIME + this.getX();
    result = result * PRIME + this.getY();
    result = result * PRIME + this.getWidth();
    result = result * PRIME + this.getHeight();
    result = result * PRIME + this.getBorderWidth();
    result = result * PRIME + this.getSibling();
    result = result * PRIME + this.getStackMode();
    return result;
  }

  @java.lang.Override
  @java.lang.SuppressWarnings("all")
  public java.lang.String toString() {
    return "ConfigureWindow(window=" + this.getWindow() + ", valueMask=" + this.getValueMask() + ", x=" + this.getX() + ", y=" + this.getY() + ", width=" + this.getWidth() + ", height=" + this.getHeight() + ", borderWidth=" + this.getBorderWidth() + ", sibling=" + this.getSibling() + ", stackMode=" + this.getStackMode() + ")";
  }
}
