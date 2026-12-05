package com.github.moaxcp.x11.protocol.xproto;

import com.github.moaxcp.x11.protocol.OneWayRequest;
import com.github.moaxcp.x11.protocol.X11Input;
import com.github.moaxcp.x11.protocol.X11Output;
import java.io.IOException;

public final class PolyText16 implements OneWayRequest {
  public static final String PLUGIN_NAME = "xproto";
  public static final byte OPCODE = 75;
  private final int drawable;
  private final int gc;
  private final short x;
  private final short y;
  private final byte[] items;

  /**
   * 获取操作代码
   *
   * @return 获取到的操作代码
   */
  public byte getOpCode() {
    return OPCODE;
  }

  /**
   * 读取PolyText16
   *
   * @param in in
   * @return 处理结果
   * @throws IOException 异常
   */
  public static PolyText16 readPolyText16(X11Input in) throws IOException {
    PolyText16.PolyText16Builder javaBuilder = PolyText16.builder();
    int javaStart = 1;
    byte[] pad1 = in.readPad(1);
    javaStart += 1;
    short length = in.readCard16();
    javaStart += 2;
    int drawable = in.readCard32();
    javaStart += 4;
    int gc = in.readCard32();
    javaStart += 4;
    short x = in.readInt16();
    javaStart += 2;
    short y = in.readInt16();
    javaStart += 2;
    byte[] items = in.readByte(Short.toUnsignedInt(length) - javaStart);
    javaBuilder.drawable(drawable);
    javaBuilder.gc(gc);
    javaBuilder.x(x);
    javaBuilder.y(y);
    javaBuilder.items(items);
    in.readPadAlign(javaBuilder.getSize());
    return javaBuilder.build();
  }

  @Override
  public void write(byte majorOpcode, X11Output out) throws IOException {
    out.writeCard8((byte) (Byte.toUnsignedInt(OPCODE)));
    out.writePad(1);
    out.writeCard16((short) getLength());
    out.writeCard32(drawable);
    out.writeCard32(gc);
    out.writeInt16(x);
    out.writeInt16(y);
    out.writeByte(items);
    out.writePadAlign(getSize());
  }

  @Override
  public int getSize() {
    return 16 + 1 * items.length;
  }

  /**
   * 获取Plugin名称
   *
   * @return 获取到的Plugin名称
   */
  public String getPluginName() {
    return PLUGIN_NAME;
  }


  public static class PolyText16Builder {
    @java.lang.SuppressWarnings("all")
    private int drawable;
    @java.lang.SuppressWarnings("all")
    private int gc;
    @java.lang.SuppressWarnings("all")
    private short x;
    @java.lang.SuppressWarnings("all")
    private short y;
    @java.lang.SuppressWarnings("all")
    private byte[] items;

    /**
     * 获取大小
     *
     * @return 获取到的大小
     */
    public int getSize() {
      return 16 + 1 * items.length;
    }

    /**
     * 构造PolyText16Builder实例
     */
    @java.lang.SuppressWarnings("all")
    PolyText16Builder() {
    }

    /**
     *
     * @param drawable 参数
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public PolyText16.PolyText16Builder drawable(final int drawable) {
      this.drawable = drawable;
      return this;
    }

    /**
     *
     * @param gc 参数
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public PolyText16.PolyText16Builder gc(final int gc) {
      this.gc = gc;
      return this;
    }

    /**
     *
     * @param x 参数
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public PolyText16.PolyText16Builder x(final short x) {
      this.x = x;
      return this;
    }

    /**
     *
     * @param y 参数
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public PolyText16.PolyText16Builder y(final short y) {
      this.y = y;
      return this;
    }

    /**
     *
     * @param items 参数
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public PolyText16.PolyText16Builder items(final byte[] items) {
      if (items == null) {
        throw new java.lang.NullPointerException("items is marked non-null but is null");
      }
      this.items = items;
      return this;
    }

    /**
     * 构建
     *
     * @return 处理结果
     */
    @java.lang.SuppressWarnings("all")
    public PolyText16 build() {
      return new PolyText16(this.drawable, this.gc, this.x, this.y, this.items);
    }

    @java.lang.Override
    @java.lang.SuppressWarnings("all")
    public java.lang.String toString() {
      return "PolyText16.PolyText16Builder(drawable=" + this.drawable + ", gc=" + this.gc + ", x=" + this.x + ", y=" + this.y + ", items=" + java.util.Arrays.toString(this.items) + ")";
    }
  }

  /**
   * 构造PolyText16实例
   *
   * @param drawable drawable
   * @param gc gc
   * @param x 参数
   * @param y 参数
   * @param items items
   */
  @java.lang.SuppressWarnings("all")
  PolyText16(final int drawable, final int gc, final short x, final short y, final byte[] items) {
    if (items == null) {
      throw new java.lang.NullPointerException("items is marked non-null but is null");
    }
    this.drawable = drawable;
    this.gc = gc;
    this.x = x;
    this.y = y;
    this.items = items;
  }

  /**
   * 获取构建器
   *
   * @return 处理结果
   */
  @java.lang.SuppressWarnings("all")
  public static PolyText16.PolyText16Builder builder() {
    return new PolyText16.PolyText16Builder();
  }

  /**
   * 获取Drawable
   *
   * @return 获取到的Drawable
   */
  @java.lang.SuppressWarnings("all")
  public int getDrawable() {
    return this.drawable;
  }

  /**
   * 获取Gc
   *
   * @return 获取到的Gc
   */
  @java.lang.SuppressWarnings("all")
  public int getGc() {
    return this.gc;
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

  /**
   * 获取Items
   *
   * @return 获取到的Items
   */
  @java.lang.SuppressWarnings("all")
  public byte[] getItems() {
    return this.items;
  }

  @java.lang.Override
  @java.lang.SuppressWarnings("all")
  public boolean equals(final java.lang.Object o) {
    if (o == this) return true;
    if (!(o instanceof PolyText16)) return false;
    final PolyText16 other = (PolyText16) o;
    if (this.getDrawable() != other.getDrawable()) return false;
    if (this.getGc() != other.getGc()) return false;
    if (this.getX() != other.getX()) return false;
    if (this.getY() != other.getY()) return false;
    if (!java.util.Arrays.equals(this.getItems(), other.getItems())) return false;
    return true;
  }

  @java.lang.Override
  @java.lang.SuppressWarnings("all")
  public int hashCode() {
    final int PRIME = 59;
    int result = 1;
    result = result * PRIME + this.getDrawable();
    result = result * PRIME + this.getGc();
    result = result * PRIME + this.getX();
    result = result * PRIME + this.getY();
    result = result * PRIME + java.util.Arrays.hashCode(this.getItems());
    return result;
  }

  @java.lang.Override
  @java.lang.SuppressWarnings("all")
  public java.lang.String toString() {
    return "PolyText16(drawable=" + this.getDrawable() + ", gc=" + this.getGc() + ", x=" + this.getX() + ", y=" + this.getY() + ", items=" + java.util.Arrays.toString(this.getItems()) + ")";
  }
}
