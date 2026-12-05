package com.github.moaxcp.x11.protocol.xfixes;

import com.github.moaxcp.x11.protocol.OneWayRequest;
import com.github.moaxcp.x11.protocol.X11Input;
import com.github.moaxcp.x11.protocol.X11Output;
import java.io.IOException;

public final class SelectSelectionInput implements OneWayRequest {
  public static final String PLUGIN_NAME = "xfixes";
  public static final byte OPCODE = 2;
  private final int window;
  private final int selection;
  private final int eventMask;

  /**
   * 获取操作代码
   *
   * @return 获取到的操作代码
   */
  public byte getOpCode() {
    return OPCODE;
  }

  /**
   * 读取选择Selection输入
   *
   * @param in in
   * @return 处理结果
   * @throws IOException 异常
   */
  public static SelectSelectionInput readSelectSelectionInput(X11Input in) throws IOException {
    SelectSelectionInput.SelectSelectionInputBuilder javaBuilder = SelectSelectionInput.builder();
    byte majorOpcode = in.readCard8();
    short length = in.readCard16();
    int window = in.readCard32();
    int selection = in.readCard32();
    int eventMask = in.readCard32();
    javaBuilder.window(window);
    javaBuilder.selection(selection);
    javaBuilder.eventMask(eventMask);
    return javaBuilder.build();
  }

  @Override
  public void write(byte majorOpcode, X11Output out) throws IOException {
    out.writeCard8(majorOpcode);
    out.writeCard8((byte) (Byte.toUnsignedInt(OPCODE)));
    out.writeCard16((short) getLength());
    out.writeCard32(window);
    out.writeCard32(selection);
    out.writeCard32(eventMask);
  }

  /**
   * 判断是否为事件MaskEnabled
   *
   * @param maskEnums maskEnums
   * @return 是否满足条件
   */
  public boolean isEventMaskEnabled(SelectionEventMask... maskEnums) {
    if (maskEnums == null) {
      throw new java.lang.NullPointerException("maskEnums is marked non-null but is null");
    }
    for (SelectionEventMask m : maskEnums) {
      if (!m.isEnabled(eventMask)) {
        return false;
      }
    }
    return true;
  }

  @Override
  public int getSize() {
    return 16;
  }

  /**
   * 获取Plugin名称
   *
   * @return 获取到的Plugin名称
   */
  public String getPluginName() {
    return PLUGIN_NAME;
  }


  public static class SelectSelectionInputBuilder {
    @java.lang.SuppressWarnings("all")
    private int window;
    @java.lang.SuppressWarnings("all")
    private int selection;
    @java.lang.SuppressWarnings("all")
    private int eventMask;

    /**
     * 判断是否为事件MaskEnabled
     *
     * @param maskEnums maskEnums
     * @return 是否满足条件
     */
    public boolean isEventMaskEnabled(SelectionEventMask... maskEnums) {
      if (maskEnums == null) {
        throw new java.lang.NullPointerException("maskEnums is marked non-null but is null");
      }
      for (SelectionEventMask m : maskEnums) {
        if (!m.isEnabled(eventMask)) {
          return false;
        }
      }
      return true;
    }

    /**
     * 获取事件MaskEnable
     *
     * @param maskEnums maskEnums
     * @return 处理结果
     */
    public SelectSelectionInput.SelectSelectionInputBuilder eventMaskEnable(SelectionEventMask... maskEnums) {
      for (SelectionEventMask m : maskEnums) {
        eventMask((int) m.enableFor(eventMask));
      }
      return this;
    }

    /**
     * 获取事件MaskDisable
     *
     * @param maskEnums maskEnums
     * @return 处理结果
     */
    public SelectSelectionInput.SelectSelectionInputBuilder eventMaskDisable(SelectionEventMask... maskEnums) {
      for (SelectionEventMask m : maskEnums) {
        eventMask((int) m.disableFor(eventMask));
      }
      return this;
    }

    /**
     * 获取大小
     *
     * @return 获取到的大小
     */
    public int getSize() {
      return 16;
    }

    /**
     * 构造SelectSelectionInputBuilder实例
     */
    @java.lang.SuppressWarnings("all")
    SelectSelectionInputBuilder() {
    }

    /**
     *
     * @param window 窗口
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public SelectSelectionInput.SelectSelectionInputBuilder window(final int window) {
      this.window = window;
      return this;
    }

    /**
     *
     * @param selection 参数
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public SelectSelectionInput.SelectSelectionInputBuilder selection(final int selection) {
      this.selection = selection;
      return this;
    }

    /**
     *
     * @param eventMask 事件Mask
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public SelectSelectionInput.SelectSelectionInputBuilder eventMask(final int eventMask) {
      this.eventMask = eventMask;
      return this;
    }

    /**
     * 构建
     *
     * @return 处理结果
     */
    @java.lang.SuppressWarnings("all")
    public SelectSelectionInput build() {
      return new SelectSelectionInput(this.window, this.selection, this.eventMask);
    }

    @java.lang.Override
    @java.lang.SuppressWarnings("all")
    public java.lang.String toString() {
      return "SelectSelectionInput.SelectSelectionInputBuilder(window=" + this.window + ", selection=" + this.selection + ", eventMask=" + this.eventMask + ")";
    }
  }

  /**
   * 构造SelectSelectionInput实例
   *
   * @param window 窗口
   * @param selection selection
   * @param eventMask 事件Mask
   */
  @java.lang.SuppressWarnings("all")
  SelectSelectionInput(final int window, final int selection, final int eventMask) {
    this.window = window;
    this.selection = selection;
    this.eventMask = eventMask;
  }

  /**
   * 获取构建器
   *
   * @return 处理结果
   */
  @java.lang.SuppressWarnings("all")
  public static SelectSelectionInput.SelectSelectionInputBuilder builder() {
    return new SelectSelectionInput.SelectSelectionInputBuilder();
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
   * 获取Selection
   *
   * @return 获取到的Selection
   */
  @java.lang.SuppressWarnings("all")
  public int getSelection() {
    return this.selection;
  }

  /**
   * 获取事件Mask
   *
   * @return 获取到的事件Mask
   */
  @java.lang.SuppressWarnings("all")
  public int getEventMask() {
    return this.eventMask;
  }

  @java.lang.Override
  @java.lang.SuppressWarnings("all")
  public boolean equals(final java.lang.Object o) {
    if (o == this) return true;
    if (!(o instanceof SelectSelectionInput)) return false;
    final SelectSelectionInput other = (SelectSelectionInput) o;
    if (this.getWindow() != other.getWindow()) return false;
    if (this.getSelection() != other.getSelection()) return false;
    if (this.getEventMask() != other.getEventMask()) return false;
    return true;
  }

  @java.lang.Override
  @java.lang.SuppressWarnings("all")
  public int hashCode() {
    final int PRIME = 59;
    int result = 1;
    result = result * PRIME + this.getWindow();
    result = result * PRIME + this.getSelection();
    result = result * PRIME + this.getEventMask();
    return result;
  }

  @java.lang.Override
  @java.lang.SuppressWarnings("all")
  public java.lang.String toString() {
    return "SelectSelectionInput(window=" + this.getWindow() + ", selection=" + this.getSelection() + ", eventMask=" + this.getEventMask() + ")";
  }
}
