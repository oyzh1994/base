package com.github.moaxcp.x11.protocol.xproto;

import com.github.moaxcp.x11.protocol.OneWayRequest;
import com.github.moaxcp.x11.protocol.X11Input;
import com.github.moaxcp.x11.protocol.X11Output;
import java.io.IOException;

public final class CreateCursor implements OneWayRequest {
  public static final String PLUGIN_NAME = "xproto";
  public static final byte OPCODE = 93;
  private final int cid;
  private final int source;
  private final int mask;
  private final short foreRed;
  private final short foreGreen;
  private final short foreBlue;
  private final short backRed;
  private final short backGreen;
  private final short backBlue;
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
    byte[] pad1 = in.readPad(1);
    short length = in.readCard16();
    int cid = in.readCard32();
    int source = in.readCard32();
    int mask = in.readCard32();
    short foreRed = in.readCard16();
    short foreGreen = in.readCard16();
    short foreBlue = in.readCard16();
    short backRed = in.readCard16();
    short backGreen = in.readCard16();
    short backBlue = in.readCard16();
    short x = in.readCard16();
    short y = in.readCard16();
    javaBuilder.cid(cid);
    javaBuilder.source(source);
    javaBuilder.mask(mask);
    javaBuilder.foreRed(foreRed);
    javaBuilder.foreGreen(foreGreen);
    javaBuilder.foreBlue(foreBlue);
    javaBuilder.backRed(backRed);
    javaBuilder.backGreen(backGreen);
    javaBuilder.backBlue(backBlue);
    javaBuilder.x(x);
    javaBuilder.y(y);
    return javaBuilder.build();
  }

  @Override
  public void write(byte majorOpcode, X11Output out) throws IOException {
    out.writeCard8((byte) (Byte.toUnsignedInt(OPCODE)));
    out.writePad(1);
    out.writeCard16((short) getLength());
    out.writeCard32(cid);
    out.writeCard32(source);
    out.writeCard32(mask);
    out.writeCard16(foreRed);
    out.writeCard16(foreGreen);
    out.writeCard16(foreBlue);
    out.writeCard16(backRed);
    out.writeCard16(backGreen);
    out.writeCard16(backBlue);
    out.writeCard16(x);
    out.writeCard16(y);
  }

  @Override
  public int getSize() {
    return 32;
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
    private int mask;
    @java.lang.SuppressWarnings("all")
    private short foreRed;
    @java.lang.SuppressWarnings("all")
    private short foreGreen;
    @java.lang.SuppressWarnings("all")
    private short foreBlue;
    @java.lang.SuppressWarnings("all")
    private short backRed;
    @java.lang.SuppressWarnings("all")
    private short backGreen;
    @java.lang.SuppressWarnings("all")
    private short backBlue;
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
      return 32;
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
     * @param mask 参数
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public CreateCursor.CreateCursorBuilder mask(final int mask) {
      this.mask = mask;
      return this;
    }

    /**
     *
     * @param foreRed foreRed
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public CreateCursor.CreateCursorBuilder foreRed(final short foreRed) {
      this.foreRed = foreRed;
      return this;
    }

    /**
     *
     * @param foreGreen foreGreen
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public CreateCursor.CreateCursorBuilder foreGreen(final short foreGreen) {
      this.foreGreen = foreGreen;
      return this;
    }

    /**
     *
     * @param foreBlue foreBlue
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public CreateCursor.CreateCursorBuilder foreBlue(final short foreBlue) {
      this.foreBlue = foreBlue;
      return this;
    }

    /**
     *
     * @param backRed backRed
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public CreateCursor.CreateCursorBuilder backRed(final short backRed) {
      this.backRed = backRed;
      return this;
    }

    /**
     *
     * @param backGreen backGreen
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public CreateCursor.CreateCursorBuilder backGreen(final short backGreen) {
      this.backGreen = backGreen;
      return this;
    }

    /**
     *
     * @param backBlue backBlue
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public CreateCursor.CreateCursorBuilder backBlue(final short backBlue) {
      this.backBlue = backBlue;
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
      return new CreateCursor(this.cid, this.source, this.mask, this.foreRed, this.foreGreen, this.foreBlue, this.backRed, this.backGreen, this.backBlue, this.x, this.y);
    }

    @java.lang.Override
    @java.lang.SuppressWarnings("all")
    public java.lang.String toString() {
      return "CreateCursor.CreateCursorBuilder(cid=" + this.cid + ", source=" + this.source + ", mask=" + this.mask + ", foreRed=" + this.foreRed + ", foreGreen=" + this.foreGreen + ", foreBlue=" + this.foreBlue + ", backRed=" + this.backRed + ", backGreen=" + this.backGreen + ", backBlue=" + this.backBlue + ", x=" + this.x + ", y=" + this.y + ")";
    }
  }

  /**
   * 构造CreateCursor实例
   *
   * @param cid cid
   * @param source 来源
   * @param mask mask
   * @param foreRed foreRed
   * @param foreGreen foreGreen
   * @param foreBlue foreBlue
   * @param backRed backRed
   * @param backGreen backGreen
   * @param backBlue backBlue
   * @param x 参数
   * @param y 参数
   */
  @java.lang.SuppressWarnings("all")
  CreateCursor(final int cid, final int source, final int mask, final short foreRed, final short foreGreen, final short foreBlue, final short backRed, final short backGreen, final short backBlue, final short x, final short y) {
    this.cid = cid;
    this.source = source;
    this.mask = mask;
    this.foreRed = foreRed;
    this.foreGreen = foreGreen;
    this.foreBlue = foreBlue;
    this.backRed = backRed;
    this.backGreen = backGreen;
    this.backBlue = backBlue;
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
   * 获取Mask
   *
   * @return 获取到的Mask
   */
  @java.lang.SuppressWarnings("all")
  public int getMask() {
    return this.mask;
  }

  /**
   * 获取ForeRed
   *
   * @return 获取到的ForeRed
   */
  @java.lang.SuppressWarnings("all")
  public short getForeRed() {
    return this.foreRed;
  }

  /**
   * 获取ForeGreen
   *
   * @return 获取到的ForeGreen
   */
  @java.lang.SuppressWarnings("all")
  public short getForeGreen() {
    return this.foreGreen;
  }

  /**
   * 获取ForeBlue
   *
   * @return 获取到的ForeBlue
   */
  @java.lang.SuppressWarnings("all")
  public short getForeBlue() {
    return this.foreBlue;
  }

  /**
   * 获取BackRed
   *
   * @return 获取到的BackRed
   */
  @java.lang.SuppressWarnings("all")
  public short getBackRed() {
    return this.backRed;
  }

  /**
   * 获取BackGreen
   *
   * @return 获取到的BackGreen
   */
  @java.lang.SuppressWarnings("all")
  public short getBackGreen() {
    return this.backGreen;
  }

  /**
   * 获取BackBlue
   *
   * @return 获取到的BackBlue
   */
  @java.lang.SuppressWarnings("all")
  public short getBackBlue() {
    return this.backBlue;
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
    if (this.getMask() != other.getMask()) return false;
    if (this.getForeRed() != other.getForeRed()) return false;
    if (this.getForeGreen() != other.getForeGreen()) return false;
    if (this.getForeBlue() != other.getForeBlue()) return false;
    if (this.getBackRed() != other.getBackRed()) return false;
    if (this.getBackGreen() != other.getBackGreen()) return false;
    if (this.getBackBlue() != other.getBackBlue()) return false;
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
    result = result * PRIME + this.getMask();
    result = result * PRIME + this.getForeRed();
    result = result * PRIME + this.getForeGreen();
    result = result * PRIME + this.getForeBlue();
    result = result * PRIME + this.getBackRed();
    result = result * PRIME + this.getBackGreen();
    result = result * PRIME + this.getBackBlue();
    result = result * PRIME + this.getX();
    result = result * PRIME + this.getY();
    return result;
  }

  @java.lang.Override
  @java.lang.SuppressWarnings("all")
  public java.lang.String toString() {
    return "CreateCursor(cid=" + this.getCid() + ", source=" + this.getSource() + ", mask=" + this.getMask() + ", foreRed=" + this.getForeRed() + ", foreGreen=" + this.getForeGreen() + ", foreBlue=" + this.getForeBlue() + ", backRed=" + this.getBackRed() + ", backGreen=" + this.getBackGreen() + ", backBlue=" + this.getBackBlue() + ", x=" + this.getX() + ", y=" + this.getY() + ")";
  }
}
