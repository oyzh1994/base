package com.github.moaxcp.x11.protocol.xproto;

import com.github.moaxcp.x11.protocol.X11Input;
import com.github.moaxcp.x11.protocol.X11Output;
import com.github.moaxcp.x11.protocol.XEvent;
import java.io.IOException;

public final class CirculateRequestEvent implements XEvent {
  public static final String PLUGIN_NAME = "xproto";
  public static final byte NUMBER = 27;
  private final byte firstEventOffset;
  private final boolean sentEvent;
  private final short sequenceNumber;
  private final int event;
  private final int window;
  private final byte place;

  @Override
  public byte getResponseCode() {
    return (byte) (firstEventOffset + NUMBER);
  }

  @Override
  public byte getNumber() {
    return NUMBER;
  }

  /**
   * 读取Circulate请求事件
   *
   * @param firstEventOffset first事件偏移量
   * @param sentEvent sent事件
   * @param in in
   * @return 处理结果
   * @throws IOException 异常
   */
  public static CirculateRequestEvent readCirculateRequestEvent(byte firstEventOffset, boolean sentEvent, X11Input in) throws IOException {
    CirculateRequestEvent.CirculateRequestEventBuilder javaBuilder = CirculateRequestEvent.builder();
    byte[] pad1 = in.readPad(1);
    short sequenceNumber = in.readCard16();
    int event = in.readCard32();
    int window = in.readCard32();
    byte[] pad5 = in.readPad(4);
    byte place = in.readByte();
    byte[] pad7 = in.readPad(3);
    byte[] pad8 = in.readPad(12);
    javaBuilder.sequenceNumber(sequenceNumber);
    javaBuilder.event(event);
    javaBuilder.window(window);
    javaBuilder.place(place);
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
    out.writePad(4);
    out.writeByte(place);
    out.writePad(3);
    out.writePad(12);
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


  public static class CirculateRequestEventBuilder {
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
    private byte place;

    /**
     * 获取place
     *
     * @param place place
     * @return 处理结果
     */
    public CirculateRequestEvent.CirculateRequestEventBuilder place(Place place) {
      this.place = (byte) place.getValue();
      return this;
    }

    /**
     * 获取place
     *
     * @param place place
     * @return 处理结果
     */
    public CirculateRequestEvent.CirculateRequestEventBuilder place(byte place) {
      this.place = place;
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
     * 构造CirculateRequestEventBuilder实例
     */
    @java.lang.SuppressWarnings("all")
    CirculateRequestEventBuilder() {
    }

    /**
     *
     * @param firstEventOffset first事件偏移量
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public CirculateRequestEvent.CirculateRequestEventBuilder firstEventOffset(final byte firstEventOffset) {
      this.firstEventOffset = firstEventOffset;
      return this;
    }

    /**
     *
     * @param sentEvent sent事件
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public CirculateRequestEvent.CirculateRequestEventBuilder sentEvent(final boolean sentEvent) {
      this.sentEvent = sentEvent;
      return this;
    }

    /**
     *
     * @param sequenceNumber sequence数值
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public CirculateRequestEvent.CirculateRequestEventBuilder sequenceNumber(final short sequenceNumber) {
      this.sequenceNumber = sequenceNumber;
      return this;
    }

    /**
     *
     * @param event 事件
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public CirculateRequestEvent.CirculateRequestEventBuilder event(final int event) {
      this.event = event;
      return this;
    }

    /**
     *
     * @param window 窗口
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public CirculateRequestEvent.CirculateRequestEventBuilder window(final int window) {
      this.window = window;
      return this;
    }

    /**
     * 构建
     *
     * @return 处理结果
     */
    @java.lang.SuppressWarnings("all")
    public CirculateRequestEvent build() {
      return new CirculateRequestEvent(this.firstEventOffset, this.sentEvent, this.sequenceNumber, this.event, this.window, this.place);
    }

    @java.lang.Override
    @java.lang.SuppressWarnings("all")
    public java.lang.String toString() {
      return "CirculateRequestEvent.CirculateRequestEventBuilder(firstEventOffset=" + this.firstEventOffset + ", sentEvent=" + this.sentEvent + ", sequenceNumber=" + this.sequenceNumber + ", event=" + this.event + ", window=" + this.window + ", place=" + this.place + ")";
    }
  }

  /**
   * 构造CirculateRequestEvent实例
   *
   * @param firstEventOffset first事件偏移量
   * @param sentEvent sent事件
   * @param sequenceNumber sequence数值
   * @param event 事件
   * @param window 窗口
   * @param place place
   */
  @java.lang.SuppressWarnings("all")
  CirculateRequestEvent(final byte firstEventOffset, final boolean sentEvent, final short sequenceNumber, final int event, final int window, final byte place) {
    this.firstEventOffset = firstEventOffset;
    this.sentEvent = sentEvent;
    this.sequenceNumber = sequenceNumber;
    this.event = event;
    this.window = window;
    this.place = place;
  }

  /**
   * 获取构建器
   *
   * @return 处理结果
   */
  @java.lang.SuppressWarnings("all")
  public static CirculateRequestEvent.CirculateRequestEventBuilder builder() {
    return new CirculateRequestEvent.CirculateRequestEventBuilder();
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
   * 获取Place
   *
   * @return 获取到的Place
   */
  @java.lang.SuppressWarnings("all")
  public byte getPlace() {
    return this.place;
  }

  @java.lang.Override
  @java.lang.SuppressWarnings("all")
  public boolean equals(final java.lang.Object o) {
    if (o == this) return true;
    if (!(o instanceof CirculateRequestEvent)) return false;
    final CirculateRequestEvent other = (CirculateRequestEvent) o;
    if (this.getFirstEventOffset() != other.getFirstEventOffset()) return false;
    if (this.isSentEvent() != other.isSentEvent()) return false;
    if (this.getSequenceNumber() != other.getSequenceNumber()) return false;
    if (this.getEvent() != other.getEvent()) return false;
    if (this.getWindow() != other.getWindow()) return false;
    if (this.getPlace() != other.getPlace()) return false;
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
    result = result * PRIME + this.getPlace();
    return result;
  }

  @java.lang.Override
  @java.lang.SuppressWarnings("all")
  public java.lang.String toString() {
    return "CirculateRequestEvent(firstEventOffset=" + this.getFirstEventOffset() + ", sentEvent=" + this.isSentEvent() + ", sequenceNumber=" + this.getSequenceNumber() + ", event=" + this.getEvent() + ", window=" + this.getWindow() + ", place=" + this.getPlace() + ")";
  }
}
