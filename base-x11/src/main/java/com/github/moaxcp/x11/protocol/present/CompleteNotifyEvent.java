package com.github.moaxcp.x11.protocol.present;

import com.github.moaxcp.x11.protocol.X11Input;
import com.github.moaxcp.x11.protocol.X11Output;
import com.github.moaxcp.x11.protocol.XGenericEvent;
import java.io.IOException;

public final class CompleteNotifyEvent implements XGenericEvent {
  public static final String PLUGIN_NAME = "present";
  public static final byte NUMBER = 35;
  private final byte firstEventOffset;
  private final boolean sentEvent;
  private final byte extension;
  private final short sequenceNumber;
  private final short eventType;
  private final byte kind;
  private final byte mode;
  private final int event;
  private final int window;
  private final int serial;
  private final long ust;
  private final long msc;

  @Override
  public byte getResponseCode() {
    return (byte) (firstEventOffset + NUMBER);
  }

  @Override
  public byte getNumber() {
    return NUMBER;
  }

  /**
   * 读取CompleteNotify事件
   *
   * @param firstEventOffset first事件偏移量
   * @param sentEvent sent事件
   * @param extension extension
   * @param sequenceNumber sequence数值
   * @param length 长度
   * @param eventType 事件类型
   * @param in in
   * @return 处理结果
   * @throws IOException 异常
   */
  public static CompleteNotifyEvent readCompleteNotifyEvent(byte firstEventOffset, boolean sentEvent, byte extension, short sequenceNumber, int length, short eventType, X11Input in) throws IOException {
    CompleteNotifyEvent.CompleteNotifyEventBuilder javaBuilder = CompleteNotifyEvent.builder();
    byte kind = in.readCard8();
    byte mode = in.readCard8();
    int event = in.readCard32();
    int window = in.readCard32();
    int serial = in.readCard32();
    long ust = in.readCard64();
    long msc = in.readCard64();
    javaBuilder.extension(extension);
    javaBuilder.sequenceNumber(sequenceNumber);
    javaBuilder.eventType(eventType);
    javaBuilder.kind(kind);
    javaBuilder.mode(mode);
    javaBuilder.event(event);
    javaBuilder.window(window);
    javaBuilder.serial(serial);
    javaBuilder.ust(ust);
    javaBuilder.msc(msc);
    javaBuilder.sentEvent(sentEvent);
    javaBuilder.firstEventOffset(firstEventOffset);
    return javaBuilder.build();
  }

  @Override
  public void write(X11Output out) throws IOException {
    out.writeCard8(sentEvent ? (byte) (128 | getResponseCode()) : getResponseCode());
    out.writeCard8(extension);
    out.writeCard16(sequenceNumber);
    out.writeCard32(getLength() - 32);
    out.writeCard16(eventType);
    out.writeCard8(kind);
    out.writeCard8(mode);
    out.writeCard32(event);
    out.writeCard32(window);
    out.writeCard32(serial);
    out.writeCard64(ust);
    out.writeCard64(msc);
  }

  @Override
  public int getSize() {
    return 40;
  }

  /**
   * 获取Plugin名称
   *
   * @return 获取到的Plugin名称
   */
  public String getPluginName() {
    return PLUGIN_NAME;
  }


  public static class CompleteNotifyEventBuilder {
    @java.lang.SuppressWarnings("all")
    private byte firstEventOffset;
    @java.lang.SuppressWarnings("all")
    private boolean sentEvent;
    @java.lang.SuppressWarnings("all")
    private byte extension;
    @java.lang.SuppressWarnings("all")
    private short sequenceNumber;
    @java.lang.SuppressWarnings("all")
    private short eventType;
    @java.lang.SuppressWarnings("all")
    private byte kind;
    @java.lang.SuppressWarnings("all")
    private byte mode;
    @java.lang.SuppressWarnings("all")
    private int event;
    @java.lang.SuppressWarnings("all")
    private int window;
    @java.lang.SuppressWarnings("all")
    private int serial;
    @java.lang.SuppressWarnings("all")
    private long ust;
    @java.lang.SuppressWarnings("all")
    private long msc;

    /**
     * 获取kind
     *
     * @param kind kind
     * @return 处理结果
     */
    public CompleteNotifyEvent.CompleteNotifyEventBuilder kind(CompleteKind kind) {
      this.kind = (byte) kind.getValue();
      return this;
    }

    /**
     * 获取kind
     *
     * @param kind kind
     * @return 处理结果
     */
    public CompleteNotifyEvent.CompleteNotifyEventBuilder kind(byte kind) {
      this.kind = kind;
      return this;
    }

    /**
     * 获取模式
     *
     * @param mode 模式
     * @return 处理结果
     */
    public CompleteNotifyEvent.CompleteNotifyEventBuilder mode(CompleteMode mode) {
      this.mode = (byte) mode.getValue();
      return this;
    }

    /**
     * 获取模式
     *
     * @param mode 模式
     * @return 处理结果
     */
    public CompleteNotifyEvent.CompleteNotifyEventBuilder mode(byte mode) {
      this.mode = mode;
      return this;
    }

    /**
     * 获取大小
     *
     * @return 获取到的大小
     */
    public int getSize() {
      return 40;
    }

    /**
     * 构造CompleteNotifyEventBuilder实例
     */
    @java.lang.SuppressWarnings("all")
    CompleteNotifyEventBuilder() {
    }

    /**
     *
     * @param firstEventOffset first事件偏移量
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public CompleteNotifyEvent.CompleteNotifyEventBuilder firstEventOffset(final byte firstEventOffset) {
      this.firstEventOffset = firstEventOffset;
      return this;
    }

    /**
     *
     * @param sentEvent sent事件
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public CompleteNotifyEvent.CompleteNotifyEventBuilder sentEvent(final boolean sentEvent) {
      this.sentEvent = sentEvent;
      return this;
    }

    /**
     *
     * @param extension 参数
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public CompleteNotifyEvent.CompleteNotifyEventBuilder extension(final byte extension) {
      this.extension = extension;
      return this;
    }

    /**
     *
     * @param sequenceNumber sequence数值
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public CompleteNotifyEvent.CompleteNotifyEventBuilder sequenceNumber(final short sequenceNumber) {
      this.sequenceNumber = sequenceNumber;
      return this;
    }

    /**
     *
     * @param eventType 事件类型
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public CompleteNotifyEvent.CompleteNotifyEventBuilder eventType(final short eventType) {
      this.eventType = eventType;
      return this;
    }

    /**
     *
     * @param event 事件
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public CompleteNotifyEvent.CompleteNotifyEventBuilder event(final int event) {
      this.event = event;
      return this;
    }

    /**
     *
     * @param window 窗口
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public CompleteNotifyEvent.CompleteNotifyEventBuilder window(final int window) {
      this.window = window;
      return this;
    }

    /**
     *
     * @param serial 参数
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public CompleteNotifyEvent.CompleteNotifyEventBuilder serial(final int serial) {
      this.serial = serial;
      return this;
    }

    /**
     *
     * @param ust 参数
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public CompleteNotifyEvent.CompleteNotifyEventBuilder ust(final long ust) {
      this.ust = ust;
      return this;
    }

    /**
     *
     * @param msc 参数
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public CompleteNotifyEvent.CompleteNotifyEventBuilder msc(final long msc) {
      this.msc = msc;
      return this;
    }

    /**
     * 构建
     *
     * @return 处理结果
     */
    @java.lang.SuppressWarnings("all")
    public CompleteNotifyEvent build() {
      return new CompleteNotifyEvent(this.firstEventOffset, this.sentEvent, this.extension, this.sequenceNumber, this.eventType, this.kind, this.mode, this.event, this.window, this.serial, this.ust, this.msc);
    }

    @java.lang.Override
    @java.lang.SuppressWarnings("all")
    public java.lang.String toString() {
      return "CompleteNotifyEvent.CompleteNotifyEventBuilder(firstEventOffset=" + this.firstEventOffset + ", sentEvent=" + this.sentEvent + ", extension=" + this.extension + ", sequenceNumber=" + this.sequenceNumber + ", eventType=" + this.eventType + ", kind=" + this.kind + ", mode=" + this.mode + ", event=" + this.event + ", window=" + this.window + ", serial=" + this.serial + ", ust=" + this.ust + ", msc=" + this.msc + ")";
    }
  }

  /**
   * 构造CompleteNotifyEvent实例
   *
   * @param firstEventOffset first事件偏移量
   * @param sentEvent sent事件
   * @param extension extension
   * @param sequenceNumber sequence数值
   * @param eventType 事件类型
   * @param kind kind
   * @param mode 模式
   * @param event 事件
   * @param window 窗口
   * @param serial serial
   * @param ust ust
   * @param msc msc
   */
  @java.lang.SuppressWarnings("all")
  CompleteNotifyEvent(final byte firstEventOffset, final boolean sentEvent, final byte extension, final short sequenceNumber, final short eventType, final byte kind, final byte mode, final int event, final int window, final int serial, final long ust, final long msc) {
    this.firstEventOffset = firstEventOffset;
    this.sentEvent = sentEvent;
    this.extension = extension;
    this.sequenceNumber = sequenceNumber;
    this.eventType = eventType;
    this.kind = kind;
    this.mode = mode;
    this.event = event;
    this.window = window;
    this.serial = serial;
    this.ust = ust;
    this.msc = msc;
  }

  /**
   * 获取构建器
   *
   * @return 处理结果
   */
  @java.lang.SuppressWarnings("all")
  public static CompleteNotifyEvent.CompleteNotifyEventBuilder builder() {
    return new CompleteNotifyEvent.CompleteNotifyEventBuilder();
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
   * 获取Extension
   *
   * @return 获取到的Extension
   */
  @java.lang.SuppressWarnings("all")
  public byte getExtension() {
    return this.extension;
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
   * 获取事件类型
   *
   * @return 获取到的事件类型
   */
  @java.lang.SuppressWarnings("all")
  public short getEventType() {
    return this.eventType;
  }

  /**
   * 获取Kind
   *
   * @return 获取到的Kind
   */
  @java.lang.SuppressWarnings("all")
  public byte getKind() {
    return this.kind;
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
   * 获取Serial
   *
   * @return 获取到的Serial
   */
  @java.lang.SuppressWarnings("all")
  public int getSerial() {
    return this.serial;
  }

  /**
   * 获取Ust
   *
   * @return 获取到的Ust
   */
  @java.lang.SuppressWarnings("all")
  public long getUst() {
    return this.ust;
  }

  /**
   * 获取Msc
   *
   * @return 获取到的Msc
   */
  @java.lang.SuppressWarnings("all")
  public long getMsc() {
    return this.msc;
  }

  @java.lang.Override
  @java.lang.SuppressWarnings("all")
  public boolean equals(final java.lang.Object o) {
    if (o == this) return true;
    if (!(o instanceof CompleteNotifyEvent)) return false;
    final CompleteNotifyEvent other = (CompleteNotifyEvent) o;
    if (this.getFirstEventOffset() != other.getFirstEventOffset()) return false;
    if (this.isSentEvent() != other.isSentEvent()) return false;
    if (this.getExtension() != other.getExtension()) return false;
    if (this.getSequenceNumber() != other.getSequenceNumber()) return false;
    if (this.getEventType() != other.getEventType()) return false;
    if (this.getKind() != other.getKind()) return false;
    if (this.getMode() != other.getMode()) return false;
    if (this.getEvent() != other.getEvent()) return false;
    if (this.getWindow() != other.getWindow()) return false;
    if (this.getSerial() != other.getSerial()) return false;
    if (this.getUst() != other.getUst()) return false;
    if (this.getMsc() != other.getMsc()) return false;
    return true;
  }

  @java.lang.Override
  @java.lang.SuppressWarnings("all")
  public int hashCode() {
    final int PRIME = 59;
    int result = 1;
    result = result * PRIME + this.getFirstEventOffset();
    result = result * PRIME + (this.isSentEvent() ? 79 : 97);
    result = result * PRIME + this.getExtension();
    result = result * PRIME + this.getSequenceNumber();
    result = result * PRIME + this.getEventType();
    result = result * PRIME + this.getKind();
    result = result * PRIME + this.getMode();
    result = result * PRIME + this.getEvent();
    result = result * PRIME + this.getWindow();
    result = result * PRIME + this.getSerial();
    final long $ust = this.getUst();
    result = result * PRIME + (int) ($ust >>> 32 ^ $ust);
    final long $msc = this.getMsc();
    result = result * PRIME + (int) ($msc >>> 32 ^ $msc);
    return result;
  }

  @java.lang.Override
  @java.lang.SuppressWarnings("all")
  public java.lang.String toString() {
    return "CompleteNotifyEvent(firstEventOffset=" + this.getFirstEventOffset() + ", sentEvent=" + this.isSentEvent() + ", extension=" + this.getExtension() + ", sequenceNumber=" + this.getSequenceNumber() + ", eventType=" + this.getEventType() + ", kind=" + this.getKind() + ", mode=" + this.getMode() + ", event=" + this.getEvent() + ", window=" + this.getWindow() + ", serial=" + this.getSerial() + ", ust=" + this.getUst() + ", msc=" + this.getMsc() + ")";
  }
}
