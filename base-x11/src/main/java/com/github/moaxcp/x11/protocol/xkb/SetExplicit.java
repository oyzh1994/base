package com.github.moaxcp.x11.protocol.xkb;

import com.github.moaxcp.x11.protocol.X11Input;
import com.github.moaxcp.x11.protocol.X11Output;
import com.github.moaxcp.x11.protocol.XStruct;
import java.io.IOException;

public final class SetExplicit implements XStruct {
  public static final String PLUGIN_NAME = "xkb";
  private final byte keycode;
  private final byte explicit;

  /**
   * 读取SetExplicit
   *
   * @param in in
   * @return 结果集合
   * @throws IOException 异常
   */
  public static SetExplicit readSetExplicit(X11Input in) throws IOException {
    SetExplicit.SetExplicitBuilder javaBuilder = SetExplicit.builder();
    byte keycode = in.readCard8();
    byte explicit = in.readCard8();
    javaBuilder.keycode(keycode);
    javaBuilder.explicit(explicit);
    return javaBuilder.build();
  }

  @Override
  public void write(X11Output out) throws IOException {
    out.writeCard8(keycode);
    out.writeCard8(explicit);
  }

  /**
   * 判断是否为ExplicitEnabled
   *
   * @param maskEnums maskEnums
   * @return 是否满足条件
   */
  public boolean isExplicitEnabled(Explicit... maskEnums) {
    if (maskEnums == null) {
      throw new java.lang.NullPointerException("maskEnums is marked non-null but is null");
    }
    for (Explicit m : maskEnums) {
      if (!m.isEnabled(explicit)) {
        return false;
      }
    }
    return true;
  }

  @Override
  public int getSize() {
    return 2;
  }

  /**
   * 获取Plugin名称
   *
   * @return 获取到的Plugin名称
   */
  public String getPluginName() {
    return PLUGIN_NAME;
  }


  public static class SetExplicitBuilder {
    @java.lang.SuppressWarnings("all")
    private byte keycode;
    @java.lang.SuppressWarnings("all")
    private byte explicit;

    /**
     * 判断是否为ExplicitEnabled
     *
     * @param maskEnums maskEnums
     * @return 是否满足条件
     */
    public boolean isExplicitEnabled(Explicit... maskEnums) {
      if (maskEnums == null) {
        throw new java.lang.NullPointerException("maskEnums is marked non-null but is null");
      }
      for (Explicit m : maskEnums) {
        if (!m.isEnabled(explicit)) {
          return false;
        }
      }
      return true;
    }

    /**
     * 获取explicitEnable
     *
     * @param maskEnums maskEnums
     * @return 结果集合
     */
    public SetExplicit.SetExplicitBuilder explicitEnable(Explicit... maskEnums) {
      for (Explicit m : maskEnums) {
        explicit((byte) m.enableFor(explicit));
      }
      return this;
    }

    /**
     * 获取explicitDisable
     *
     * @param maskEnums maskEnums
     * @return 结果集合
     */
    public SetExplicit.SetExplicitBuilder explicitDisable(Explicit... maskEnums) {
      for (Explicit m : maskEnums) {
        explicit((byte) m.disableFor(explicit));
      }
      return this;
    }

    /**
     * 获取大小
     *
     * @return 获取到的大小
     */
    public int getSize() {
      return 2;
    }

    /**
     * 构造SetExplicitBuilder实例
     */
    @java.lang.SuppressWarnings("all")
    SetExplicitBuilder() {
    }

    /**
     *
     * @param keycode 参数
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public SetExplicit.SetExplicitBuilder keycode(final byte keycode) {
      this.keycode = keycode;
      return this;
    }

    /**
     *
     * @param explicit 参数
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public SetExplicit.SetExplicitBuilder explicit(final byte explicit) {
      this.explicit = explicit;
      return this;
    }

    /**
     * 构建
     *
     * @return 结果集合
     */
    @java.lang.SuppressWarnings("all")
    public SetExplicit build() {
      return new SetExplicit(this.keycode, this.explicit);
    }

    @java.lang.Override
    @java.lang.SuppressWarnings("all")
    public java.lang.String toString() {
      return "SetExplicit.SetExplicitBuilder(keycode=" + this.keycode + ", explicit=" + this.explicit + ")";
    }
  }

  /**
   * 构造SetExplicit实例
   *
   * @param keycode keycode
   * @param explicit explicit
   */
  @java.lang.SuppressWarnings("all")
  SetExplicit(final byte keycode, final byte explicit) {
    this.keycode = keycode;
    this.explicit = explicit;
  }

  /**
   * 获取构建器
   *
   * @return 结果集合
   */
  @java.lang.SuppressWarnings("all")
  public static SetExplicit.SetExplicitBuilder builder() {
    return new SetExplicit.SetExplicitBuilder();
  }

  /**
   * 获取Keycode
   *
   * @return 获取到的Keycode
   */
  @java.lang.SuppressWarnings("all")
  public byte getKeycode() {
    return this.keycode;
  }

  /**
   * 获取Explicit
   *
   * @return 获取到的Explicit
   */
  @java.lang.SuppressWarnings("all")
  public byte getExplicit() {
    return this.explicit;
  }

  @java.lang.Override
  @java.lang.SuppressWarnings("all")
  public boolean equals(final java.lang.Object o) {
    if (o == this) return true;
    if (!(o instanceof SetExplicit)) return false;
    final SetExplicit other = (SetExplicit) o;
    if (this.getKeycode() != other.getKeycode()) return false;
    if (this.getExplicit() != other.getExplicit()) return false;
    return true;
  }

  @java.lang.Override
  @java.lang.SuppressWarnings("all")
  public int hashCode() {
    final int PRIME = 59;
    int result = 1;
    result = result * PRIME + this.getKeycode();
    result = result * PRIME + this.getExplicit();
    return result;
  }

  @java.lang.Override
  @java.lang.SuppressWarnings("all")
  public java.lang.String toString() {
    return "SetExplicit(keycode=" + this.getKeycode() + ", explicit=" + this.getExplicit() + ")";
  }
}
