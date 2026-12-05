package com.github.moaxcp.x11.protocol.xfixes;

import com.github.moaxcp.x11.protocol.OneWayRequest;
import com.github.moaxcp.x11.protocol.X11Input;
import com.github.moaxcp.x11.protocol.X11Output;
import java.io.IOException;

public final class CopyRegion implements OneWayRequest {
  public static final String PLUGIN_NAME = "xfixes";
  public static final byte OPCODE = 12;
  private final int source;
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
   * 读取复制Region
   *
   * @param in in
   * @return 处理结果
   * @throws IOException 异常
   */
  public static CopyRegion readCopyRegion(X11Input in) throws IOException {
    CopyRegion.CopyRegionBuilder javaBuilder = CopyRegion.builder();
    byte majorOpcode = in.readCard8();
    short length = in.readCard16();
    int source = in.readCard32();
    int destination = in.readCard32();
    javaBuilder.source(source);
    javaBuilder.destination(destination);
    return javaBuilder.build();
  }

  @Override
  public void write(byte majorOpcode, X11Output out) throws IOException {
    out.writeCard8(majorOpcode);
    out.writeCard8((byte) (Byte.toUnsignedInt(OPCODE)));
    out.writeCard16((short) getLength());
    out.writeCard32(source);
    out.writeCard32(destination);
  }

  @Override
  public int getSize() {
    return 12;
  }

  /**
   * 获取Plugin名称
   *
   * @return 获取到的Plugin名称
   */
  public String getPluginName() {
    return PLUGIN_NAME;
  }


  public static class CopyRegionBuilder {
    @java.lang.SuppressWarnings("all")
    private int source;
    @java.lang.SuppressWarnings("all")
    private int destination;

    /**
     * 获取大小
     *
     * @return 获取到的大小
     */
    public int getSize() {
      return 12;
    }

    /**
     * 构造CopyRegionBuilder实例
     */
    @java.lang.SuppressWarnings("all")
    CopyRegionBuilder() {
    }

    /**
     *
     * @param source 来源
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public CopyRegion.CopyRegionBuilder source(final int source) {
      this.source = source;
      return this;
    }

    /**
     *
     * @param destination 参数
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public CopyRegion.CopyRegionBuilder destination(final int destination) {
      this.destination = destination;
      return this;
    }

    /**
     * 构建
     *
     * @return 处理结果
     */
    @java.lang.SuppressWarnings("all")
    public CopyRegion build() {
      return new CopyRegion(this.source, this.destination);
    }

    @java.lang.Override
    @java.lang.SuppressWarnings("all")
    public java.lang.String toString() {
      return "CopyRegion.CopyRegionBuilder(source=" + this.source + ", destination=" + this.destination + ")";
    }
  }

  /**
   * 构造CopyRegion实例
   *
   * @param source 来源
   * @param destination destination
   */
  @java.lang.SuppressWarnings("all")
  CopyRegion(final int source, final int destination) {
    this.source = source;
    this.destination = destination;
  }

  /**
   * 获取构建器
   *
   * @return 处理结果
   */
  @java.lang.SuppressWarnings("all")
  public static CopyRegion.CopyRegionBuilder builder() {
    return new CopyRegion.CopyRegionBuilder();
  }

  /**
   * 获取来源
   *
   * @return 获取到的来源
   */
  @java.lang.SuppressWarnings("all")
  public int getSource() {
    return this.source;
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
    if (!(o instanceof CopyRegion)) return false;
    final CopyRegion other = (CopyRegion) o;
    if (this.getSource() != other.getSource()) return false;
    if (this.getDestination() != other.getDestination()) return false;
    return true;
  }

  @java.lang.Override
  @java.lang.SuppressWarnings("all")
  public int hashCode() {
    final int PRIME = 59;
    int result = 1;
    result = result * PRIME + this.getSource();
    result = result * PRIME + this.getDestination();
    return result;
  }

  @java.lang.Override
  @java.lang.SuppressWarnings("all")
  public java.lang.String toString() {
    return "CopyRegion(source=" + this.getSource() + ", destination=" + this.getDestination() + ")";
  }
}
