package com.github.moaxcp.x11.protocol.xkb;

import com.github.moaxcp.x11.protocol.X11Input;
import com.github.moaxcp.x11.protocol.X11Output;
import com.github.moaxcp.x11.protocol.XEvent;
import java.io.IOException;

public final class CompatMapNotifyEvent implements XEvent {
  public static final String PLUGIN_NAME = "xkb";
  public static final byte NUMBER = 7;
  private final byte firstEventOffset;
  private final boolean sentEvent;
  private final byte xkbType;
  private final short sequenceNumber;
  private final int time;
  private final byte deviceID;
  private final byte changedGroups;
  private final short firstSI;
  private final short nSI;
  private final short nTotalSI;

  @Override
  public byte getResponseCode() {
    return (byte) (firstEventOffset + NUMBER);
  }

  @Override
  public byte getNumber() {
    return NUMBER;
  }

  /**
   * 读取Compat映射Notify事件
   *
   * @param firstEventOffset first事件偏移量
   * @param sentEvent sent事件
   * @param in in
   * @return 结果集合
   * @throws IOException 异常
   */
  public static CompatMapNotifyEvent readCompatMapNotifyEvent(byte firstEventOffset, boolean sentEvent, X11Input in) throws IOException {
    CompatMapNotifyEvent.CompatMapNotifyEventBuilder javaBuilder = CompatMapNotifyEvent.builder();
    byte xkbType = in.readCard8();
    short sequenceNumber = in.readCard16();
    int time = in.readCard32();
    byte deviceID = in.readCard8();
    byte changedGroups = in.readCard8();
    short firstSI = in.readCard16();
    short nSI = in.readCard16();
    short nTotalSI = in.readCard16();
    byte[] pad9 = in.readPad(16);
    javaBuilder.xkbType(xkbType);
    javaBuilder.sequenceNumber(sequenceNumber);
    javaBuilder.time(time);
    javaBuilder.deviceID(deviceID);
    javaBuilder.changedGroups(changedGroups);
    javaBuilder.firstSI(firstSI);
    javaBuilder.nSI(nSI);
    javaBuilder.nTotalSI(nTotalSI);
    javaBuilder.sentEvent(sentEvent);
    javaBuilder.firstEventOffset(firstEventOffset);
    return javaBuilder.build();
  }

  @Override
  public void write(X11Output out) throws IOException {
    out.writeCard8(sentEvent ? (byte) (128 | getResponseCode()) : getResponseCode());
    out.writeCard8(xkbType);
    out.writeCard16(sequenceNumber);
    out.writeCard32(time);
    out.writeCard8(deviceID);
    out.writeCard8(changedGroups);
    out.writeCard16(firstSI);
    out.writeCard16(nSI);
    out.writeCard16(nTotalSI);
    out.writePad(16);
  }

  /**
   * 判断是否为ChangedGroupsEnabled
   *
   * @param maskEnums maskEnums
   * @return 是否满足条件
   */
  public boolean isChangedGroupsEnabled(SetOfGroup... maskEnums) {
    if (maskEnums == null) {
      throw new java.lang.NullPointerException("maskEnums is marked non-null but is null");
    }
    for (SetOfGroup m : maskEnums) {
      if (!m.isEnabled(changedGroups)) {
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


  public static class CompatMapNotifyEventBuilder {
    @java.lang.SuppressWarnings("all")
    private byte firstEventOffset;
    @java.lang.SuppressWarnings("all")
    private boolean sentEvent;
    @java.lang.SuppressWarnings("all")
    private byte xkbType;
    @java.lang.SuppressWarnings("all")
    private short sequenceNumber;
    @java.lang.SuppressWarnings("all")
    private int time;
    @java.lang.SuppressWarnings("all")
    private byte deviceID;
    @java.lang.SuppressWarnings("all")
    private byte changedGroups;
    @java.lang.SuppressWarnings("all")
    private short firstSI;
    @java.lang.SuppressWarnings("all")
    private short nSI;
    @java.lang.SuppressWarnings("all")
    private short nTotalSI;

    /**
     * 判断是否为ChangedGroupsEnabled
     *
     * @param maskEnums maskEnums
     * @return 是否满足条件
     */
    public boolean isChangedGroupsEnabled(SetOfGroup... maskEnums) {
      if (maskEnums == null) {
        throw new java.lang.NullPointerException("maskEnums is marked non-null but is null");
      }
      for (SetOfGroup m : maskEnums) {
        if (!m.isEnabled(changedGroups)) {
          return false;
        }
      }
      return true;
    }

    /**
     * 获取changedGroupsEnable
     *
     * @param maskEnums maskEnums
     * @return 结果集合
     */
    public CompatMapNotifyEvent.CompatMapNotifyEventBuilder changedGroupsEnable(SetOfGroup... maskEnums) {
      for (SetOfGroup m : maskEnums) {
        changedGroups((byte) m.enableFor(changedGroups));
      }
      return this;
    }

    /**
     * 获取changedGroupsDisable
     *
     * @param maskEnums maskEnums
     * @return 结果集合
     */
    public CompatMapNotifyEvent.CompatMapNotifyEventBuilder changedGroupsDisable(SetOfGroup... maskEnums) {
      for (SetOfGroup m : maskEnums) {
        changedGroups((byte) m.disableFor(changedGroups));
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
     * 构造CompatMapNotifyEventBuilder实例
     */
    @java.lang.SuppressWarnings("all")
    CompatMapNotifyEventBuilder() {
    }

    /**
     *
     * @param firstEventOffset first事件偏移量
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public CompatMapNotifyEvent.CompatMapNotifyEventBuilder firstEventOffset(final byte firstEventOffset) {
      this.firstEventOffset = firstEventOffset;
      return this;
    }

    /**
     *
     * @param sentEvent sent事件
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public CompatMapNotifyEvent.CompatMapNotifyEventBuilder sentEvent(final boolean sentEvent) {
      this.sentEvent = sentEvent;
      return this;
    }

    /**
     *
     * @param xkbType xkb类型
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public CompatMapNotifyEvent.CompatMapNotifyEventBuilder xkbType(final byte xkbType) {
      this.xkbType = xkbType;
      return this;
    }

    /**
     *
     * @param sequenceNumber sequence数值
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public CompatMapNotifyEvent.CompatMapNotifyEventBuilder sequenceNumber(final short sequenceNumber) {
      this.sequenceNumber = sequenceNumber;
      return this;
    }

    /**
     *
     * @param time 时间
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public CompatMapNotifyEvent.CompatMapNotifyEventBuilder time(final int time) {
      this.time = time;
      return this;
    }

    /**
     *
     * @param deviceID device标识
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public CompatMapNotifyEvent.CompatMapNotifyEventBuilder deviceID(final byte deviceID) {
      this.deviceID = deviceID;
      return this;
    }

    /**
     *
     * @param changedGroups changedGroups
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public CompatMapNotifyEvent.CompatMapNotifyEventBuilder changedGroups(final byte changedGroups) {
      this.changedGroups = changedGroups;
      return this;
    }

    /**
     *
     * @param firstSI firstSI
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public CompatMapNotifyEvent.CompatMapNotifyEventBuilder firstSI(final short firstSI) {
      this.firstSI = firstSI;
      return this;
    }

    /**
     *
     * @param nSI nSI
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public CompatMapNotifyEvent.CompatMapNotifyEventBuilder nSI(final short nSI) {
      this.nSI = nSI;
      return this;
    }

    /**
     *
     * @param nTotalSI n总数SI
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public CompatMapNotifyEvent.CompatMapNotifyEventBuilder nTotalSI(final short nTotalSI) {
      this.nTotalSI = nTotalSI;
      return this;
    }

    /**
     * 构建
     *
     * @return 结果集合
     */
    @java.lang.SuppressWarnings("all")
    public CompatMapNotifyEvent build() {
      return new CompatMapNotifyEvent(this.firstEventOffset, this.sentEvent, this.xkbType, this.sequenceNumber, this.time, this.deviceID, this.changedGroups, this.firstSI, this.nSI, this.nTotalSI);
    }

    @java.lang.Override
    @java.lang.SuppressWarnings("all")
    public java.lang.String toString() {
      return "CompatMapNotifyEvent.CompatMapNotifyEventBuilder(firstEventOffset=" + this.firstEventOffset + ", sentEvent=" + this.sentEvent + ", xkbType=" + this.xkbType + ", sequenceNumber=" + this.sequenceNumber + ", time=" + this.time + ", deviceID=" + this.deviceID + ", changedGroups=" + this.changedGroups + ", firstSI=" + this.firstSI + ", nSI=" + this.nSI + ", nTotalSI=" + this.nTotalSI + ")";
    }
  }

  /**
   * 构造CompatMapNotifyEvent实例
   *
   * @param firstEventOffset first事件偏移量
   * @param sentEvent sent事件
   * @param xkbType xkb类型
   * @param sequenceNumber sequence数值
   * @param time 时间
   * @param deviceID device标识
   * @param changedGroups changedGroups
   * @param firstSI firstSI
   * @param nSI nSI
   * @param nTotalSI n总数SI
   */
  @java.lang.SuppressWarnings("all")
  CompatMapNotifyEvent(final byte firstEventOffset, final boolean sentEvent, final byte xkbType, final short sequenceNumber, final int time, final byte deviceID, final byte changedGroups, final short firstSI, final short nSI, final short nTotalSI) {
    this.firstEventOffset = firstEventOffset;
    this.sentEvent = sentEvent;
    this.xkbType = xkbType;
    this.sequenceNumber = sequenceNumber;
    this.time = time;
    this.deviceID = deviceID;
    this.changedGroups = changedGroups;
    this.firstSI = firstSI;
    this.nSI = nSI;
    this.nTotalSI = nTotalSI;
  }

  /**
   * 获取构建器
   *
   * @return 结果集合
   */
  @java.lang.SuppressWarnings("all")
  public static CompatMapNotifyEvent.CompatMapNotifyEventBuilder builder() {
    return new CompatMapNotifyEvent.CompatMapNotifyEventBuilder();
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
   * 获取Xkb类型
   *
   * @return 获取到的Xkb类型
   */
  @java.lang.SuppressWarnings("all")
  public byte getXkbType() {
    return this.xkbType;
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
   * 获取Device标识
   *
   * @return 获取到的Device标识
   */
  @java.lang.SuppressWarnings("all")
  public byte getDeviceID() {
    return this.deviceID;
  }

  /**
   * 获取ChangedGroups
   *
   * @return 获取到的ChangedGroups
   */
  @java.lang.SuppressWarnings("all")
  public byte getChangedGroups() {
    return this.changedGroups;
  }

  /**
   * 获取FirstSI
   *
   * @return 获取到的FirstSI
   */
  @java.lang.SuppressWarnings("all")
  public short getFirstSI() {
    return this.firstSI;
  }

  /**
   * 获取NSI
   *
   * @return 获取到的NSI
   */
  @java.lang.SuppressWarnings("all")
  public short getNSI() {
    return this.nSI;
  }

  /**
   * 获取N总数SI
   *
   * @return 获取到的N总数SI
   */
  @java.lang.SuppressWarnings("all")
  public short getNTotalSI() {
    return this.nTotalSI;
  }

  @java.lang.Override
  @java.lang.SuppressWarnings("all")
  public boolean equals(final java.lang.Object o) {
    if (o == this) return true;
    if (!(o instanceof CompatMapNotifyEvent)) return false;
    final CompatMapNotifyEvent other = (CompatMapNotifyEvent) o;
    if (this.getFirstEventOffset() != other.getFirstEventOffset()) return false;
    if (this.isSentEvent() != other.isSentEvent()) return false;
    if (this.getXkbType() != other.getXkbType()) return false;
    if (this.getSequenceNumber() != other.getSequenceNumber()) return false;
    if (this.getTime() != other.getTime()) return false;
    if (this.getDeviceID() != other.getDeviceID()) return false;
    if (this.getChangedGroups() != other.getChangedGroups()) return false;
    if (this.getFirstSI() != other.getFirstSI()) return false;
    if (this.getNSI() != other.getNSI()) return false;
    if (this.getNTotalSI() != other.getNTotalSI()) return false;
    return true;
  }

  @java.lang.Override
  @java.lang.SuppressWarnings("all")
  public int hashCode() {
    final int PRIME = 59;
    int result = 1;
    result = result * PRIME + this.getFirstEventOffset();
    result = result * PRIME + (this.isSentEvent() ? 79 : 97);
    result = result * PRIME + this.getXkbType();
    result = result * PRIME + this.getSequenceNumber();
    result = result * PRIME + this.getTime();
    result = result * PRIME + this.getDeviceID();
    result = result * PRIME + this.getChangedGroups();
    result = result * PRIME + this.getFirstSI();
    result = result * PRIME + this.getNSI();
    result = result * PRIME + this.getNTotalSI();
    return result;
  }

  @java.lang.Override
  @java.lang.SuppressWarnings("all")
  public java.lang.String toString() {
    return "CompatMapNotifyEvent(firstEventOffset=" + this.getFirstEventOffset() + ", sentEvent=" + this.isSentEvent() + ", xkbType=" + this.getXkbType() + ", sequenceNumber=" + this.getSequenceNumber() + ", time=" + this.getTime() + ", deviceID=" + this.getDeviceID() + ", changedGroups=" + this.getChangedGroups() + ", firstSI=" + this.getFirstSI() + ", nSI=" + this.getNSI() + ", nTotalSI=" + this.getNTotalSI() + ")";
  }
}
