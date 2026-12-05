package com.github.moaxcp.x11.protocol.xkb;

import com.github.moaxcp.x11.protocol.X11Input;
import com.github.moaxcp.x11.protocol.X11Output;
import com.github.moaxcp.x11.protocol.XReply;
import com.github.moaxcp.x11.protocol.xproto.KeyButMask;
import com.github.moaxcp.x11.protocol.xproto.ModMask;
import java.io.IOException;

public final class GetStateReply implements XReply {
  public static final String PLUGIN_NAME = "xkb";
  private final byte deviceID;
  private final short sequenceNumber;
  private final byte mods;
  private final byte baseMods;
  private final byte latchedMods;
  private final byte lockedMods;
  private final byte group;
  private final byte lockedGroup;
  private final short baseGroup;
  private final short latchedGroup;
  private final byte compatState;
  private final byte grabMods;
  private final byte compatGrabMods;
  private final byte lookupMods;
  private final byte compatLookupMods;
  private final short ptrBtnState;

  /**
   * 读取Get状态Reply
   *
   * @param deviceID device标识
   * @param sequenceNumber sequence数值
   * @param in in
   * @return 处理结果
   * @throws IOException 异常
   */
  public static GetStateReply readGetStateReply(byte deviceID, short sequenceNumber, X11Input in) throws IOException {
    GetStateReply.GetStateReplyBuilder javaBuilder = GetStateReply.builder();
    int length = in.readCard32();
    byte mods = in.readCard8();
    byte baseMods = in.readCard8();
    byte latchedMods = in.readCard8();
    byte lockedMods = in.readCard8();
    byte group = in.readCard8();
    byte lockedGroup = in.readCard8();
    short baseGroup = in.readInt16();
    short latchedGroup = in.readInt16();
    byte compatState = in.readCard8();
    byte grabMods = in.readCard8();
    byte compatGrabMods = in.readCard8();
    byte lookupMods = in.readCard8();
    byte compatLookupMods = in.readCard8();
    byte[] pad17 = in.readPad(1);
    short ptrBtnState = in.readCard16();
    byte[] pad19 = in.readPad(6);
    javaBuilder.deviceID(deviceID);
    javaBuilder.sequenceNumber(sequenceNumber);
    javaBuilder.mods(mods);
    javaBuilder.baseMods(baseMods);
    javaBuilder.latchedMods(latchedMods);
    javaBuilder.lockedMods(lockedMods);
    javaBuilder.group(group);
    javaBuilder.lockedGroup(lockedGroup);
    javaBuilder.baseGroup(baseGroup);
    javaBuilder.latchedGroup(latchedGroup);
    javaBuilder.compatState(compatState);
    javaBuilder.grabMods(grabMods);
    javaBuilder.compatGrabMods(compatGrabMods);
    javaBuilder.lookupMods(lookupMods);
    javaBuilder.compatLookupMods(compatLookupMods);
    javaBuilder.ptrBtnState(ptrBtnState);
    return javaBuilder.build();
  }

  @Override
  public void write(X11Output out) throws IOException {
    out.writeCard8(getResponseCode());
    out.writeCard8(deviceID);
    out.writeCard16(sequenceNumber);
    out.writeCard32(getLength());
    out.writeCard8(mods);
    out.writeCard8(baseMods);
    out.writeCard8(latchedMods);
    out.writeCard8(lockedMods);
    out.writeCard8(group);
    out.writeCard8(lockedGroup);
    out.writeInt16(baseGroup);
    out.writeInt16(latchedGroup);
    out.writeCard8(compatState);
    out.writeCard8(grabMods);
    out.writeCard8(compatGrabMods);
    out.writeCard8(lookupMods);
    out.writeCard8(compatLookupMods);
    out.writePad(1);
    out.writeCard16(ptrBtnState);
    out.writePad(6);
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
   * 判断是否为CompatLookupModsEnabled
   *
   * @param maskEnums maskEnums
   * @return 是否满足条件
   */
  public boolean isCompatLookupModsEnabled(ModMask... maskEnums) {
    if (maskEnums == null) {
      throw new java.lang.NullPointerException("maskEnums is marked non-null but is null");
    }
    for (ModMask m : maskEnums) {
      if (!m.isEnabled(compatLookupMods)) {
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


  public static class GetStateReplyBuilder {
    @java.lang.SuppressWarnings("all")
    private byte deviceID;
    @java.lang.SuppressWarnings("all")
    private short sequenceNumber;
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
    private byte lockedGroup;
    @java.lang.SuppressWarnings("all")
    private short baseGroup;
    @java.lang.SuppressWarnings("all")
    private short latchedGroup;
    @java.lang.SuppressWarnings("all")
    private byte compatState;
    @java.lang.SuppressWarnings("all")
    private byte grabMods;
    @java.lang.SuppressWarnings("all")
    private byte compatGrabMods;
    @java.lang.SuppressWarnings("all")
    private byte lookupMods;
    @java.lang.SuppressWarnings("all")
    private byte compatLookupMods;
    @java.lang.SuppressWarnings("all")
    private short ptrBtnState;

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
    public GetStateReply.GetStateReplyBuilder modsEnable(ModMask... maskEnums) {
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
    public GetStateReply.GetStateReplyBuilder modsDisable(ModMask... maskEnums) {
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
    public GetStateReply.GetStateReplyBuilder baseModsEnable(ModMask... maskEnums) {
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
    public GetStateReply.GetStateReplyBuilder baseModsDisable(ModMask... maskEnums) {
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
    public GetStateReply.GetStateReplyBuilder latchedModsEnable(ModMask... maskEnums) {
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
    public GetStateReply.GetStateReplyBuilder latchedModsDisable(ModMask... maskEnums) {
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
    public GetStateReply.GetStateReplyBuilder lockedModsEnable(ModMask... maskEnums) {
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
    public GetStateReply.GetStateReplyBuilder lockedModsDisable(ModMask... maskEnums) {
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
    public GetStateReply.GetStateReplyBuilder group(Group group) {
      this.group = (byte) group.getValue();
      return this;
    }

    /**
     * 获取组
     *
     * @param group 组
     * @return 处理结果
     */
    public GetStateReply.GetStateReplyBuilder group(byte group) {
      this.group = group;
      return this;
    }

    /**
     * 获取locked组
     *
     * @param lockedGroup locked组
     * @return 处理结果
     */
    public GetStateReply.GetStateReplyBuilder lockedGroup(Group lockedGroup) {
      this.lockedGroup = (byte) lockedGroup.getValue();
      return this;
    }

    /**
     * 获取locked组
     *
     * @param lockedGroup locked组
     * @return 处理结果
     */
    public GetStateReply.GetStateReplyBuilder lockedGroup(byte lockedGroup) {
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
    public GetStateReply.GetStateReplyBuilder compatStateEnable(ModMask... maskEnums) {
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
    public GetStateReply.GetStateReplyBuilder compatStateDisable(ModMask... maskEnums) {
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
    public GetStateReply.GetStateReplyBuilder grabModsEnable(ModMask... maskEnums) {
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
    public GetStateReply.GetStateReplyBuilder grabModsDisable(ModMask... maskEnums) {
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
    public GetStateReply.GetStateReplyBuilder compatGrabModsEnable(ModMask... maskEnums) {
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
    public GetStateReply.GetStateReplyBuilder compatGrabModsDisable(ModMask... maskEnums) {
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
    public GetStateReply.GetStateReplyBuilder lookupModsEnable(ModMask... maskEnums) {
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
    public GetStateReply.GetStateReplyBuilder lookupModsDisable(ModMask... maskEnums) {
      for (ModMask m : maskEnums) {
        lookupMods((byte) m.disableFor(lookupMods));
      }
      return this;
    }

    /**
     * 判断是否为CompatLookupModsEnabled
     *
     * @param maskEnums maskEnums
     * @return 是否满足条件
     */
    public boolean isCompatLookupModsEnabled(ModMask... maskEnums) {
      if (maskEnums == null) {
        throw new java.lang.NullPointerException("maskEnums is marked non-null but is null");
      }
      for (ModMask m : maskEnums) {
        if (!m.isEnabled(compatLookupMods)) {
          return false;
        }
      }
      return true;
    }

    /**
     * 获取compatLookupModsEnable
     *
     * @param maskEnums maskEnums
     * @return 处理结果
     */
    public GetStateReply.GetStateReplyBuilder compatLookupModsEnable(ModMask... maskEnums) {
      for (ModMask m : maskEnums) {
        compatLookupMods((byte) m.enableFor(compatLookupMods));
      }
      return this;
    }

    /**
     * 获取compatLookupModsDisable
     *
     * @param maskEnums maskEnums
     * @return 处理结果
     */
    public GetStateReply.GetStateReplyBuilder compatLookupModsDisable(ModMask... maskEnums) {
      for (ModMask m : maskEnums) {
        compatLookupMods((byte) m.disableFor(compatLookupMods));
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
    public GetStateReply.GetStateReplyBuilder ptrBtnStateEnable(KeyButMask... maskEnums) {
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
    public GetStateReply.GetStateReplyBuilder ptrBtnStateDisable(KeyButMask... maskEnums) {
      for (KeyButMask m : maskEnums) {
        ptrBtnState((short) m.disableFor(ptrBtnState));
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
     * 构造GetStateReplyBuilder实例
     */
    @java.lang.SuppressWarnings("all")
    GetStateReplyBuilder() {
    }

    /**
     *
     * @param deviceID device标识
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public GetStateReply.GetStateReplyBuilder deviceID(final byte deviceID) {
      this.deviceID = deviceID;
      return this;
    }

    /**
     *
     * @param sequenceNumber sequence数值
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public GetStateReply.GetStateReplyBuilder sequenceNumber(final short sequenceNumber) {
      this.sequenceNumber = sequenceNumber;
      return this;
    }

    /**
     *
     * @param mods 参数
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public GetStateReply.GetStateReplyBuilder mods(final byte mods) {
      this.mods = mods;
      return this;
    }

    /**
     *
     * @param baseMods baseMods
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public GetStateReply.GetStateReplyBuilder baseMods(final byte baseMods) {
      this.baseMods = baseMods;
      return this;
    }

    /**
     *
     * @param latchedMods latchedMods
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public GetStateReply.GetStateReplyBuilder latchedMods(final byte latchedMods) {
      this.latchedMods = latchedMods;
      return this;
    }

    /**
     *
     * @param lockedMods lockedMods
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public GetStateReply.GetStateReplyBuilder lockedMods(final byte lockedMods) {
      this.lockedMods = lockedMods;
      return this;
    }

    /**
     *
     * @param baseGroup base组
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public GetStateReply.GetStateReplyBuilder baseGroup(final short baseGroup) {
      this.baseGroup = baseGroup;
      return this;
    }

    /**
     *
     * @param latchedGroup latched组
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public GetStateReply.GetStateReplyBuilder latchedGroup(final short latchedGroup) {
      this.latchedGroup = latchedGroup;
      return this;
    }

    /**
     *
     * @param compatState compat状态
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public GetStateReply.GetStateReplyBuilder compatState(final byte compatState) {
      this.compatState = compatState;
      return this;
    }

    /**
     *
     * @param grabMods grabMods
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public GetStateReply.GetStateReplyBuilder grabMods(final byte grabMods) {
      this.grabMods = grabMods;
      return this;
    }

    /**
     *
     * @param compatGrabMods compatGrabMods
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public GetStateReply.GetStateReplyBuilder compatGrabMods(final byte compatGrabMods) {
      this.compatGrabMods = compatGrabMods;
      return this;
    }

    /**
     *
     * @param lookupMods lookupMods
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public GetStateReply.GetStateReplyBuilder lookupMods(final byte lookupMods) {
      this.lookupMods = lookupMods;
      return this;
    }

    /**
     *
     * @param compatLookupMods compatLookupMods
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public GetStateReply.GetStateReplyBuilder compatLookupMods(final byte compatLookupMods) {
      this.compatLookupMods = compatLookupMods;
      return this;
    }

    /**
     *
     * @param ptrBtnState ptrBtn状态
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public GetStateReply.GetStateReplyBuilder ptrBtnState(final short ptrBtnState) {
      this.ptrBtnState = ptrBtnState;
      return this;
    }

    /**
     * 构建
     *
     * @return 处理结果
     */
    @java.lang.SuppressWarnings("all")
    public GetStateReply build() {
      return new GetStateReply(this.deviceID, this.sequenceNumber, this.mods, this.baseMods, this.latchedMods, this.lockedMods, this.group, this.lockedGroup, this.baseGroup, this.latchedGroup, this.compatState, this.grabMods, this.compatGrabMods, this.lookupMods, this.compatLookupMods, this.ptrBtnState);
    }

    @java.lang.Override
    @java.lang.SuppressWarnings("all")
    public java.lang.String toString() {
      return "GetStateReply.GetStateReplyBuilder(deviceID=" + this.deviceID + ", sequenceNumber=" + this.sequenceNumber + ", mods=" + this.mods + ", baseMods=" + this.baseMods + ", latchedMods=" + this.latchedMods + ", lockedMods=" + this.lockedMods + ", group=" + this.group + ", lockedGroup=" + this.lockedGroup + ", baseGroup=" + this.baseGroup + ", latchedGroup=" + this.latchedGroup + ", compatState=" + this.compatState + ", grabMods=" + this.grabMods + ", compatGrabMods=" + this.compatGrabMods + ", lookupMods=" + this.lookupMods + ", compatLookupMods=" + this.compatLookupMods + ", ptrBtnState=" + this.ptrBtnState + ")";
    }
  }

  /**
   * 构造GetStateReply实例
   *
   * @param deviceID device标识
   * @param sequenceNumber sequence数值
   * @param mods mods
   * @param baseMods baseMods
   * @param latchedMods latchedMods
   * @param lockedMods lockedMods
   * @param group 组
   * @param lockedGroup locked组
   * @param baseGroup base组
   * @param latchedGroup latched组
   * @param compatState compat状态
   * @param grabMods grabMods
   * @param compatGrabMods compatGrabMods
   * @param lookupMods lookupMods
   * @param compatLookupMods compatLookupMods
   * @param ptrBtnState ptrBtn状态
   */
  @java.lang.SuppressWarnings("all")
  GetStateReply(final byte deviceID, final short sequenceNumber, final byte mods, final byte baseMods, final byte latchedMods, final byte lockedMods, final byte group, final byte lockedGroup, final short baseGroup, final short latchedGroup, final byte compatState, final byte grabMods, final byte compatGrabMods, final byte lookupMods, final byte compatLookupMods, final short ptrBtnState) {
    this.deviceID = deviceID;
    this.sequenceNumber = sequenceNumber;
    this.mods = mods;
    this.baseMods = baseMods;
    this.latchedMods = latchedMods;
    this.lockedMods = lockedMods;
    this.group = group;
    this.lockedGroup = lockedGroup;
    this.baseGroup = baseGroup;
    this.latchedGroup = latchedGroup;
    this.compatState = compatState;
    this.grabMods = grabMods;
    this.compatGrabMods = compatGrabMods;
    this.lookupMods = lookupMods;
    this.compatLookupMods = compatLookupMods;
    this.ptrBtnState = ptrBtnState;
  }

  /**
   * 获取构建器
   *
   * @return 处理结果
   */
  @java.lang.SuppressWarnings("all")
  public static GetStateReply.GetStateReplyBuilder builder() {
    return new GetStateReply.GetStateReplyBuilder();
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
   * 获取Sequence数值
   *
   * @return 获取到的Sequence数值
   */
  @java.lang.SuppressWarnings("all")
  public short getSequenceNumber() {
    return this.sequenceNumber;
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
   * 获取Locked组
   *
   * @return 获取到的Locked组
   */
  @java.lang.SuppressWarnings("all")
  public byte getLockedGroup() {
    return this.lockedGroup;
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
   * 获取CompatLookupMods
   *
   * @return 获取到的CompatLookupMods
   */
  @java.lang.SuppressWarnings("all")
  public byte getCompatLookupMods() {
    return this.compatLookupMods;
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

  @java.lang.Override
  @java.lang.SuppressWarnings("all")
  public boolean equals(final java.lang.Object o) {
    if (o == this) return true;
    if (!(o instanceof GetStateReply)) return false;
    final GetStateReply other = (GetStateReply) o;
    if (this.getDeviceID() != other.getDeviceID()) return false;
    if (this.getSequenceNumber() != other.getSequenceNumber()) return false;
    if (this.getMods() != other.getMods()) return false;
    if (this.getBaseMods() != other.getBaseMods()) return false;
    if (this.getLatchedMods() != other.getLatchedMods()) return false;
    if (this.getLockedMods() != other.getLockedMods()) return false;
    if (this.getGroup() != other.getGroup()) return false;
    if (this.getLockedGroup() != other.getLockedGroup()) return false;
    if (this.getBaseGroup() != other.getBaseGroup()) return false;
    if (this.getLatchedGroup() != other.getLatchedGroup()) return false;
    if (this.getCompatState() != other.getCompatState()) return false;
    if (this.getGrabMods() != other.getGrabMods()) return false;
    if (this.getCompatGrabMods() != other.getCompatGrabMods()) return false;
    if (this.getLookupMods() != other.getLookupMods()) return false;
    if (this.getCompatLookupMods() != other.getCompatLookupMods()) return false;
    if (this.getPtrBtnState() != other.getPtrBtnState()) return false;
    return true;
  }

  @java.lang.Override
  @java.lang.SuppressWarnings("all")
  public int hashCode() {
    final int PRIME = 59;
    int result = 1;
    result = result * PRIME + this.getDeviceID();
    result = result * PRIME + this.getSequenceNumber();
    result = result * PRIME + this.getMods();
    result = result * PRIME + this.getBaseMods();
    result = result * PRIME + this.getLatchedMods();
    result = result * PRIME + this.getLockedMods();
    result = result * PRIME + this.getGroup();
    result = result * PRIME + this.getLockedGroup();
    result = result * PRIME + this.getBaseGroup();
    result = result * PRIME + this.getLatchedGroup();
    result = result * PRIME + this.getCompatState();
    result = result * PRIME + this.getGrabMods();
    result = result * PRIME + this.getCompatGrabMods();
    result = result * PRIME + this.getLookupMods();
    result = result * PRIME + this.getCompatLookupMods();
    result = result * PRIME + this.getPtrBtnState();
    return result;
  }

  @java.lang.Override
  @java.lang.SuppressWarnings("all")
  public java.lang.String toString() {
    return "GetStateReply(deviceID=" + this.getDeviceID() + ", sequenceNumber=" + this.getSequenceNumber() + ", mods=" + this.getMods() + ", baseMods=" + this.getBaseMods() + ", latchedMods=" + this.getLatchedMods() + ", lockedMods=" + this.getLockedMods() + ", group=" + this.getGroup() + ", lockedGroup=" + this.getLockedGroup() + ", baseGroup=" + this.getBaseGroup() + ", latchedGroup=" + this.getLatchedGroup() + ", compatState=" + this.getCompatState() + ", grabMods=" + this.getGrabMods() + ", compatGrabMods=" + this.getCompatGrabMods() + ", lookupMods=" + this.getLookupMods() + ", compatLookupMods=" + this.getCompatLookupMods() + ", ptrBtnState=" + this.getPtrBtnState() + ")";
  }
}
