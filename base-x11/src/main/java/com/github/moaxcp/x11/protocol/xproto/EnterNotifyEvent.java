package com.github.moaxcp.x11.protocol.xproto;

import com.github.moaxcp.x11.protocol.X11Input;
import com.github.moaxcp.x11.protocol.X11Output;
import com.github.moaxcp.x11.protocol.XEvent;
import java.io.IOException;

public final class EnterNotifyEvent implements XEvent {
  public static final String PLUGIN_NAME = "xproto";
  public static final byte NUMBER = 7;
  private final byte firstEventOffset;
  private final boolean sentEvent;
  private final byte detail;
  private final short sequenceNumber;
  private final int time;
  private final int root;
  private final int event;
  private final int child;
  private final short rootX;
  private final short rootY;
  private final short eventX;
  private final short eventY;
  private final short state;
  private final byte mode;
  private final byte sameScreenFocus;

  @Override
  public byte getResponseCode() {
    return (byte) (firstEventOffset + NUMBER);
  }

  @Override
  public byte getNumber() {
    return NUMBER;
  }

  /**
   * 读取EnterNotify事件
   *
   * @param firstEventOffset first事件偏移量
   * @param sentEvent sent事件
   * @param in in
   * @return 处理结果
   * @throws IOException 异常
   */
  public static EnterNotifyEvent readEnterNotifyEvent(byte firstEventOffset, boolean sentEvent, X11Input in) throws IOException {
    EnterNotifyEvent.EnterNotifyEventBuilder javaBuilder = EnterNotifyEvent.builder();
    byte detail = in.readByte();
    short sequenceNumber = in.readCard16();
    int time = in.readCard32();
    int root = in.readCard32();
    int event = in.readCard32();
    int child = in.readCard32();
    short rootX = in.readInt16();
    short rootY = in.readInt16();
    short eventX = in.readInt16();
    short eventY = in.readInt16();
    short state = in.readCard16();
    byte mode = in.readByte();
    byte sameScreenFocus = in.readByte();
    javaBuilder.detail(detail);
    javaBuilder.sequenceNumber(sequenceNumber);
    javaBuilder.time(time);
    javaBuilder.root(root);
    javaBuilder.event(event);
    javaBuilder.child(child);
    javaBuilder.rootX(rootX);
    javaBuilder.rootY(rootY);
    javaBuilder.eventX(eventX);
    javaBuilder.eventY(eventY);
    javaBuilder.state(state);
    javaBuilder.mode(mode);
    javaBuilder.sameScreenFocus(sameScreenFocus);
    javaBuilder.sentEvent(sentEvent);
    javaBuilder.firstEventOffset(firstEventOffset);
    return javaBuilder.build();
  }

  @Override
  public void write(X11Output out) throws IOException {
    out.writeCard8(sentEvent ? (byte) (128 | getResponseCode()) : getResponseCode());
    out.writeByte(detail);
    out.writeCard16(sequenceNumber);
    out.writeCard32(time);
    out.writeCard32(root);
    out.writeCard32(event);
    out.writeCard32(child);
    out.writeInt16(rootX);
    out.writeInt16(rootY);
    out.writeInt16(eventX);
    out.writeInt16(eventY);
    out.writeCard16(state);
    out.writeByte(mode);
    out.writeByte(sameScreenFocus);
  }

  /**
   * 判断是否为状态Enabled
   *
   * @param maskEnums maskEnums
   * @return 是否满足条件
   */
  public boolean isStateEnabled(KeyButMask... maskEnums) {
    if (maskEnums == null) {
      throw new java.lang.NullPointerException("maskEnums is marked non-null but is null");
    }
    for (KeyButMask m : maskEnums) {
      if (!m.isEnabled(state)) {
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


  public static class EnterNotifyEventBuilder {
    @java.lang.SuppressWarnings("all")
    private byte firstEventOffset;
    @java.lang.SuppressWarnings("all")
    private boolean sentEvent;
    @java.lang.SuppressWarnings("all")
    private byte detail;
    @java.lang.SuppressWarnings("all")
    private short sequenceNumber;
    @java.lang.SuppressWarnings("all")
    private int time;
    @java.lang.SuppressWarnings("all")
    private int root;
    @java.lang.SuppressWarnings("all")
    private int event;
    @java.lang.SuppressWarnings("all")
    private int child;
    @java.lang.SuppressWarnings("all")
    private short rootX;
    @java.lang.SuppressWarnings("all")
    private short rootY;
    @java.lang.SuppressWarnings("all")
    private short eventX;
    @java.lang.SuppressWarnings("all")
    private short eventY;
    @java.lang.SuppressWarnings("all")
    private short state;
    @java.lang.SuppressWarnings("all")
    private byte mode;
    @java.lang.SuppressWarnings("all")
    private byte sameScreenFocus;

    /**
     * 获取detail
     *
     * @param detail detail
     * @return 处理结果
     */
    public EnterNotifyEvent.EnterNotifyEventBuilder detail(NotifyDetail detail) {
      this.detail = (byte) detail.getValue();
      return this;
    }

    /**
     * 获取detail
     *
     * @param detail detail
     * @return 处理结果
     */
    public EnterNotifyEvent.EnterNotifyEventBuilder detail(byte detail) {
      this.detail = detail;
      return this;
    }

    /**
     * 判断是否为状态Enabled
     *
     * @param maskEnums maskEnums
     * @return 是否满足条件
     */
    public boolean isStateEnabled(KeyButMask... maskEnums) {
      if (maskEnums == null) {
        throw new java.lang.NullPointerException("maskEnums is marked non-null but is null");
      }
      for (KeyButMask m : maskEnums) {
        if (!m.isEnabled(state)) {
          return false;
        }
      }
      return true;
    }

    /**
     * 获取状态Enable
     *
     * @param maskEnums maskEnums
     * @return 处理结果
     */
    public EnterNotifyEvent.EnterNotifyEventBuilder stateEnable(KeyButMask... maskEnums) {
      for (KeyButMask m : maskEnums) {
        state((short) m.enableFor(state));
      }
      return this;
    }

    /**
     * 获取状态Disable
     *
     * @param maskEnums maskEnums
     * @return 处理结果
     */
    public EnterNotifyEvent.EnterNotifyEventBuilder stateDisable(KeyButMask... maskEnums) {
      for (KeyButMask m : maskEnums) {
        state((short) m.disableFor(state));
      }
      return this;
    }

    /**
     * 获取模式
     *
     * @param mode 模式
     * @return 处理结果
     */
    public EnterNotifyEvent.EnterNotifyEventBuilder mode(NotifyMode mode) {
      this.mode = (byte) mode.getValue();
      return this;
    }

    /**
     * 获取模式
     *
     * @param mode 模式
     * @return 处理结果
     */
    public EnterNotifyEvent.EnterNotifyEventBuilder mode(byte mode) {
      this.mode = mode;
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
     * 构造EnterNotifyEventBuilder实例
     */
    @java.lang.SuppressWarnings("all")
    EnterNotifyEventBuilder() {
    }

    /**
     *
     * @param firstEventOffset first事件偏移量
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public EnterNotifyEvent.EnterNotifyEventBuilder firstEventOffset(final byte firstEventOffset) {
      this.firstEventOffset = firstEventOffset;
      return this;
    }

    /**
     *
     * @param sentEvent sent事件
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public EnterNotifyEvent.EnterNotifyEventBuilder sentEvent(final boolean sentEvent) {
      this.sentEvent = sentEvent;
      return this;
    }

    /**
     *
     * @param sequenceNumber sequence数值
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public EnterNotifyEvent.EnterNotifyEventBuilder sequenceNumber(final short sequenceNumber) {
      this.sequenceNumber = sequenceNumber;
      return this;
    }

    /**
     *
     * @param time 时间
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public EnterNotifyEvent.EnterNotifyEventBuilder time(final int time) {
      this.time = time;
      return this;
    }

    /**
     *
     * @param root 根
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public EnterNotifyEvent.EnterNotifyEventBuilder root(final int root) {
      this.root = root;
      return this;
    }

    /**
     *
     * @param event 事件
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public EnterNotifyEvent.EnterNotifyEventBuilder event(final int event) {
      this.event = event;
      return this;
    }

    /**
     *
     * @param child 子级
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public EnterNotifyEvent.EnterNotifyEventBuilder child(final int child) {
      this.child = child;
      return this;
    }

    /**
     *
     * @param rootX 根X
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public EnterNotifyEvent.EnterNotifyEventBuilder rootX(final short rootX) {
      this.rootX = rootX;
      return this;
    }

    /**
     *
     * @param rootY 根Y
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public EnterNotifyEvent.EnterNotifyEventBuilder rootY(final short rootY) {
      this.rootY = rootY;
      return this;
    }

    /**
     *
     * @param eventX 事件X
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public EnterNotifyEvent.EnterNotifyEventBuilder eventX(final short eventX) {
      this.eventX = eventX;
      return this;
    }

    /**
     *
     * @param eventY 事件Y
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public EnterNotifyEvent.EnterNotifyEventBuilder eventY(final short eventY) {
      this.eventY = eventY;
      return this;
    }

    /**
     *
     * @param state 状态
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public EnterNotifyEvent.EnterNotifyEventBuilder state(final short state) {
      this.state = state;
      return this;
    }

    /**
     *
     * @param sameScreenFocus sameScreenFocus
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public EnterNotifyEvent.EnterNotifyEventBuilder sameScreenFocus(final byte sameScreenFocus) {
      this.sameScreenFocus = sameScreenFocus;
      return this;
    }

    /**
     * 构建
     *
     * @return 处理结果
     */
    @java.lang.SuppressWarnings("all")
    public EnterNotifyEvent build() {
      return new EnterNotifyEvent(this.firstEventOffset, this.sentEvent, this.detail, this.sequenceNumber, this.time, this.root, this.event, this.child, this.rootX, this.rootY, this.eventX, this.eventY, this.state, this.mode, this.sameScreenFocus);
    }

    @java.lang.Override
    @java.lang.SuppressWarnings("all")
    public java.lang.String toString() {
      return "EnterNotifyEvent.EnterNotifyEventBuilder(firstEventOffset=" + this.firstEventOffset + ", sentEvent=" + this.sentEvent + ", detail=" + this.detail + ", sequenceNumber=" + this.sequenceNumber + ", time=" + this.time + ", root=" + this.root + ", event=" + this.event + ", child=" + this.child + ", rootX=" + this.rootX + ", rootY=" + this.rootY + ", eventX=" + this.eventX + ", eventY=" + this.eventY + ", state=" + this.state + ", mode=" + this.mode + ", sameScreenFocus=" + this.sameScreenFocus + ")";
    }
  }

  /**
   * 构造EnterNotifyEvent实例
   *
   * @param firstEventOffset first事件偏移量
   * @param sentEvent sent事件
   * @param detail detail
   * @param sequenceNumber sequence数值
   * @param time 时间
   * @param root 根
   * @param event 事件
   * @param child 子级
   * @param rootX 根X
   * @param rootY 根Y
   * @param eventX 事件X
   * @param eventY 事件Y
   * @param state 状态
   * @param mode 模式
   * @param sameScreenFocus sameScreenFocus
   */
  @java.lang.SuppressWarnings("all")
  EnterNotifyEvent(final byte firstEventOffset, final boolean sentEvent, final byte detail, final short sequenceNumber, final int time, final int root, final int event, final int child, final short rootX, final short rootY, final short eventX, final short eventY, final short state, final byte mode, final byte sameScreenFocus) {
    this.firstEventOffset = firstEventOffset;
    this.sentEvent = sentEvent;
    this.detail = detail;
    this.sequenceNumber = sequenceNumber;
    this.time = time;
    this.root = root;
    this.event = event;
    this.child = child;
    this.rootX = rootX;
    this.rootY = rootY;
    this.eventX = eventX;
    this.eventY = eventY;
    this.state = state;
    this.mode = mode;
    this.sameScreenFocus = sameScreenFocus;
  }

  /**
   * 获取构建器
   *
   * @return 处理结果
   */
  @java.lang.SuppressWarnings("all")
  public static EnterNotifyEvent.EnterNotifyEventBuilder builder() {
    return new EnterNotifyEvent.EnterNotifyEventBuilder();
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
   * 获取Detail
   *
   * @return 获取到的Detail
   */
  @java.lang.SuppressWarnings("all")
  public byte getDetail() {
    return this.detail;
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
   * 获取时间
   *
   * @return 获取到的时间
   */
  @java.lang.SuppressWarnings("all")
  public int getTime() {
    return this.time;
  }

  /**
   * 获取根
   *
   * @return 获取到的根
   */
  @java.lang.SuppressWarnings("all")
  public int getRoot() {
    return this.root;
  }

  /**
   * 获取事件
   *
   * @return 获取到的事件
   */
  @java.lang.SuppressWarnings("all")
  public int getEvent() {
    return this.event;
  }

  /**
   * 获取子级
   *
   * @return 获取到的子级
   */
  @java.lang.SuppressWarnings("all")
  public int getChild() {
    return this.child;
  }

  /**
   * 获取根X
   *
   * @return 获取到的根X
   */
  @java.lang.SuppressWarnings("all")
  public short getRootX() {
    return this.rootX;
  }

  /**
   * 获取根Y
   *
   * @return 获取到的根Y
   */
  @java.lang.SuppressWarnings("all")
  public short getRootY() {
    return this.rootY;
  }

  /**
   * 获取事件X
   *
   * @return 获取到的事件X
   */
  @java.lang.SuppressWarnings("all")
  public short getEventX() {
    return this.eventX;
  }

  /**
   * 获取事件Y
   *
   * @return 获取到的事件Y
   */
  @java.lang.SuppressWarnings("all")
  public short getEventY() {
    return this.eventY;
  }

  /**
   * 获取状态
   *
   * @return 获取到的状态
   */
  @java.lang.SuppressWarnings("all")
  public short getState() {
    return this.state;
  }

  /**
   * 获取模式
   *
   * @return 获取到的模式
   */
  @java.lang.SuppressWarnings("all")
  public byte getMode() {
    return this.mode;
  }

  /**
   * 获取SameScreenFocus
   *
   * @return 获取到的SameScreenFocus
   */
  @java.lang.SuppressWarnings("all")
  public byte getSameScreenFocus() {
    return this.sameScreenFocus;
  }

  @java.lang.Override
  @java.lang.SuppressWarnings("all")
  public boolean equals(final java.lang.Object o) {
    if (o == this) return true;
    if (!(o instanceof EnterNotifyEvent)) return false;
    final EnterNotifyEvent other = (EnterNotifyEvent) o;
    if (this.getFirstEventOffset() != other.getFirstEventOffset()) return false;
    if (this.isSentEvent() != other.isSentEvent()) return false;
    if (this.getDetail() != other.getDetail()) return false;
    if (this.getSequenceNumber() != other.getSequenceNumber()) return false;
    if (this.getTime() != other.getTime()) return false;
    if (this.getRoot() != other.getRoot()) return false;
    if (this.getEvent() != other.getEvent()) return false;
    if (this.getChild() != other.getChild()) return false;
    if (this.getRootX() != other.getRootX()) return false;
    if (this.getRootY() != other.getRootY()) return false;
    if (this.getEventX() != other.getEventX()) return false;
    if (this.getEventY() != other.getEventY()) return false;
    if (this.getState() != other.getState()) return false;
    if (this.getMode() != other.getMode()) return false;
    if (this.getSameScreenFocus() != other.getSameScreenFocus()) return false;
    return true;
  }

  @java.lang.Override
  @java.lang.SuppressWarnings("all")
  public int hashCode() {
    final int PRIME = 59;
    int result = 1;
    result = result * PRIME + this.getFirstEventOffset();
    result = result * PRIME + (this.isSentEvent() ? 79 : 97);
    result = result * PRIME + this.getDetail();
    result = result * PRIME + this.getSequenceNumber();
    result = result * PRIME + this.getTime();
    result = result * PRIME + this.getRoot();
    result = result * PRIME + this.getEvent();
    result = result * PRIME + this.getChild();
    result = result * PRIME + this.getRootX();
    result = result * PRIME + this.getRootY();
    result = result * PRIME + this.getEventX();
    result = result * PRIME + this.getEventY();
    result = result * PRIME + this.getState();
    result = result * PRIME + this.getMode();
    result = result * PRIME + this.getSameScreenFocus();
    return result;
  }

  @java.lang.Override
  @java.lang.SuppressWarnings("all")
  public java.lang.String toString() {
    return "EnterNotifyEvent(firstEventOffset=" + this.getFirstEventOffset() + ", sentEvent=" + this.isSentEvent() + ", detail=" + this.getDetail() + ", sequenceNumber=" + this.getSequenceNumber() + ", time=" + this.getTime() + ", root=" + this.getRoot() + ", event=" + this.getEvent() + ", child=" + this.getChild() + ", rootX=" + this.getRootX() + ", rootY=" + this.getRootY() + ", eventX=" + this.getEventX() + ", eventY=" + this.getEventY() + ", state=" + this.getState() + ", mode=" + this.getMode() + ", sameScreenFocus=" + this.getSameScreenFocus() + ")";
  }
}
