package com.github.moaxcp.x11.protocol.xproto;

import com.github.moaxcp.x11.protocol.OneWayRequest;
import com.github.moaxcp.x11.protocol.X11Input;
import com.github.moaxcp.x11.protocol.X11Output;
import java.io.IOException;

public final class AllowEvents implements OneWayRequest {
  public static final String PLUGIN_NAME = "xproto";
  public static final byte OPCODE = 35;
  private final byte mode;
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
   * 读取AllowEvents
   *
   * @param in in
   * @return 处理结果
   * @throws IOException 异常
   */
  public static AllowEvents readAllowEvents(X11Input in) throws IOException {
    AllowEvents.AllowEventsBuilder javaBuilder = AllowEvents.builder();
    byte mode = in.readCard8();
    short length = in.readCard16();
    int time = in.readCard32();
    javaBuilder.mode(mode);
    javaBuilder.time(time);
    return javaBuilder.build();
  }

  @Override
  public void write(byte majorOpcode, X11Output out) throws IOException {
    out.writeCard8((byte) (Byte.toUnsignedInt(OPCODE)));
    out.writeCard8(mode);
    out.writeCard16((short) getLength());
    out.writeCard32(time);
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


  public static class AllowEventsBuilder {
    @java.lang.SuppressWarnings("all")
    private byte mode;
    @java.lang.SuppressWarnings("all")
    private int time;

    /**
     * 获取模式
     *
     * @param mode 模式
     * @return 处理结果
     */
    public AllowEvents.AllowEventsBuilder mode(Allow mode) {
      this.mode = (byte) mode.getValue();
      return this;
    }

    /**
     * 获取模式
     *
     * @param mode 模式
     * @return 处理结果
     */
    public AllowEvents.AllowEventsBuilder mode(byte mode) {
      this.mode = mode;
      return this;
    }

    /**
     * 获取大小
     *
     * @return 获取到的大小
     */
    public int getSize() {
      return 8;
    }

    /**
     * 构造AllowEventsBuilder实例
     */
    @java.lang.SuppressWarnings("all")
    AllowEventsBuilder() {
    }

    /**
     *
     * @param time 时间
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public AllowEvents.AllowEventsBuilder time(final int time) {
      this.time = time;
      return this;
    }

    /**
     * 构建
     *
     * @return 处理结果
     */
    @java.lang.SuppressWarnings("all")
    public AllowEvents build() {
      return new AllowEvents(this.mode, this.time);
    }

    @java.lang.Override
    @java.lang.SuppressWarnings("all")
    public java.lang.String toString() {
      return "AllowEvents.AllowEventsBuilder(mode=" + this.mode + ", time=" + this.time + ")";
    }
  }

  /**
   * 构造AllowEvents实例
   *
   * @param mode 模式
   * @param time 时间
   */
  @java.lang.SuppressWarnings("all")
  AllowEvents(final byte mode, final int time) {
    this.mode = mode;
    this.time = time;
  }

  /**
   * 获取构建器
   *
   * @return 处理结果
   */
  @java.lang.SuppressWarnings("all")
  public static AllowEvents.AllowEventsBuilder builder() {
    return new AllowEvents.AllowEventsBuilder();
  }

  /**
   * 获取模式
   *
   * @return 获取到的模式
   */
  @java.lang.SuppressWarnings("all")
  public byte getMode() {
    return this.mode;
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
    if (!(o instanceof AllowEvents)) return false;
    final AllowEvents other = (AllowEvents) o;
    if (this.getMode() != other.getMode()) return false;
    if (this.getTime() != other.getTime()) return false;
    return true;
  }

  @java.lang.Override
  @java.lang.SuppressWarnings("all")
  public int hashCode() {
    final int PRIME = 59;
    int result = 1;
    result = result * PRIME + this.getMode();
    result = result * PRIME + this.getTime();
    return result;
  }

  @java.lang.Override
  @java.lang.SuppressWarnings("all")
  public java.lang.String toString() {
    return "AllowEvents(mode=" + this.getMode() + ", time=" + this.getTime() + ")";
  }
}
