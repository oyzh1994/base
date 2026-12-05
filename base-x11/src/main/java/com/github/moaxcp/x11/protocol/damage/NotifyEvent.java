package com.github.moaxcp.x11.protocol.damage;

import com.github.moaxcp.x11.protocol.X11Input;
import com.github.moaxcp.x11.protocol.X11Output;
import com.github.moaxcp.x11.protocol.XEvent;
import com.github.moaxcp.x11.protocol.xproto.Rectangle;
import java.io.IOException;

public final class NotifyEvent implements XEvent {
  public static final String PLUGIN_NAME = "damage";
  public static final byte NUMBER = 0;
  private final byte firstEventOffset;
  private final boolean sentEvent;
  private final byte level;
  private final short sequenceNumber;
  private final int drawable;
  private final int damage;
  private final int timestamp;
  private final Rectangle area;
  private final Rectangle geometry;

  @Override
  public byte getResponseCode() {
    return (byte) (firstEventOffset + NUMBER);
  }

  @Override
  public byte getNumber() {
    return NUMBER;
  }

  /**
   * 读取Notify事件
   *
   * @param firstEventOffset first事件偏移量
   * @param sentEvent sent事件
   * @param in in
   * @return 处理结果
   * @throws IOException 异常
   */
  public static NotifyEvent readNotifyEvent(byte firstEventOffset, boolean sentEvent, X11Input in) throws IOException {
    NotifyEvent.NotifyEventBuilder javaBuilder = NotifyEvent.builder();
    byte level = in.readCard8();
    short sequenceNumber = in.readCard16();
    int drawable = in.readCard32();
    int damage = in.readCard32();
    int timestamp = in.readCard32();
    Rectangle area = Rectangle.readRectangle(in);
    Rectangle geometry = Rectangle.readRectangle(in);
    javaBuilder.level(level);
    javaBuilder.sequenceNumber(sequenceNumber);
    javaBuilder.drawable(drawable);
    javaBuilder.damage(damage);
    javaBuilder.timestamp(timestamp);
    javaBuilder.area(area);
    javaBuilder.geometry(geometry);
    javaBuilder.sentEvent(sentEvent);
    javaBuilder.firstEventOffset(firstEventOffset);
    return javaBuilder.build();
  }

  @Override
  public void write(X11Output out) throws IOException {
    out.writeCard8(sentEvent ? (byte) (128 | getResponseCode()) : getResponseCode());
    out.writeCard8(level);
    out.writeCard16(sequenceNumber);
    out.writeCard32(drawable);
    out.writeCard32(damage);
    out.writeCard32(timestamp);
    area.write(out);
    geometry.write(out);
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


  public static class NotifyEventBuilder {
    @java.lang.SuppressWarnings("all")
    private byte firstEventOffset;
    @java.lang.SuppressWarnings("all")
    private boolean sentEvent;
    @java.lang.SuppressWarnings("all")
    private byte level;
    @java.lang.SuppressWarnings("all")
    private short sequenceNumber;
    @java.lang.SuppressWarnings("all")
    private int drawable;
    @java.lang.SuppressWarnings("all")
    private int damage;
    @java.lang.SuppressWarnings("all")
    private int timestamp;
    @java.lang.SuppressWarnings("all")
    private Rectangle area;
    @java.lang.SuppressWarnings("all")
    private Rectangle geometry;

    /**
     * 获取级别
     *
     * @param level 级别
     * @return 处理结果
     */
    public NotifyEvent.NotifyEventBuilder level(ReportLevel level) {
      this.level = (byte) level.getValue();
      return this;
    }

    /**
     * 获取级别
     *
     * @param level 级别
     * @return 处理结果
     */
    public NotifyEvent.NotifyEventBuilder level(byte level) {
      this.level = level;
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
     * 构造NotifyEventBuilder实例
     */
    @java.lang.SuppressWarnings("all")
    NotifyEventBuilder() {
    }

    /**
     *
     * @param firstEventOffset first事件偏移量
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public NotifyEvent.NotifyEventBuilder firstEventOffset(final byte firstEventOffset) {
      this.firstEventOffset = firstEventOffset;
      return this;
    }

    /**
     *
     * @param sentEvent sent事件
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public NotifyEvent.NotifyEventBuilder sentEvent(final boolean sentEvent) {
      this.sentEvent = sentEvent;
      return this;
    }

    /**
     *
     * @param sequenceNumber sequence数值
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public NotifyEvent.NotifyEventBuilder sequenceNumber(final short sequenceNumber) {
      this.sequenceNumber = sequenceNumber;
      return this;
    }

    /**
     *
     * @param drawable 参数
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public NotifyEvent.NotifyEventBuilder drawable(final int drawable) {
      this.drawable = drawable;
      return this;
    }

    /**
     *
     * @param damage 参数
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public NotifyEvent.NotifyEventBuilder damage(final int damage) {
      this.damage = damage;
      return this;
    }

    /**
     *
     * @param timestamp 参数
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public NotifyEvent.NotifyEventBuilder timestamp(final int timestamp) {
      this.timestamp = timestamp;
      return this;
    }

    /**
     *
     * @param area 区域
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public NotifyEvent.NotifyEventBuilder area(final Rectangle area) {
      if (area == null) {
        throw new java.lang.NullPointerException("area is marked non-null but is null");
      }
      this.area = area;
      return this;
    }

    /**
     *
     * @param geometry 参数
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public NotifyEvent.NotifyEventBuilder geometry(final Rectangle geometry) {
      if (geometry == null) {
        throw new java.lang.NullPointerException("geometry is marked non-null but is null");
      }
      this.geometry = geometry;
      return this;
    }

    /**
     * 构建
     *
     * @return 处理结果
     */
    @java.lang.SuppressWarnings("all")
    public NotifyEvent build() {
      return new NotifyEvent(this.firstEventOffset, this.sentEvent, this.level, this.sequenceNumber, this.drawable, this.damage, this.timestamp, this.area, this.geometry);
    }

    @java.lang.Override
    @java.lang.SuppressWarnings("all")
    public java.lang.String toString() {
      return "NotifyEvent.NotifyEventBuilder(firstEventOffset=" + this.firstEventOffset + ", sentEvent=" + this.sentEvent + ", level=" + this.level + ", sequenceNumber=" + this.sequenceNumber + ", drawable=" + this.drawable + ", damage=" + this.damage + ", timestamp=" + this.timestamp + ", area=" + this.area + ", geometry=" + this.geometry + ")";
    }
  }

  /**
   * 构造NotifyEvent实例
   *
   * @param firstEventOffset first事件偏移量
   * @param sentEvent sent事件
   * @param level 级别
   * @param sequenceNumber sequence数值
   * @param drawable drawable
   * @param damage damage
   * @param timestamp timestamp
   * @param area 区域
   * @param geometry geometry
   */
  @java.lang.SuppressWarnings("all")
  NotifyEvent(final byte firstEventOffset, final boolean sentEvent, final byte level, final short sequenceNumber, final int drawable, final int damage, final int timestamp, final Rectangle area, final Rectangle geometry) {
    if (area == null) {
      throw new java.lang.NullPointerException("area is marked non-null but is null");
    }
    if (geometry == null) {
      throw new java.lang.NullPointerException("geometry is marked non-null but is null");
    }
    this.firstEventOffset = firstEventOffset;
    this.sentEvent = sentEvent;
    this.level = level;
    this.sequenceNumber = sequenceNumber;
    this.drawable = drawable;
    this.damage = damage;
    this.timestamp = timestamp;
    this.area = area;
    this.geometry = geometry;
  }

  /**
   * 获取构建器
   *
   * @return 处理结果
   */
  @java.lang.SuppressWarnings("all")
  public static NotifyEvent.NotifyEventBuilder builder() {
    return new NotifyEvent.NotifyEventBuilder();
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
   * 获取级别
   *
   * @return 获取到的级别
   */
  @java.lang.SuppressWarnings("all")
  public byte getLevel() {
    return this.level;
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
   * 获取Drawable
   *
   * @return 获取到的Drawable
   */
  @java.lang.SuppressWarnings("all")
  public int getDrawable() {
    return this.drawable;
  }

  /**
   * 获取Damage
   *
   * @return 获取到的Damage
   */
  @java.lang.SuppressWarnings("all")
  public int getDamage() {
    return this.damage;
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
   * 获取区域
   *
   * @return 获取到的区域
   */
  @java.lang.SuppressWarnings("all")
  public Rectangle getArea() {
    return this.area;
  }

  /**
   * 获取Geometry
   *
   * @return 获取到的Geometry
   */
  @java.lang.SuppressWarnings("all")
  public Rectangle getGeometry() {
    return this.geometry;
  }

  @java.lang.Override
  @java.lang.SuppressWarnings("all")
  public boolean equals(final java.lang.Object o) {
    if (o == this) return true;
    if (!(o instanceof NotifyEvent)) return false;
    final NotifyEvent other = (NotifyEvent) o;
    if (this.getFirstEventOffset() != other.getFirstEventOffset()) return false;
    if (this.isSentEvent() != other.isSentEvent()) return false;
    if (this.getLevel() != other.getLevel()) return false;
    if (this.getSequenceNumber() != other.getSequenceNumber()) return false;
    if (this.getDrawable() != other.getDrawable()) return false;
    if (this.getDamage() != other.getDamage()) return false;
    if (this.getTimestamp() != other.getTimestamp()) return false;
    final java.lang.Object this$area = this.getArea();
    final java.lang.Object other$area = other.getArea();
    if (this$area == null ? other$area != null : !this$area.equals(other$area)) return false;
    final java.lang.Object this$geometry = this.getGeometry();
    final java.lang.Object other$geometry = other.getGeometry();
    if (this$geometry == null ? other$geometry != null : !this$geometry.equals(other$geometry)) return false;
    return true;
  }

  @java.lang.Override
  @java.lang.SuppressWarnings("all")
  public int hashCode() {
    final int PRIME = 59;
    int result = 1;
    result = result * PRIME + this.getFirstEventOffset();
    result = result * PRIME + (this.isSentEvent() ? 79 : 97);
    result = result * PRIME + this.getLevel();
    result = result * PRIME + this.getSequenceNumber();
    result = result * PRIME + this.getDrawable();
    result = result * PRIME + this.getDamage();
    result = result * PRIME + this.getTimestamp();
    final java.lang.Object $area = this.getArea();
    result = result * PRIME + ($area == null ? 43 : $area.hashCode());
    final java.lang.Object $geometry = this.getGeometry();
    result = result * PRIME + ($geometry == null ? 43 : $geometry.hashCode());
    return result;
  }

  @java.lang.Override
  @java.lang.SuppressWarnings("all")
  public java.lang.String toString() {
    return "NotifyEvent(firstEventOffset=" + this.getFirstEventOffset() + ", sentEvent=" + this.isSentEvent() + ", level=" + this.getLevel() + ", sequenceNumber=" + this.getSequenceNumber() + ", drawable=" + this.getDrawable() + ", damage=" + this.getDamage() + ", timestamp=" + this.getTimestamp() + ", area=" + this.getArea() + ", geometry=" + this.getGeometry() + ")";
  }
}
