package com.github.moaxcp.x11.protocol.sync;

import com.github.moaxcp.x11.protocol.OneWayRequest;
import com.github.moaxcp.x11.protocol.X11Input;
import com.github.moaxcp.x11.protocol.X11Output;
import java.io.IOException;

public final class AwaitFence implements OneWayRequest {
  public static final String PLUGIN_NAME = "sync";
  public static final byte OPCODE = 19;
  private final int[] fenceList;

  /**
   * 获取操作代码
   *
   * @return 获取到的操作代码
   */
  public byte getOpCode() {
    return OPCODE;
  }

  /**
   * 读取AwaitFence
   *
   * @param in in
   * @return 处理结果
   * @throws IOException 异常
   */
  public static AwaitFence readAwaitFence(X11Input in) throws IOException {
    AwaitFence.AwaitFenceBuilder javaBuilder = AwaitFence.builder();
    int javaStart = 1;
    byte majorOpcode = in.readCard8();
    javaStart += 1;
    short length = in.readCard16();
    javaStart += 2;
    int[] fenceList = in.readCard32(Short.toUnsignedInt(length) - javaStart);
    javaBuilder.fenceList(fenceList);
    in.readPadAlign(javaBuilder.getSize());
    return javaBuilder.build();
  }

  @Override
  public void write(byte majorOpcode, X11Output out) throws IOException {
    out.writeCard8(majorOpcode);
    out.writeCard8((byte) (Byte.toUnsignedInt(OPCODE)));
    out.writeCard16((short) getLength());
    out.writeCard32(fenceList);
    out.writePadAlign(getSize());
  }

  @Override
  public int getSize() {
    return 4 + 4 * fenceList.length;
  }

  /**
   * 获取Plugin名称
   *
   * @return 获取到的Plugin名称
   */
  public String getPluginName() {
    return PLUGIN_NAME;
  }


  public static class AwaitFenceBuilder {
    @java.lang.SuppressWarnings("all")
    private int[] fenceList;

    /**
     * 获取大小
     *
     * @return 获取到的大小
     */
    public int getSize() {
      return 4 + 4 * fenceList.length;
    }

    /**
     * 构造AwaitFenceBuilder实例
     */
    @java.lang.SuppressWarnings("all")
    AwaitFenceBuilder() {
    }

    /**
     *
     * @param fenceList fence列表
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public AwaitFence.AwaitFenceBuilder fenceList(final int[] fenceList) {
      if (fenceList == null) {
        throw new java.lang.NullPointerException("fenceList is marked non-null but is null");
      }
      this.fenceList = fenceList;
      return this;
    }

    /**
     * 构建
     *
     * @return 处理结果
     */
    @java.lang.SuppressWarnings("all")
    public AwaitFence build() {
      return new AwaitFence(this.fenceList);
    }

    @java.lang.Override
    @java.lang.SuppressWarnings("all")
    public java.lang.String toString() {
      return "AwaitFence.AwaitFenceBuilder(fenceList=" + java.util.Arrays.toString(this.fenceList) + ")";
    }
  }

  /**
   * 构造AwaitFence实例
   *
   * @param fenceList fence列表
   */
  @java.lang.SuppressWarnings("all")
  AwaitFence(final int[] fenceList) {
    if (fenceList == null) {
      throw new java.lang.NullPointerException("fenceList is marked non-null but is null");
    }
    this.fenceList = fenceList;
  }

  /**
   * 获取构建器
   *
   * @return 处理结果
   */
  @java.lang.SuppressWarnings("all")
  public static AwaitFence.AwaitFenceBuilder builder() {
    return new AwaitFence.AwaitFenceBuilder();
  }

  /**
   * 获取Fence列表
   *
   * @return 获取到的Fence列表
   */
  @java.lang.SuppressWarnings("all")
  public int[] getFenceList() {
    return this.fenceList;
  }

  @java.lang.Override
  @java.lang.SuppressWarnings("all")
  public boolean equals(final java.lang.Object o) {
    if (o == this) return true;
    if (!(o instanceof AwaitFence)) return false;
    final AwaitFence other = (AwaitFence) o;
    if (!java.util.Arrays.equals(this.getFenceList(), other.getFenceList())) return false;
    return true;
  }

  @java.lang.Override
  @java.lang.SuppressWarnings("all")
  public int hashCode() {
    final int PRIME = 59;
    int result = 1;
    result = result * PRIME + java.util.Arrays.hashCode(this.getFenceList());
    return result;
  }

  @java.lang.Override
  @java.lang.SuppressWarnings("all")
  public java.lang.String toString() {
    return "AwaitFence(fenceList=" + java.util.Arrays.toString(this.getFenceList()) + ")";
  }
}
