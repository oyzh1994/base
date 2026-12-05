package com.github.moaxcp.x11.protocol.xfixes;

import com.github.moaxcp.x11.protocol.OneWayRequest;
import com.github.moaxcp.x11.protocol.X11Input;
import com.github.moaxcp.x11.protocol.X11Output;
import java.io.IOException;

public final class SubtractRegion implements OneWayRequest {
  public static final String PLUGIN_NAME = "xfixes";
  public static final byte OPCODE = 15;
  private final int source1;
  private final int source2;
  private final int destination;

  /**
   * 获取操作代码
   *
   * @return 获取到的操作代码
   */
  public byte getOpCode() {
    return OPCODE;
  }

  /**
   * 读取SubtractRegion
   *
   * @param in in
   * @return 处理结果
   * @throws IOException 异常
   */
  public static SubtractRegion readSubtractRegion(X11Input in) throws IOException {
    SubtractRegion.SubtractRegionBuilder javaBuilder = SubtractRegion.builder();
    byte majorOpcode = in.readCard8();
    short length = in.readCard16();
    int source1 = in.readCard32();
    int source2 = in.readCard32();
    int destination = in.readCard32();
    javaBuilder.source1(source1);
    javaBuilder.source2(source2);
    javaBuilder.destination(destination);
    return javaBuilder.build();
  }

  @Override
  public void write(byte majorOpcode, X11Output out) throws IOException {
    out.writeCard8(majorOpcode);
    out.writeCard8((byte) (Byte.toUnsignedInt(OPCODE)));
    out.writeCard16((short) getLength());
    out.writeCard32(source1);
    out.writeCard32(source2);
    out.writeCard32(destination);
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


  public static class SubtractRegionBuilder {
    @java.lang.SuppressWarnings("all")
    private int source1;
    @java.lang.SuppressWarnings("all")
    private int source2;
    @java.lang.SuppressWarnings("all")
    private int destination;

    /**
     * 获取大小
     *
     * @return 获取到的大小
     */
    public int getSize() {
      return 16;
    }

    /**
     * 构造SubtractRegionBuilder实例
     */
    @java.lang.SuppressWarnings("all")
    SubtractRegionBuilder() {
    }

    /**
     *
     * @param source1 参数
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public SubtractRegion.SubtractRegionBuilder source1(final int source1) {
      this.source1 = source1;
      return this;
    }

    /**
     *
     * @param source2 参数
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public SubtractRegion.SubtractRegionBuilder source2(final int source2) {
      this.source2 = source2;
      return this;
    }

    /**
     *
     * @param destination 参数
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public SubtractRegion.SubtractRegionBuilder destination(final int destination) {
      this.destination = destination;
      return this;
    }

    /**
     * 构建
     *
     * @return 处理结果
     */
    @java.lang.SuppressWarnings("all")
    public SubtractRegion build() {
      return new SubtractRegion(this.source1, this.source2, this.destination);
    }

    @java.lang.Override
    @java.lang.SuppressWarnings("all")
    public java.lang.String toString() {
      return "SubtractRegion.SubtractRegionBuilder(source1=" + this.source1 + ", source2=" + this.source2 + ", destination=" + this.destination + ")";
    }
  }

  /**
   * 构造SubtractRegion实例
   *
   * @param source1 source1
   * @param source2 source2
   * @param destination destination
   */
  @java.lang.SuppressWarnings("all")
  SubtractRegion(final int source1, final int source2, final int destination) {
    this.source1 = source1;
    this.source2 = source2;
    this.destination = destination;
  }

  /**
   * 获取构建器
   *
   * @return 处理结果
   */
  @java.lang.SuppressWarnings("all")
  public static SubtractRegion.SubtractRegionBuilder builder() {
    return new SubtractRegion.SubtractRegionBuilder();
  }

  /**
   * 获取Source1
   *
   * @return 获取到的Source1
   */
  @java.lang.SuppressWarnings("all")
  public int getSource1() {
    return this.source1;
  }

  /**
   * 获取Source2
   *
   * @return 获取到的Source2
   */
  @java.lang.SuppressWarnings("all")
  public int getSource2() {
    return this.source2;
  }

  /**
   * 获取Destination
   *
   * @return 获取到的Destination
   */
  @java.lang.SuppressWarnings("all")
  public int getDestination() {
    return this.destination;
  }

  @java.lang.Override
  @java.lang.SuppressWarnings("all")
  public boolean equals(final java.lang.Object o) {
    if (o == this) return true;
    if (!(o instanceof SubtractRegion)) return false;
    final SubtractRegion other = (SubtractRegion) o;
    if (this.getSource1() != other.getSource1()) return false;
    if (this.getSource2() != other.getSource2()) return false;
    if (this.getDestination() != other.getDestination()) return false;
    return true;
  }

  @java.lang.Override
  @java.lang.SuppressWarnings("all")
  public int hashCode() {
    final int PRIME = 59;
    int result = 1;
    result = result * PRIME + this.getSource1();
    result = result * PRIME + this.getSource2();
    result = result * PRIME + this.getDestination();
    return result;
  }

  @java.lang.Override
  @java.lang.SuppressWarnings("all")
  public java.lang.String toString() {
    return "SubtractRegion(source1=" + this.getSource1() + ", source2=" + this.getSource2() + ", destination=" + this.getDestination() + ")";
  }
}
