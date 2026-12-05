package com.github.moaxcp.x11.protocol.render;

import com.github.moaxcp.x11.protocol.OneWayRequest;
import com.github.moaxcp.x11.protocol.X11Input;
import com.github.moaxcp.x11.protocol.X11Output;
import java.io.IOException;

public final class CreateCursor implements OneWayRequest {
  public static final String PLUGIN_NAME = "render";
  public static final byte OPCODE = 27;
  private final int cid;
  private final int source;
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
   * 读取创建Cursor
   *
   * @param in in
   * @return 处理结果
   * @throws IOException 异常
   */
  public static CreateCursor readCreateCursor(X11Input in) throws IOException {
    CreateCursor.CreateCursorBuilder javaBuilder = CreateCursor.builder();
    byte majorOpcode = in.readCard8();
    short length = in.readCard16();
    int cid = in.readCard32();
    int source = in.readCard32();
    short x = in.readCard16();
    short y = in.readCard16();
    javaBuilder.cid(cid);
    javaBuilder.source(source);
    javaBuilder.x(x);
    javaBuilder.y(y);
    return javaBuilder.build();
  }

  @Override
  public void write(byte majorOpcode, X11Output out) throws IOException {
    out.writeCard8(majorOpcode);
    out.writeCard8((byte) (Byte.toUnsignedInt(OPCODE)));
    out.writeCard16((short) getLength());
    out.writeCard32(cid);
    out.writeCard32(source);
    out.writeCard16(x);
    out.writeCard16(y);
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


  public static class CreateCursorBuilder {
    @java.lang.SuppressWarnings("all")
    private int cid;
    @java.lang.SuppressWarnings("all")
    private int source;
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
     * 构造CreateCursorBuilder实例
     */
    @java.lang.SuppressWarnings("all")
    CreateCursorBuilder() {
    }

    /**
     *
     * @param cid 参数
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public CreateCursor.CreateCursorBuilder cid(final int cid) {
      this.cid = cid;
      return this;
    }

    /**
     *
     * @param source 来源
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public CreateCursor.CreateCursorBuilder source(final int source) {
      this.source = source;
      return this;
    }

    /**
     *
     * @param x 参数
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public CreateCursor.CreateCursorBuilder x(final short x) {
      this.x = x;
      return this;
    }

    /**
     *
     * @param y 参数
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public CreateCursor.CreateCursorBuilder y(final short y) {
      this.y = y;
      return this;
    }

    /**
     * 构建
     *
     * @return 处理结果
     */
    @java.lang.SuppressWarnings("all")
    public CreateCursor build() {
      return new CreateCursor(this.cid, this.source, this.x, this.y);
    }

    @java.lang.Override
    @java.lang.SuppressWarnings("all")
    public java.lang.String toString() {
      return "CreateCursor.CreateCursorBuilder(cid=" + this.cid + ", source=" + this.source + ", x=" + this.x + ", y=" + this.y + ")";
    }
  }

  /**
   * 构造CreateCursor实例
   *
   * @param cid cid
   * @param source 来源
   * @param x 参数
   * @param y 参数
   */
  @java.lang.SuppressWarnings("all")
  CreateCursor(final int cid, final int source, final short x, final short y) {
    this.cid = cid;
    this.source = source;
    this.x = x;
    this.y = y;
  }

  /**
   * 获取构建器
   *
   * @return 处理结果
   */
  @java.lang.SuppressWarnings("all")
  public static CreateCursor.CreateCursorBuilder builder() {
    return new CreateCursor.CreateCursorBuilder();
  }

  /**
   * 获取Cid
   *
   * @return 获取到的Cid
   */
  @java.lang.SuppressWarnings("all")
  public int getCid() {
    return this.cid;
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
    if (!(o instanceof CreateCursor)) return false;
    final CreateCursor other = (CreateCursor) o;
    if (this.getCid() != other.getCid()) return false;
    if (this.getSource() != other.getSource()) return false;
    if (this.getX() != other.getX()) return false;
    if (this.getY() != other.getY()) return false;
    return true;
  }

  @java.lang.Override
  @java.lang.SuppressWarnings("all")
  public int hashCode() {
    final int PRIME = 59;
    int result = 1;
    result = result * PRIME + this.getCid();
    result = result * PRIME + this.getSource();
    result = result * PRIME + this.getX();
    result = result * PRIME + this.getY();
    return result;
  }

  @java.lang.Override
  @java.lang.SuppressWarnings("all")
  public java.lang.String toString() {
    return "CreateCursor(cid=" + this.getCid() + ", source=" + this.getSource() + ", x=" + this.getX() + ", y=" + this.getY() + ")";
  }
}
