package com.github.moaxcp.x11.protocol.render;

import java.util.ArrayList;
import java.util.List;
import com.github.moaxcp.x11.protocol.OneWayRequest;
import com.github.moaxcp.x11.protocol.X11Input;
import com.github.moaxcp.x11.protocol.X11Output;
import com.github.moaxcp.x11.protocol.XObject;
import java.io.IOException;

public final class Trapezoids implements OneWayRequest {
  public static final String PLUGIN_NAME = "render";
  public static final byte OPCODE = 10;
  private final byte op;
  private final int src;
  private final int dst;
  private final int maskFormat;
  private final short srcX;
  private final short srcY;
  private final List<Trapezoid> traps;

  /**
   * 获取操作代码
   *
   * @return 获取到的操作代码
   */
  public byte getOpCode() {
    return OPCODE;
  }

  /**
   * 读取Trapezoids
   *
   * @param in in
   * @return 处理结果
   * @throws IOException 异常
   */
  public static Trapezoids readTrapezoids(X11Input in) throws IOException {
    Trapezoids.TrapezoidsBuilder javaBuilder = Trapezoids.builder();
    int javaStart = 1;
    byte majorOpcode = in.readCard8();
    javaStart += 1;
    short length = in.readCard16();
    javaStart += 2;
    byte op = in.readCard8();
    javaStart += 1;
    byte[] pad4 = in.readPad(3);
    javaStart += 3;
    int src = in.readCard32();
    javaStart += 4;
    int dst = in.readCard32();
    javaStart += 4;
    int maskFormat = in.readCard32();
    javaStart += 4;
    short srcX = in.readInt16();
    javaStart += 2;
    short srcY = in.readInt16();
    javaStart += 2;
    List<Trapezoid> traps = new ArrayList<>(Short.toUnsignedInt(length) - javaStart);
    while (javaStart < Short.toUnsignedInt(length) * 4) {
      Trapezoid baseObject = Trapezoid.readTrapezoid(in);
      traps.add(baseObject);
      javaStart += baseObject.getSize();
    }
    javaBuilder.op(op);
    javaBuilder.src(src);
    javaBuilder.dst(dst);
    javaBuilder.maskFormat(maskFormat);
    javaBuilder.srcX(srcX);
    javaBuilder.srcY(srcY);
    javaBuilder.traps(List.copyOf(traps));
    in.readPadAlign(javaBuilder.getSize());
    return javaBuilder.build();
  }

  @Override
  public void write(byte majorOpcode, X11Output out) throws IOException {
    out.writeCard8(majorOpcode);
    out.writeCard8((byte) (Byte.toUnsignedInt(OPCODE)));
    out.writeCard16((short) getLength());
    out.writeCard8(op);
    out.writePad(3);
    out.writeCard32(src);
    out.writeCard32(dst);
    out.writeCard32(maskFormat);
    out.writeInt16(srcX);
    out.writeInt16(srcY);
    for (Trapezoid t : traps) {
      t.write(out);
    }
    out.writePadAlign(getSize());
  }

  @Override
  public int getSize() {
    return 24 + XObject.sizeOf(traps);
  }

  /**
   * 获取Plugin名称
   *
   * @return 获取到的Plugin名称
   */
  public String getPluginName() {
    return PLUGIN_NAME;
  }


  public static class TrapezoidsBuilder {
    @java.lang.SuppressWarnings("all")
    private byte op;
    @java.lang.SuppressWarnings("all")
    private int src;
    @java.lang.SuppressWarnings("all")
    private int dst;
    @java.lang.SuppressWarnings("all")
    private int maskFormat;
    @java.lang.SuppressWarnings("all")
    private short srcX;
    @java.lang.SuppressWarnings("all")
    private short srcY;
    @java.lang.SuppressWarnings("all")
    private List<Trapezoid> traps;

    /**
     * 获取操作
     *
     * @param op 操作
     * @return 处理结果
     */
    public Trapezoids.TrapezoidsBuilder op(PictOp op) {
      this.op = (byte) op.getValue();
      return this;
    }

    /**
     * 获取操作
     *
     * @param op 操作
     * @return 处理结果
     */
    public Trapezoids.TrapezoidsBuilder op(byte op) {
      this.op = op;
      return this;
    }

    /**
     * 获取大小
     *
     * @return 获取到的大小
     */
    public int getSize() {
      return 24 + XObject.sizeOf(traps);
    }

    /**
     * 构造TrapezoidsBuilder实例
     */
    @java.lang.SuppressWarnings("all")
    TrapezoidsBuilder() {
    }

    /**
     *
     * @param src 参数
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public Trapezoids.TrapezoidsBuilder src(final int src) {
      this.src = src;
      return this;
    }

    /**
     *
     * @param dst 参数
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public Trapezoids.TrapezoidsBuilder dst(final int dst) {
      this.dst = dst;
      return this;
    }

    /**
     *
     * @param maskFormat mask格式
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public Trapezoids.TrapezoidsBuilder maskFormat(final int maskFormat) {
      this.maskFormat = maskFormat;
      return this;
    }

    /**
     *
     * @param srcX srcX
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public Trapezoids.TrapezoidsBuilder srcX(final short srcX) {
      this.srcX = srcX;
      return this;
    }

    /**
     *
     * @param srcY srcY
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public Trapezoids.TrapezoidsBuilder srcY(final short srcY) {
      this.srcY = srcY;
      return this;
    }

    /**
     *
     * @param traps 参数
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public Trapezoids.TrapezoidsBuilder traps(final List<Trapezoid> traps) {
      if (traps == null) {
        throw new java.lang.NullPointerException("traps is marked non-null but is null");
      }
      this.traps = traps;
      return this;
    }

    /**
     * 构建
     *
     * @return 处理结果
     */
    @java.lang.SuppressWarnings("all")
    public Trapezoids build() {
      return new Trapezoids(this.op, this.src, this.dst, this.maskFormat, this.srcX, this.srcY, this.traps);
    }

    @java.lang.Override
    @java.lang.SuppressWarnings("all")
    public java.lang.String toString() {
      return "Trapezoids.TrapezoidsBuilder(op=" + this.op + ", src=" + this.src + ", dst=" + this.dst + ", maskFormat=" + this.maskFormat + ", srcX=" + this.srcX + ", srcY=" + this.srcY + ", traps=" + this.traps + ")";
    }
  }

  /**
   * 构造Trapezoids实例
   *
   * @param op 操作
   * @param src src
   * @param dst dst
   * @param maskFormat mask格式
   * @param srcX srcX
   * @param srcY srcY
   * @param traps traps
   */
  @java.lang.SuppressWarnings("all")
  Trapezoids(final byte op, final int src, final int dst, final int maskFormat, final short srcX, final short srcY, final List<Trapezoid> traps) {
    if (traps == null) {
      throw new java.lang.NullPointerException("traps is marked non-null but is null");
    }
    this.op = op;
    this.src = src;
    this.dst = dst;
    this.maskFormat = maskFormat;
    this.srcX = srcX;
    this.srcY = srcY;
    this.traps = traps;
  }

  /**
   * 获取构建器
   *
   * @return 处理结果
   */
  @java.lang.SuppressWarnings("all")
  public static Trapezoids.TrapezoidsBuilder builder() {
    return new Trapezoids.TrapezoidsBuilder();
  }

  /**
   * 获取操作
   *
   * @return 获取到的操作
   */
  @java.lang.SuppressWarnings("all")
  public byte getOp() {
    return this.op;
  }

  /**
   * 获取Src
   *
   * @return 获取到的Src
   */
  @java.lang.SuppressWarnings("all")
  public int getSrc() {
    return this.src;
  }

  /**
   * 获取Dst
   *
   * @return 获取到的Dst
   */
  @java.lang.SuppressWarnings("all")
  public int getDst() {
    return this.dst;
  }

  /**
   * 获取Mask格式
   *
   * @return 获取到的Mask格式
   */
  @java.lang.SuppressWarnings("all")
  public int getMaskFormat() {
    return this.maskFormat;
  }

  /**
   * 获取SrcX
   *
   * @return 获取到的SrcX
   */
  @java.lang.SuppressWarnings("all")
  public short getSrcX() {
    return this.srcX;
  }

  /**
   * 获取SrcY
   *
   * @return 获取到的SrcY
   */
  @java.lang.SuppressWarnings("all")
  public short getSrcY() {
    return this.srcY;
  }

  /**
   * 获取Traps
   *
   * @return 获取到的Traps
   */
  @java.lang.SuppressWarnings("all")
  public List<Trapezoid> getTraps() {
    return this.traps;
  }

  @java.lang.Override
  @java.lang.SuppressWarnings("all")
  public boolean equals(final java.lang.Object o) {
    if (o == this) return true;
    if (!(o instanceof Trapezoids)) return false;
    final Trapezoids other = (Trapezoids) o;
    if (this.getOp() != other.getOp()) return false;
    if (this.getSrc() != other.getSrc()) return false;
    if (this.getDst() != other.getDst()) return false;
    if (this.getMaskFormat() != other.getMaskFormat()) return false;
    if (this.getSrcX() != other.getSrcX()) return false;
    if (this.getSrcY() != other.getSrcY()) return false;
    final java.lang.Object this$traps = this.getTraps();
    final java.lang.Object other$traps = other.getTraps();
    if (this$traps == null ? other$traps != null : !this$traps.equals(other$traps)) return false;
    return true;
  }

  @java.lang.Override
  @java.lang.SuppressWarnings("all")
  public int hashCode() {
    final int PRIME = 59;
    int result = 1;
    result = result * PRIME + this.getOp();
    result = result * PRIME + this.getSrc();
    result = result * PRIME + this.getDst();
    result = result * PRIME + this.getMaskFormat();
    result = result * PRIME + this.getSrcX();
    result = result * PRIME + this.getSrcY();
    final java.lang.Object $traps = this.getTraps();
    result = result * PRIME + ($traps == null ? 43 : $traps.hashCode());
    return result;
  }

  @java.lang.Override
  @java.lang.SuppressWarnings("all")
  public java.lang.String toString() {
    return "Trapezoids(op=" + this.getOp() + ", src=" + this.getSrc() + ", dst=" + this.getDst() + ", maskFormat=" + this.getMaskFormat() + ", srcX=" + this.getSrcX() + ", srcY=" + this.getSrcY() + ", traps=" + this.getTraps() + ")";
  }
}
