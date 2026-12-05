package com.github.moaxcp.x11.protocol.render;

import com.github.moaxcp.x11.protocol.X11Input;
import com.github.moaxcp.x11.protocol.X11Output;
import com.github.moaxcp.x11.protocol.XStruct;
import java.io.IOException;

public final class Animcursorelt implements XStruct {
  public static final String PLUGIN_NAME = "render";
  private final int cursor;
  private final int delay;

  /**
   * 读取Animcursorelt
   *
   * @param in in
   * @return 处理结果
   * @throws IOException 异常
   */
  public static Animcursorelt readAnimcursorelt(X11Input in) throws IOException {
    Animcursorelt.AnimcursoreltBuilder javaBuilder = Animcursorelt.builder();
    int cursor = in.readCard32();
    int delay = in.readCard32();
    javaBuilder.cursor(cursor);
    javaBuilder.delay(delay);
    return javaBuilder.build();
  }

  @Override
  public void write(X11Output out) throws IOException {
    out.writeCard32(cursor);
    out.writeCard32(delay);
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


  public static class AnimcursoreltBuilder {
    @java.lang.SuppressWarnings("all")
    private int cursor;
    @java.lang.SuppressWarnings("all")
    private int delay;

    /**
     * 获取大小
     *
     * @return 获取到的大小
     */
    public int getSize() {
      return 8;
    }

    /**
     * 构造AnimcursoreltBuilder实例
     */
    @java.lang.SuppressWarnings("all")
    AnimcursoreltBuilder() {
    }

    /**
     *
     * @param cursor 参数
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public Animcursorelt.AnimcursoreltBuilder cursor(final int cursor) {
      this.cursor = cursor;
      return this;
    }

    /**
     *
     * @param delay 延迟
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public Animcursorelt.AnimcursoreltBuilder delay(final int delay) {
      this.delay = delay;
      return this;
    }

    /**
     * 构建
     *
     * @return 处理结果
     */
    @java.lang.SuppressWarnings("all")
    public Animcursorelt build() {
      return new Animcursorelt(this.cursor, this.delay);
    }

    @java.lang.Override
    @java.lang.SuppressWarnings("all")
    public java.lang.String toString() {
      return "Animcursorelt.AnimcursoreltBuilder(cursor=" + this.cursor + ", delay=" + this.delay + ")";
    }
  }

  /**
   * 构造Animcursorelt实例
   *
   * @param cursor cursor
   * @param delay 延迟
   */
  @java.lang.SuppressWarnings("all")
  Animcursorelt(final int cursor, final int delay) {
    this.cursor = cursor;
    this.delay = delay;
  }

  /**
   * 获取构建器
   *
   * @return 处理结果
   */
  @java.lang.SuppressWarnings("all")
  public static Animcursorelt.AnimcursoreltBuilder builder() {
    return new Animcursorelt.AnimcursoreltBuilder();
  }

  /**
   * 获取Cursor
   *
   * @return 获取到的Cursor
   */
  @java.lang.SuppressWarnings("all")
  public int getCursor() {
    return this.cursor;
  }

  /**
   * 获取延迟
   *
   * @return 获取到的延迟
   */
  @java.lang.SuppressWarnings("all")
  public int getDelay() {
    return this.delay;
  }

  @java.lang.Override
  @java.lang.SuppressWarnings("all")
  public boolean equals(final java.lang.Object o) {
    if (o == this) return true;
    if (!(o instanceof Animcursorelt)) return false;
    final Animcursorelt other = (Animcursorelt) o;
    if (this.getCursor() != other.getCursor()) return false;
    if (this.getDelay() != other.getDelay()) return false;
    return true;
  }

  @java.lang.Override
  @java.lang.SuppressWarnings("all")
  public int hashCode() {
    final int PRIME = 59;
    int result = 1;
    result = result * PRIME + this.getCursor();
    result = result * PRIME + this.getDelay();
    return result;
  }

  @java.lang.Override
  @java.lang.SuppressWarnings("all")
  public java.lang.String toString() {
    return "Animcursorelt(cursor=" + this.getCursor() + ", delay=" + this.getDelay() + ")";
  }
}
