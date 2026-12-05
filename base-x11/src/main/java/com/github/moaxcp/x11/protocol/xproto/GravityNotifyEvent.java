package com.github.moaxcp.x11.protocol.xproto;

import com.github.moaxcp.x11.protocol.X11Input;
import com.github.moaxcp.x11.protocol.X11Output;
import com.github.moaxcp.x11.protocol.XEvent;
import java.io.IOException;

public final class GravityNotifyEvent implements XEvent {
  public static final String PLUGIN_NAME = "xproto";
  public static final byte NUMBER = 24;
  private final byte firstEventOffset;
  private final boolean sentEvent;
  private final short sequenceNumber;
  private final int event;
  private final int window;
  private final short x;
  private final short y;

  @Override
  public byte getResponseCode() {
    return (byte) (firstEventOffset + NUMBER);
  }

  @Override
  public byte getNumber() {
    return NUMBER;
  }

  /**
   * 读取GravityNotify事件
   *
   * @param firstEventOffset first事件偏移量
   * @param sentEvent sent事件
   * @param in in
   * @return 处理结果
   * @throws IOException 异常
   */
  public static GravityNotifyEvent readGravityNotifyEvent(byte firstEventOffset, boolean sentEvent, X11Input in) throws IOException {
    GravityNotifyEvent.GravityNotifyEventBuilder javaBuilder = GravityNotifyEvent.builder();
    byte[] pad1 = in.readPad(1);
    short sequenceNumber = in.readCard16();
    int event = in.readCard32();
    int window = in.readCard32();
    short x = in.readInt16();
    short y = in.readInt16();
    byte[] pad7 = in.readPad(16);
    javaBuilder.sequenceNumber(sequenceNumber);
    javaBuilder.event(event);
    javaBuilder.window(window);
    javaBuilder.x(x);
    javaBuilder.y(y);
    javaBuilder.sentEvent(sentEvent);
    javaBuilder.firstEventOffset(firstEventOffset);
    return javaBuilder.build();
  }

  @Override
  public void write(X11Output out) throws IOException {
    out.writeCard8(sentEvent ? (byte) (128 | getResponseCode()) : getResponseCode());
    out.writePad(1);
    out.writeCard16(sequenceNumber);
    out.writeCard32(event);
    out.writeCard32(window);
    out.writeInt16(x);
    out.writeInt16(y);
    out.writePad(16);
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


  public static class GravityNotifyEventBuilder {
    @java.lang.SuppressWarnings("all")
    private byte firstEventOffset;
    @java.lang.SuppressWarnings("all")
    private boolean sentEvent;
    @java.lang.SuppressWarnings("all")
    private short sequenceNumber;
    @java.lang.SuppressWarnings("all")
    private int event;
    @java.lang.SuppressWarnings("all")
    private int window;
    @java.lang.SuppressWarnings("all")
    private short x;
    @java.lang.SuppressWarnings("all")
    private short y;

    /**
     * 获取大小
     *
     * @return 获取到的大小
     */
    public int getSize() {
      return 32;
    }

    /**
     * 构造GravityNotifyEventBuilder实例
     */
    @java.lang.SuppressWarnings("all")
    GravityNotifyEventBuilder() {
    }

    /**
     *
     * @param firstEventOffset first事件偏移量
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public GravityNotifyEvent.GravityNotifyEventBuilder firstEventOffset(final byte firstEventOffset) {
      this.firstEventOffset = firstEventOffset;
      return this;
    }

    /**
     *
     * @param sentEvent sent事件
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public GravityNotifyEvent.GravityNotifyEventBuilder sentEvent(final boolean sentEvent) {
      this.sentEvent = sentEvent;
      return this;
    }

    /**
     *
     * @param sequenceNumber sequence数值
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public GravityNotifyEvent.GravityNotifyEventBuilder sequenceNumber(final short sequenceNumber) {
      this.sequenceNumber = sequenceNumber;
      return this;
    }

    /**
     *
     * @param event 事件
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public GravityNotifyEvent.GravityNotifyEventBuilder event(final int event) {
      this.event = event;
      return this;
    }

    /**
     *
     * @param window 窗口
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public GravityNotifyEvent.GravityNotifyEventBuilder window(final int window) {
      this.window = window;
      return this;
    }

    /**
     *
     * @param x 参数
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public GravityNotifyEvent.GravityNotifyEventBuilder x(final short x) {
      this.x = x;
      return this;
    }

    /**
     *
     * @param y 参数
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public GravityNotifyEvent.GravityNotifyEventBuilder y(final short y) {
      this.y = y;
      return this;
    }

    /**
     * 构建
     *
     * @return 处理结果
     */
    @java.lang.SuppressWarnings("all")
    public GravityNotifyEvent build() {
      return new GravityNotifyEvent(this.firstEventOffset, this.sentEvent, this.sequenceNumber, this.event, this.window, this.x, this.y);
    }

    @java.lang.Override
    @java.lang.SuppressWarnings("all")
    public java.lang.String toString() {
      return "GravityNotifyEvent.GravityNotifyEventBuilder(firstEventOffset=" + this.firstEventOffset + ", sentEvent=" + this.sentEvent + ", sequenceNumber=" + this.sequenceNumber + ", event=" + this.event + ", window=" + this.window + ", x=" + this.x + ", y=" + this.y + ")";
    }
  }

  /**
   * 构造GravityNotifyEvent实例
   *
   * @param firstEventOffset first事件偏移量
   * @param sentEvent sent事件
   * @param sequenceNumber sequence数值
   * @param event 事件
   * @param window 窗口
   * @param x 参数
   * @param y 参数
   */
  @java.lang.SuppressWarnings("all")
  GravityNotifyEvent(final byte firstEventOffset, final boolean sentEvent, final short sequenceNumber, final int event, final int window, final short x, final short y) {
    this.firstEventOffset = firstEventOffset;
    this.sentEvent = sentEvent;
    this.sequenceNumber = sequenceNumber;
    this.event = event;
    this.window = window;
    this.x = x;
    this.y = y;
  }

  /**
   * 获取构建器
   *
   * @return 处理结果
   */
  @java.lang.SuppressWarnings("all")
  public static GravityNotifyEvent.GravityNotifyEventBuilder builder() {
    return new GravityNotifyEvent.GravityNotifyEventBuilder();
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
   * 获取Sequence数值
   *
   * @return 获取到的Sequence数值
   */
  @java.lang.SuppressWarnings("all")
  public short getSequenceNumber() {
    return this.sequenceNumber;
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
   * 获取窗口
   *
   * @return 获取到的窗口
   */
  @java.lang.SuppressWarnings("all")
  public int getWindow() {
    return this.window;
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

  @java.lang.Override
  @java.lang.SuppressWarnings("all")
  public boolean equals(final java.lang.Object o) {
    if (o == this) return true;
    if (!(o instanceof GravityNotifyEvent)) return false;
    final GravityNotifyEvent other = (GravityNotifyEvent) o;
    if (this.getFirstEventOffset() != other.getFirstEventOffset()) return false;
    if (this.isSentEvent() != other.isSentEvent()) return false;
    if (this.getSequenceNumber() != other.getSequenceNumber()) return false;
    if (this.getEvent() != other.getEvent()) return false;
    if (this.getWindow() != other.getWindow()) return false;
    if (this.getX() != other.getX()) return false;
    if (this.getY() != other.getY()) return false;
    return true;
  }

  @java.lang.Override
  @java.lang.SuppressWarnings("all")
  public int hashCode() {
    final int PRIME = 59;
    int result = 1;
    result = result * PRIME + this.getFirstEventOffset();
    result = result * PRIME + (this.isSentEvent() ? 79 : 97);
    result = result * PRIME + this.getSequenceNumber();
    result = result * PRIME + this.getEvent();
    result = result * PRIME + this.getWindow();
    result = result * PRIME + this.getX();
    result = result * PRIME + this.getY();
    return result;
  }

  @java.lang.Override
  @java.lang.SuppressWarnings("all")
  public java.lang.String toString() {
    return "GravityNotifyEvent(firstEventOffset=" + this.getFirstEventOffset() + ", sentEvent=" + this.isSentEvent() + ", sequenceNumber=" + this.getSequenceNumber() + ", event=" + this.getEvent() + ", window=" + this.getWindow() + ", x=" + this.getX() + ", y=" + this.getY() + ")";
  }
}
