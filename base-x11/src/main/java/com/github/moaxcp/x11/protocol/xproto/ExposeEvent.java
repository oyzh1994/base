package com.github.moaxcp.x11.protocol.xproto;

import com.github.moaxcp.x11.protocol.X11Input;
import com.github.moaxcp.x11.protocol.X11Output;
import com.github.moaxcp.x11.protocol.XEvent;
import java.io.IOException;

public final class ExposeEvent implements XEvent {
  public static final String PLUGIN_NAME = "xproto";
  public static final byte NUMBER = 12;
  private final byte firstEventOffset;
  private final boolean sentEvent;
  private final short sequenceNumber;
  private final int window;
  private final short x;
  private final short y;
  private final short width;
  private final short height;
  private final short count;

  @Override
  public byte getResponseCode() {
    return (byte) (firstEventOffset + NUMBER);
  }

  @Override
  public byte getNumber() {
    return NUMBER;
  }

  /**
   * 读取Expose事件
   *
   * @param firstEventOffset first事件偏移量
   * @param sentEvent sent事件
   * @param in in
   * @return 处理结果
   * @throws IOException 异常
   */
  public static ExposeEvent readExposeEvent(byte firstEventOffset, boolean sentEvent, X11Input in) throws IOException {
    ExposeEvent.ExposeEventBuilder javaBuilder = ExposeEvent.builder();
    byte[] pad1 = in.readPad(1);
    short sequenceNumber = in.readCard16();
    int window = in.readCard32();
    short x = in.readCard16();
    short y = in.readCard16();
    short width = in.readCard16();
    short height = in.readCard16();
    short count = in.readCard16();
    byte[] pad9 = in.readPad(2);
    byte[] pad10 = in.readPad(12);
    javaBuilder.sequenceNumber(sequenceNumber);
    javaBuilder.window(window);
    javaBuilder.x(x);
    javaBuilder.y(y);
    javaBuilder.width(width);
    javaBuilder.height(height);
    javaBuilder.count(count);
    javaBuilder.sentEvent(sentEvent);
    javaBuilder.firstEventOffset(firstEventOffset);
    return javaBuilder.build();
  }

  @Override
  public void write(X11Output out) throws IOException {
    out.writeCard8(sentEvent ? (byte) (128 | getResponseCode()) : getResponseCode());
    out.writePad(1);
    out.writeCard16(sequenceNumber);
    out.writeCard32(window);
    out.writeCard16(x);
    out.writeCard16(y);
    out.writeCard16(width);
    out.writeCard16(height);
    out.writeCard16(count);
    out.writePad(2);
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


  public static class ExposeEventBuilder {
    @java.lang.SuppressWarnings("all")
    private byte firstEventOffset;
    @java.lang.SuppressWarnings("all")
    private boolean sentEvent;
    @java.lang.SuppressWarnings("all")
    private short sequenceNumber;
    @java.lang.SuppressWarnings("all")
    private int window;
    @java.lang.SuppressWarnings("all")
    private short x;
    @java.lang.SuppressWarnings("all")
    private short y;
    @java.lang.SuppressWarnings("all")
    private short width;
    @java.lang.SuppressWarnings("all")
    private short height;
    @java.lang.SuppressWarnings("all")
    private short count;

    /**
     * 获取大小
     *
     * @return 获取到的大小
     */
    public int getSize() {
      return 32;
    }

    /**
     * 构造ExposeEventBuilder实例
     */
    @java.lang.SuppressWarnings("all")
    ExposeEventBuilder() {
    }

    /**
     *
     * @param firstEventOffset first事件偏移量
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public ExposeEvent.ExposeEventBuilder firstEventOffset(final byte firstEventOffset) {
      this.firstEventOffset = firstEventOffset;
      return this;
    }

    /**
     *
     * @param sentEvent sent事件
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public ExposeEvent.ExposeEventBuilder sentEvent(final boolean sentEvent) {
      this.sentEvent = sentEvent;
      return this;
    }

    /**
     *
     * @param sequenceNumber sequence数值
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public ExposeEvent.ExposeEventBuilder sequenceNumber(final short sequenceNumber) {
      this.sequenceNumber = sequenceNumber;
      return this;
    }

    /**
     *
     * @param window 窗口
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public ExposeEvent.ExposeEventBuilder window(final int window) {
      this.window = window;
      return this;
    }

    /**
     *
     * @param x 参数
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public ExposeEvent.ExposeEventBuilder x(final short x) {
      this.x = x;
      return this;
    }

    /**
     *
     * @param y 参数
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public ExposeEvent.ExposeEventBuilder y(final short y) {
      this.y = y;
      return this;
    }

    /**
     *
     * @param width 宽度
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public ExposeEvent.ExposeEventBuilder width(final short width) {
      this.width = width;
      return this;
    }

    /**
     *
     * @param height 高度
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public ExposeEvent.ExposeEventBuilder height(final short height) {
      this.height = height;
      return this;
    }

    /**
     *
     * @param count 数量
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public ExposeEvent.ExposeEventBuilder count(final short count) {
      this.count = count;
      return this;
    }

    /**
     * 构建
     *
     * @return 处理结果
     */
    @java.lang.SuppressWarnings("all")
    public ExposeEvent build() {
      return new ExposeEvent(this.firstEventOffset, this.sentEvent, this.sequenceNumber, this.window, this.x, this.y, this.width, this.height, this.count);
    }

    @java.lang.Override
    @java.lang.SuppressWarnings("all")
    public java.lang.String toString() {
      return "ExposeEvent.ExposeEventBuilder(firstEventOffset=" + this.firstEventOffset + ", sentEvent=" + this.sentEvent + ", sequenceNumber=" + this.sequenceNumber + ", window=" + this.window + ", x=" + this.x + ", y=" + this.y + ", width=" + this.width + ", height=" + this.height + ", count=" + this.count + ")";
    }
  }

  /**
   * 构造ExposeEvent实例
   *
   * @param firstEventOffset first事件偏移量
   * @param sentEvent sent事件
   * @param sequenceNumber sequence数值
   * @param window 窗口
   * @param x 参数
   * @param y 参数
   * @param width 宽度
   * @param height 高度
   * @param count 数量
   */
  @java.lang.SuppressWarnings("all")
  ExposeEvent(final byte firstEventOffset, final boolean sentEvent, final short sequenceNumber, final int window, final short x, final short y, final short width, final short height, final short count) {
    this.firstEventOffset = firstEventOffset;
    this.sentEvent = sentEvent;
    this.sequenceNumber = sequenceNumber;
    this.window = window;
    this.x = x;
    this.y = y;
    this.width = width;
    this.height = height;
    this.count = count;
  }

  /**
   * 获取构建器
   *
   * @return 处理结果
   */
  @java.lang.SuppressWarnings("all")
  public static ExposeEvent.ExposeEventBuilder builder() {
    return new ExposeEvent.ExposeEventBuilder();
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
   * 获取数量
   *
   * @return 获取到的数量
   */
  @java.lang.SuppressWarnings("all")
  public short getCount() {
    return this.count;
  }

  @java.lang.Override
  @java.lang.SuppressWarnings("all")
  public boolean equals(final java.lang.Object o) {
    if (o == this) return true;
    if (!(o instanceof ExposeEvent)) return false;
    final ExposeEvent other = (ExposeEvent) o;
    if (this.getFirstEventOffset() != other.getFirstEventOffset()) return false;
    if (this.isSentEvent() != other.isSentEvent()) return false;
    if (this.getSequenceNumber() != other.getSequenceNumber()) return false;
    if (this.getWindow() != other.getWindow()) return false;
    if (this.getX() != other.getX()) return false;
    if (this.getY() != other.getY()) return false;
    if (this.getWidth() != other.getWidth()) return false;
    if (this.getHeight() != other.getHeight()) return false;
    if (this.getCount() != other.getCount()) return false;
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
    result = result * PRIME + this.getWindow();
    result = result * PRIME + this.getX();
    result = result * PRIME + this.getY();
    result = result * PRIME + this.getWidth();
    result = result * PRIME + this.getHeight();
    result = result * PRIME + this.getCount();
    return result;
  }

  @java.lang.Override
  @java.lang.SuppressWarnings("all")
  public java.lang.String toString() {
    return "ExposeEvent(firstEventOffset=" + this.getFirstEventOffset() + ", sentEvent=" + this.isSentEvent() + ", sequenceNumber=" + this.getSequenceNumber() + ", window=" + this.getWindow() + ", x=" + this.getX() + ", y=" + this.getY() + ", width=" + this.getWidth() + ", height=" + this.getHeight() + ", count=" + this.getCount() + ")";
  }
}
