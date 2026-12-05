package com.github.moaxcp.x11.protocol.xproto;

import com.github.moaxcp.x11.protocol.OneWayRequest;
import com.github.moaxcp.x11.protocol.X11Input;
import com.github.moaxcp.x11.protocol.X11Output;
import java.io.IOException;

public final class CirculateWindow implements OneWayRequest {
  public static final String PLUGIN_NAME = "xproto";
  public static final byte OPCODE = 13;
  private final byte direction;
  private final int window;

  /**
   * 获取操作代码
   *
   * @return 获取到的操作代码
   */
  public byte getOpCode() {
    return OPCODE;
  }

  /**
   * 读取Circulate窗口
   *
   * @param in in
   * @return 处理结果
   * @throws IOException 异常
   */
  public static CirculateWindow readCirculateWindow(X11Input in) throws IOException {
    CirculateWindow.CirculateWindowBuilder javaBuilder = CirculateWindow.builder();
    byte direction = in.readCard8();
    short length = in.readCard16();
    int window = in.readCard32();
    javaBuilder.direction(direction);
    javaBuilder.window(window);
    return javaBuilder.build();
  }

  @Override
  public void write(byte majorOpcode, X11Output out) throws IOException {
    out.writeCard8((byte) (Byte.toUnsignedInt(OPCODE)));
    out.writeCard8(direction);
    out.writeCard16((short) getLength());
    out.writeCard32(window);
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


  public static class CirculateWindowBuilder {
    @java.lang.SuppressWarnings("all")
    private byte direction;
    @java.lang.SuppressWarnings("all")
    private int window;

    /**
     * 获取direction
     *
     * @param direction direction
     * @return 处理结果
     */
    public CirculateWindow.CirculateWindowBuilder direction(Circulate direction) {
      this.direction = (byte) direction.getValue();
      return this;
    }

    /**
     * 获取direction
     *
     * @param direction direction
     * @return 处理结果
     */
    public CirculateWindow.CirculateWindowBuilder direction(byte direction) {
      this.direction = direction;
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
     * 构造CirculateWindowBuilder实例
     */
    @java.lang.SuppressWarnings("all")
    CirculateWindowBuilder() {
    }

    /**
     *
     * @param window 窗口
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public CirculateWindow.CirculateWindowBuilder window(final int window) {
      this.window = window;
      return this;
    }

    /**
     * 构建
     *
     * @return 处理结果
     */
    @java.lang.SuppressWarnings("all")
    public CirculateWindow build() {
      return new CirculateWindow(this.direction, this.window);
    }

    @java.lang.Override
    @java.lang.SuppressWarnings("all")
    public java.lang.String toString() {
      return "CirculateWindow.CirculateWindowBuilder(direction=" + this.direction + ", window=" + this.window + ")";
    }
  }

  /**
   * 构造CirculateWindow实例
   *
   * @param direction direction
   * @param window 窗口
   */
  @java.lang.SuppressWarnings("all")
  CirculateWindow(final byte direction, final int window) {
    this.direction = direction;
    this.window = window;
  }

  /**
   * 获取构建器
   *
   * @return 处理结果
   */
  @java.lang.SuppressWarnings("all")
  public static CirculateWindow.CirculateWindowBuilder builder() {
    return new CirculateWindow.CirculateWindowBuilder();
  }

  /**
   * 获取Direction
   *
   * @return 获取到的Direction
   */
  @java.lang.SuppressWarnings("all")
  public byte getDirection() {
    return this.direction;
  }

  /**
   * 获取窗口
   *
   * @return 获取到的窗口
   */
  @java.lang.SuppressWarnings("all")
  public int getWindow() {
    return this.window;
  }

  @java.lang.Override
  @java.lang.SuppressWarnings("all")
  public boolean equals(final java.lang.Object o) {
    if (o == this) return true;
    if (!(o instanceof CirculateWindow)) return false;
    final CirculateWindow other = (CirculateWindow) o;
    if (this.getDirection() != other.getDirection()) return false;
    if (this.getWindow() != other.getWindow()) return false;
    return true;
  }

  @java.lang.Override
  @java.lang.SuppressWarnings("all")
  public int hashCode() {
    final int PRIME = 59;
    int result = 1;
    result = result * PRIME + this.getDirection();
    result = result * PRIME + this.getWindow();
    return result;
  }

  @java.lang.Override
  @java.lang.SuppressWarnings("all")
  public java.lang.String toString() {
    return "CirculateWindow(direction=" + this.getDirection() + ", window=" + this.getWindow() + ")";
  }
}
