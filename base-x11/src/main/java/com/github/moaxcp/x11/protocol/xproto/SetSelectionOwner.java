package com.github.moaxcp.x11.protocol.xproto;

import com.github.moaxcp.x11.protocol.OneWayRequest;
import com.github.moaxcp.x11.protocol.X11Input;
import com.github.moaxcp.x11.protocol.X11Output;
import java.io.IOException;

public final class SetSelectionOwner implements OneWayRequest {
  public static final String PLUGIN_NAME = "xproto";
  public static final byte OPCODE = 22;
  private final int owner;
  private final int selection;
  private final int time;

  /**
   * 获取操作代码
   *
   * @return 获取到的操作代码
   */
  public byte getOpCode() {
    return OPCODE;
  }

  /**
   * 读取SetSelectionOwner
   *
   * @param in in
   * @return 结果集合
   * @throws IOException 异常
   */
  public static SetSelectionOwner readSetSelectionOwner(X11Input in) throws IOException {
    SetSelectionOwner.SetSelectionOwnerBuilder javaBuilder = SetSelectionOwner.builder();
    byte[] pad1 = in.readPad(1);
    short length = in.readCard16();
    int owner = in.readCard32();
    int selection = in.readCard32();
    int time = in.readCard32();
    javaBuilder.owner(owner);
    javaBuilder.selection(selection);
    javaBuilder.time(time);
    return javaBuilder.build();
  }

  @Override
  public void write(byte majorOpcode, X11Output out) throws IOException {
    out.writeCard8((byte) (Byte.toUnsignedInt(OPCODE)));
    out.writePad(1);
    out.writeCard16((short) getLength());
    out.writeCard32(owner);
    out.writeCard32(selection);
    out.writeCard32(time);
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


  public static class SetSelectionOwnerBuilder {
    @java.lang.SuppressWarnings("all")
    private int owner;
    @java.lang.SuppressWarnings("all")
    private int selection;
    @java.lang.SuppressWarnings("all")
    private int time;

    /**
     * 获取大小
     *
     * @return 获取到的大小
     */
    public int getSize() {
      return 16;
    }

    /**
     * 构造SetSelectionOwnerBuilder实例
     */
    @java.lang.SuppressWarnings("all")
    SetSelectionOwnerBuilder() {
    }

    /**
     *
     * @param owner 参数
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public SetSelectionOwner.SetSelectionOwnerBuilder owner(final int owner) {
      this.owner = owner;
      return this;
    }

    /**
     *
     * @param selection 参数
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public SetSelectionOwner.SetSelectionOwnerBuilder selection(final int selection) {
      this.selection = selection;
      return this;
    }

    /**
     *
     * @param time 时间
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public SetSelectionOwner.SetSelectionOwnerBuilder time(final int time) {
      this.time = time;
      return this;
    }

    /**
     * 构建
     *
     * @return 结果集合
     */
    @java.lang.SuppressWarnings("all")
    public SetSelectionOwner build() {
      return new SetSelectionOwner(this.owner, this.selection, this.time);
    }

    @java.lang.Override
    @java.lang.SuppressWarnings("all")
    public java.lang.String toString() {
      return "SetSelectionOwner.SetSelectionOwnerBuilder(owner=" + this.owner + ", selection=" + this.selection + ", time=" + this.time + ")";
    }
  }

  /**
   * 构造SetSelectionOwner实例
   *
   * @param owner owner
   * @param selection selection
   * @param time 时间
   */
  @java.lang.SuppressWarnings("all")
  SetSelectionOwner(final int owner, final int selection, final int time) {
    this.owner = owner;
    this.selection = selection;
    this.time = time;
  }

  /**
   * 获取构建器
   *
   * @return 结果集合
   */
  @java.lang.SuppressWarnings("all")
  public static SetSelectionOwner.SetSelectionOwnerBuilder builder() {
    return new SetSelectionOwner.SetSelectionOwnerBuilder();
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
   * 获取Selection
   *
   * @return 获取到的Selection
   */
  @java.lang.SuppressWarnings("all")
  public int getSelection() {
    return this.selection;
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

  @java.lang.Override
  @java.lang.SuppressWarnings("all")
  public boolean equals(final java.lang.Object o) {
    if (o == this) return true;
    if (!(o instanceof SetSelectionOwner)) return false;
    final SetSelectionOwner other = (SetSelectionOwner) o;
    if (this.getOwner() != other.getOwner()) return false;
    if (this.getSelection() != other.getSelection()) return false;
    if (this.getTime() != other.getTime()) return false;
    return true;
  }

  @java.lang.Override
  @java.lang.SuppressWarnings("all")
  public int hashCode() {
    final int PRIME = 59;
    int result = 1;
    result = result * PRIME + this.getOwner();
    result = result * PRIME + this.getSelection();
    result = result * PRIME + this.getTime();
    return result;
  }

  @java.lang.Override
  @java.lang.SuppressWarnings("all")
  public java.lang.String toString() {
    return "SetSelectionOwner(owner=" + this.getOwner() + ", selection=" + this.getSelection() + ", time=" + this.getTime() + ")";
  }
}
