package com.github.moaxcp.x11.protocol.xproto;

import com.github.moaxcp.x11.protocol.X11Input;
import com.github.moaxcp.x11.protocol.X11Output;
import com.github.moaxcp.x11.protocol.XEvent;
import java.io.IOException;

public final class ConfigureRequestEvent implements XEvent {
  public static final String PLUGIN_NAME = "xproto";
  public static final byte NUMBER = 23;
  private final byte firstEventOffset;
  private final boolean sentEvent;
  private final byte stackMode;
  private final short sequenceNumber;
  private final int parent;
  private final int window;
  private final int sibling;
  private final short x;
  private final short y;
  private final short width;
  private final short height;
  private final short borderWidth;
  private final short valueMask;

  @Override
  public byte getResponseCode() {
    return (byte) (firstEventOffset + NUMBER);
  }

  @Override
  public byte getNumber() {
    return NUMBER;
  }

  /**
   * 读取Configure请求事件
   *
   * @param firstEventOffset first事件偏移量
   * @param sentEvent sent事件
   * @param in in
   * @return 处理结果
   * @throws IOException 异常
   */
  public static ConfigureRequestEvent readConfigureRequestEvent(byte firstEventOffset, boolean sentEvent, X11Input in) throws IOException {
    ConfigureRequestEvent.ConfigureRequestEventBuilder javaBuilder = ConfigureRequestEvent.builder();
    byte stackMode = in.readByte();
    short sequenceNumber = in.readCard16();
    int parent = in.readCard32();
    int window = in.readCard32();
    int sibling = in.readCard32();
    short x = in.readInt16();
    short y = in.readInt16();
    short width = in.readCard16();
    short height = in.readCard16();
    short borderWidth = in.readCard16();
    short valueMask = in.readCard16();
    byte[] pad12 = in.readPad(4);
    javaBuilder.stackMode(stackMode);
    javaBuilder.sequenceNumber(sequenceNumber);
    javaBuilder.parent(parent);
    javaBuilder.window(window);
    javaBuilder.sibling(sibling);
    javaBuilder.x(x);
    javaBuilder.y(y);
    javaBuilder.width(width);
    javaBuilder.height(height);
    javaBuilder.borderWidth(borderWidth);
    javaBuilder.valueMask(valueMask);
    javaBuilder.sentEvent(sentEvent);
    javaBuilder.firstEventOffset(firstEventOffset);
    return javaBuilder.build();
  }

  @Override
  public void write(X11Output out) throws IOException {
    out.writeCard8(sentEvent ? (byte) (128 | getResponseCode()) : getResponseCode());
    out.writeByte(stackMode);
    out.writeCard16(sequenceNumber);
    out.writeCard32(parent);
    out.writeCard32(window);
    out.writeCard32(sibling);
    out.writeInt16(x);
    out.writeInt16(y);
    out.writeCard16(width);
    out.writeCard16(height);
    out.writeCard16(borderWidth);
    out.writeCard16(valueMask);
    out.writePad(4);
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
    return 32;
  }

  /**
   * 获取Plugin名称
   *
   * @return 获取到的Plugin名称
   */
  public String getPluginName() {
    return PLUGIN_NAME;
  }


  public static class ConfigureRequestEventBuilder {
    @java.lang.SuppressWarnings("all")
    private byte firstEventOffset;
    @java.lang.SuppressWarnings("all")
    private boolean sentEvent;
    @java.lang.SuppressWarnings("all")
    private byte stackMode;
    @java.lang.SuppressWarnings("all")
    private short sequenceNumber;
    @java.lang.SuppressWarnings("all")
    private int parent;
    @java.lang.SuppressWarnings("all")
    private int window;
    @java.lang.SuppressWarnings("all")
    private int sibling;
    @java.lang.SuppressWarnings("all")
    private short x;
    @java.lang.SuppressWarnings("all")
    private short y;
    @java.lang.SuppressWarnings("all")
    private short width;
    @java.lang.SuppressWarnings("all")
    private short height;
    @java.lang.SuppressWarnings("all")
    private short borderWidth;
    @java.lang.SuppressWarnings("all")
    private short valueMask;

    /**
     * 获取stack模式
     *
     * @param stackMode stack模式
     * @return 处理结果
     */
    public ConfigureRequestEvent.ConfigureRequestEventBuilder stackMode(StackMode stackMode) {
      this.stackMode = (byte) stackMode.getValue();
      return this;
    }

    /**
     * 获取stack模式
     *
     * @param stackMode stack模式
     * @return 处理结果
     */
    public ConfigureRequestEvent.ConfigureRequestEventBuilder stackMode(byte stackMode) {
      this.stackMode = stackMode;
      return this;
    }

    /**
     * 获取值Mask
     *
     * @param valueMask 值Mask
     * @return 处理结果
     */
    private ConfigureRequestEvent.ConfigureRequestEventBuilder valueMask(short valueMask) {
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
    private ConfigureRequestEvent.ConfigureRequestEventBuilder valueMaskEnable(ConfigWindow... maskEnums) {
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
    private ConfigureRequestEvent.ConfigureRequestEventBuilder valueMaskDisable(ConfigWindow... maskEnums) {
      for (ConfigWindow m : maskEnums) {
        valueMask((short) m.disableFor(valueMask));
      }
      return this;
    }

    /**
     * 获取大小
     *
     * @return 获取到的大小
     */
    public int getSize() {
      return 32;
    }

    /**
     * 构造ConfigureRequestEventBuilder实例
     */
    @java.lang.SuppressWarnings("all")
    ConfigureRequestEventBuilder() {
    }

    /**
     *
     * @param firstEventOffset first事件偏移量
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public ConfigureRequestEvent.ConfigureRequestEventBuilder firstEventOffset(final byte firstEventOffset) {
      this.firstEventOffset = firstEventOffset;
      return this;
    }

    /**
     *
     * @param sentEvent sent事件
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public ConfigureRequestEvent.ConfigureRequestEventBuilder sentEvent(final boolean sentEvent) {
      this.sentEvent = sentEvent;
      return this;
    }

    /**
     *
     * @param sequenceNumber sequence数值
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public ConfigureRequestEvent.ConfigureRequestEventBuilder sequenceNumber(final short sequenceNumber) {
      this.sequenceNumber = sequenceNumber;
      return this;
    }

    /**
     *
     * @param parent 父级
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public ConfigureRequestEvent.ConfigureRequestEventBuilder parent(final int parent) {
      this.parent = parent;
      return this;
    }

    /**
     *
     * @param window 窗口
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public ConfigureRequestEvent.ConfigureRequestEventBuilder window(final int window) {
      this.window = window;
      return this;
    }

    /**
     *
     * @param sibling 参数
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public ConfigureRequestEvent.ConfigureRequestEventBuilder sibling(final int sibling) {
      this.sibling = sibling;
      return this;
    }

    /**
     *
     * @param x 参数
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public ConfigureRequestEvent.ConfigureRequestEventBuilder x(final short x) {
      this.x = x;
      return this;
    }

    /**
     *
     * @param y 参数
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public ConfigureRequestEvent.ConfigureRequestEventBuilder y(final short y) {
      this.y = y;
      return this;
    }

    /**
     *
     * @param width 宽度
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public ConfigureRequestEvent.ConfigureRequestEventBuilder width(final short width) {
      this.width = width;
      return this;
    }

    /**
     *
     * @param height 高度
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public ConfigureRequestEvent.ConfigureRequestEventBuilder height(final short height) {
      this.height = height;
      return this;
    }

    /**
     *
     * @param borderWidth border宽度
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public ConfigureRequestEvent.ConfigureRequestEventBuilder borderWidth(final short borderWidth) {
      this.borderWidth = borderWidth;
      return this;
    }

    /**
     * 构建
     *
     * @return 处理结果
     */
    @java.lang.SuppressWarnings("all")
    public ConfigureRequestEvent build() {
      return new ConfigureRequestEvent(this.firstEventOffset, this.sentEvent, this.stackMode, this.sequenceNumber, this.parent, this.window, this.sibling, this.x, this.y, this.width, this.height, this.borderWidth, this.valueMask);
    }

    @java.lang.Override
    @java.lang.SuppressWarnings("all")
    public java.lang.String toString() {
      return "ConfigureRequestEvent.ConfigureRequestEventBuilder(firstEventOffset=" + this.firstEventOffset + ", sentEvent=" + this.sentEvent + ", stackMode=" + this.stackMode + ", sequenceNumber=" + this.sequenceNumber + ", parent=" + this.parent + ", window=" + this.window + ", sibling=" + this.sibling + ", x=" + this.x + ", y=" + this.y + ", width=" + this.width + ", height=" + this.height + ", borderWidth=" + this.borderWidth + ", valueMask=" + this.valueMask + ")";
    }
  }

  /**
   * 构造ConfigureRequestEvent实例
   *
   * @param firstEventOffset first事件偏移量
   * @param sentEvent sent事件
   * @param stackMode stack模式
   * @param sequenceNumber sequence数值
   * @param parent 父级
   * @param window 窗口
   * @param sibling sibling
   * @param x 参数
   * @param y 参数
   * @param width 宽度
   * @param height 高度
   * @param borderWidth border宽度
   * @param valueMask 值Mask
   */
  @java.lang.SuppressWarnings("all")
  ConfigureRequestEvent(final byte firstEventOffset, final boolean sentEvent, final byte stackMode, final short sequenceNumber, final int parent, final int window, final int sibling, final short x, final short y, final short width, final short height, final short borderWidth, final short valueMask) {
    this.firstEventOffset = firstEventOffset;
    this.sentEvent = sentEvent;
    this.stackMode = stackMode;
    this.sequenceNumber = sequenceNumber;
    this.parent = parent;
    this.window = window;
    this.sibling = sibling;
    this.x = x;
    this.y = y;
    this.width = width;
    this.height = height;
    this.borderWidth = borderWidth;
    this.valueMask = valueMask;
  }

  /**
   * 获取构建器
   *
   * @return 处理结果
   */
  @java.lang.SuppressWarnings("all")
  public static ConfigureRequestEvent.ConfigureRequestEventBuilder builder() {
    return new ConfigureRequestEvent.ConfigureRequestEventBuilder();
  }

  /**
   * 获取First事件偏移量
   *
   * @return 获取到的First事件偏移量
   */
  @java.lang.SuppressWarnings("all")
  public byte getFirstEventOffset() {
    return this.firstEventOffset;
  }

  /**
   * 判断是否为Sent事件
   *
   * @return 是否满足条件
   */
  @java.lang.SuppressWarnings("all")
  public boolean isSentEvent() {
    return this.sentEvent;
  }

  /**
   * 获取Stack模式
   *
   * @return 获取到的Stack模式
   */
  @java.lang.SuppressWarnings("all")
  public byte getStackMode() {
    return this.stackMode;
  }

  /**
   * 获取Sequence数值
   *
   * @return 获取到的Sequence数值
   */
  @java.lang.SuppressWarnings("all")
  public short getSequenceNumber() {
    return this.sequenceNumber;
  }

  /**
   * 获取父级
   *
   * @return 获取到的父级
   */
  @java.lang.SuppressWarnings("all")
  public int getParent() {
    return this.parent;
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
   * 获取Sibling
   *
   * @return 获取到的Sibling
   */
  @java.lang.SuppressWarnings("all")
  public int getSibling() {
    return this.sibling;
  }

  /**
   * 获取X
   *
   * @return 获取到的X
   */
  @java.lang.SuppressWarnings("all")
  public short getX() {
    return this.x;
  }

  /**
   * 获取Y
   *
   * @return 获取到的Y
   */
  @java.lang.SuppressWarnings("all")
  public short getY() {
    return this.y;
  }

  /**
   * 获取宽度
   *
   * @return 获取到的宽度
   */
  @java.lang.SuppressWarnings("all")
  public short getWidth() {
    return this.width;
  }

  /**
   * 获取高度
   *
   * @return 获取到的高度
   */
  @java.lang.SuppressWarnings("all")
  public short getHeight() {
    return this.height;
  }

  /**
   * 获取Border宽度
   *
   * @return 获取到的Border宽度
   */
  @java.lang.SuppressWarnings("all")
  public short getBorderWidth() {
    return this.borderWidth;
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

  @java.lang.Override
  @java.lang.SuppressWarnings("all")
  public boolean equals(final java.lang.Object o) {
    if (o == this) return true;
    if (!(o instanceof ConfigureRequestEvent)) return false;
    final ConfigureRequestEvent other = (ConfigureRequestEvent) o;
    if (this.getFirstEventOffset() != other.getFirstEventOffset()) return false;
    if (this.isSentEvent() != other.isSentEvent()) return false;
    if (this.getStackMode() != other.getStackMode()) return false;
    if (this.getSequenceNumber() != other.getSequenceNumber()) return false;
    if (this.getParent() != other.getParent()) return false;
    if (this.getWindow() != other.getWindow()) return false;
    if (this.getSibling() != other.getSibling()) return false;
    if (this.getX() != other.getX()) return false;
    if (this.getY() != other.getY()) return false;
    if (this.getWidth() != other.getWidth()) return false;
    if (this.getHeight() != other.getHeight()) return false;
    if (this.getBorderWidth() != other.getBorderWidth()) return false;
    if (this.getValueMask() != other.getValueMask()) return false;
    return true;
  }

  @java.lang.Override
  @java.lang.SuppressWarnings("all")
  public int hashCode() {
    final int PRIME = 59;
    int result = 1;
    result = result * PRIME + this.getFirstEventOffset();
    result = result * PRIME + (this.isSentEvent() ? 79 : 97);
    result = result * PRIME + this.getStackMode();
    result = result * PRIME + this.getSequenceNumber();
    result = result * PRIME + this.getParent();
    result = result * PRIME + this.getWindow();
    result = result * PRIME + this.getSibling();
    result = result * PRIME + this.getX();
    result = result * PRIME + this.getY();
    result = result * PRIME + this.getWidth();
    result = result * PRIME + this.getHeight();
    result = result * PRIME + this.getBorderWidth();
    result = result * PRIME + this.getValueMask();
    return result;
  }

  @java.lang.Override
  @java.lang.SuppressWarnings("all")
  public java.lang.String toString() {
    return "ConfigureRequestEvent(firstEventOffset=" + this.getFirstEventOffset() + ", sentEvent=" + this.isSentEvent() + ", stackMode=" + this.getStackMode() + ", sequenceNumber=" + this.getSequenceNumber() + ", parent=" + this.getParent() + ", window=" + this.getWindow() + ", sibling=" + this.getSibling() + ", x=" + this.getX() + ", y=" + this.getY() + ", width=" + this.getWidth() + ", height=" + this.getHeight() + ", borderWidth=" + this.getBorderWidth() + ", valueMask=" + this.getValueMask() + ")";
  }
}
