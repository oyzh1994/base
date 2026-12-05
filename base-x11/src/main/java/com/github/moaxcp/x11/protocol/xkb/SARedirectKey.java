package com.github.moaxcp.x11.protocol.xkb;

import com.github.moaxcp.x11.protocol.X11Input;
import com.github.moaxcp.x11.protocol.X11Output;
import com.github.moaxcp.x11.protocol.XStruct;
import com.github.moaxcp.x11.protocol.xproto.ModMask;
import java.io.IOException;

public final class SARedirectKey implements ActionUnion, XStruct {
  public static final String PLUGIN_NAME = "xkb";
  private final byte type;
  private final byte newkey;
  private final byte mask;
  private final byte realModifiers;
  private final byte vmodsMaskHigh;
  private final byte vmodsMaskLow;
  private final byte vmodsHigh;
  private final byte vmodsLow;

  /**
   * 读取SARedirect键
   *
   * @param in in
   * @return 处理结果
   * @throws IOException 异常
   */
  public static SARedirectKey readSARedirectKey(X11Input in) throws IOException {
    SARedirectKey.SARedirectKeyBuilder javaBuilder = SARedirectKey.builder();
    byte type = in.readCard8();
    byte newkey = in.readCard8();
    byte mask = in.readCard8();
    byte realModifiers = in.readCard8();
    byte vmodsMaskHigh = in.readCard8();
    byte vmodsMaskLow = in.readCard8();
    byte vmodsHigh = in.readCard8();
    byte vmodsLow = in.readCard8();
    javaBuilder.type(type);
    javaBuilder.newkey(newkey);
    javaBuilder.mask(mask);
    javaBuilder.realModifiers(realModifiers);
    javaBuilder.vmodsMaskHigh(vmodsMaskHigh);
    javaBuilder.vmodsMaskLow(vmodsMaskLow);
    javaBuilder.vmodsHigh(vmodsHigh);
    javaBuilder.vmodsLow(vmodsLow);
    return javaBuilder.build();
  }

  @Override
  public void write(X11Output out) throws IOException {
    out.writeCard8(type);
    out.writeCard8(newkey);
    out.writeCard8(mask);
    out.writeCard8(realModifiers);
    out.writeCard8(vmodsMaskHigh);
    out.writeCard8(vmodsMaskLow);
    out.writeCard8(vmodsHigh);
    out.writeCard8(vmodsLow);
  }

  /**
   * 判断是否为MaskEnabled
   *
   * @param maskEnums maskEnums
   * @return 是否满足条件
   */
  public boolean isMaskEnabled(ModMask... maskEnums) {
    if (maskEnums == null) {
      throw new java.lang.NullPointerException("maskEnums is marked non-null but is null");
    }
    for (ModMask m : maskEnums) {
      if (!m.isEnabled(mask)) {
        return false;
      }
    }
    return true;
  }

  /**
   * 判断是否为RealModifiersEnabled
   *
   * @param maskEnums maskEnums
   * @return 是否满足条件
   */
  public boolean isRealModifiersEnabled(ModMask... maskEnums) {
    if (maskEnums == null) {
      throw new java.lang.NullPointerException("maskEnums is marked non-null but is null");
    }
    for (ModMask m : maskEnums) {
      if (!m.isEnabled(realModifiers)) {
        return false;
      }
    }
    return true;
  }

  /**
   * 判断是否为VmodsMaskHighEnabled
   *
   * @param maskEnums maskEnums
   * @return 是否满足条件
   */
  public boolean isVmodsMaskHighEnabled(VModsHigh... maskEnums) {
    if (maskEnums == null) {
      throw new java.lang.NullPointerException("maskEnums is marked non-null but is null");
    }
    for (VModsHigh m : maskEnums) {
      if (!m.isEnabled(vmodsMaskHigh)) {
        return false;
      }
    }
    return true;
  }

  /**
   * 判断是否为VmodsMaskLowEnabled
   *
   * @param maskEnums maskEnums
   * @return 是否满足条件
   */
  public boolean isVmodsMaskLowEnabled(VModsLow... maskEnums) {
    if (maskEnums == null) {
      throw new java.lang.NullPointerException("maskEnums is marked non-null but is null");
    }
    for (VModsLow m : maskEnums) {
      if (!m.isEnabled(vmodsMaskLow)) {
        return false;
      }
    }
    return true;
  }

  /**
   * 判断是否为VmodsHighEnabled
   *
   * @param maskEnums maskEnums
   * @return 是否满足条件
   */
  public boolean isVmodsHighEnabled(VModsHigh... maskEnums) {
    if (maskEnums == null) {
      throw new java.lang.NullPointerException("maskEnums is marked non-null but is null");
    }
    for (VModsHigh m : maskEnums) {
      if (!m.isEnabled(vmodsHigh)) {
        return false;
      }
    }
    return true;
  }

  /**
   * 判断是否为VmodsLowEnabled
   *
   * @param maskEnums maskEnums
   * @return 是否满足条件
   */
  public boolean isVmodsLowEnabled(VModsLow... maskEnums) {
    if (maskEnums == null) {
      throw new java.lang.NullPointerException("maskEnums is marked non-null but is null");
    }
    for (VModsLow m : maskEnums) {
      if (!m.isEnabled(vmodsLow)) {
        return false;
      }
    }
    return true;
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


  public static class SARedirectKeyBuilder {
    @java.lang.SuppressWarnings("all")
    private byte type;
    @java.lang.SuppressWarnings("all")
    private byte newkey;
    @java.lang.SuppressWarnings("all")
    private byte mask;
    @java.lang.SuppressWarnings("all")
    private byte realModifiers;
    @java.lang.SuppressWarnings("all")
    private byte vmodsMaskHigh;
    @java.lang.SuppressWarnings("all")
    private byte vmodsMaskLow;
    @java.lang.SuppressWarnings("all")
    private byte vmodsHigh;
    @java.lang.SuppressWarnings("all")
    private byte vmodsLow;

    /**
     * 获取类型
     *
     * @param type 类型
     * @return 处理结果
     */
    public SARedirectKey.SARedirectKeyBuilder type(SAType type) {
      this.type = (byte) type.getValue();
      return this;
    }

    /**
     * 获取类型
     *
     * @param type 类型
     * @return 处理结果
     */
    public SARedirectKey.SARedirectKeyBuilder type(byte type) {
      this.type = type;
      return this;
    }

    /**
     * 判断是否为MaskEnabled
     *
     * @param maskEnums maskEnums
     * @return 是否满足条件
     */
    public boolean isMaskEnabled(ModMask... maskEnums) {
      if (maskEnums == null) {
        throw new java.lang.NullPointerException("maskEnums is marked non-null but is null");
      }
      for (ModMask m : maskEnums) {
        if (!m.isEnabled(mask)) {
          return false;
        }
      }
      return true;
    }

    /**
     * 获取maskEnable
     *
     * @param maskEnums maskEnums
     * @return 处理结果
     */
    public SARedirectKey.SARedirectKeyBuilder maskEnable(ModMask... maskEnums) {
      for (ModMask m : maskEnums) {
        mask((byte) m.enableFor(mask));
      }
      return this;
    }

    /**
     * 获取maskDisable
     *
     * @param maskEnums maskEnums
     * @return 处理结果
     */
    public SARedirectKey.SARedirectKeyBuilder maskDisable(ModMask... maskEnums) {
      for (ModMask m : maskEnums) {
        mask((byte) m.disableFor(mask));
      }
      return this;
    }

    /**
     * 判断是否为RealModifiersEnabled
     *
     * @param maskEnums maskEnums
     * @return 是否满足条件
     */
    public boolean isRealModifiersEnabled(ModMask... maskEnums) {
      if (maskEnums == null) {
        throw new java.lang.NullPointerException("maskEnums is marked non-null but is null");
      }
      for (ModMask m : maskEnums) {
        if (!m.isEnabled(realModifiers)) {
          return false;
        }
      }
      return true;
    }

    /**
     * 获取realModifiersEnable
     *
     * @param maskEnums maskEnums
     * @return 处理结果
     */
    public SARedirectKey.SARedirectKeyBuilder realModifiersEnable(ModMask... maskEnums) {
      for (ModMask m : maskEnums) {
        realModifiers((byte) m.enableFor(realModifiers));
      }
      return this;
    }

    /**
     * 获取realModifiersDisable
     *
     * @param maskEnums maskEnums
     * @return 处理结果
     */
    public SARedirectKey.SARedirectKeyBuilder realModifiersDisable(ModMask... maskEnums) {
      for (ModMask m : maskEnums) {
        realModifiers((byte) m.disableFor(realModifiers));
      }
      return this;
    }

    /**
     * 判断是否为VmodsMaskHighEnabled
     *
     * @param maskEnums maskEnums
     * @return 是否满足条件
     */
    public boolean isVmodsMaskHighEnabled(VModsHigh... maskEnums) {
      if (maskEnums == null) {
        throw new java.lang.NullPointerException("maskEnums is marked non-null but is null");
      }
      for (VModsHigh m : maskEnums) {
        if (!m.isEnabled(vmodsMaskHigh)) {
          return false;
        }
      }
      return true;
    }

    /**
     * 获取vmodsMaskHighEnable
     *
     * @param maskEnums maskEnums
     * @return 处理结果
     */
    public SARedirectKey.SARedirectKeyBuilder vmodsMaskHighEnable(VModsHigh... maskEnums) {
      for (VModsHigh m : maskEnums) {
        vmodsMaskHigh((byte) m.enableFor(vmodsMaskHigh));
      }
      return this;
    }

    /**
     * 获取vmodsMaskHighDisable
     *
     * @param maskEnums maskEnums
     * @return 处理结果
     */
    public SARedirectKey.SARedirectKeyBuilder vmodsMaskHighDisable(VModsHigh... maskEnums) {
      for (VModsHigh m : maskEnums) {
        vmodsMaskHigh((byte) m.disableFor(vmodsMaskHigh));
      }
      return this;
    }

    /**
     * 判断是否为VmodsMaskLowEnabled
     *
     * @param maskEnums maskEnums
     * @return 是否满足条件
     */
    public boolean isVmodsMaskLowEnabled(VModsLow... maskEnums) {
      if (maskEnums == null) {
        throw new java.lang.NullPointerException("maskEnums is marked non-null but is null");
      }
      for (VModsLow m : maskEnums) {
        if (!m.isEnabled(vmodsMaskLow)) {
          return false;
        }
      }
      return true;
    }

    /**
     * 获取vmodsMaskLowEnable
     *
     * @param maskEnums maskEnums
     * @return 处理结果
     */
    public SARedirectKey.SARedirectKeyBuilder vmodsMaskLowEnable(VModsLow... maskEnums) {
      for (VModsLow m : maskEnums) {
        vmodsMaskLow((byte) m.enableFor(vmodsMaskLow));
      }
      return this;
    }

    /**
     * 获取vmodsMaskLowDisable
     *
     * @param maskEnums maskEnums
     * @return 处理结果
     */
    public SARedirectKey.SARedirectKeyBuilder vmodsMaskLowDisable(VModsLow... maskEnums) {
      for (VModsLow m : maskEnums) {
        vmodsMaskLow((byte) m.disableFor(vmodsMaskLow));
      }
      return this;
    }

    /**
     * 判断是否为VmodsHighEnabled
     *
     * @param maskEnums maskEnums
     * @return 是否满足条件
     */
    public boolean isVmodsHighEnabled(VModsHigh... maskEnums) {
      if (maskEnums == null) {
        throw new java.lang.NullPointerException("maskEnums is marked non-null but is null");
      }
      for (VModsHigh m : maskEnums) {
        if (!m.isEnabled(vmodsHigh)) {
          return false;
        }
      }
      return true;
    }

    /**
     * 获取vmodsHighEnable
     *
     * @param maskEnums maskEnums
     * @return 处理结果
     */
    public SARedirectKey.SARedirectKeyBuilder vmodsHighEnable(VModsHigh... maskEnums) {
      for (VModsHigh m : maskEnums) {
        vmodsHigh((byte) m.enableFor(vmodsHigh));
      }
      return this;
    }

    /**
     * 获取vmodsHighDisable
     *
     * @param maskEnums maskEnums
     * @return 处理结果
     */
    public SARedirectKey.SARedirectKeyBuilder vmodsHighDisable(VModsHigh... maskEnums) {
      for (VModsHigh m : maskEnums) {
        vmodsHigh((byte) m.disableFor(vmodsHigh));
      }
      return this;
    }

    /**
     * 判断是否为VmodsLowEnabled
     *
     * @param maskEnums maskEnums
     * @return 是否满足条件
     */
    public boolean isVmodsLowEnabled(VModsLow... maskEnums) {
      if (maskEnums == null) {
        throw new java.lang.NullPointerException("maskEnums is marked non-null but is null");
      }
      for (VModsLow m : maskEnums) {
        if (!m.isEnabled(vmodsLow)) {
          return false;
        }
      }
      return true;
    }

    /**
     * 获取vmodsLowEnable
     *
     * @param maskEnums maskEnums
     * @return 处理结果
     */
    public SARedirectKey.SARedirectKeyBuilder vmodsLowEnable(VModsLow... maskEnums) {
      for (VModsLow m : maskEnums) {
        vmodsLow((byte) m.enableFor(vmodsLow));
      }
      return this;
    }

    /**
     * 获取vmodsLowDisable
     *
     * @param maskEnums maskEnums
     * @return 处理结果
     */
    public SARedirectKey.SARedirectKeyBuilder vmodsLowDisable(VModsLow... maskEnums) {
      for (VModsLow m : maskEnums) {
        vmodsLow((byte) m.disableFor(vmodsLow));
      }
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
     * 构造SARedirectKeyBuilder实例
     */
    @java.lang.SuppressWarnings("all")
    SARedirectKeyBuilder() {
    }

    /**
     *
     * @param newkey 参数
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public SARedirectKey.SARedirectKeyBuilder newkey(final byte newkey) {
      this.newkey = newkey;
      return this;
    }

    /**
     *
     * @param mask 参数
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public SARedirectKey.SARedirectKeyBuilder mask(final byte mask) {
      this.mask = mask;
      return this;
    }

    /**
     *
     * @param realModifiers realModifiers
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public SARedirectKey.SARedirectKeyBuilder realModifiers(final byte realModifiers) {
      this.realModifiers = realModifiers;
      return this;
    }

    /**
     *
     * @param vmodsMaskHigh vmodsMaskHigh
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public SARedirectKey.SARedirectKeyBuilder vmodsMaskHigh(final byte vmodsMaskHigh) {
      this.vmodsMaskHigh = vmodsMaskHigh;
      return this;
    }

    /**
     *
     * @param vmodsMaskLow vmodsMaskLow
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public SARedirectKey.SARedirectKeyBuilder vmodsMaskLow(final byte vmodsMaskLow) {
      this.vmodsMaskLow = vmodsMaskLow;
      return this;
    }

    /**
     *
     * @param vmodsHigh vmodsHigh
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public SARedirectKey.SARedirectKeyBuilder vmodsHigh(final byte vmodsHigh) {
      this.vmodsHigh = vmodsHigh;
      return this;
    }

    /**
     *
     * @param vmodsLow vmodsLow
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public SARedirectKey.SARedirectKeyBuilder vmodsLow(final byte vmodsLow) {
      this.vmodsLow = vmodsLow;
      return this;
    }

    /**
     * 构建
     *
     * @return 处理结果
     */
    @java.lang.SuppressWarnings("all")
    public SARedirectKey build() {
      return new SARedirectKey(this.type, this.newkey, this.mask, this.realModifiers, this.vmodsMaskHigh, this.vmodsMaskLow, this.vmodsHigh, this.vmodsLow);
    }

    @java.lang.Override
    @java.lang.SuppressWarnings("all")
    public java.lang.String toString() {
      return "SARedirectKey.SARedirectKeyBuilder(type=" + this.type + ", newkey=" + this.newkey + ", mask=" + this.mask + ", realModifiers=" + this.realModifiers + ", vmodsMaskHigh=" + this.vmodsMaskHigh + ", vmodsMaskLow=" + this.vmodsMaskLow + ", vmodsHigh=" + this.vmodsHigh + ", vmodsLow=" + this.vmodsLow + ")";
    }
  }

  /**
   * 构造SARedirectKey实例
   *
   * @param type 类型
   * @param newkey newkey
   * @param mask mask
   * @param realModifiers realModifiers
   * @param vmodsMaskHigh vmodsMaskHigh
   * @param vmodsMaskLow vmodsMaskLow
   * @param vmodsHigh vmodsHigh
   * @param vmodsLow vmodsLow
   */
  @java.lang.SuppressWarnings("all")
  SARedirectKey(final byte type, final byte newkey, final byte mask, final byte realModifiers, final byte vmodsMaskHigh, final byte vmodsMaskLow, final byte vmodsHigh, final byte vmodsLow) {
    this.type = type;
    this.newkey = newkey;
    this.mask = mask;
    this.realModifiers = realModifiers;
    this.vmodsMaskHigh = vmodsMaskHigh;
    this.vmodsMaskLow = vmodsMaskLow;
    this.vmodsHigh = vmodsHigh;
    this.vmodsLow = vmodsLow;
  }

  /**
   * 获取构建器
   *
   * @return 处理结果
   */
  @java.lang.SuppressWarnings("all")
  public static SARedirectKey.SARedirectKeyBuilder builder() {
    return new SARedirectKey.SARedirectKeyBuilder();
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
   * 获取Newkey
   *
   * @return 获取到的Newkey
   */
  @java.lang.SuppressWarnings("all")
  public byte getNewkey() {
    return this.newkey;
  }

  /**
   * 获取Mask
   *
   * @return 获取到的Mask
   */
  @java.lang.SuppressWarnings("all")
  public byte getMask() {
    return this.mask;
  }

  /**
   * 获取RealModifiers
   *
   * @return 获取到的RealModifiers
   */
  @java.lang.SuppressWarnings("all")
  public byte getRealModifiers() {
    return this.realModifiers;
  }

  /**
   * 获取VmodsMaskHigh
   *
   * @return 获取到的VmodsMaskHigh
   */
  @java.lang.SuppressWarnings("all")
  public byte getVmodsMaskHigh() {
    return this.vmodsMaskHigh;
  }

  /**
   * 获取VmodsMaskLow
   *
   * @return 获取到的VmodsMaskLow
   */
  @java.lang.SuppressWarnings("all")
  public byte getVmodsMaskLow() {
    return this.vmodsMaskLow;
  }

  /**
   * 获取VmodsHigh
   *
   * @return 获取到的VmodsHigh
   */
  @java.lang.SuppressWarnings("all")
  public byte getVmodsHigh() {
    return this.vmodsHigh;
  }

  /**
   * 获取VmodsLow
   *
   * @return 获取到的VmodsLow
   */
  @java.lang.SuppressWarnings("all")
  public byte getVmodsLow() {
    return this.vmodsLow;
  }

  @java.lang.Override
  @java.lang.SuppressWarnings("all")
  public boolean equals(final java.lang.Object o) {
    if (o == this) return true;
    if (!(o instanceof SARedirectKey)) return false;
    final SARedirectKey other = (SARedirectKey) o;
    if (this.getType() != other.getType()) return false;
    if (this.getNewkey() != other.getNewkey()) return false;
    if (this.getMask() != other.getMask()) return false;
    if (this.getRealModifiers() != other.getRealModifiers()) return false;
    if (this.getVmodsMaskHigh() != other.getVmodsMaskHigh()) return false;
    if (this.getVmodsMaskLow() != other.getVmodsMaskLow()) return false;
    if (this.getVmodsHigh() != other.getVmodsHigh()) return false;
    if (this.getVmodsLow() != other.getVmodsLow()) return false;
    return true;
  }

  @java.lang.Override
  @java.lang.SuppressWarnings("all")
  public int hashCode() {
    final int PRIME = 59;
    int result = 1;
    result = result * PRIME + this.getType();
    result = result * PRIME + this.getNewkey();
    result = result * PRIME + this.getMask();
    result = result * PRIME + this.getRealModifiers();
    result = result * PRIME + this.getVmodsMaskHigh();
    result = result * PRIME + this.getVmodsMaskLow();
    result = result * PRIME + this.getVmodsHigh();
    result = result * PRIME + this.getVmodsLow();
    return result;
  }

  @java.lang.Override
  @java.lang.SuppressWarnings("all")
  public java.lang.String toString() {
    return "SARedirectKey(type=" + this.getType() + ", newkey=" + this.getNewkey() + ", mask=" + this.getMask() + ", realModifiers=" + this.getRealModifiers() + ", vmodsMaskHigh=" + this.getVmodsMaskHigh() + ", vmodsMaskLow=" + this.getVmodsMaskLow() + ", vmodsHigh=" + this.getVmodsHigh() + ", vmodsLow=" + this.getVmodsLow() + ")";
  }
}
