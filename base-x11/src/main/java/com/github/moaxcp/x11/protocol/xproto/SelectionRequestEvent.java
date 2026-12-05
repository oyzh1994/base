package com.github.moaxcp.x11.protocol.xproto;

import com.github.moaxcp.x11.protocol.X11Input;
import com.github.moaxcp.x11.protocol.X11Output;
import com.github.moaxcp.x11.protocol.XEvent;
import java.io.IOException;

public final class SelectionRequestEvent implements XEvent {
  public static final String PLUGIN_NAME = "xproto";
  public static final byte NUMBER = 30;
  private final byte firstEventOffset;
  private final boolean sentEvent;
  private final short sequenceNumber;
  private final int time;
  private final int owner;
  private final int requestor;
  private final int selection;
  private final int target;
  private final int property;

  @Override
  public byte getResponseCode() {
    return (byte) (firstEventOffset + NUMBER);
  }

  @Override
  public byte getNumber() {
    return NUMBER;
  }

  /**
   * 读取Selection请求事件
   *
   * @param firstEventOffset first事件偏移量
   * @param sentEvent sent事件
   * @param in in
   * @return 处理结果
   * @throws IOException 异常
   */
  public static SelectionRequestEvent readSelectionRequestEvent(byte firstEventOffset, boolean sentEvent, X11Input in) throws IOException {
    SelectionRequestEvent.SelectionRequestEventBuilder javaBuilder = SelectionRequestEvent.builder();
    byte[] pad1 = in.readPad(1);
    short sequenceNumber = in.readCard16();
    int time = in.readCard32();
    int owner = in.readCard32();
    int requestor = in.readCard32();
    int selection = in.readCard32();
    int target = in.readCard32();
    int property = in.readCard32();
    byte[] pad9 = in.readPad(4);
    javaBuilder.sequenceNumber(sequenceNumber);
    javaBuilder.time(time);
    javaBuilder.owner(owner);
    javaBuilder.requestor(requestor);
    javaBuilder.selection(selection);
    javaBuilder.target(target);
    javaBuilder.property(property);
    javaBuilder.sentEvent(sentEvent);
    javaBuilder.firstEventOffset(firstEventOffset);
    return javaBuilder.build();
  }

  @Override
  public void write(X11Output out) throws IOException {
    out.writeCard8(sentEvent ? (byte) (128 | getResponseCode()) : getResponseCode());
    out.writePad(1);
    out.writeCard16(sequenceNumber);
    out.writeCard32(time);
    out.writeCard32(owner);
    out.writeCard32(requestor);
    out.writeCard32(selection);
    out.writeCard32(target);
    out.writeCard32(property);
    out.writePad(4);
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


  public static class SelectionRequestEventBuilder {
    @java.lang.SuppressWarnings("all")
    private byte firstEventOffset;
    @java.lang.SuppressWarnings("all")
    private boolean sentEvent;
    @java.lang.SuppressWarnings("all")
    private short sequenceNumber;
    @java.lang.SuppressWarnings("all")
    private int time;
    @java.lang.SuppressWarnings("all")
    private int owner;
    @java.lang.SuppressWarnings("all")
    private int requestor;
    @java.lang.SuppressWarnings("all")
    private int selection;
    @java.lang.SuppressWarnings("all")
    private int target;
    @java.lang.SuppressWarnings("all")
    private int property;

    /**
     * 获取大小
     *
     * @return 获取到的大小
     */
    public int getSize() {
      return 32;
    }

    /**
     * 构造SelectionRequestEventBuilder实例
     */
    @java.lang.SuppressWarnings("all")
    SelectionRequestEventBuilder() {
    }

    /**
     *
     * @param firstEventOffset first事件偏移量
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public SelectionRequestEvent.SelectionRequestEventBuilder firstEventOffset(final byte firstEventOffset) {
      this.firstEventOffset = firstEventOffset;
      return this;
    }

    /**
     *
     * @param sentEvent sent事件
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public SelectionRequestEvent.SelectionRequestEventBuilder sentEvent(final boolean sentEvent) {
      this.sentEvent = sentEvent;
      return this;
    }

    /**
     *
     * @param sequenceNumber sequence数值
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public SelectionRequestEvent.SelectionRequestEventBuilder sequenceNumber(final short sequenceNumber) {
      this.sequenceNumber = sequenceNumber;
      return this;
    }

    /**
     *
     * @param time 时间
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public SelectionRequestEvent.SelectionRequestEventBuilder time(final int time) {
      this.time = time;
      return this;
    }

    /**
     *
     * @param owner 参数
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public SelectionRequestEvent.SelectionRequestEventBuilder owner(final int owner) {
      this.owner = owner;
      return this;
    }

    /**
     *
     * @param requestor 参数
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public SelectionRequestEvent.SelectionRequestEventBuilder requestor(final int requestor) {
      this.requestor = requestor;
      return this;
    }

    /**
     *
     * @param selection 参数
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public SelectionRequestEvent.SelectionRequestEventBuilder selection(final int selection) {
      this.selection = selection;
      return this;
    }

    /**
     *
     * @param target 目标
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public SelectionRequestEvent.SelectionRequestEventBuilder target(final int target) {
      this.target = target;
      return this;
    }

    /**
     *
     * @param property 属性
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public SelectionRequestEvent.SelectionRequestEventBuilder property(final int property) {
      this.property = property;
      return this;
    }

    /**
     * 构建
     *
     * @return 处理结果
     */
    @java.lang.SuppressWarnings("all")
    public SelectionRequestEvent build() {
      return new SelectionRequestEvent(this.firstEventOffset, this.sentEvent, this.sequenceNumber, this.time, this.owner, this.requestor, this.selection, this.target, this.property);
    }

    @java.lang.Override
    @java.lang.SuppressWarnings("all")
    public java.lang.String toString() {
      return "SelectionRequestEvent.SelectionRequestEventBuilder(firstEventOffset=" + this.firstEventOffset + ", sentEvent=" + this.sentEvent + ", sequenceNumber=" + this.sequenceNumber + ", time=" + this.time + ", owner=" + this.owner + ", requestor=" + this.requestor + ", selection=" + this.selection + ", target=" + this.target + ", property=" + this.property + ")";
    }
  }

  /**
   * 构造SelectionRequestEvent实例
   *
   * @param firstEventOffset first事件偏移量
   * @param sentEvent sent事件
   * @param sequenceNumber sequence数值
   * @param time 时间
   * @param owner owner
   * @param requestor requestor
   * @param selection selection
   * @param target 目标
   * @param property 属性
   */
  @java.lang.SuppressWarnings("all")
  SelectionRequestEvent(final byte firstEventOffset, final boolean sentEvent, final short sequenceNumber, final int time, final int owner, final int requestor, final int selection, final int target, final int property) {
    this.firstEventOffset = firstEventOffset;
    this.sentEvent = sentEvent;
    this.sequenceNumber = sequenceNumber;
    this.time = time;
    this.owner = owner;
    this.requestor = requestor;
    this.selection = selection;
    this.target = target;
    this.property = property;
  }

  /**
   * 获取构建器
   *
   * @return 处理结果
   */
  @java.lang.SuppressWarnings("all")
  public static SelectionRequestEvent.SelectionRequestEventBuilder builder() {
    return new SelectionRequestEvent.SelectionRequestEventBuilder();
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
   * 获取时间
   *
   * @return 获取到的时间
   */
  @java.lang.SuppressWarnings("all")
  public int getTime() {
    return this.time;
  }

  /**
   * 获取Owner
   *
   * @return 获取到的Owner
   */
  @java.lang.SuppressWarnings("all")
  public int getOwner() {
    return this.owner;
  }

  /**
   * 获取Requestor
   *
   * @return 获取到的Requestor
   */
  @java.lang.SuppressWarnings("all")
  public int getRequestor() {
    return this.requestor;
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
   * 获取目标
   *
   * @return 获取到的目标
   */
  @java.lang.SuppressWarnings("all")
  public int getTarget() {
    return this.target;
  }

  /**
   * 获取属性
   *
   * @return 获取到的属性
   */
  @java.lang.SuppressWarnings("all")
  public int getProperty() {
    return this.property;
  }

  @java.lang.Override
  @java.lang.SuppressWarnings("all")
  public boolean equals(final java.lang.Object o) {
    if (o == this) return true;
    if (!(o instanceof SelectionRequestEvent)) return false;
    final SelectionRequestEvent other = (SelectionRequestEvent) o;
    if (this.getFirstEventOffset() != other.getFirstEventOffset()) return false;
    if (this.isSentEvent() != other.isSentEvent()) return false;
    if (this.getSequenceNumber() != other.getSequenceNumber()) return false;
    if (this.getTime() != other.getTime()) return false;
    if (this.getOwner() != other.getOwner()) return false;
    if (this.getRequestor() != other.getRequestor()) return false;
    if (this.getSelection() != other.getSelection()) return false;
    if (this.getTarget() != other.getTarget()) return false;
    if (this.getProperty() != other.getProperty()) return false;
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
    result = result * PRIME + this.getTime();
    result = result * PRIME + this.getOwner();
    result = result * PRIME + this.getRequestor();
    result = result * PRIME + this.getSelection();
    result = result * PRIME + this.getTarget();
    result = result * PRIME + this.getProperty();
    return result;
  }

  @java.lang.Override
  @java.lang.SuppressWarnings("all")
  public java.lang.String toString() {
    return "SelectionRequestEvent(firstEventOffset=" + this.getFirstEventOffset() + ", sentEvent=" + this.isSentEvent() + ", sequenceNumber=" + this.getSequenceNumber() + ", time=" + this.getTime() + ", owner=" + this.getOwner() + ", requestor=" + this.getRequestor() + ", selection=" + this.getSelection() + ", target=" + this.getTarget() + ", property=" + this.getProperty() + ")";
  }
}
