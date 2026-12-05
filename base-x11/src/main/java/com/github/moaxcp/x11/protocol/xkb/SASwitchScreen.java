package com.github.moaxcp.x11.protocol.xkb;

import com.github.moaxcp.x11.protocol.X11Input;
import com.github.moaxcp.x11.protocol.X11Output;
import com.github.moaxcp.x11.protocol.XStruct;
import java.io.IOException;

public final class SASwitchScreen implements ActionUnion, XStruct {
  public static final String PLUGIN_NAME = "xkb";
  private final byte type;
  private final byte flags;
  private final byte newScreen;

  /**
   * 读取SASwitchScreen
   *
   * @param in in
   * @return 处理结果
   * @throws IOException 异常
   */
  public static SASwitchScreen readSASwitchScreen(X11Input in) throws IOException {
    SASwitchScreen.SASwitchScreenBuilder javaBuilder = SASwitchScreen.builder();
    byte type = in.readCard8();
    byte flags = in.readCard8();
    byte newScreen = in.readInt8();
    byte[] pad3 = in.readPad(5);
    javaBuilder.type(type);
    javaBuilder.flags(flags);
    javaBuilder.newScreen(newScreen);
    return javaBuilder.build();
  }

  @Override
  public void write(X11Output out) throws IOException {
    out.writeCard8(type);
    out.writeCard8(flags);
    out.writeInt8(newScreen);
    out.writePad(5);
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


  public static class SASwitchScreenBuilder {
    @java.lang.SuppressWarnings("all")
    private byte type;
    @java.lang.SuppressWarnings("all")
    private byte flags;
    @java.lang.SuppressWarnings("all")
    private byte newScreen;

    /**
     * 获取类型
     *
     * @param type 类型
     * @return 处理结果
     */
    public SASwitchScreen.SASwitchScreenBuilder type(SAType type) {
      this.type = (byte) type.getValue();
      return this;
    }

    /**
     * 获取类型
     *
     * @param type 类型
     * @return 处理结果
     */
    public SASwitchScreen.SASwitchScreenBuilder type(byte type) {
      this.type = type;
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
     * 构造SASwitchScreenBuilder实例
     */
    @java.lang.SuppressWarnings("all")
    SASwitchScreenBuilder() {
    }

    /**
     *
     * @param flags 参数
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public SASwitchScreen.SASwitchScreenBuilder flags(final byte flags) {
      this.flags = flags;
      return this;
    }

    /**
     *
     * @param newScreen newScreen
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public SASwitchScreen.SASwitchScreenBuilder newScreen(final byte newScreen) {
      this.newScreen = newScreen;
      return this;
    }

    /**
     * 构建
     *
     * @return 处理结果
     */
    @java.lang.SuppressWarnings("all")
    public SASwitchScreen build() {
      return new SASwitchScreen(this.type, this.flags, this.newScreen);
    }

    @java.lang.Override
    @java.lang.SuppressWarnings("all")
    public java.lang.String toString() {
      return "SASwitchScreen.SASwitchScreenBuilder(type=" + this.type + ", flags=" + this.flags + ", newScreen=" + this.newScreen + ")";
    }
  }

  /**
   * 构造SASwitchScreen实例
   *
   * @param type 类型
   * @param flags flags
   * @param newScreen newScreen
   */
  @java.lang.SuppressWarnings("all")
  SASwitchScreen(final byte type, final byte flags, final byte newScreen) {
    this.type = type;
    this.flags = flags;
    this.newScreen = newScreen;
  }

  /**
   * 获取构建器
   *
   * @return 处理结果
   */
  @java.lang.SuppressWarnings("all")
  public static SASwitchScreen.SASwitchScreenBuilder builder() {
    return new SASwitchScreen.SASwitchScreenBuilder();
  }

  /**
   * 获取类型
   *
   * @return 获取到的类型
   */
  @java.lang.SuppressWarnings("all")
  public byte getType() {
    return this.type;
  }

  /**
   * 获取Flags
   *
   * @return 获取到的Flags
   */
  @java.lang.SuppressWarnings("all")
  public byte getFlags() {
    return this.flags;
  }

  /**
   * 获取NewScreen
   *
   * @return 获取到的NewScreen
   */
  @java.lang.SuppressWarnings("all")
  public byte getNewScreen() {
    return this.newScreen;
  }

  @java.lang.Override
  @java.lang.SuppressWarnings("all")
  public boolean equals(final java.lang.Object o) {
    if (o == this) return true;
    if (!(o instanceof SASwitchScreen)) return false;
    final SASwitchScreen other = (SASwitchScreen) o;
    if (this.getType() != other.getType()) return false;
    if (this.getFlags() != other.getFlags()) return false;
    if (this.getNewScreen() != other.getNewScreen()) return false;
    return true;
  }

  @java.lang.Override
  @java.lang.SuppressWarnings("all")
  public int hashCode() {
    final int PRIME = 59;
    int result = 1;
    result = result * PRIME + this.getType();
    result = result * PRIME + this.getFlags();
    result = result * PRIME + this.getNewScreen();
    return result;
  }

  @java.lang.Override
  @java.lang.SuppressWarnings("all")
  public java.lang.String toString() {
    return "SASwitchScreen(type=" + this.getType() + ", flags=" + this.getFlags() + ", newScreen=" + this.getNewScreen() + ")";
  }
}
