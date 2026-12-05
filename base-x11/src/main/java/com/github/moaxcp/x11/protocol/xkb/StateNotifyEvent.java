package com.github.moaxcp.x11.protocol.xkb;

import com.github.moaxcp.x11.protocol.X11Input;
import com.github.moaxcp.x11.protocol.X11Output;
import com.github.moaxcp.x11.protocol.XEvent;
import com.github.moaxcp.x11.protocol.xproto.KeyButMask;
import com.github.moaxcp.x11.protocol.xproto.ModMask;
import java.io.IOException;

public final class StateNotifyEvent implements XEvent {
  public static final String PLUGIN_NAME = "xkb";
  public static final byte NUMBER = 2;
  private final byte firstEventOffset;
  private final boolean sentEvent;
  private final byte xkbType;
  private final short sequenceNumber;
  private final int time;
  private final byte deviceID;
  private final byte mods;
  private final byte baseMods;
  private final byte latchedMods;
  private final byte lockedMods;
  private final byte group;
  private final short baseGroup;
  private final short latchedGroup;
  private final byte lockedGroup;
  private final byte compatState;
  private final byte grabMods;
  private final byte compatGrabMods;
  private final byte lookupMods;
  private final byte compatLoockupMods;
  private final short ptrBtnState;
  private final short changed;
  private final byte keycode;
  private final byte eventType;
  private final byte requestMajor;
  private final byte requestMinor;

  @Override
  public byte getResponseCode() {
    return (byte) (firstEventOffset + NUMBER);
  }

  @Override
  public byte getNumber() {
    return NUMBER;
  }

  /**
   * 读取状态Notify事件
   *
   * @param firstEventOffset first事件偏移量
   * @param sentEvent sent事件
   * @param in in
   * @return 处理结果
   * @throws IOException 异常
   */
  public static StateNotifyEvent readStateNotifyEvent(byte firstEventOffset, boolean sentEvent, X11Input in) throws IOException {
    StateNotifyEvent.StateNotifyEventBuilder javaBuilder = StateNotifyEvent.builder();
    byte xkbType = in.readCard8();
    short sequenceNumber = in.readCard16();
    int time = in.readCard32();
    byte deviceID = in.readCard8();
    byte mods = in.readCard8();
    byte baseMods = in.readCard8();
    byte latchedMods = in.readCard8();
    byte lockedMods = in.readCard8();
    byte group = in.readCard8();
    short baseGroup = in.readInt16();
    short latchedGroup = in.readInt16();
    byte lockedGroup = in.readCard8();
    byte compatState = in.readCard8();
    byte grabMods = in.readCard8();
    byte compatGrabMods = in.readCard8();
    byte lookupMods = in.readCard8();
    byte compatLoockupMods = in.readCard8();
    short ptrBtnState = in.readCard16();
    short changed = in.readCard16();
    byte keycode = in.readCard8();
    byte eventType = in.readCard8();
    byte requestMajor = in.readCard8();
    byte requestMinor = in.readCard8();
    javaBuilder.xkbType(xkbType);
    javaBuilder.sequenceNumber(sequenceNumber);
    javaBuilder.time(time);
    javaBuilder.deviceID(deviceID);
    javaBuilder.mods(mods);
    javaBuilder.baseMods(baseMods);
    javaBuilder.latchedMods(latchedMods);
    javaBuilder.lockedMods(lockedMods);
    javaBuilder.group(group);
    javaBuilder.baseGroup(baseGroup);
    javaBuilder.latchedGroup(latchedGroup);
    javaBuilder.lockedGroup(lockedGroup);
    javaBuilder.compatState(compatState);
    javaBuilder.grabMods(grabMods);
    javaBuilder.compatGrabMods(compatGrabMods);
    javaBuilder.lookupMods(lookupMods);
    javaBuilder.compatLoockupMods(compatLoockupMods);
    javaBuilder.ptrBtnState(ptrBtnState);
    javaBuilder.changed(changed);
    javaBuilder.keycode(keycode);
    javaBuilder.eventType(eventType);
    javaBuilder.requestMajor(requestMajor);
    javaBuilder.requestMinor(requestMinor);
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
    out.writeCard8(mods);
    out.writeCard8(baseMods);
    out.writeCard8(latchedMods);
    out.writeCard8(lockedMods);
    out.writeCard8(group);
    out.writeInt16(baseGroup);
    out.writeInt16(latchedGroup);
    out.writeCard8(lockedGroup);
    out.writeCard8(compatState);
    out.writeCard8(grabMods);
    out.writeCard8(compatGrabMods);
    out.writeCard8(lookupMods);
    out.writeCard8(compatLoockupMods);
    out.writeCard16(ptrBtnState);
    out.writeCard16(changed);
    out.writeCard8(keycode);
    out.writeCard8(eventType);
    out.writeCard8(requestMajor);
    out.writeCard8(requestMinor);
  }

  /**
   * 判断是否为ModsEnabled
   *
   * @param maskEnums maskEnums
   * @return 是否满足条件
   */
  public boolean isModsEnabled(ModMask... maskEnums) {
    if (maskEnums == null) {
      throw new java.lang.NullPointerException("maskEnums is marked non-null but is null");
    }
    for (ModMask m : maskEnums) {
      if (!m.isEnabled(mods)) {
        return false;
      }
    }
    return true;
  }

  /**
   * 判断是否为BaseModsEnabled
   *
   * @param maskEnums maskEnums
   * @return 是否满足条件
   */
  public boolean isBaseModsEnabled(ModMask... maskEnums) {
    if (maskEnums == null) {
      throw new java.lang.NullPointerException("maskEnums is marked non-null but is null");
    }
    for (ModMask m : maskEnums) {
      if (!m.isEnabled(baseMods)) {
        return false;
      }
    }
    return true;
  }

  /**
   * 判断是否为LatchedModsEnabled
   *
   * @param maskEnums maskEnums
   * @return 是否满足条件
   */
  public boolean isLatchedModsEnabled(ModMask... maskEnums) {
    if (maskEnums == null) {
      throw new java.lang.NullPointerException("maskEnums is marked non-null but is null");
    }
    for (ModMask m : maskEnums) {
      if (!m.isEnabled(latchedMods)) {
        return false;
      }
    }
    return true;
  }

  /**
   * 判断是否为LockedModsEnabled
   *
   * @param maskEnums maskEnums
   * @return 是否满足条件
   */
  public boolean isLockedModsEnabled(ModMask... maskEnums) {
    if (maskEnums == null) {
      throw new java.lang.NullPointerException("maskEnums is marked non-null but is null");
    }
    for (ModMask m : maskEnums) {
      if (!m.isEnabled(lockedMods)) {
        return false;
      }
    }
    return true;
  }

  /**
   * 判断是否为Compat状态Enabled
   *
   * @param maskEnums maskEnums
   * @return 是否满足条件
   */
  public boolean isCompatStateEnabled(ModMask... maskEnums) {
    if (maskEnums == null) {
      throw new java.lang.NullPointerException("maskEnums is marked non-null but is null");
    }
    for (ModMask m : maskEnums) {
      if (!m.isEnabled(compatState)) {
        return false;
      }
    }
    return true;
  }

  /**
   * 判断是否为GrabModsEnabled
   *
   * @param maskEnums maskEnums
   * @return 是否满足条件
   */
  public boolean isGrabModsEnabled(ModMask... maskEnums) {
    if (maskEnums == null) {
      throw new java.lang.NullPointerException("maskEnums is marked non-null but is null");
    }
    for (ModMask m : maskEnums) {
      if (!m.isEnabled(grabMods)) {
        return false;
      }
    }
    return true;
  }

  /**
   * 判断是否为CompatGrabModsEnabled
   *
   * @param maskEnums maskEnums
   * @return 是否满足条件
   */
  public boolean isCompatGrabModsEnabled(ModMask... maskEnums) {
    if (maskEnums == null) {
      throw new java.lang.NullPointerException("maskEnums is marked non-null but is null");
    }
    for (ModMask m : maskEnums) {
      if (!m.isEnabled(compatGrabMods)) {
        return false;
      }
    }
    return true;
  }

  /**
   * 判断是否为LookupModsEnabled
   *
   * @param maskEnums maskEnums
   * @return 是否满足条件
   */
  public boolean isLookupModsEnabled(ModMask... maskEnums) {
    if (maskEnums == null) {
      throw new java.lang.NullPointerException("maskEnums is marked non-null but is null");
    }
    for (ModMask m : maskEnums) {
      if (!m.isEnabled(lookupMods)) {
        return false;
      }
    }
    return true;
  }

  /**
   * 判断是否为CompatLoockupModsEnabled
   *
   * @param maskEnums maskEnums
   * @return 是否满足条件
   */
  public boolean isCompatLoockupModsEnabled(ModMask... maskEnums) {
    if (maskEnums == null) {
      throw new java.lang.NullPointerException("maskEnums is marked non-null but is null");
    }
    for (ModMask m : maskEnums) {
      if (!m.isEnabled(compatLoockupMods)) {
        return false;
      }
    }
    return true;
  }

  /**
   * 判断是否为PtrBtn状态Enabled
   *
   * @param maskEnums maskEnums
   * @return 是否满足条件
   */
  public boolean isPtrBtnStateEnabled(KeyButMask... maskEnums) {
    if (maskEnums == null) {
      throw new java.lang.NullPointerException("maskEnums is marked non-null but is null");
    }
    for (KeyButMask m : maskEnums) {
      if (!m.isEnabled(ptrBtnState)) {
        return false;
      }
    }
    return true;
  }

  /**
   * 判断是否为ChangedEnabled
   *
   * @param maskEnums maskEnums
   * @return 是否满足条件
   */
  public boolean isChangedEnabled(StatePart... maskEnums) {
    if (maskEnums == null) {
      throw new java.lang.NullPointerException("maskEnums is marked non-null but is null");
    }
    for (StatePart m : maskEnums) {
      if (!m.isEnabled(changed)) {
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


  public static class StateNotifyEventBuilder {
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
    private byte mods;
    @java.lang.SuppressWarnings("all")
    private byte baseMods;
    @java.lang.SuppressWarnings("all")
    private byte latchedMods;
    @java.lang.SuppressWarnings("all")
    private byte lockedMods;
    @java.lang.SuppressWarnings("all")
    private byte group;
    @java.lang.SuppressWarnings("all")
    private short baseGroup;
    @java.lang.SuppressWarnings("all")
    private short latchedGroup;
    @java.lang.SuppressWarnings("all")
    private byte lockedGroup;
    @java.lang.SuppressWarnings("all")
    private byte compatState;
    @java.lang.SuppressWarnings("all")
    private byte grabMods;
    @java.lang.SuppressWarnings("all")
    private byte compatGrabMods;
    @java.lang.SuppressWarnings("all")
    private byte lookupMods;
    @java.lang.SuppressWarnings("all")
    private byte compatLoockupMods;
    @java.lang.SuppressWarnings("all")
    private short ptrBtnState;
    @java.lang.SuppressWarnings("all")
    private short changed;
    @java.lang.SuppressWarnings("all")
    private byte keycode;
    @java.lang.SuppressWarnings("all")
    private byte eventType;
    @java.lang.SuppressWarnings("all")
    private byte requestMajor;
    @java.lang.SuppressWarnings("all")
    private byte requestMinor;

    /**
     * 判断是否为ModsEnabled
     *
     * @param maskEnums maskEnums
     * @return 是否满足条件
     */
    public boolean isModsEnabled(ModMask... maskEnums) {
      if (maskEnums == null) {
        throw new java.lang.NullPointerException("maskEnums is marked non-null but is null");
      }
      for (ModMask m : maskEnums) {
        if (!m.isEnabled(mods)) {
          return false;
        }
      }
      return true;
    }

    /**
     * 获取modsEnable
     *
     * @param maskEnums maskEnums
     * @return 处理结果
     */
    public StateNotifyEvent.StateNotifyEventBuilder modsEnable(ModMask... maskEnums) {
      for (ModMask m : maskEnums) {
        mods((byte) m.enableFor(mods));
      }
      return this;
    }

    /**
     * 获取modsDisable
     *
     * @param maskEnums maskEnums
     * @return 处理结果
     */
    public StateNotifyEvent.StateNotifyEventBuilder modsDisable(ModMask... maskEnums) {
      for (ModMask m : maskEnums) {
        mods((byte) m.disableFor(mods));
      }
      return this;
    }

    /**
     * 判断是否为BaseModsEnabled
     *
     * @param maskEnums maskEnums
     * @return 是否满足条件
     */
    public boolean isBaseModsEnabled(ModMask... maskEnums) {
      if (maskEnums == null) {
        throw new java.lang.NullPointerException("maskEnums is marked non-null but is null");
      }
      for (ModMask m : maskEnums) {
        if (!m.isEnabled(baseMods)) {
          return false;
        }
      }
      return true;
    }

    /**
     * 获取baseModsEnable
     *
     * @param maskEnums maskEnums
     * @return 处理结果
     */
    public StateNotifyEvent.StateNotifyEventBuilder baseModsEnable(ModMask... maskEnums) {
      for (ModMask m : maskEnums) {
        baseMods((byte) m.enableFor(baseMods));
      }
      return this;
    }

    /**
     * 获取baseModsDisable
     *
     * @param maskEnums maskEnums
     * @return 处理结果
     */
    public StateNotifyEvent.StateNotifyEventBuilder baseModsDisable(ModMask... maskEnums) {
      for (ModMask m : maskEnums) {
        baseMods((byte) m.disableFor(baseMods));
      }
      return this;
    }

    /**
     * 判断是否为LatchedModsEnabled
     *
     * @param maskEnums maskEnums
     * @return 是否满足条件
     */
    public boolean isLatchedModsEnabled(ModMask... maskEnums) {
      if (maskEnums == null) {
        throw new java.lang.NullPointerException("maskEnums is marked non-null but is null");
      }
      for (ModMask m : maskEnums) {
        if (!m.isEnabled(latchedMods)) {
          return false;
        }
      }
      return true;
    }

    /**
     * 获取latchedModsEnable
     *
     * @param maskEnums maskEnums
     * @return 处理结果
     */
    public StateNotifyEvent.StateNotifyEventBuilder latchedModsEnable(ModMask... maskEnums) {
      for (ModMask m : maskEnums) {
        latchedMods((byte) m.enableFor(latchedMods));
      }
      return this;
    }

    /**
     * 获取latchedModsDisable
     *
     * @param maskEnums maskEnums
     * @return 处理结果
     */
    public StateNotifyEvent.StateNotifyEventBuilder latchedModsDisable(ModMask... maskEnums) {
      for (ModMask m : maskEnums) {
        latchedMods((byte) m.disableFor(latchedMods));
      }
      return this;
    }

    /**
     * 判断是否为LockedModsEnabled
     *
     * @param maskEnums maskEnums
     * @return 是否满足条件
     */
    public boolean isLockedModsEnabled(ModMask... maskEnums) {
      if (maskEnums == null) {
        throw new java.lang.NullPointerException("maskEnums is marked non-null but is null");
      }
      for (ModMask m : maskEnums) {
        if (!m.isEnabled(lockedMods)) {
          return false;
        }
      }
      return true;
    }

    /**
     * 获取lockedModsEnable
     *
     * @param maskEnums maskEnums
     * @return 处理结果
     */
    public StateNotifyEvent.StateNotifyEventBuilder lockedModsEnable(ModMask... maskEnums) {
      for (ModMask m : maskEnums) {
        lockedMods((byte) m.enableFor(lockedMods));
      }
      return this;
    }

    /**
     * 获取lockedModsDisable
     *
     * @param maskEnums maskEnums
     * @return 处理结果
     */
    public StateNotifyEvent.StateNotifyEventBuilder lockedModsDisable(ModMask... maskEnums) {
      for (ModMask m : maskEnums) {
        lockedMods((byte) m.disableFor(lockedMods));
      }
      return this;
    }

    /**
     * 获取组
     *
     * @param group 组
     * @return 处理结果
     */
    public StateNotifyEvent.StateNotifyEventBuilder group(Group group) {
      this.group = (byte) group.getValue();
      return this;
    }

    /**
     * 获取组
     *
     * @param group 组
     * @return 处理结果
     */
    public StateNotifyEvent.StateNotifyEventBuilder group(byte group) {
      this.group = group;
      return this;
    }

    /**
     * 获取locked组
     *
     * @param lockedGroup locked组
     * @return 处理结果
     */
    public StateNotifyEvent.StateNotifyEventBuilder lockedGroup(Group lockedGroup) {
      this.lockedGroup = (byte) lockedGroup.getValue();
      return this;
    }

    /**
     * 获取locked组
     *
     * @param lockedGroup locked组
     * @return 处理结果
     */
    public StateNotifyEvent.StateNotifyEventBuilder lockedGroup(byte lockedGroup) {
      this.lockedGroup = lockedGroup;
      return this;
    }

    /**
     * 判断是否为Compat状态Enabled
     *
     * @param maskEnums maskEnums
     * @return 是否满足条件
     */
    public boolean isCompatStateEnabled(ModMask... maskEnums) {
      if (maskEnums == null) {
        throw new java.lang.NullPointerException("maskEnums is marked non-null but is null");
      }
      for (ModMask m : maskEnums) {
        if (!m.isEnabled(compatState)) {
          return false;
        }
      }
      return true;
    }

    /**
     * 获取compat状态Enable
     *
     * @param maskEnums maskEnums
     * @return 处理结果
     */
    public StateNotifyEvent.StateNotifyEventBuilder compatStateEnable(ModMask... maskEnums) {
      for (ModMask m : maskEnums) {
        compatState((byte) m.enableFor(compatState));
      }
      return this;
    }

    /**
     * 获取compat状态Disable
     *
     * @param maskEnums maskEnums
     * @return 处理结果
     */
    public StateNotifyEvent.StateNotifyEventBuilder compatStateDisable(ModMask... maskEnums) {
      for (ModMask m : maskEnums) {
        compatState((byte) m.disableFor(compatState));
      }
      return this;
    }

    /**
     * 判断是否为GrabModsEnabled
     *
     * @param maskEnums maskEnums
     * @return 是否满足条件
     */
    public boolean isGrabModsEnabled(ModMask... maskEnums) {
      if (maskEnums == null) {
        throw new java.lang.NullPointerException("maskEnums is marked non-null but is null");
      }
      for (ModMask m : maskEnums) {
        if (!m.isEnabled(grabMods)) {
          return false;
        }
      }
      return true;
    }

    /**
     * 获取grabModsEnable
     *
     * @param maskEnums maskEnums
     * @return 处理结果
     */
    public StateNotifyEvent.StateNotifyEventBuilder grabModsEnable(ModMask... maskEnums) {
      for (ModMask m : maskEnums) {
        grabMods((byte) m.enableFor(grabMods));
      }
      return this;
    }

    /**
     * 获取grabModsDisable
     *
     * @param maskEnums maskEnums
     * @return 处理结果
     */
    public StateNotifyEvent.StateNotifyEventBuilder grabModsDisable(ModMask... maskEnums) {
      for (ModMask m : maskEnums) {
        grabMods((byte) m.disableFor(grabMods));
      }
      return this;
    }

    /**
     * 判断是否为CompatGrabModsEnabled
     *
     * @param maskEnums maskEnums
     * @return 是否满足条件
     */
    public boolean isCompatGrabModsEnabled(ModMask... maskEnums) {
      if (maskEnums == null) {
        throw new java.lang.NullPointerException("maskEnums is marked non-null but is null");
      }
      for (ModMask m : maskEnums) {
        if (!m.isEnabled(compatGrabMods)) {
          return false;
        }
      }
      return true;
    }

    /**
     * 获取compatGrabModsEnable
     *
     * @param maskEnums maskEnums
     * @return 处理结果
     */
    public StateNotifyEvent.StateNotifyEventBuilder compatGrabModsEnable(ModMask... maskEnums) {
      for (ModMask m : maskEnums) {
        compatGrabMods((byte) m.enableFor(compatGrabMods));
      }
      return this;
    }

    /**
     * 获取compatGrabModsDisable
     *
     * @param maskEnums maskEnums
     * @return 处理结果
     */
    public StateNotifyEvent.StateNotifyEventBuilder compatGrabModsDisable(ModMask... maskEnums) {
      for (ModMask m : maskEnums) {
        compatGrabMods((byte) m.disableFor(compatGrabMods));
      }
      return this;
    }

    /**
     * 判断是否为LookupModsEnabled
     *
     * @param maskEnums maskEnums
     * @return 是否满足条件
     */
    public boolean isLookupModsEnabled(ModMask... maskEnums) {
      if (maskEnums == null) {
        throw new java.lang.NullPointerException("maskEnums is marked non-null but is null");
      }
      for (ModMask m : maskEnums) {
        if (!m.isEnabled(lookupMods)) {
          return false;
        }
      }
      return true;
    }

    /**
     * 获取lookupModsEnable
     *
     * @param maskEnums maskEnums
     * @return 处理结果
     */
    public StateNotifyEvent.StateNotifyEventBuilder lookupModsEnable(ModMask... maskEnums) {
      for (ModMask m : maskEnums) {
        lookupMods((byte) m.enableFor(lookupMods));
      }
      return this;
    }

    /**
     * 获取lookupModsDisable
     *
     * @param maskEnums maskEnums
     * @return 处理结果
     */
    public StateNotifyEvent.StateNotifyEventBuilder lookupModsDisable(ModMask... maskEnums) {
      for (ModMask m : maskEnums) {
        lookupMods((byte) m.disableFor(lookupMods));
      }
      return this;
    }

    /**
     * 判断是否为CompatLoockupModsEnabled
     *
     * @param maskEnums maskEnums
     * @return 是否满足条件
     */
    public boolean isCompatLoockupModsEnabled(ModMask... maskEnums) {
      if (maskEnums == null) {
        throw new java.lang.NullPointerException("maskEnums is marked non-null but is null");
      }
      for (ModMask m : maskEnums) {
        if (!m.isEnabled(compatLoockupMods)) {
          return false;
        }
      }
      return true;
    }

    /**
     * 获取compatLoockupModsEnable
     *
     * @param maskEnums maskEnums
     * @return 处理结果
     */
    public StateNotifyEvent.StateNotifyEventBuilder compatLoockupModsEnable(ModMask... maskEnums) {
      for (ModMask m : maskEnums) {
        compatLoockupMods((byte) m.enableFor(compatLoockupMods));
      }
      return this;
    }

    /**
     * 获取compatLoockupModsDisable
     *
     * @param maskEnums maskEnums
     * @return 处理结果
     */
    public StateNotifyEvent.StateNotifyEventBuilder compatLoockupModsDisable(ModMask... maskEnums) {
      for (ModMask m : maskEnums) {
        compatLoockupMods((byte) m.disableFor(compatLoockupMods));
      }
      return this;
    }

    /**
     * 判断是否为PtrBtn状态Enabled
     *
     * @param maskEnums maskEnums
     * @return 是否满足条件
     */
    public boolean isPtrBtnStateEnabled(KeyButMask... maskEnums) {
      if (maskEnums == null) {
        throw new java.lang.NullPointerException("maskEnums is marked non-null but is null");
      }
      for (KeyButMask m : maskEnums) {
        if (!m.isEnabled(ptrBtnState)) {
          return false;
        }
      }
      return true;
    }

    /**
     * 获取ptrBtn状态Enable
     *
     * @param maskEnums maskEnums
     * @return 处理结果
     */
    public StateNotifyEvent.StateNotifyEventBuilder ptrBtnStateEnable(KeyButMask... maskEnums) {
      for (KeyButMask m : maskEnums) {
        ptrBtnState((short) m.enableFor(ptrBtnState));
      }
      return this;
    }

    /**
     * 获取ptrBtn状态Disable
     *
     * @param maskEnums maskEnums
     * @return 处理结果
     */
    public StateNotifyEvent.StateNotifyEventBuilder ptrBtnStateDisable(KeyButMask... maskEnums) {
      for (KeyButMask m : maskEnums) {
        ptrBtnState((short) m.disableFor(ptrBtnState));
      }
      return this;
    }

    /**
     * 判断是否为ChangedEnabled
     *
     * @param maskEnums maskEnums
     * @return 是否满足条件
     */
    public boolean isChangedEnabled(StatePart... maskEnums) {
      if (maskEnums == null) {
        throw new java.lang.NullPointerException("maskEnums is marked non-null but is null");
      }
      for (StatePart m : maskEnums) {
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
    public StateNotifyEvent.StateNotifyEventBuilder changedEnable(StatePart... maskEnums) {
      for (StatePart m : maskEnums) {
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
    public StateNotifyEvent.StateNotifyEventBuilder changedDisable(StatePart... maskEnums) {
      for (StatePart m : maskEnums) {
        changed((short) m.disableFor(changed));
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
     * 构造StateNotifyEventBuilder实例
     */
    @java.lang.SuppressWarnings("all")
    StateNotifyEventBuilder() {
    }

    /**
     *
     * @param firstEventOffset first事件偏移量
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public StateNotifyEvent.StateNotifyEventBuilder firstEventOffset(final byte firstEventOffset) {
      this.firstEventOffset = firstEventOffset;
      return this;
    }

    /**
     *
     * @param sentEvent sent事件
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public StateNotifyEvent.StateNotifyEventBuilder sentEvent(final boolean sentEvent) {
      this.sentEvent = sentEvent;
      return this;
    }

    /**
     *
     * @param xkbType xkb类型
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public StateNotifyEvent.StateNotifyEventBuilder xkbType(final byte xkbType) {
      this.xkbType = xkbType;
      return this;
    }

    /**
     *
     * @param sequenceNumber sequence数值
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public StateNotifyEvent.StateNotifyEventBuilder sequenceNumber(final short sequenceNumber) {
      this.sequenceNumber = sequenceNumber;
      return this;
    }

    /**
     *
     * @param time 时间
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public StateNotifyEvent.StateNotifyEventBuilder time(final int time) {
      this.time = time;
      return this;
    }

    /**
     *
     * @param deviceID device标识
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public StateNotifyEvent.StateNotifyEventBuilder deviceID(final byte deviceID) {
      this.deviceID = deviceID;
      return this;
    }

    /**
     *
     * @param mods 参数
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public StateNotifyEvent.StateNotifyEventBuilder mods(final byte mods) {
      this.mods = mods;
      return this;
    }

    /**
     *
     * @param baseMods baseMods
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public StateNotifyEvent.StateNotifyEventBuilder baseMods(final byte baseMods) {
      this.baseMods = baseMods;
      return this;
    }

    /**
     *
     * @param latchedMods latchedMods
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public StateNotifyEvent.StateNotifyEventBuilder latchedMods(final byte latchedMods) {
      this.latchedMods = latchedMods;
      return this;
    }

    /**
     *
     * @param lockedMods lockedMods
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public StateNotifyEvent.StateNotifyEventBuilder lockedMods(final byte lockedMods) {
      this.lockedMods = lockedMods;
      return this;
    }

    /**
     *
     * @param baseGroup base组
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public StateNotifyEvent.StateNotifyEventBuilder baseGroup(final short baseGroup) {
      this.baseGroup = baseGroup;
      return this;
    }

    /**
     *
     * @param latchedGroup latched组
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public StateNotifyEvent.StateNotifyEventBuilder latchedGroup(final short latchedGroup) {
      this.latchedGroup = latchedGroup;
      return this;
    }

    /**
     *
     * @param compatState compat状态
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public StateNotifyEvent.StateNotifyEventBuilder compatState(final byte compatState) {
      this.compatState = compatState;
      return this;
    }

    /**
     *
     * @param grabMods grabMods
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public StateNotifyEvent.StateNotifyEventBuilder grabMods(final byte grabMods) {
      this.grabMods = grabMods;
      return this;
    }

    /**
     *
     * @param compatGrabMods compatGrabMods
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public StateNotifyEvent.StateNotifyEventBuilder compatGrabMods(final byte compatGrabMods) {
      this.compatGrabMods = compatGrabMods;
      return this;
    }

    /**
     *
     * @param lookupMods lookupMods
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public StateNotifyEvent.StateNotifyEventBuilder lookupMods(final byte lookupMods) {
      this.lookupMods = lookupMods;
      return this;
    }

    /**
     *
     * @param compatLoockupMods compatLoockupMods
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public StateNotifyEvent.StateNotifyEventBuilder compatLoockupMods(final byte compatLoockupMods) {
      this.compatLoockupMods = compatLoockupMods;
      return this;
    }

    /**
     *
     * @param ptrBtnState ptrBtn状态
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public StateNotifyEvent.StateNotifyEventBuilder ptrBtnState(final short ptrBtnState) {
      this.ptrBtnState = ptrBtnState;
      return this;
    }

    /**
     *
     * @param changed 参数
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public StateNotifyEvent.StateNotifyEventBuilder changed(final short changed) {
      this.changed = changed;
      return this;
    }

    /**
     *
     * @param keycode 参数
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public StateNotifyEvent.StateNotifyEventBuilder keycode(final byte keycode) {
      this.keycode = keycode;
      return this;
    }

    /**
     *
     * @param eventType 事件类型
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public StateNotifyEvent.StateNotifyEventBuilder eventType(final byte eventType) {
      this.eventType = eventType;
      return this;
    }

    /**
     *
     * @param requestMajor 请求Major
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public StateNotifyEvent.StateNotifyEventBuilder requestMajor(final byte requestMajor) {
      this.requestMajor = requestMajor;
      return this;
    }

    /**
     *
     * @param requestMinor 请求Minor
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public StateNotifyEvent.StateNotifyEventBuilder requestMinor(final byte requestMinor) {
      this.requestMinor = requestMinor;
      return this;
    }

    /**
     * 构建
     *
     * @return 处理结果
     */
    @java.lang.SuppressWarnings("all")
    public StateNotifyEvent build() {
      return new StateNotifyEvent(this.firstEventOffset, this.sentEvent, this.xkbType, this.sequenceNumber, this.time, this.deviceID, this.mods, this.baseMods, this.latchedMods, this.lockedMods, this.group, this.baseGroup, this.latchedGroup, this.lockedGroup, this.compatState, this.grabMods, this.compatGrabMods, this.lookupMods, this.compatLoockupMods, this.ptrBtnState, this.changed, this.keycode, this.eventType, this.requestMajor, this.requestMinor);
    }

    @java.lang.Override
    @java.lang.SuppressWarnings("all")
    public java.lang.String toString() {
      return "StateNotifyEvent.StateNotifyEventBuilder(firstEventOffset=" + this.firstEventOffset + ", sentEvent=" + this.sentEvent + ", xkbType=" + this.xkbType + ", sequenceNumber=" + this.sequenceNumber + ", time=" + this.time + ", deviceID=" + this.deviceID + ", mods=" + this.mods + ", baseMods=" + this.baseMods + ", latchedMods=" + this.latchedMods + ", lockedMods=" + this.lockedMods + ", group=" + this.group + ", baseGroup=" + this.baseGroup + ", latchedGroup=" + this.latchedGroup + ", lockedGroup=" + this.lockedGroup + ", compatState=" + this.compatState + ", grabMods=" + this.grabMods + ", compatGrabMods=" + this.compatGrabMods + ", lookupMods=" + this.lookupMods + ", compatLoockupMods=" + this.compatLoockupMods + ", ptrBtnState=" + this.ptrBtnState + ", changed=" + this.changed + ", keycode=" + this.keycode + ", eventType=" + this.eventType + ", requestMajor=" + this.requestMajor + ", requestMinor=" + this.requestMinor + ")";
    }
  }

  /**
   * 构造StateNotifyEvent实例
   *
   * @param firstEventOffset first事件偏移量
   * @param sentEvent sent事件
   * @param xkbType xkb类型
   * @param sequenceNumber sequence数值
   * @param time 时间
   * @param deviceID device标识
   * @param mods mods
   * @param baseMods baseMods
   * @param latchedMods latchedMods
   * @param lockedMods lockedMods
   * @param group 组
   * @param baseGroup base组
   * @param latchedGroup latched组
   * @param lockedGroup locked组
   * @param compatState compat状态
   * @param grabMods grabMods
   * @param compatGrabMods compatGrabMods
   * @param lookupMods lookupMods
   * @param compatLoockupMods compatLoockupMods
   * @param ptrBtnState ptrBtn状态
   * @param changed changed
   * @param keycode keycode
   * @param eventType 事件类型
   * @param requestMajor 请求Major
   * @param requestMinor 请求Minor
   */
  @java.lang.SuppressWarnings("all")
  StateNotifyEvent(final byte firstEventOffset, final boolean sentEvent, final byte xkbType, final short sequenceNumber, final int time, final byte deviceID, final byte mods, final byte baseMods, final byte latchedMods, final byte lockedMods, final byte group, final short baseGroup, final short latchedGroup, final byte lockedGroup, final byte compatState, final byte grabMods, final byte compatGrabMods, final byte lookupMods, final byte compatLoockupMods, final short ptrBtnState, final short changed, final byte keycode, final byte eventType, final byte requestMajor, final byte requestMinor) {
    this.firstEventOffset = firstEventOffset;
    this.sentEvent = sentEvent;
    this.xkbType = xkbType;
    this.sequenceNumber = sequenceNumber;
    this.time = time;
    this.deviceID = deviceID;
    this.mods = mods;
    this.baseMods = baseMods;
    this.latchedMods = latchedMods;
    this.lockedMods = lockedMods;
    this.group = group;
    this.baseGroup = baseGroup;
    this.latchedGroup = latchedGroup;
    this.lockedGroup = lockedGroup;
    this.compatState = compatState;
    this.grabMods = grabMods;
    this.compatGrabMods = compatGrabMods;
    this.lookupMods = lookupMods;
    this.compatLoockupMods = compatLoockupMods;
    this.ptrBtnState = ptrBtnState;
    this.changed = changed;
    this.keycode = keycode;
    this.eventType = eventType;
    this.requestMajor = requestMajor;
    this.requestMinor = requestMinor;
  }

  /**
   * 获取构建器
   *
   * @return 处理结果
   */
  @java.lang.SuppressWarnings("all")
  public static StateNotifyEvent.StateNotifyEventBuilder builder() {
    return new StateNotifyEvent.StateNotifyEventBuilder();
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
   * 获取Mods
   *
   * @return 获取到的Mods
   */
  @java.lang.SuppressWarnings("all")
  public byte getMods() {
    return this.mods;
  }

  /**
   * 获取BaseMods
   *
   * @return 获取到的BaseMods
   */
  @java.lang.SuppressWarnings("all")
  public byte getBaseMods() {
    return this.baseMods;
  }

  /**
   * 获取LatchedMods
   *
   * @return 获取到的LatchedMods
   */
  @java.lang.SuppressWarnings("all")
  public byte getLatchedMods() {
    return this.latchedMods;
  }

  /**
   * 获取LockedMods
   *
   * @return 获取到的LockedMods
   */
  @java.lang.SuppressWarnings("all")
  public byte getLockedMods() {
    return this.lockedMods;
  }

  /**
   * 获取组
   *
   * @return 获取到的组
   */
  @java.lang.SuppressWarnings("all")
  public byte getGroup() {
    return this.group;
  }

  /**
   * 获取Base组
   *
   * @return 获取到的Base组
   */
  @java.lang.SuppressWarnings("all")
  public short getBaseGroup() {
    return this.baseGroup;
  }

  /**
   * 获取Latched组
   *
   * @return 获取到的Latched组
   */
  @java.lang.SuppressWarnings("all")
  public short getLatchedGroup() {
    return this.latchedGroup;
  }

  /**
   * 获取Locked组
   *
   * @return 获取到的Locked组
   */
  @java.lang.SuppressWarnings("all")
  public byte getLockedGroup() {
    return this.lockedGroup;
  }

  /**
   * 获取Compat状态
   *
   * @return 获取到的Compat状态
   */
  @java.lang.SuppressWarnings("all")
  public byte getCompatState() {
    return this.compatState;
  }

  /**
   * 获取GrabMods
   *
   * @return 获取到的GrabMods
   */
  @java.lang.SuppressWarnings("all")
  public byte getGrabMods() {
    return this.grabMods;
  }

  /**
   * 获取CompatGrabMods
   *
   * @return 获取到的CompatGrabMods
   */
  @java.lang.SuppressWarnings("all")
  public byte getCompatGrabMods() {
    return this.compatGrabMods;
  }

  /**
   * 获取LookupMods
   *
   * @return 获取到的LookupMods
   */
  @java.lang.SuppressWarnings("all")
  public byte getLookupMods() {
    return this.lookupMods;
  }

  /**
   * 获取CompatLoockupMods
   *
   * @return 获取到的CompatLoockupMods
   */
  @java.lang.SuppressWarnings("all")
  public byte getCompatLoockupMods() {
    return this.compatLoockupMods;
  }

  /**
   * 获取PtrBtn状态
   *
   * @return 获取到的PtrBtn状态
   */
  @java.lang.SuppressWarnings("all")
  public short getPtrBtnState() {
    return this.ptrBtnState;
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
   * 获取Keycode
   *
   * @return 获取到的Keycode
   */
  @java.lang.SuppressWarnings("all")
  public byte getKeycode() {
    return this.keycode;
  }

  /**
   * 获取事件类型
   *
   * @return 获取到的事件类型
   */
  @java.lang.SuppressWarnings("all")
  public byte getEventType() {
    return this.eventType;
  }

  /**
   * 获取请求Major
   *
   * @return 获取到的请求Major
   */
  @java.lang.SuppressWarnings("all")
  public byte getRequestMajor() {
    return this.requestMajor;
  }

  /**
   * 获取请求Minor
   *
   * @return 获取到的请求Minor
   */
  @java.lang.SuppressWarnings("all")
  public byte getRequestMinor() {
    return this.requestMinor;
  }

  @java.lang.Override
  @java.lang.SuppressWarnings("all")
  public boolean equals(final java.lang.Object o) {
    if (o == this) return true;
    if (!(o instanceof StateNotifyEvent)) return false;
    final StateNotifyEvent other = (StateNotifyEvent) o;
    if (this.getFirstEventOffset() != other.getFirstEventOffset()) return false;
    if (this.isSentEvent() != other.isSentEvent()) return false;
    if (this.getXkbType() != other.getXkbType()) return false;
    if (this.getSequenceNumber() != other.getSequenceNumber()) return false;
    if (this.getTime() != other.getTime()) return false;
    if (this.getDeviceID() != other.getDeviceID()) return false;
    if (this.getMods() != other.getMods()) return false;
    if (this.getBaseMods() != other.getBaseMods()) return false;
    if (this.getLatchedMods() != other.getLatchedMods()) return false;
    if (this.getLockedMods() != other.getLockedMods()) return false;
    if (this.getGroup() != other.getGroup()) return false;
    if (this.getBaseGroup() != other.getBaseGroup()) return false;
    if (this.getLatchedGroup() != other.getLatchedGroup()) return false;
    if (this.getLockedGroup() != other.getLockedGroup()) return false;
    if (this.getCompatState() != other.getCompatState()) return false;
    if (this.getGrabMods() != other.getGrabMods()) return false;
    if (this.getCompatGrabMods() != other.getCompatGrabMods()) return false;
    if (this.getLookupMods() != other.getLookupMods()) return false;
    if (this.getCompatLoockupMods() != other.getCompatLoockupMods()) return false;
    if (this.getPtrBtnState() != other.getPtrBtnState()) return false;
    if (this.getChanged() != other.getChanged()) return false;
    if (this.getKeycode() != other.getKeycode()) return false;
    if (this.getEventType() != other.getEventType()) return false;
    if (this.getRequestMajor() != other.getRequestMajor()) return false;
    if (this.getRequestMinor() != other.getRequestMinor()) return false;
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
    result = result * PRIME + this.getMods();
    result = result * PRIME + this.getBaseMods();
    result = result * PRIME + this.getLatchedMods();
    result = result * PRIME + this.getLockedMods();
    result = result * PRIME + this.getGroup();
    result = result * PRIME + this.getBaseGroup();
    result = result * PRIME + this.getLatchedGroup();
    result = result * PRIME + this.getLockedGroup();
    result = result * PRIME + this.getCompatState();
    result = result * PRIME + this.getGrabMods();
    result = result * PRIME + this.getCompatGrabMods();
    result = result * PRIME + this.getLookupMods();
    result = result * PRIME + this.getCompatLoockupMods();
    result = result * PRIME + this.getPtrBtnState();
    result = result * PRIME + this.getChanged();
    result = result * PRIME + this.getKeycode();
    result = result * PRIME + this.getEventType();
    result = result * PRIME + this.getRequestMajor();
    result = result * PRIME + this.getRequestMinor();
    return result;
  }

  @java.lang.Override
  @java.lang.SuppressWarnings("all")
  public java.lang.String toString() {
    return "StateNotifyEvent(firstEventOffset=" + this.getFirstEventOffset() + ", sentEvent=" + this.isSentEvent() + ", xkbType=" + this.getXkbType() + ", sequenceNumber=" + this.getSequenceNumber() + ", time=" + this.getTime() + ", deviceID=" + this.getDeviceID() + ", mods=" + this.getMods() + ", baseMods=" + this.getBaseMods() + ", latchedMods=" + this.getLatchedMods() + ", lockedMods=" + this.getLockedMods() + ", group=" + this.getGroup() + ", baseGroup=" + this.getBaseGroup() + ", latchedGroup=" + this.getLatchedGroup() + ", lockedGroup=" + this.getLockedGroup() + ", compatState=" + this.getCompatState() + ", grabMods=" + this.getGrabMods() + ", compatGrabMods=" + this.getCompatGrabMods() + ", lookupMods=" + this.getLookupMods() + ", compatLoockupMods=" + this.getCompatLoockupMods() + ", ptrBtnState=" + this.getPtrBtnState() + ", changed=" + this.getChanged() + ", keycode=" + this.getKeycode() + ", eventType=" + this.getEventType() + ", requestMajor=" + this.getRequestMajor() + ", requestMinor=" + this.getRequestMinor() + ")";
  }
}
