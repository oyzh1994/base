package com.github.moaxcp.x11.protocol.sync;

import com.github.moaxcp.x11.protocol.OneWayRequest;
import com.github.moaxcp.x11.protocol.X11Input;
import com.github.moaxcp.x11.protocol.X11Output;
import java.io.IOException;

public final class ResetFence implements OneWayRequest {
  public static final String PLUGIN_NAME = "sync";
  public static final byte OPCODE = 16;
  private final int fence;

  /**
   * 获取操作代码
   *
   * @return 获取到的操作代码
   */
  public byte getOpCode() {
    return OPCODE;
  }

  /**
   * 读取ResetFence
   *
   * @param in in
   * @return 处理结果
   * @throws IOException 异常
   */
  public static ResetFence readResetFence(X11Input in) throws IOException {
    ResetFence.ResetFenceBuilder javaBuilder = ResetFence.builder();
    byte majorOpcode = in.readCard8();
    short length = in.readCard16();
    int fence = in.readCard32();
    javaBuilder.fence(fence);
    return javaBuilder.build();
  }

  @Override
  public void write(byte majorOpcode, X11Output out) throws IOException {
    out.writeCard8(majorOpcode);
    out.writeCard8((byte) (Byte.toUnsignedInt(OPCODE)));
    out.writeCard16((short) getLength());
    out.writeCard32(fence);
  }

  @Override
  public int getSize() {
    return 8;
  }

  /**
   * 获取Plugin名称
   *
   * @return 获取到的Plugin名称
   */
  public String getPluginName() {
    return PLUGIN_NAME;
  }


  public static class ResetFenceBuilder {
    @java.lang.SuppressWarnings("all")
    private int fence;

    /**
     * 获取大小
     *
     * @return 获取到的大小
     */
    public int getSize() {
      return 8;
    }

    /**
     * 构造ResetFenceBuilder实例
     */
    @java.lang.SuppressWarnings("all")
    ResetFenceBuilder() {
    }

    /**
     *
     * @param fence 参数
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public ResetFence.ResetFenceBuilder fence(final int fence) {
      this.fence = fence;
      return this;
    }

    /**
     * 构建
     *
     * @return 处理结果
     */
    @java.lang.SuppressWarnings("all")
    public ResetFence build() {
      return new ResetFence(this.fence);
    }

    @java.lang.Override
    @java.lang.SuppressWarnings("all")
    public java.lang.String toString() {
      return "ResetFence.ResetFenceBuilder(fence=" + this.fence + ")";
    }
  }

  /**
   * 构造ResetFence实例
   *
   * @param fence fence
   */
  @java.lang.SuppressWarnings("all")
  ResetFence(final int fence) {
    this.fence = fence;
  }

  /**
   * 获取构建器
   *
   * @return 处理结果
   */
  @java.lang.SuppressWarnings("all")
  public static ResetFence.ResetFenceBuilder builder() {
    return new ResetFence.ResetFenceBuilder();
  }

  /**
   * 获取Fence
   *
   * @return 获取到的Fence
   */
  @java.lang.SuppressWarnings("all")
  public int getFence() {
    return this.fence;
  }

  @java.lang.Override
  @java.lang.SuppressWarnings("all")
  public boolean equals(final java.lang.Object o) {
    if (o == this) return true;
    if (!(o instanceof ResetFence)) return false;
    final ResetFence other = (ResetFence) o;
    if (this.getFence() != other.getFence()) return false;
    return true;
  }

  @java.lang.Override
  @java.lang.SuppressWarnings("all")
  public int hashCode() {
    final int PRIME = 59;
    int result = 1;
    result = result * PRIME + this.getFence();
    return result;
  }

  @java.lang.Override
  @java.lang.SuppressWarnings("all")
  public java.lang.String toString() {
    return "ResetFence(fence=" + this.getFence() + ")";
  }
}
