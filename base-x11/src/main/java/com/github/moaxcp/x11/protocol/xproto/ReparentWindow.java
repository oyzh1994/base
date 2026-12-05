package com.github.moaxcp.x11.protocol.xproto;

import com.github.moaxcp.x11.protocol.OneWayRequest;
import com.github.moaxcp.x11.protocol.X11Input;
import com.github.moaxcp.x11.protocol.X11Output;
import java.io.IOException;

public final class ReparentWindow implements OneWayRequest {
  public static final String PLUGIN_NAME = "xproto";
  public static final byte OPCODE = 7;
  private final int window;
  private final int parent;
  private final short x;
  private final short y;

  /**
   * 获取操作代码
   *
   * @return 获取到的操作代码
   */
  public byte getOpCode() {
    return OPCODE;
  }

  /**
   * 读取Reparent窗口
   *
   * @param in in
   * @return 处理结果
   * @throws IOException 异常
   */
  public static ReparentWindow readReparentWindow(X11Input in) throws IOException {
    ReparentWindow.ReparentWindowBuilder javaBuilder = ReparentWindow.builder();
    byte[] pad1 = in.readPad(1);
    short length = in.readCard16();
    int window = in.readCard32();
    int parent = in.readCard32();
    short x = in.readInt16();
    short y = in.readInt16();
    javaBuilder.window(window);
    javaBuilder.parent(parent);
    javaBuilder.x(x);
    javaBuilder.y(y);
    return javaBuilder.build();
  }

  @Override
  public void write(byte majorOpcode, X11Output out) throws IOException {
    out.writeCard8((byte) (Byte.toUnsignedInt(OPCODE)));
    out.writePad(1);
    out.writeCard16((short) getLength());
    out.writeCard32(window);
    out.writeCard32(parent);
    out.writeInt16(x);
    out.writeInt16(y);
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


  public static class ReparentWindowBuilder {
    @java.lang.SuppressWarnings("all")
    private int window;
    @java.lang.SuppressWarnings("all")
    private int parent;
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
      return 16;
    }

    /**
     * 构造ReparentWindowBuilder实例
     */
    @java.lang.SuppressWarnings("all")
    ReparentWindowBuilder() {
    }

    /**
     *
     * @param window 窗口
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public ReparentWindow.ReparentWindowBuilder window(final int window) {
      this.window = window;
      return this;
    }

    /**
     *
     * @param parent 父级
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public ReparentWindow.ReparentWindowBuilder parent(final int parent) {
      this.parent = parent;
      return this;
    }

    /**
     *
     * @param x 参数
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public ReparentWindow.ReparentWindowBuilder x(final short x) {
      this.x = x;
      return this;
    }

    /**
     *
     * @param y 参数
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public ReparentWindow.ReparentWindowBuilder y(final short y) {
      this.y = y;
      return this;
    }

    /**
     * 构建
     *
     * @return 处理结果
     */
    @java.lang.SuppressWarnings("all")
    public ReparentWindow build() {
      return new ReparentWindow(this.window, this.parent, this.x, this.y);
    }

    @java.lang.Override
    @java.lang.SuppressWarnings("all")
    public java.lang.String toString() {
      return "ReparentWindow.ReparentWindowBuilder(window=" + this.window + ", parent=" + this.parent + ", x=" + this.x + ", y=" + this.y + ")";
    }
  }

  /**
   * 构造ReparentWindow实例
   *
   * @param window 窗口
   * @param parent 父级
   * @param x 参数
   * @param y 参数
   */
  @java.lang.SuppressWarnings("all")
  ReparentWindow(final int window, final int parent, final short x, final short y) {
    this.window = window;
    this.parent = parent;
    this.x = x;
    this.y = y;
  }

  /**
   * 获取构建器
   *
   * @return 处理结果
   */
  @java.lang.SuppressWarnings("all")
  public static ReparentWindow.ReparentWindowBuilder builder() {
    return new ReparentWindow.ReparentWindowBuilder();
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

  /**
   * 获取父级
   *
   * @return 获取到的父级
   */
  @java.lang.SuppressWarnings("all")
  public int getParent() {
    return this.parent;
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
    if (!(o instanceof ReparentWindow)) return false;
    final ReparentWindow other = (ReparentWindow) o;
    if (this.getWindow() != other.getWindow()) return false;
    if (this.getParent() != other.getParent()) return false;
    if (this.getX() != other.getX()) return false;
    if (this.getY() != other.getY()) return false;
    return true;
  }

  @java.lang.Override
  @java.lang.SuppressWarnings("all")
  public int hashCode() {
    final int PRIME = 59;
    int result = 1;
    result = result * PRIME + this.getWindow();
    result = result * PRIME + this.getParent();
    result = result * PRIME + this.getX();
    result = result * PRIME + this.getY();
    return result;
  }

  @java.lang.Override
  @java.lang.SuppressWarnings("all")
  public java.lang.String toString() {
    return "ReparentWindow(window=" + this.getWindow() + ", parent=" + this.getParent() + ", x=" + this.getX() + ", y=" + this.getY() + ")";
  }
}
