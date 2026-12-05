package com.github.moaxcp.x11.protocol.xkb;

import com.github.moaxcp.x11.protocol.OneWayRequest;
import com.github.moaxcp.x11.protocol.X11Input;
import com.github.moaxcp.x11.protocol.X11Output;
import com.github.moaxcp.x11.protocol.xproto.ModMask;
import java.io.IOException;

public final class LatchLockState implements OneWayRequest {
  public static final String PLUGIN_NAME = "xkb";
  public static final byte OPCODE = 5;
  private final short deviceSpec;
  private final byte affectModLocks;
  private final byte modLocks;
  private final boolean lockGroup;
  private final byte groupLock;
  private final byte affectModLatches;
  private final boolean latchGroup;
  private final short groupLatch;

  /**
   * 获取操作代码
   *
   * @return 获取到的操作代码
   */
  public byte getOpCode() {
    return OPCODE;
  }

  /**
   * 读取Latch锁状态
   *
   * @param in in
   * @return 处理结果
   * @throws IOException 异常
   */
  public static LatchLockState readLatchLockState(X11Input in) throws IOException {
    LatchLockState.LatchLockStateBuilder javaBuilder = LatchLockState.builder();
    byte majorOpcode = in.readCard8();
    short length = in.readCard16();
    short deviceSpec = in.readCard16();
    byte affectModLocks = in.readCard8();
    byte modLocks = in.readCard8();
    boolean lockGroup = in.readBool();
    byte groupLock = in.readCard8();
    byte affectModLatches = in.readCard8();
    byte[] pad9 = in.readPad(1);
    byte[] pad10 = in.readPad(1);
    boolean latchGroup = in.readBool();
    short groupLatch = in.readCard16();
    javaBuilder.deviceSpec(deviceSpec);
    javaBuilder.affectModLocks(affectModLocks);
    javaBuilder.modLocks(modLocks);
    javaBuilder.lockGroup(lockGroup);
    javaBuilder.groupLock(groupLock);
    javaBuilder.affectModLatches(affectModLatches);
    javaBuilder.latchGroup(latchGroup);
    javaBuilder.groupLatch(groupLatch);
    return javaBuilder.build();
  }

  @Override
  public void write(byte majorOpcode, X11Output out) throws IOException {
    out.writeCard8(majorOpcode);
    out.writeCard8((byte) (Byte.toUnsignedInt(OPCODE)));
    out.writeCard16((short) getLength());
    out.writeCard16(deviceSpec);
    out.writeCard8(affectModLocks);
    out.writeCard8(modLocks);
    out.writeBool(lockGroup);
    out.writeCard8(groupLock);
    out.writeCard8(affectModLatches);
    out.writePad(1);
    out.writePad(1);
    out.writeBool(latchGroup);
    out.writeCard16(groupLatch);
  }

  /**
   * 判断是否为AffectModLocksEnabled
   *
   * @param maskEnums maskEnums
   * @return 是否满足条件
   */
  public boolean isAffectModLocksEnabled(ModMask... maskEnums) {
    if (maskEnums == null) {
      throw new java.lang.NullPointerException("maskEnums is marked non-null but is null");
    }
    for (ModMask m : maskEnums) {
      if (!m.isEnabled(affectModLocks)) {
        return false;
      }
    }
    return true;
  }

  /**
   * 判断是否为ModLocksEnabled
   *
   * @param maskEnums maskEnums
   * @return 是否满足条件
   */
  public boolean isModLocksEnabled(ModMask... maskEnums) {
    if (maskEnums == null) {
      throw new java.lang.NullPointerException("maskEnums is marked non-null but is null");
    }
    for (ModMask m : maskEnums) {
      if (!m.isEnabled(modLocks)) {
        return false;
      }
    }
    return true;
  }

  /**
   * 判断是否为AffectModLatchesEnabled
   *
   * @param maskEnums maskEnums
   * @return 是否满足条件
   */
  public boolean isAffectModLatchesEnabled(ModMask... maskEnums) {
    if (maskEnums == null) {
      throw new java.lang.NullPointerException("maskEnums is marked non-null but is null");
    }
    for (ModMask m : maskEnums) {
      if (!m.isEnabled(affectModLatches)) {
        return false;
      }
    }
    return true;
  }

  @Override
  public int getSize() {
    return 16;
  }

  /**
   * 获取Plugin名称
   *
   * @return 获取到的Plugin名称
   */
  public String getPluginName() {
    return PLUGIN_NAME;
  }


  public static class LatchLockStateBuilder {
    @java.lang.SuppressWarnings("all")
    private short deviceSpec;
    @java.lang.SuppressWarnings("all")
    private byte affectModLocks;
    @java.lang.SuppressWarnings("all")
    private byte modLocks;
    @java.lang.SuppressWarnings("all")
    private boolean lockGroup;
    @java.lang.SuppressWarnings("all")
    private byte groupLock;
    @java.lang.SuppressWarnings("all")
    private byte affectModLatches;
    @java.lang.SuppressWarnings("all")
    private boolean latchGroup;
    @java.lang.SuppressWarnings("all")
    private short groupLatch;

    /**
     * 判断是否为AffectModLocksEnabled
     *
     * @param maskEnums maskEnums
     * @return 是否满足条件
     */
    public boolean isAffectModLocksEnabled(ModMask... maskEnums) {
      if (maskEnums == null) {
        throw new java.lang.NullPointerException("maskEnums is marked non-null but is null");
      }
      for (ModMask m : maskEnums) {
        if (!m.isEnabled(affectModLocks)) {
          return false;
        }
      }
      return true;
    }

    /**
     * 获取affectModLocksEnable
     *
     * @param maskEnums maskEnums
     * @return 处理结果
     */
    public LatchLockState.LatchLockStateBuilder affectModLocksEnable(ModMask... maskEnums) {
      for (ModMask m : maskEnums) {
        affectModLocks((byte) m.enableFor(affectModLocks));
      }
      return this;
    }

    /**
     * 获取affectModLocksDisable
     *
     * @param maskEnums maskEnums
     * @return 处理结果
     */
    public LatchLockState.LatchLockStateBuilder affectModLocksDisable(ModMask... maskEnums) {
      for (ModMask m : maskEnums) {
        affectModLocks((byte) m.disableFor(affectModLocks));
      }
      return this;
    }

    /**
     * 判断是否为ModLocksEnabled
     *
     * @param maskEnums maskEnums
     * @return 是否满足条件
     */
    public boolean isModLocksEnabled(ModMask... maskEnums) {
      if (maskEnums == null) {
        throw new java.lang.NullPointerException("maskEnums is marked non-null but is null");
      }
      for (ModMask m : maskEnums) {
        if (!m.isEnabled(modLocks)) {
          return false;
        }
      }
      return true;
    }

    /**
     * 获取modLocksEnable
     *
     * @param maskEnums maskEnums
     * @return 处理结果
     */
    public LatchLockState.LatchLockStateBuilder modLocksEnable(ModMask... maskEnums) {
      for (ModMask m : maskEnums) {
        modLocks((byte) m.enableFor(modLocks));
      }
      return this;
    }

    /**
     * 获取modLocksDisable
     *
     * @param maskEnums maskEnums
     * @return 处理结果
     */
    public LatchLockState.LatchLockStateBuilder modLocksDisable(ModMask... maskEnums) {
      for (ModMask m : maskEnums) {
        modLocks((byte) m.disableFor(modLocks));
      }
      return this;
    }

    /**
     * 获取组锁
     *
     * @param groupLock 组锁
     * @return 处理结果
     */
    public LatchLockState.LatchLockStateBuilder groupLock(Group groupLock) {
      this.groupLock = (byte) groupLock.getValue();
      return this;
    }

    /**
     * 获取组锁
     *
     * @param groupLock 组锁
     * @return 处理结果
     */
    public LatchLockState.LatchLockStateBuilder groupLock(byte groupLock) {
      this.groupLock = groupLock;
      return this;
    }

    /**
     * 判断是否为AffectModLatchesEnabled
     *
     * @param maskEnums maskEnums
     * @return 是否满足条件
     */
    public boolean isAffectModLatchesEnabled(ModMask... maskEnums) {
      if (maskEnums == null) {
        throw new java.lang.NullPointerException("maskEnums is marked non-null but is null");
      }
      for (ModMask m : maskEnums) {
        if (!m.isEnabled(affectModLatches)) {
          return false;
        }
      }
      return true;
    }

    /**
     * 获取affectModLatchesEnable
     *
     * @param maskEnums maskEnums
     * @return 处理结果
     */
    public LatchLockState.LatchLockStateBuilder affectModLatchesEnable(ModMask... maskEnums) {
      for (ModMask m : maskEnums) {
        affectModLatches((byte) m.enableFor(affectModLatches));
      }
      return this;
    }

    /**
     * 获取affectModLatchesDisable
     *
     * @param maskEnums maskEnums
     * @return 处理结果
     */
    public LatchLockState.LatchLockStateBuilder affectModLatchesDisable(ModMask... maskEnums) {
      for (ModMask m : maskEnums) {
        affectModLatches((byte) m.disableFor(affectModLatches));
      }
      return this;
    }

    /**
     * 获取大小
     *
     * @return 获取到的大小
     */
    public int getSize() {
      return 16;
    }

    /**
     * 构造LatchLockStateBuilder实例
     */
    @java.lang.SuppressWarnings("all")
    LatchLockStateBuilder() {
    }

    /**
     *
     * @param deviceSpec deviceSpec
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public LatchLockState.LatchLockStateBuilder deviceSpec(final short deviceSpec) {
      this.deviceSpec = deviceSpec;
      return this;
    }

    /**
     *
     * @param affectModLocks affectModLocks
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public LatchLockState.LatchLockStateBuilder affectModLocks(final byte affectModLocks) {
      this.affectModLocks = affectModLocks;
      return this;
    }

    /**
     *
     * @param modLocks modLocks
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public LatchLockState.LatchLockStateBuilder modLocks(final byte modLocks) {
      this.modLocks = modLocks;
      return this;
    }

    /**
     *
     * @param lockGroup 锁组
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public LatchLockState.LatchLockStateBuilder lockGroup(final boolean lockGroup) {
      this.lockGroup = lockGroup;
      return this;
    }

    /**
     *
     * @param affectModLatches affectModLatches
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public LatchLockState.LatchLockStateBuilder affectModLatches(final byte affectModLatches) {
      this.affectModLatches = affectModLatches;
      return this;
    }

    /**
     *
     * @param latchGroup latch组
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public LatchLockState.LatchLockStateBuilder latchGroup(final boolean latchGroup) {
      this.latchGroup = latchGroup;
      return this;
    }

    /**
     *
     * @param groupLatch 组Latch
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public LatchLockState.LatchLockStateBuilder groupLatch(final short groupLatch) {
      this.groupLatch = groupLatch;
      return this;
    }

    /**
     * 构建
     *
     * @return 处理结果
     */
    @java.lang.SuppressWarnings("all")
    public LatchLockState build() {
      return new LatchLockState(this.deviceSpec, this.affectModLocks, this.modLocks, this.lockGroup, this.groupLock, this.affectModLatches, this.latchGroup, this.groupLatch);
    }

    @java.lang.Override
    @java.lang.SuppressWarnings("all")
    public java.lang.String toString() {
      return "LatchLockState.LatchLockStateBuilder(deviceSpec=" + this.deviceSpec + ", affectModLocks=" + this.affectModLocks + ", modLocks=" + this.modLocks + ", lockGroup=" + this.lockGroup + ", groupLock=" + this.groupLock + ", affectModLatches=" + this.affectModLatches + ", latchGroup=" + this.latchGroup + ", groupLatch=" + this.groupLatch + ")";
    }
  }

  /**
   * 构造LatchLockState实例
   *
   * @param deviceSpec deviceSpec
   * @param affectModLocks affectModLocks
   * @param modLocks modLocks
   * @param lockGroup 锁组
   * @param groupLock 组锁
   * @param affectModLatches affectModLatches
   * @param latchGroup latch组
   * @param groupLatch 组Latch
   */
  @java.lang.SuppressWarnings("all")
  LatchLockState(final short deviceSpec, final byte affectModLocks, final byte modLocks, final boolean lockGroup, final byte groupLock, final byte affectModLatches, final boolean latchGroup, final short groupLatch) {
    this.deviceSpec = deviceSpec;
    this.affectModLocks = affectModLocks;
    this.modLocks = modLocks;
    this.lockGroup = lockGroup;
    this.groupLock = groupLock;
    this.affectModLatches = affectModLatches;
    this.latchGroup = latchGroup;
    this.groupLatch = groupLatch;
  }

  /**
   * 获取构建器
   *
   * @return 处理结果
   */
  @java.lang.SuppressWarnings("all")
  public static LatchLockState.LatchLockStateBuilder builder() {
    return new LatchLockState.LatchLockStateBuilder();
  }

  /**
   * 获取DeviceSpec
   *
   * @return 获取到的DeviceSpec
   */
  @java.lang.SuppressWarnings("all")
  public short getDeviceSpec() {
    return this.deviceSpec;
  }

  /**
   * 获取AffectModLocks
   *
   * @return 获取到的AffectModLocks
   */
  @java.lang.SuppressWarnings("all")
  public byte getAffectModLocks() {
    return this.affectModLocks;
  }

  /**
   * 获取ModLocks
   *
   * @return 获取到的ModLocks
   */
  @java.lang.SuppressWarnings("all")
  public byte getModLocks() {
    return this.modLocks;
  }

  /**
   * 判断是否为锁组
   *
   * @return 是否满足条件
   */
  @java.lang.SuppressWarnings("all")
  public boolean isLockGroup() {
    return this.lockGroup;
  }

  /**
   * 获取组锁
   *
   * @return 获取到的组锁
   */
  @java.lang.SuppressWarnings("all")
  public byte getGroupLock() {
    return this.groupLock;
  }

  /**
   * 获取AffectModLatches
   *
   * @return 获取到的AffectModLatches
   */
  @java.lang.SuppressWarnings("all")
  public byte getAffectModLatches() {
    return this.affectModLatches;
  }

  /**
   * 判断是否为Latch组
   *
   * @return 是否满足条件
   */
  @java.lang.SuppressWarnings("all")
  public boolean isLatchGroup() {
    return this.latchGroup;
  }

  /**
   * 获取组Latch
   *
   * @return 获取到的组Latch
   */
  @java.lang.SuppressWarnings("all")
  public short getGroupLatch() {
    return this.groupLatch;
  }

  @java.lang.Override
  @java.lang.SuppressWarnings("all")
  public boolean equals(final java.lang.Object o) {
    if (o == this) return true;
    if (!(o instanceof LatchLockState)) return false;
    final LatchLockState other = (LatchLockState) o;
    if (this.getDeviceSpec() != other.getDeviceSpec()) return false;
    if (this.getAffectModLocks() != other.getAffectModLocks()) return false;
    if (this.getModLocks() != other.getModLocks()) return false;
    if (this.isLockGroup() != other.isLockGroup()) return false;
    if (this.getGroupLock() != other.getGroupLock()) return false;
    if (this.getAffectModLatches() != other.getAffectModLatches()) return false;
    if (this.isLatchGroup() != other.isLatchGroup()) return false;
    if (this.getGroupLatch() != other.getGroupLatch()) return false;
    return true;
  }

  @java.lang.Override
  @java.lang.SuppressWarnings("all")
  public int hashCode() {
    final int PRIME = 59;
    int result = 1;
    result = result * PRIME + this.getDeviceSpec();
    result = result * PRIME + this.getAffectModLocks();
    result = result * PRIME + this.getModLocks();
    result = result * PRIME + (this.isLockGroup() ? 79 : 97);
    result = result * PRIME + this.getGroupLock();
    result = result * PRIME + this.getAffectModLatches();
    result = result * PRIME + (this.isLatchGroup() ? 79 : 97);
    result = result * PRIME + this.getGroupLatch();
    return result;
  }

  @java.lang.Override
  @java.lang.SuppressWarnings("all")
  public java.lang.String toString() {
    return "LatchLockState(deviceSpec=" + this.getDeviceSpec() + ", affectModLocks=" + this.getAffectModLocks() + ", modLocks=" + this.getModLocks() + ", lockGroup=" + this.isLockGroup() + ", groupLock=" + this.getGroupLock() + ", affectModLatches=" + this.getAffectModLatches() + ", latchGroup=" + this.isLatchGroup() + ", groupLatch=" + this.getGroupLatch() + ")";
  }
}
