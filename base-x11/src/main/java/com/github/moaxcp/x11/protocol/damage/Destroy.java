package com.github.moaxcp.x11.protocol.damage;

import com.github.moaxcp.x11.protocol.OneWayRequest;
import com.github.moaxcp.x11.protocol.X11Input;
import com.github.moaxcp.x11.protocol.X11Output;
import java.io.IOException;

public final class Destroy implements OneWayRequest {
  public static final String PLUGIN_NAME = "damage";
  public static final byte OPCODE = 2;
  private final int damage;

  /**
   * 获取操作代码
   *
   * @return 获取到的操作代码
   */
  public byte getOpCode() {
    return OPCODE;
  }

  /**
   * 读取Destroy
   *
   * @param in in
   * @return 处理结果
   * @throws IOException 异常
   */
  public static Destroy readDestroy(X11Input in) throws IOException {
    Destroy.DestroyBuilder javaBuilder = Destroy.builder();
    byte majorOpcode = in.readCard8();
    short length = in.readCard16();
    int damage = in.readCard32();
    javaBuilder.damage(damage);
    return javaBuilder.build();
  }

  @Override
  public void write(byte majorOpcode, X11Output out) throws IOException {
    out.writeCard8(majorOpcode);
    out.writeCard8((byte) (Byte.toUnsignedInt(OPCODE)));
    out.writeCard16((short) getLength());
    out.writeCard32(damage);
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


  public static class DestroyBuilder {
    @java.lang.SuppressWarnings("all")
    private int damage;

    /**
     * 获取大小
     *
     * @return 获取到的大小
     */
    public int getSize() {
      return 8;
    }

    /**
     * 构造DestroyBuilder实例
     */
    @java.lang.SuppressWarnings("all")
    DestroyBuilder() {
    }

    /**
     *
     * @param damage 参数
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public Destroy.DestroyBuilder damage(final int damage) {
      this.damage = damage;
      return this;
    }

    /**
     * 构建
     *
     * @return 处理结果
     */
    @java.lang.SuppressWarnings("all")
    public Destroy build() {
      return new Destroy(this.damage);
    }

    @java.lang.Override
    @java.lang.SuppressWarnings("all")
    public java.lang.String toString() {
      return "Destroy.DestroyBuilder(damage=" + this.damage + ")";
    }
  }

  /**
   * 构造Destroy实例
   *
   * @param damage damage
   */
  @java.lang.SuppressWarnings("all")
  Destroy(final int damage) {
    this.damage = damage;
  }

  /**
   * 获取构建器
   *
   * @return 处理结果
   */
  @java.lang.SuppressWarnings("all")
  public static Destroy.DestroyBuilder builder() {
    return new Destroy.DestroyBuilder();
  }

  /**
   * 获取Damage
   *
   * @return 获取到的Damage
   */
  @java.lang.SuppressWarnings("all")
  public int getDamage() {
    return this.damage;
  }

  @java.lang.Override
  @java.lang.SuppressWarnings("all")
  public boolean equals(final java.lang.Object o) {
    if (o == this) return true;
    if (!(o instanceof Destroy)) return false;
    final Destroy other = (Destroy) o;
    if (this.getDamage() != other.getDamage()) return false;
    return true;
  }

  @java.lang.Override
  @java.lang.SuppressWarnings("all")
  public int hashCode() {
    final int PRIME = 59;
    int result = 1;
    result = result * PRIME + this.getDamage();
    return result;
  }

  @java.lang.Override
  @java.lang.SuppressWarnings("all")
  public java.lang.String toString() {
    return "Destroy(damage=" + this.getDamage() + ")";
  }
}
