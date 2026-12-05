package com.github.moaxcp.x11.protocol.xproto;

import com.github.moaxcp.x11.protocol.OneWayRequest;
import com.github.moaxcp.x11.protocol.X11Input;
import com.github.moaxcp.x11.protocol.X11Output;
import java.io.IOException;

public final class CopyGC implements OneWayRequest {
  public static final String PLUGIN_NAME = "xproto";
  public static final byte OPCODE = 57;
  private final int srcGc;
  private final int dstGc;
  private final int valueMask;

  /**
   * 获取操作代码
   *
   * @return 获取到的操作代码
   */
  public byte getOpCode() {
    return OPCODE;
  }

  /**
   * 读取复制GC
   *
   * @param in in
   * @return 处理结果
   * @throws IOException 异常
   */
  public static CopyGC readCopyGC(X11Input in) throws IOException {
    CopyGC.CopyGCBuilder javaBuilder = CopyGC.builder();
    byte[] pad1 = in.readPad(1);
    short length = in.readCard16();
    int srcGc = in.readCard32();
    int dstGc = in.readCard32();
    int valueMask = in.readCard32();
    javaBuilder.srcGc(srcGc);
    javaBuilder.dstGc(dstGc);
    javaBuilder.valueMask(valueMask);
    return javaBuilder.build();
  }

  @Override
  public void write(byte majorOpcode, X11Output out) throws IOException {
    out.writeCard8((byte) (Byte.toUnsignedInt(OPCODE)));
    out.writePad(1);
    out.writeCard16((short) getLength());
    out.writeCard32(srcGc);
    out.writeCard32(dstGc);
    out.writeCard32(valueMask);
  }

  /**
   * 判断是否为值MaskEnabled
   *
   * @param maskEnums maskEnums
   * @return 是否满足条件
   */
  public boolean isValueMaskEnabled(Gc... maskEnums) {
    if (maskEnums == null) {
      throw new java.lang.NullPointerException("maskEnums is marked non-null but is null");
    }
    for (Gc m : maskEnums) {
      if (!m.isEnabled(valueMask)) {
        return false;
      }
    }
    return true;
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


  public static class CopyGCBuilder {
    @java.lang.SuppressWarnings("all")
    private int srcGc;
    @java.lang.SuppressWarnings("all")
    private int dstGc;
    @java.lang.SuppressWarnings("all")
    private int valueMask;

    /**
     * 获取值Mask
     *
     * @param valueMask 值Mask
     * @return 处理结果
     */
    private CopyGC.CopyGCBuilder valueMask(int valueMask) {
      this.valueMask = valueMask;
      return this;
    }

    /**
     * 判断是否为值MaskEnabled
     *
     * @param maskEnums maskEnums
     * @return 是否满足条件
     */
    public boolean isValueMaskEnabled(Gc... maskEnums) {
      if (maskEnums == null) {
        throw new java.lang.NullPointerException("maskEnums is marked non-null but is null");
      }
      for (Gc m : maskEnums) {
        if (!m.isEnabled(valueMask)) {
          return false;
        }
      }
      return true;
    }

    /**
     * 获取值MaskEnable
     *
     * @param maskEnums maskEnums
     * @return 处理结果
     */
    private CopyGC.CopyGCBuilder valueMaskEnable(Gc... maskEnums) {
      for (Gc m : maskEnums) {
        valueMask((int) m.enableFor(valueMask));
      }
      return this;
    }

    /**
     * 获取值MaskDisable
     *
     * @param maskEnums maskEnums
     * @return 处理结果
     */
    private CopyGC.CopyGCBuilder valueMaskDisable(Gc... maskEnums) {
      for (Gc m : maskEnums) {
        valueMask((int) m.disableFor(valueMask));
      }
      return this;
    }

    /**
     * 获取大小
     *
     * @return 获取到的大小
     */
    public int getSize() {
      return 16;
    }

    /**
     * 构造CopyGCBuilder实例
     */
    @java.lang.SuppressWarnings("all")
    CopyGCBuilder() {
    }

    /**
     *
     * @param srcGc srcGc
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public CopyGC.CopyGCBuilder srcGc(final int srcGc) {
      this.srcGc = srcGc;
      return this;
    }

    /**
     *
     * @param dstGc dstGc
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public CopyGC.CopyGCBuilder dstGc(final int dstGc) {
      this.dstGc = dstGc;
      return this;
    }

    /**
     * 构建
     *
     * @return 处理结果
     */
    @java.lang.SuppressWarnings("all")
    public CopyGC build() {
      return new CopyGC(this.srcGc, this.dstGc, this.valueMask);
    }

    @java.lang.Override
    @java.lang.SuppressWarnings("all")
    public java.lang.String toString() {
      return "CopyGC.CopyGCBuilder(srcGc=" + this.srcGc + ", dstGc=" + this.dstGc + ", valueMask=" + this.valueMask + ")";
    }
  }

  /**
   * 构造CopyGC实例
   *
   * @param srcGc srcGc
   * @param dstGc dstGc
   * @param valueMask 值Mask
   */
  @java.lang.SuppressWarnings("all")
  CopyGC(final int srcGc, final int dstGc, final int valueMask) {
    this.srcGc = srcGc;
    this.dstGc = dstGc;
    this.valueMask = valueMask;
  }

  /**
   * 获取构建器
   *
   * @return 处理结果
   */
  @java.lang.SuppressWarnings("all")
  public static CopyGC.CopyGCBuilder builder() {
    return new CopyGC.CopyGCBuilder();
  }

  /**
   * 获取SrcGc
   *
   * @return 获取到的SrcGc
   */
  @java.lang.SuppressWarnings("all")
  public int getSrcGc() {
    return this.srcGc;
  }

  /**
   * 获取DstGc
   *
   * @return 获取到的DstGc
   */
  @java.lang.SuppressWarnings("all")
  public int getDstGc() {
    return this.dstGc;
  }

  /**
   * 获取值Mask
   *
   * @return 获取到的值Mask
   */
  @java.lang.SuppressWarnings("all")
  public int getValueMask() {
    return this.valueMask;
  }

  @java.lang.Override
  @java.lang.SuppressWarnings("all")
  public boolean equals(final java.lang.Object o) {
    if (o == this) return true;
    if (!(o instanceof CopyGC)) return false;
    final CopyGC other = (CopyGC) o;
    if (this.getSrcGc() != other.getSrcGc()) return false;
    if (this.getDstGc() != other.getDstGc()) return false;
    if (this.getValueMask() != other.getValueMask()) return false;
    return true;
  }

  @java.lang.Override
  @java.lang.SuppressWarnings("all")
  public int hashCode() {
    final int PRIME = 59;
    int result = 1;
    result = result * PRIME + this.getSrcGc();
    result = result * PRIME + this.getDstGc();
    result = result * PRIME + this.getValueMask();
    return result;
  }

  @java.lang.Override
  @java.lang.SuppressWarnings("all")
  public java.lang.String toString() {
    return "CopyGC(srcGc=" + this.getSrcGc() + ", dstGc=" + this.getDstGc() + ", valueMask=" + this.getValueMask() + ")";
  }
}
