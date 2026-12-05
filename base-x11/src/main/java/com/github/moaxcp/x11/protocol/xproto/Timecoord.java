package com.github.moaxcp.x11.protocol.xproto;

import com.github.moaxcp.x11.protocol.X11Input;
import com.github.moaxcp.x11.protocol.X11Output;
import com.github.moaxcp.x11.protocol.XStruct;
import java.io.IOException;

public final class Timecoord implements XStruct {
  public static final String PLUGIN_NAME = "xproto";
  private final int time;
  private final short x;
  private final short y;

  /**
   * 读取Timecoord
   *
   * @param in in
   * @return 处理结果
   * @throws IOException 异常
   */
  public static Timecoord readTimecoord(X11Input in) throws IOException {
    Timecoord.TimecoordBuilder javaBuilder = Timecoord.builder();
    int time = in.readCard32();
    short x = in.readInt16();
    short y = in.readInt16();
    javaBuilder.time(time);
    javaBuilder.x(x);
    javaBuilder.y(y);
    return javaBuilder.build();
  }

  @Override
  public void write(X11Output out) throws IOException {
    out.writeCard32(time);
    out.writeInt16(x);
    out.writeInt16(y);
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


  public static class TimecoordBuilder {
    @java.lang.SuppressWarnings("all")
    private int time;
    @java.lang.SuppressWarnings("all")
    private short x;
    @java.lang.SuppressWarnings("all")
    private short y;

    /**
     * 获取大小
     *
     * @return 获取到的大小
     */
    public int getSize() {
      return 8;
    }

    /**
     * 构造TimecoordBuilder实例
     */
    @java.lang.SuppressWarnings("all")
    TimecoordBuilder() {
    }

    /**
     *
     * @param time 时间
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public Timecoord.TimecoordBuilder time(final int time) {
      this.time = time;
      return this;
    }

    /**
     *
     * @param x 参数
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public Timecoord.TimecoordBuilder x(final short x) {
      this.x = x;
      return this;
    }

    /**
     *
     * @param y 参数
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public Timecoord.TimecoordBuilder y(final short y) {
      this.y = y;
      return this;
    }

    /**
     * 构建
     *
     * @return 处理结果
     */
    @java.lang.SuppressWarnings("all")
    public Timecoord build() {
      return new Timecoord(this.time, this.x, this.y);
    }

    @java.lang.Override
    @java.lang.SuppressWarnings("all")
    public java.lang.String toString() {
      return "Timecoord.TimecoordBuilder(time=" + this.time + ", x=" + this.x + ", y=" + this.y + ")";
    }
  }

  /**
   * 构造Timecoord实例
   *
   * @param time 时间
   * @param x 参数
   * @param y 参数
   */
  @java.lang.SuppressWarnings("all")
  Timecoord(final int time, final short x, final short y) {
    this.time = time;
    this.x = x;
    this.y = y;
  }

  /**
   * 获取构建器
   *
   * @return 处理结果
   */
  @java.lang.SuppressWarnings("all")
  public static Timecoord.TimecoordBuilder builder() {
    return new Timecoord.TimecoordBuilder();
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
   * 获取X
   *
   * @return 获取到的X
   */
  @java.lang.SuppressWarnings("all")
  public short getX() {
    return this.x;
  }

  /**
   * 获取Y
   *
   * @return 获取到的Y
   */
  @java.lang.SuppressWarnings("all")
  public short getY() {
    return this.y;
  }

  @java.lang.Override
  @java.lang.SuppressWarnings("all")
  public boolean equals(final java.lang.Object o) {
    if (o == this) return true;
    if (!(o instanceof Timecoord)) return false;
    final Timecoord other = (Timecoord) o;
    if (this.getTime() != other.getTime()) return false;
    if (this.getX() != other.getX()) return false;
    if (this.getY() != other.getY()) return false;
    return true;
  }

  @java.lang.Override
  @java.lang.SuppressWarnings("all")
  public int hashCode() {
    final int PRIME = 59;
    int result = 1;
    result = result * PRIME + this.getTime();
    result = result * PRIME + this.getX();
    result = result * PRIME + this.getY();
    return result;
  }

  @java.lang.Override
  @java.lang.SuppressWarnings("all")
  public java.lang.String toString() {
    return "Timecoord(time=" + this.getTime() + ", x=" + this.getX() + ", y=" + this.getY() + ")";
  }
}
