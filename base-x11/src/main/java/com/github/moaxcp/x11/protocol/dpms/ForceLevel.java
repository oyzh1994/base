package com.github.moaxcp.x11.protocol.dpms;

import com.github.moaxcp.x11.protocol.OneWayRequest;
import com.github.moaxcp.x11.protocol.X11Input;
import com.github.moaxcp.x11.protocol.X11Output;
import java.io.IOException;

public final class ForceLevel implements OneWayRequest {
  public static final String PLUGIN_NAME = "dpms";
  public static final byte OPCODE = 6;
  private final short powerLevel;

  /**
   * 获取操作代码
   *
   * @return 获取到的操作代码
   */
  public byte getOpCode() {
    return OPCODE;
  }

  /**
   * 读取Force级别
   *
   * @param in in
   * @return 处理结果
   * @throws IOException 异常
   */
  public static ForceLevel readForceLevel(X11Input in) throws IOException {
    ForceLevel.ForceLevelBuilder javaBuilder = ForceLevel.builder();
    byte majorOpcode = in.readCard8();
    short length = in.readCard16();
    short powerLevel = in.readCard16();
    javaBuilder.powerLevel(powerLevel);
    in.readPadAlign(javaBuilder.getSize());
    return javaBuilder.build();
  }

  @Override
  public void write(byte majorOpcode, X11Output out) throws IOException {
    out.writeCard8(majorOpcode);
    out.writeCard8((byte) (Byte.toUnsignedInt(OPCODE)));
    out.writeCard16((short) getLength());
    out.writeCard16(powerLevel);
    out.writePadAlign(getSize());
  }

  @Override
  public int getSize() {
    return 6;
  }

  /**
   * 获取Plugin名称
   *
   * @return 获取到的Plugin名称
   */
  public String getPluginName() {
    return PLUGIN_NAME;
  }


  public static class ForceLevelBuilder {
    @java.lang.SuppressWarnings("all")
    private short powerLevel;

    /**
     * 获取power级别
     *
     * @param powerLevel power级别
     * @return 处理结果
     */
    public ForceLevel.ForceLevelBuilder powerLevel(DPMSMode powerLevel) {
      this.powerLevel = (short) powerLevel.getValue();
      return this;
    }

    /**
     * 获取power级别
     *
     * @param powerLevel power级别
     * @return 处理结果
     */
    public ForceLevel.ForceLevelBuilder powerLevel(short powerLevel) {
      this.powerLevel = powerLevel;
      return this;
    }

    /**
     * 获取大小
     *
     * @return 获取到的大小
     */
    public int getSize() {
      return 6;
    }

    /**
     * 构造ForceLevelBuilder实例
     */
    @java.lang.SuppressWarnings("all")
    ForceLevelBuilder() {
    }

    /**
     * 构建
     *
     * @return 处理结果
     */
    @java.lang.SuppressWarnings("all")
    public ForceLevel build() {
      return new ForceLevel(this.powerLevel);
    }

    @java.lang.Override
    @java.lang.SuppressWarnings("all")
    public java.lang.String toString() {
      return "ForceLevel.ForceLevelBuilder(powerLevel=" + this.powerLevel + ")";
    }
  }

  /**
   * 构造ForceLevel实例
   *
   * @param powerLevel power级别
   */
  @java.lang.SuppressWarnings("all")
  ForceLevel(final short powerLevel) {
    this.powerLevel = powerLevel;
  }

  /**
   * 获取构建器
   *
   * @return 处理结果
   */
  @java.lang.SuppressWarnings("all")
  public static ForceLevel.ForceLevelBuilder builder() {
    return new ForceLevel.ForceLevelBuilder();
  }

  /**
   * 获取Power级别
   *
   * @return 获取到的Power级别
   */
  @java.lang.SuppressWarnings("all")
  public short getPowerLevel() {
    return this.powerLevel;
  }

  @java.lang.Override
  @java.lang.SuppressWarnings("all")
  public boolean equals(final java.lang.Object o) {
    if (o == this) return true;
    if (!(o instanceof ForceLevel)) return false;
    final ForceLevel other = (ForceLevel) o;
    if (this.getPowerLevel() != other.getPowerLevel()) return false;
    return true;
  }

  @java.lang.Override
  @java.lang.SuppressWarnings("all")
  public int hashCode() {
    final int PRIME = 59;
    int result = 1;
    result = result * PRIME + this.getPowerLevel();
    return result;
  }

  @java.lang.Override
  @java.lang.SuppressWarnings("all")
  public java.lang.String toString() {
    return "ForceLevel(powerLevel=" + this.getPowerLevel() + ")";
  }
}
