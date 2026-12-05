package com.github.moaxcp.x11.protocol.sync;

import com.github.moaxcp.x11.protocol.X11Input;
import com.github.moaxcp.x11.protocol.X11Output;
import com.github.moaxcp.x11.protocol.XEvent;
import java.io.IOException;

public final class AlarmNotifyEvent implements XEvent {
  public static final String PLUGIN_NAME = "sync";
  public static final byte NUMBER = 1;
  private final byte firstEventOffset;
  private final boolean sentEvent;
  private final byte kind;
  private final short sequenceNumber;
  private final int alarm;
  private final Int64 counterValue;
  private final Int64 alarmValue;
  private final int timestamp;
  private final byte state;

  @Override
  public byte getResponseCode() {
    return (byte) (firstEventOffset + NUMBER);
  }

  @Override
  public byte getNumber() {
    return NUMBER;
  }

  /**
   * 读取AlarmNotify事件
   *
   * @param firstEventOffset first事件偏移量
   * @param sentEvent sent事件
   * @param in in
   * @return 处理结果
   * @throws IOException 异常
   */
  public static AlarmNotifyEvent readAlarmNotifyEvent(byte firstEventOffset, boolean sentEvent, X11Input in) throws IOException {
    AlarmNotifyEvent.AlarmNotifyEventBuilder javaBuilder = AlarmNotifyEvent.builder();
    byte kind = in.readCard8();
    short sequenceNumber = in.readCard16();
    int alarm = in.readCard32();
    Int64 counterValue = Int64.readInt64(in);
    Int64 alarmValue = Int64.readInt64(in);
    int timestamp = in.readCard32();
    byte state = in.readCard8();
    byte[] pad8 = in.readPad(3);
    javaBuilder.kind(kind);
    javaBuilder.sequenceNumber(sequenceNumber);
    javaBuilder.alarm(alarm);
    javaBuilder.counterValue(counterValue);
    javaBuilder.alarmValue(alarmValue);
    javaBuilder.timestamp(timestamp);
    javaBuilder.state(state);
    javaBuilder.sentEvent(sentEvent);
    javaBuilder.firstEventOffset(firstEventOffset);
    return javaBuilder.build();
  }

  @Override
  public void write(X11Output out) throws IOException {
    out.writeCard8(sentEvent ? (byte) (128 | getResponseCode()) : getResponseCode());
    out.writeCard8(kind);
    out.writeCard16(sequenceNumber);
    out.writeCard32(alarm);
    counterValue.write(out);
    alarmValue.write(out);
    out.writeCard32(timestamp);
    out.writeCard8(state);
    out.writePad(3);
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


  public static class AlarmNotifyEventBuilder {
    @java.lang.SuppressWarnings("all")
    private byte firstEventOffset;
    @java.lang.SuppressWarnings("all")
    private boolean sentEvent;
    @java.lang.SuppressWarnings("all")
    private byte kind;
    @java.lang.SuppressWarnings("all")
    private short sequenceNumber;
    @java.lang.SuppressWarnings("all")
    private int alarm;
    @java.lang.SuppressWarnings("all")
    private Int64 counterValue;
    @java.lang.SuppressWarnings("all")
    private Int64 alarmValue;
    @java.lang.SuppressWarnings("all")
    private int timestamp;
    @java.lang.SuppressWarnings("all")
    private byte state;

    /**
     * 获取状态
     *
     * @param state 状态
     * @return 处理结果
     */
    public AlarmNotifyEvent.AlarmNotifyEventBuilder state(Alarmstate state) {
      this.state = (byte) state.getValue();
      return this;
    }

    /**
     * 获取状态
     *
     * @param state 状态
     * @return 处理结果
     */
    public AlarmNotifyEvent.AlarmNotifyEventBuilder state(byte state) {
      this.state = state;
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
     * 构造AlarmNotifyEventBuilder实例
     */
    @java.lang.SuppressWarnings("all")
    AlarmNotifyEventBuilder() {
    }

    /**
     *
     * @param firstEventOffset first事件偏移量
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public AlarmNotifyEvent.AlarmNotifyEventBuilder firstEventOffset(final byte firstEventOffset) {
      this.firstEventOffset = firstEventOffset;
      return this;
    }

    /**
     *
     * @param sentEvent sent事件
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public AlarmNotifyEvent.AlarmNotifyEventBuilder sentEvent(final boolean sentEvent) {
      this.sentEvent = sentEvent;
      return this;
    }

    /**
     *
     * @param kind 参数
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public AlarmNotifyEvent.AlarmNotifyEventBuilder kind(final byte kind) {
      this.kind = kind;
      return this;
    }

    /**
     *
     * @param sequenceNumber sequence数值
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public AlarmNotifyEvent.AlarmNotifyEventBuilder sequenceNumber(final short sequenceNumber) {
      this.sequenceNumber = sequenceNumber;
      return this;
    }

    /**
     *
     * @param alarm 参数
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public AlarmNotifyEvent.AlarmNotifyEventBuilder alarm(final int alarm) {
      this.alarm = alarm;
      return this;
    }

    /**
     *
     * @param counterValue 计数器值
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public AlarmNotifyEvent.AlarmNotifyEventBuilder counterValue(final Int64 counterValue) {
      if (counterValue == null) {
        throw new java.lang.NullPointerException("counterValue is marked non-null but is null");
      }
      this.counterValue = counterValue;
      return this;
    }

    /**
     *
     * @param alarmValue alarm值
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public AlarmNotifyEvent.AlarmNotifyEventBuilder alarmValue(final Int64 alarmValue) {
      if (alarmValue == null) {
        throw new java.lang.NullPointerException("alarmValue is marked non-null but is null");
      }
      this.alarmValue = alarmValue;
      return this;
    }

    /**
     *
     * @param timestamp 参数
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public AlarmNotifyEvent.AlarmNotifyEventBuilder timestamp(final int timestamp) {
      this.timestamp = timestamp;
      return this;
    }

    /**
     * 构建
     *
     * @return 处理结果
     */
    @java.lang.SuppressWarnings("all")
    public AlarmNotifyEvent build() {
      return new AlarmNotifyEvent(this.firstEventOffset, this.sentEvent, this.kind, this.sequenceNumber, this.alarm, this.counterValue, this.alarmValue, this.timestamp, this.state);
    }

    @java.lang.Override
    @java.lang.SuppressWarnings("all")
    public java.lang.String toString() {
      return "AlarmNotifyEvent.AlarmNotifyEventBuilder(firstEventOffset=" + this.firstEventOffset + ", sentEvent=" + this.sentEvent + ", kind=" + this.kind + ", sequenceNumber=" + this.sequenceNumber + ", alarm=" + this.alarm + ", counterValue=" + this.counterValue + ", alarmValue=" + this.alarmValue + ", timestamp=" + this.timestamp + ", state=" + this.state + ")";
    }
  }

  /**
   * 构造AlarmNotifyEvent实例
   *
   * @param firstEventOffset first事件偏移量
   * @param sentEvent sent事件
   * @param kind kind
   * @param sequenceNumber sequence数值
   * @param alarm alarm
   * @param counterValue 计数器值
   * @param alarmValue alarm值
   * @param timestamp timestamp
   * @param state 状态
   */
  @java.lang.SuppressWarnings("all")
  AlarmNotifyEvent(final byte firstEventOffset, final boolean sentEvent, final byte kind, final short sequenceNumber, final int alarm, final Int64 counterValue, final Int64 alarmValue, final int timestamp, final byte state) {
    if (counterValue == null) {
      throw new java.lang.NullPointerException("counterValue is marked non-null but is null");
    }
    if (alarmValue == null) {
      throw new java.lang.NullPointerException("alarmValue is marked non-null but is null");
    }
    this.firstEventOffset = firstEventOffset;
    this.sentEvent = sentEvent;
    this.kind = kind;
    this.sequenceNumber = sequenceNumber;
    this.alarm = alarm;
    this.counterValue = counterValue;
    this.alarmValue = alarmValue;
    this.timestamp = timestamp;
    this.state = state;
  }

  /**
   * 获取构建器
   *
   * @return 处理结果
   */
  @java.lang.SuppressWarnings("all")
  public static AlarmNotifyEvent.AlarmNotifyEventBuilder builder() {
    return new AlarmNotifyEvent.AlarmNotifyEventBuilder();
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
   * 获取Kind
   *
   * @return 获取到的Kind
   */
  @java.lang.SuppressWarnings("all")
  public byte getKind() {
    return this.kind;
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
   * 获取Alarm
   *
   * @return 获取到的Alarm
   */
  @java.lang.SuppressWarnings("all")
  public int getAlarm() {
    return this.alarm;
  }

  /**
   * 获取计数器值
   *
   * @return 获取到的计数器值
   */
  @java.lang.SuppressWarnings("all")
  public Int64 getCounterValue() {
    return this.counterValue;
  }

  /**
   * 获取Alarm值
   *
   * @return 获取到的Alarm值
   */
  @java.lang.SuppressWarnings("all")
  public Int64 getAlarmValue() {
    return this.alarmValue;
  }

  /**
   * 获取Timestamp
   *
   * @return 获取到的Timestamp
   */
  @java.lang.SuppressWarnings("all")
  public int getTimestamp() {
    return this.timestamp;
  }

  /**
   * 获取状态
   *
   * @return 获取到的状态
   */
  @java.lang.SuppressWarnings("all")
  public byte getState() {
    return this.state;
  }

  @java.lang.Override
  @java.lang.SuppressWarnings("all")
  public boolean equals(final java.lang.Object o) {
    if (o == this) return true;
    if (!(o instanceof AlarmNotifyEvent)) return false;
    final AlarmNotifyEvent other = (AlarmNotifyEvent) o;
    if (this.getFirstEventOffset() != other.getFirstEventOffset()) return false;
    if (this.isSentEvent() != other.isSentEvent()) return false;
    if (this.getKind() != other.getKind()) return false;
    if (this.getSequenceNumber() != other.getSequenceNumber()) return false;
    if (this.getAlarm() != other.getAlarm()) return false;
    if (this.getTimestamp() != other.getTimestamp()) return false;
    if (this.getState() != other.getState()) return false;
    final java.lang.Object this$counterValue = this.getCounterValue();
    final java.lang.Object other$counterValue = other.getCounterValue();
    if (this$counterValue == null ? other$counterValue != null : !this$counterValue.equals(other$counterValue)) return false;
    final java.lang.Object this$alarmValue = this.getAlarmValue();
    final java.lang.Object other$alarmValue = other.getAlarmValue();
    if (this$alarmValue == null ? other$alarmValue != null : !this$alarmValue.equals(other$alarmValue)) return false;
    return true;
  }

  @java.lang.Override
  @java.lang.SuppressWarnings("all")
  public int hashCode() {
    final int PRIME = 59;
    int result = 1;
    result = result * PRIME + this.getFirstEventOffset();
    result = result * PRIME + (this.isSentEvent() ? 79 : 97);
    result = result * PRIME + this.getKind();
    result = result * PRIME + this.getSequenceNumber();
    result = result * PRIME + this.getAlarm();
    result = result * PRIME + this.getTimestamp();
    result = result * PRIME + this.getState();
    final java.lang.Object $counterValue = this.getCounterValue();
    result = result * PRIME + ($counterValue == null ? 43 : $counterValue.hashCode());
    final java.lang.Object $alarmValue = this.getAlarmValue();
    result = result * PRIME + ($alarmValue == null ? 43 : $alarmValue.hashCode());
    return result;
  }

  @java.lang.Override
  @java.lang.SuppressWarnings("all")
  public java.lang.String toString() {
    return "AlarmNotifyEvent(firstEventOffset=" + this.getFirstEventOffset() + ", sentEvent=" + this.isSentEvent() + ", kind=" + this.getKind() + ", sequenceNumber=" + this.getSequenceNumber() + ", alarm=" + this.getAlarm() + ", counterValue=" + this.getCounterValue() + ", alarmValue=" + this.getAlarmValue() + ", timestamp=" + this.getTimestamp() + ", state=" + this.getState() + ")";
  }
}
