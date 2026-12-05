package com.github.moaxcp.x11.protocol.xkb;

import com.github.moaxcp.x11.protocol.X11Input;
import com.github.moaxcp.x11.protocol.X11Output;
import com.github.moaxcp.x11.protocol.XEvent;
import java.io.IOException;

public final class NamesNotifyEvent implements XEvent {
  public static final String PLUGIN_NAME = "xkb";
  public static final byte NUMBER = 6;
  private final byte firstEventOffset;
  private final boolean sentEvent;
  private final byte xkbType;
  private final short sequenceNumber;
  private final int time;
  private final byte deviceID;
  private final short changed;
  private final byte firstType;
  private final byte nTypes;
  private final byte firstLevelName;
  private final byte nLevelNames;
  private final byte nRadioGroups;
  private final byte nKeyAliases;
  private final byte changedGroupNames;
  private final short changedVirtualMods;
  private final byte firstKey;
  private final byte nKeys;
  private final int changedIndicators;

  @Override
  public byte getResponseCode() {
    return (byte) (firstEventOffset + NUMBER);
  }

  @Override
  public byte getNumber() {
    return NUMBER;
  }

  /**
   * 读取NamesNotify事件
   *
   * @param firstEventOffset first事件偏移量
   * @param sentEvent sent事件
   * @param in in
   * @return 处理结果
   * @throws IOException 异常
   */
  public static NamesNotifyEvent readNamesNotifyEvent(byte firstEventOffset, boolean sentEvent, X11Input in) throws IOException {
    NamesNotifyEvent.NamesNotifyEventBuilder javaBuilder = NamesNotifyEvent.builder();
    byte xkbType = in.readCard8();
    short sequenceNumber = in.readCard16();
    int time = in.readCard32();
    byte deviceID = in.readCard8();
    byte[] pad5 = in.readPad(1);
    short changed = in.readCard16();
    byte firstType = in.readCard8();
    byte nTypes = in.readCard8();
    byte firstLevelName = in.readCard8();
    byte nLevelNames = in.readCard8();
    byte[] pad11 = in.readPad(1);
    byte nRadioGroups = in.readCard8();
    byte nKeyAliases = in.readCard8();
    byte changedGroupNames = in.readCard8();
    short changedVirtualMods = in.readCard16();
    byte firstKey = in.readCard8();
    byte nKeys = in.readCard8();
    int changedIndicators = in.readCard32();
    byte[] pad19 = in.readPad(4);
    javaBuilder.xkbType(xkbType);
    javaBuilder.sequenceNumber(sequenceNumber);
    javaBuilder.time(time);
    javaBuilder.deviceID(deviceID);
    javaBuilder.changed(changed);
    javaBuilder.firstType(firstType);
    javaBuilder.nTypes(nTypes);
    javaBuilder.firstLevelName(firstLevelName);
    javaBuilder.nLevelNames(nLevelNames);
    javaBuilder.nRadioGroups(nRadioGroups);
    javaBuilder.nKeyAliases(nKeyAliases);
    javaBuilder.changedGroupNames(changedGroupNames);
    javaBuilder.changedVirtualMods(changedVirtualMods);
    javaBuilder.firstKey(firstKey);
    javaBuilder.nKeys(nKeys);
    javaBuilder.changedIndicators(changedIndicators);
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
    out.writePad(1);
    out.writeCard16(changed);
    out.writeCard8(firstType);
    out.writeCard8(nTypes);
    out.writeCard8(firstLevelName);
    out.writeCard8(nLevelNames);
    out.writePad(1);
    out.writeCard8(nRadioGroups);
    out.writeCard8(nKeyAliases);
    out.writeCard8(changedGroupNames);
    out.writeCard16(changedVirtualMods);
    out.writeCard8(firstKey);
    out.writeCard8(nKeys);
    out.writeCard32(changedIndicators);
    out.writePad(4);
  }

  /**
   * 判断是否为ChangedEnabled
   *
   * @param maskEnums maskEnums
   * @return 是否满足条件
   */
  public boolean isChangedEnabled(NameDetail... maskEnums) {
    if (maskEnums == null) {
      throw new java.lang.NullPointerException("maskEnums is marked non-null but is null");
    }
    for (NameDetail m : maskEnums) {
      if (!m.isEnabled(changed)) {
        return false;
      }
    }
    return true;
  }

  /**
   * 判断是否为Changed组NamesEnabled
   *
   * @param maskEnums maskEnums
   * @return 是否满足条件
   */
  public boolean isChangedGroupNamesEnabled(SetOfGroup... maskEnums) {
    if (maskEnums == null) {
      throw new java.lang.NullPointerException("maskEnums is marked non-null but is null");
    }
    for (SetOfGroup m : maskEnums) {
      if (!m.isEnabled(changedGroupNames)) {
        return false;
      }
    }
    return true;
  }

  /**
   * 判断是否为ChangedVirtualModsEnabled
   *
   * @param maskEnums maskEnums
   * @return 是否满足条件
   */
  public boolean isChangedVirtualModsEnabled(VMod... maskEnums) {
    if (maskEnums == null) {
      throw new java.lang.NullPointerException("maskEnums is marked non-null but is null");
    }
    for (VMod m : maskEnums) {
      if (!m.isEnabled(changedVirtualMods)) {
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


  public static class NamesNotifyEventBuilder {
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
    private short changed;
    @java.lang.SuppressWarnings("all")
    private byte firstType;
    @java.lang.SuppressWarnings("all")
    private byte nTypes;
    @java.lang.SuppressWarnings("all")
    private byte firstLevelName;
    @java.lang.SuppressWarnings("all")
    private byte nLevelNames;
    @java.lang.SuppressWarnings("all")
    private byte nRadioGroups;
    @java.lang.SuppressWarnings("all")
    private byte nKeyAliases;
    @java.lang.SuppressWarnings("all")
    private byte changedGroupNames;
    @java.lang.SuppressWarnings("all")
    private short changedVirtualMods;
    @java.lang.SuppressWarnings("all")
    private byte firstKey;
    @java.lang.SuppressWarnings("all")
    private byte nKeys;
    @java.lang.SuppressWarnings("all")
    private int changedIndicators;

    /**
     * 判断是否为ChangedEnabled
     *
     * @param maskEnums maskEnums
     * @return 是否满足条件
     */
    public boolean isChangedEnabled(NameDetail... maskEnums) {
      if (maskEnums == null) {
        throw new java.lang.NullPointerException("maskEnums is marked non-null but is null");
      }
      for (NameDetail m : maskEnums) {
        if (!m.isEnabled(changed)) {
          return false;
        }
      }
      return true;
    }

    /**
     * 获取changedEnable
     *
     * @param maskEnums maskEnums
     * @return 处理结果
     */
    public NamesNotifyEvent.NamesNotifyEventBuilder changedEnable(NameDetail... maskEnums) {
      for (NameDetail m : maskEnums) {
        changed((short) m.enableFor(changed));
      }
      return this;
    }

    /**
     * 获取changedDisable
     *
     * @param maskEnums maskEnums
     * @return 处理结果
     */
    public NamesNotifyEvent.NamesNotifyEventBuilder changedDisable(NameDetail... maskEnums) {
      for (NameDetail m : maskEnums) {
        changed((short) m.disableFor(changed));
      }
      return this;
    }

    /**
     * 判断是否为Changed组NamesEnabled
     *
     * @param maskEnums maskEnums
     * @return 是否满足条件
     */
    public boolean isChangedGroupNamesEnabled(SetOfGroup... maskEnums) {
      if (maskEnums == null) {
        throw new java.lang.NullPointerException("maskEnums is marked non-null but is null");
      }
      for (SetOfGroup m : maskEnums) {
        if (!m.isEnabled(changedGroupNames)) {
          return false;
        }
      }
      return true;
    }

    /**
     * 获取changed组NamesEnable
     *
     * @param maskEnums maskEnums
     * @return 处理结果
     */
    public NamesNotifyEvent.NamesNotifyEventBuilder changedGroupNamesEnable(SetOfGroup... maskEnums) {
      for (SetOfGroup m : maskEnums) {
        changedGroupNames((byte) m.enableFor(changedGroupNames));
      }
      return this;
    }

    /**
     * 获取changed组NamesDisable
     *
     * @param maskEnums maskEnums
     * @return 处理结果
     */
    public NamesNotifyEvent.NamesNotifyEventBuilder changedGroupNamesDisable(SetOfGroup... maskEnums) {
      for (SetOfGroup m : maskEnums) {
        changedGroupNames((byte) m.disableFor(changedGroupNames));
      }
      return this;
    }

    /**
     * 判断是否为ChangedVirtualModsEnabled
     *
     * @param maskEnums maskEnums
     * @return 是否满足条件
     */
    public boolean isChangedVirtualModsEnabled(VMod... maskEnums) {
      if (maskEnums == null) {
        throw new java.lang.NullPointerException("maskEnums is marked non-null but is null");
      }
      for (VMod m : maskEnums) {
        if (!m.isEnabled(changedVirtualMods)) {
          return false;
        }
      }
      return true;
    }

    /**
     * 获取changedVirtualModsEnable
     *
     * @param maskEnums maskEnums
     * @return 处理结果
     */
    public NamesNotifyEvent.NamesNotifyEventBuilder changedVirtualModsEnable(VMod... maskEnums) {
      for (VMod m : maskEnums) {
        changedVirtualMods((short) m.enableFor(changedVirtualMods));
      }
      return this;
    }

    /**
     * 获取changedVirtualModsDisable
     *
     * @param maskEnums maskEnums
     * @return 处理结果
     */
    public NamesNotifyEvent.NamesNotifyEventBuilder changedVirtualModsDisable(VMod... maskEnums) {
      for (VMod m : maskEnums) {
        changedVirtualMods((short) m.disableFor(changedVirtualMods));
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
     * 构造NamesNotifyEventBuilder实例
     */
    @java.lang.SuppressWarnings("all")
    NamesNotifyEventBuilder() {
    }

    /**
     *
     * @param firstEventOffset first事件偏移量
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public NamesNotifyEvent.NamesNotifyEventBuilder firstEventOffset(final byte firstEventOffset) {
      this.firstEventOffset = firstEventOffset;
      return this;
    }

    /**
     *
     * @param sentEvent sent事件
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public NamesNotifyEvent.NamesNotifyEventBuilder sentEvent(final boolean sentEvent) {
      this.sentEvent = sentEvent;
      return this;
    }

    /**
     *
     * @param xkbType xkb类型
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public NamesNotifyEvent.NamesNotifyEventBuilder xkbType(final byte xkbType) {
      this.xkbType = xkbType;
      return this;
    }

    /**
     *
     * @param sequenceNumber sequence数值
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public NamesNotifyEvent.NamesNotifyEventBuilder sequenceNumber(final short sequenceNumber) {
      this.sequenceNumber = sequenceNumber;
      return this;
    }

    /**
     *
     * @param time 时间
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public NamesNotifyEvent.NamesNotifyEventBuilder time(final int time) {
      this.time = time;
      return this;
    }

    /**
     *
     * @param deviceID device标识
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public NamesNotifyEvent.NamesNotifyEventBuilder deviceID(final byte deviceID) {
      this.deviceID = deviceID;
      return this;
    }

    /**
     *
     * @param changed 参数
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public NamesNotifyEvent.NamesNotifyEventBuilder changed(final short changed) {
      this.changed = changed;
      return this;
    }

    /**
     *
     * @param firstType first类型
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public NamesNotifyEvent.NamesNotifyEventBuilder firstType(final byte firstType) {
      this.firstType = firstType;
      return this;
    }

    /**
     *
     * @param nTypes nTypes
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public NamesNotifyEvent.NamesNotifyEventBuilder nTypes(final byte nTypes) {
      this.nTypes = nTypes;
      return this;
    }

    /**
     *
     * @param firstLevelName first级别名称
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public NamesNotifyEvent.NamesNotifyEventBuilder firstLevelName(final byte firstLevelName) {
      this.firstLevelName = firstLevelName;
      return this;
    }

    /**
     *
     * @param nLevelNames n级别Names
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public NamesNotifyEvent.NamesNotifyEventBuilder nLevelNames(final byte nLevelNames) {
      this.nLevelNames = nLevelNames;
      return this;
    }

    /**
     *
     * @param nRadioGroups nRadioGroups
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public NamesNotifyEvent.NamesNotifyEventBuilder nRadioGroups(final byte nRadioGroups) {
      this.nRadioGroups = nRadioGroups;
      return this;
    }

    /**
     *
     * @param nKeyAliases n键Aliases
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public NamesNotifyEvent.NamesNotifyEventBuilder nKeyAliases(final byte nKeyAliases) {
      this.nKeyAliases = nKeyAliases;
      return this;
    }

    /**
     *
     * @param changedGroupNames changed组Names
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public NamesNotifyEvent.NamesNotifyEventBuilder changedGroupNames(final byte changedGroupNames) {
      this.changedGroupNames = changedGroupNames;
      return this;
    }

    /**
     *
     * @param changedVirtualMods changedVirtualMods
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public NamesNotifyEvent.NamesNotifyEventBuilder changedVirtualMods(final short changedVirtualMods) {
      this.changedVirtualMods = changedVirtualMods;
      return this;
    }

    /**
     *
     * @param firstKey first键
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public NamesNotifyEvent.NamesNotifyEventBuilder firstKey(final byte firstKey) {
      this.firstKey = firstKey;
      return this;
    }

    /**
     *
     * @param nKeys nKeys
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public NamesNotifyEvent.NamesNotifyEventBuilder nKeys(final byte nKeys) {
      this.nKeys = nKeys;
      return this;
    }

    /**
     *
     * @param changedIndicators changedIndicators
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public NamesNotifyEvent.NamesNotifyEventBuilder changedIndicators(final int changedIndicators) {
      this.changedIndicators = changedIndicators;
      return this;
    }

    /**
     * 构建
     *
     * @return 处理结果
     */
    @java.lang.SuppressWarnings("all")
    public NamesNotifyEvent build() {
      return new NamesNotifyEvent(this.firstEventOffset, this.sentEvent, this.xkbType, this.sequenceNumber, this.time, this.deviceID, this.changed, this.firstType, this.nTypes, this.firstLevelName, this.nLevelNames, this.nRadioGroups, this.nKeyAliases, this.changedGroupNames, this.changedVirtualMods, this.firstKey, this.nKeys, this.changedIndicators);
    }

    @java.lang.Override
    @java.lang.SuppressWarnings("all")
    public java.lang.String toString() {
      return "NamesNotifyEvent.NamesNotifyEventBuilder(firstEventOffset=" + this.firstEventOffset + ", sentEvent=" + this.sentEvent + ", xkbType=" + this.xkbType + ", sequenceNumber=" + this.sequenceNumber + ", time=" + this.time + ", deviceID=" + this.deviceID + ", changed=" + this.changed + ", firstType=" + this.firstType + ", nTypes=" + this.nTypes + ", firstLevelName=" + this.firstLevelName + ", nLevelNames=" + this.nLevelNames + ", nRadioGroups=" + this.nRadioGroups + ", nKeyAliases=" + this.nKeyAliases + ", changedGroupNames=" + this.changedGroupNames + ", changedVirtualMods=" + this.changedVirtualMods + ", firstKey=" + this.firstKey + ", nKeys=" + this.nKeys + ", changedIndicators=" + this.changedIndicators + ")";
    }
  }

  /**
   * 构造NamesNotifyEvent实例
   *
   * @param firstEventOffset first事件偏移量
   * @param sentEvent sent事件
   * @param xkbType xkb类型
   * @param sequenceNumber sequence数值
   * @param time 时间
   * @param deviceID device标识
   * @param changed changed
   * @param firstType first类型
   * @param nTypes nTypes
   * @param firstLevelName first级别名称
   * @param nLevelNames n级别Names
   * @param nRadioGroups nRadioGroups
   * @param nKeyAliases n键Aliases
   * @param changedGroupNames changed组Names
   * @param changedVirtualMods changedVirtualMods
   * @param firstKey first键
   * @param nKeys nKeys
   * @param changedIndicators changedIndicators
   */
  @java.lang.SuppressWarnings("all")
  NamesNotifyEvent(final byte firstEventOffset, final boolean sentEvent, final byte xkbType, final short sequenceNumber, final int time, final byte deviceID, final short changed, final byte firstType, final byte nTypes, final byte firstLevelName, final byte nLevelNames, final byte nRadioGroups, final byte nKeyAliases, final byte changedGroupNames, final short changedVirtualMods, final byte firstKey, final byte nKeys, final int changedIndicators) {
    this.firstEventOffset = firstEventOffset;
    this.sentEvent = sentEvent;
    this.xkbType = xkbType;
    this.sequenceNumber = sequenceNumber;
    this.time = time;
    this.deviceID = deviceID;
    this.changed = changed;
    this.firstType = firstType;
    this.nTypes = nTypes;
    this.firstLevelName = firstLevelName;
    this.nLevelNames = nLevelNames;
    this.nRadioGroups = nRadioGroups;
    this.nKeyAliases = nKeyAliases;
    this.changedGroupNames = changedGroupNames;
    this.changedVirtualMods = changedVirtualMods;
    this.firstKey = firstKey;
    this.nKeys = nKeys;
    this.changedIndicators = changedIndicators;
  }

  /**
   * 获取构建器
   *
   * @return 处理结果
   */
  @java.lang.SuppressWarnings("all")
  public static NamesNotifyEvent.NamesNotifyEventBuilder builder() {
    return new NamesNotifyEvent.NamesNotifyEventBuilder();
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
   * 获取Changed
   *
   * @return 获取到的Changed
   */
  @java.lang.SuppressWarnings("all")
  public short getChanged() {
    return this.changed;
  }

  /**
   * 获取First类型
   *
   * @return 获取到的First类型
   */
  @java.lang.SuppressWarnings("all")
  public byte getFirstType() {
    return this.firstType;
  }

  /**
   * 获取NTypes
   *
   * @return 获取到的NTypes
   */
  @java.lang.SuppressWarnings("all")
  public byte getNTypes() {
    return this.nTypes;
  }

  /**
   * 获取First级别名称
   *
   * @return 获取到的First级别名称
   */
  @java.lang.SuppressWarnings("all")
  public byte getFirstLevelName() {
    return this.firstLevelName;
  }

  /**
   * 获取N级别Names
   *
   * @return 获取到的N级别Names
   */
  @java.lang.SuppressWarnings("all")
  public byte getNLevelNames() {
    return this.nLevelNames;
  }

  /**
   * 获取NRadioGroups
   *
   * @return 获取到的NRadioGroups
   */
  @java.lang.SuppressWarnings("all")
  public byte getNRadioGroups() {
    return this.nRadioGroups;
  }

  /**
   * 获取N键Aliases
   *
   * @return 获取到的N键Aliases
   */
  @java.lang.SuppressWarnings("all")
  public byte getNKeyAliases() {
    return this.nKeyAliases;
  }

  /**
   * 获取Changed组Names
   *
   * @return 获取到的Changed组Names
   */
  @java.lang.SuppressWarnings("all")
  public byte getChangedGroupNames() {
    return this.changedGroupNames;
  }

  /**
   * 获取ChangedVirtualMods
   *
   * @return 获取到的ChangedVirtualMods
   */
  @java.lang.SuppressWarnings("all")
  public short getChangedVirtualMods() {
    return this.changedVirtualMods;
  }

  /**
   * 获取First键
   *
   * @return 获取到的First键
   */
  @java.lang.SuppressWarnings("all")
  public byte getFirstKey() {
    return this.firstKey;
  }

  /**
   * 获取NKeys
   *
   * @return 获取到的NKeys
   */
  @java.lang.SuppressWarnings("all")
  public byte getNKeys() {
    return this.nKeys;
  }

  /**
   * 获取ChangedIndicators
   *
   * @return 获取到的ChangedIndicators
   */
  @java.lang.SuppressWarnings("all")
  public int getChangedIndicators() {
    return this.changedIndicators;
  }

  @java.lang.Override
  @java.lang.SuppressWarnings("all")
  public boolean equals(final java.lang.Object o) {
    if (o == this) return true;
    if (!(o instanceof NamesNotifyEvent)) return false;
    final NamesNotifyEvent other = (NamesNotifyEvent) o;
    if (this.getFirstEventOffset() != other.getFirstEventOffset()) return false;
    if (this.isSentEvent() != other.isSentEvent()) return false;
    if (this.getXkbType() != other.getXkbType()) return false;
    if (this.getSequenceNumber() != other.getSequenceNumber()) return false;
    if (this.getTime() != other.getTime()) return false;
    if (this.getDeviceID() != other.getDeviceID()) return false;
    if (this.getChanged() != other.getChanged()) return false;
    if (this.getFirstType() != other.getFirstType()) return false;
    if (this.getNTypes() != other.getNTypes()) return false;
    if (this.getFirstLevelName() != other.getFirstLevelName()) return false;
    if (this.getNLevelNames() != other.getNLevelNames()) return false;
    if (this.getNRadioGroups() != other.getNRadioGroups()) return false;
    if (this.getNKeyAliases() != other.getNKeyAliases()) return false;
    if (this.getChangedGroupNames() != other.getChangedGroupNames()) return false;
    if (this.getChangedVirtualMods() != other.getChangedVirtualMods()) return false;
    if (this.getFirstKey() != other.getFirstKey()) return false;
    if (this.getNKeys() != other.getNKeys()) return false;
    if (this.getChangedIndicators() != other.getChangedIndicators()) return false;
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
    result = result * PRIME + this.getChanged();
    result = result * PRIME + this.getFirstType();
    result = result * PRIME + this.getNTypes();
    result = result * PRIME + this.getFirstLevelName();
    result = result * PRIME + this.getNLevelNames();
    result = result * PRIME + this.getNRadioGroups();
    result = result * PRIME + this.getNKeyAliases();
    result = result * PRIME + this.getChangedGroupNames();
    result = result * PRIME + this.getChangedVirtualMods();
    result = result * PRIME + this.getFirstKey();
    result = result * PRIME + this.getNKeys();
    result = result * PRIME + this.getChangedIndicators();
    return result;
  }

  @java.lang.Override
  @java.lang.SuppressWarnings("all")
  public java.lang.String toString() {
    return "NamesNotifyEvent(firstEventOffset=" + this.getFirstEventOffset() + ", sentEvent=" + this.isSentEvent() + ", xkbType=" + this.getXkbType() + ", sequenceNumber=" + this.getSequenceNumber() + ", time=" + this.getTime() + ", deviceID=" + this.getDeviceID() + ", changed=" + this.getChanged() + ", firstType=" + this.getFirstType() + ", nTypes=" + this.getNTypes() + ", firstLevelName=" + this.getFirstLevelName() + ", nLevelNames=" + this.getNLevelNames() + ", nRadioGroups=" + this.getNRadioGroups() + ", nKeyAliases=" + this.getNKeyAliases() + ", changedGroupNames=" + this.getChangedGroupNames() + ", changedVirtualMods=" + this.getChangedVirtualMods() + ", firstKey=" + this.getFirstKey() + ", nKeys=" + this.getNKeys() + ", changedIndicators=" + this.getChangedIndicators() + ")";
  }
}
