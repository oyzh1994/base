package com.github.moaxcp.x11.protocol.composite;

import com.github.moaxcp.x11.protocol.OneWayRequest;
import com.github.moaxcp.x11.protocol.X11Input;
import com.github.moaxcp.x11.protocol.X11Output;
import java.io.IOException;

public final class UnredirectWindow implements OneWayRequest {
  public static final String PLUGIN_NAME = "composite";
  public static final byte OPCODE = 3;
  private final int window;
  private final byte update;

  /**
   * 获取操作代码
   *
   * @return 获取到的操作代码
   */
  public byte getOpCode() {
    return OPCODE;
  }

  /**
   * 读取Unredirect窗口
   *
   * @param in in
   * @return 处理结果
   * @throws IOException 异常
   */
  public static UnredirectWindow readUnredirectWindow(X11Input in) throws IOException {
    UnredirectWindow.UnredirectWindowBuilder javaBuilder = UnredirectWindow.builder();
    byte majorOpcode = in.readCard8();
    short length = in.readCard16();
    int window = in.readCard32();
    byte update = in.readCard8();
    byte[] pad5 = in.readPad(3);
    javaBuilder.window(window);
    javaBuilder.update(update);
    return javaBuilder.build();
  }

  @Override
  public void write(byte majorOpcode, X11Output out) throws IOException {
    out.writeCard8(majorOpcode);
    out.writeCard8((byte) (Byte.toUnsignedInt(OPCODE)));
    out.writeCard16((short) getLength());
    out.writeCard32(window);
    out.writeCard8(update);
    out.writePad(3);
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


  public static class UnredirectWindowBuilder {
    @java.lang.SuppressWarnings("all")
    private int window;
    @java.lang.SuppressWarnings("all")
    private byte update;

    /**
     * 更新
     *
     * @param update 更新
     * @return 处理结果
     */
    public UnredirectWindow.UnredirectWindowBuilder update(Redirect update) {
      this.update = (byte) update.getValue();
      return this;
    }

    /**
     * 更新
     *
     * @param update 更新
     * @return 处理结果
     */
    public UnredirectWindow.UnredirectWindowBuilder update(byte update) {
      this.update = update;
      return this;
    }

    /**
     * 获取大小
     *
     * @return 获取到的大小
     */
    public int getSize() {
      return 12;
    }

    /**
     * 构造UnredirectWindowBuilder实例
     */
    @java.lang.SuppressWarnings("all")
    UnredirectWindowBuilder() {
    }

    /**
     *
     * @param window 窗口
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public UnredirectWindow.UnredirectWindowBuilder window(final int window) {
      this.window = window;
      return this;
    }

    /**
     * 构建
     *
     * @return 处理结果
     */
    @java.lang.SuppressWarnings("all")
    public UnredirectWindow build() {
      return new UnredirectWindow(this.window, this.update);
    }

    @java.lang.Override
    @java.lang.SuppressWarnings("all")
    public java.lang.String toString() {
      return "UnredirectWindow.UnredirectWindowBuilder(window=" + this.window + ", update=" + this.update + ")";
    }
  }

  /**
   * 构造UnredirectWindow实例
   *
   * @param window 窗口
   * @param update 更新
   */
  @java.lang.SuppressWarnings("all")
  UnredirectWindow(final int window, final byte update) {
    this.window = window;
    this.update = update;
  }

  /**
   * 获取构建器
   *
   * @return 处理结果
   */
  @java.lang.SuppressWarnings("all")
  public static UnredirectWindow.UnredirectWindowBuilder builder() {
    return new UnredirectWindow.UnredirectWindowBuilder();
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
   * 获取更新
   *
   * @return 获取到的更新
   */
  @java.lang.SuppressWarnings("all")
  public byte getUpdate() {
    return this.update;
  }

  @java.lang.Override
  @java.lang.SuppressWarnings("all")
  public boolean equals(final java.lang.Object o) {
    if (o == this) return true;
    if (!(o instanceof UnredirectWindow)) return false;
    final UnredirectWindow other = (UnredirectWindow) o;
    if (this.getWindow() != other.getWindow()) return false;
    if (this.getUpdate() != other.getUpdate()) return false;
    return true;
  }

  @java.lang.Override
  @java.lang.SuppressWarnings("all")
  public int hashCode() {
    final int PRIME = 59;
    int result = 1;
    result = result * PRIME + this.getWindow();
    result = result * PRIME + this.getUpdate();
    return result;
  }

  @java.lang.Override
  @java.lang.SuppressWarnings("all")
  public java.lang.String toString() {
    return "UnredirectWindow(window=" + this.getWindow() + ", update=" + this.getUpdate() + ")";
  }
}
