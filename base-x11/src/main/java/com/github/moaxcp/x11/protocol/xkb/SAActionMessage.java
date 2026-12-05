package com.github.moaxcp.x11.protocol.xkb;

import com.github.moaxcp.x11.protocol.X11Input;
import com.github.moaxcp.x11.protocol.X11Output;
import com.github.moaxcp.x11.protocol.XStruct;
import java.io.IOException;

public final class SAActionMessage implements ActionUnion, XStruct {
  public static final String PLUGIN_NAME = "xkb";
  private final byte type;
  private final byte flags;
  private final byte[] message;

  /**
   * 读取SAAction消息
   *
   * @param in in
   * @return 处理结果
   * @throws IOException 异常
   */
  public static SAActionMessage readSAActionMessage(X11Input in) throws IOException {
    SAActionMessage.SAActionMessageBuilder javaBuilder = SAActionMessage.builder();
    byte type = in.readCard8();
    byte flags = in.readCard8();
    byte[] message = in.readCard8(6);
    javaBuilder.type(type);
    javaBuilder.flags(flags);
    javaBuilder.message(message);
    return javaBuilder.build();
  }

  @Override
  public void write(X11Output out) throws IOException {
    out.writeCard8(type);
    out.writeCard8(flags);
    out.writeCard8(message);
  }

  /**
   * 判断是否为FlagsEnabled
   *
   * @param maskEnums maskEnums
   * @return 是否满足条件
   */
  public boolean isFlagsEnabled(ActionMessageFlag... maskEnums) {
    if (maskEnums == null) {
      throw new java.lang.NullPointerException("maskEnums is marked non-null but is null");
    }
    for (ActionMessageFlag m : maskEnums) {
      if (!m.isEnabled(flags)) {
        return false;
      }
    }
    return true;
  }

  @Override
  public int getSize() {
    return 2 + 1 * message.length;
  }

  /**
   * 获取Plugin名称
   *
   * @return 获取到的Plugin名称
   */
  public String getPluginName() {
    return PLUGIN_NAME;
  }


  public static class SAActionMessageBuilder {
    @java.lang.SuppressWarnings("all")
    private byte type;
    @java.lang.SuppressWarnings("all")
    private byte flags;
    @java.lang.SuppressWarnings("all")
    private byte[] message;

    /**
     * 获取类型
     *
     * @param type 类型
     * @return 处理结果
     */
    public SAActionMessage.SAActionMessageBuilder type(SAType type) {
      this.type = (byte) type.getValue();
      return this;
    }

    /**
     * 获取类型
     *
     * @param type 类型
     * @return 处理结果
     */
    public SAActionMessage.SAActionMessageBuilder type(byte type) {
      this.type = type;
      return this;
    }

    /**
     * 判断是否为FlagsEnabled
     *
     * @param maskEnums maskEnums
     * @return 是否满足条件
     */
    public boolean isFlagsEnabled(ActionMessageFlag... maskEnums) {
      if (maskEnums == null) {
        throw new java.lang.NullPointerException("maskEnums is marked non-null but is null");
      }
      for (ActionMessageFlag m : maskEnums) {
        if (!m.isEnabled(flags)) {
          return false;
        }
      }
      return true;
    }

    /**
     * 获取flagsEnable
     *
     * @param maskEnums maskEnums
     * @return 处理结果
     */
    public SAActionMessage.SAActionMessageBuilder flagsEnable(ActionMessageFlag... maskEnums) {
      for (ActionMessageFlag m : maskEnums) {
        flags((byte) m.enableFor(flags));
      }
      return this;
    }

    /**
     * 获取flagsDisable
     *
     * @param maskEnums maskEnums
     * @return 处理结果
     */
    public SAActionMessage.SAActionMessageBuilder flagsDisable(ActionMessageFlag... maskEnums) {
      for (ActionMessageFlag m : maskEnums) {
        flags((byte) m.disableFor(flags));
      }
      return this;
    }

    /**
     * 获取大小
     *
     * @return 获取到的大小
     */
    public int getSize() {
      return 2 + 1 * message.length;
    }

    /**
     * 构造SAActionMessageBuilder实例
     */
    @java.lang.SuppressWarnings("all")
    SAActionMessageBuilder() {
    }

    /**
     *
     * @param flags 参数
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public SAActionMessage.SAActionMessageBuilder flags(final byte flags) {
      this.flags = flags;
      return this;
    }

    /**
     *
     * @param message 消息
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public SAActionMessage.SAActionMessageBuilder message(final byte[] message) {
      if (message == null) {
        throw new java.lang.NullPointerException("message is marked non-null but is null");
      }
      this.message = message;
      return this;
    }

    /**
     * 构建
     *
     * @return 处理结果
     */
    @java.lang.SuppressWarnings("all")
    public SAActionMessage build() {
      return new SAActionMessage(this.type, this.flags, this.message);
    }

    @java.lang.Override
    @java.lang.SuppressWarnings("all")
    public java.lang.String toString() {
      return "SAActionMessage.SAActionMessageBuilder(type=" + this.type + ", flags=" + this.flags + ", message=" + java.util.Arrays.toString(this.message) + ")";
    }
  }

  /**
   * 构造SAActionMessage实例
   *
   * @param type 类型
   * @param flags flags
   * @param message 消息
   */
  @java.lang.SuppressWarnings("all")
  SAActionMessage(final byte type, final byte flags, final byte[] message) {
    if (message == null) {
      throw new java.lang.NullPointerException("message is marked non-null but is null");
    }
    this.type = type;
    this.flags = flags;
    this.message = message;
  }

  /**
   * 获取构建器
   *
   * @return 处理结果
   */
  @java.lang.SuppressWarnings("all")
  public static SAActionMessage.SAActionMessageBuilder builder() {
    return new SAActionMessage.SAActionMessageBuilder();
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
   * 获取消息
   *
   * @return 获取到的消息
   */
  @java.lang.SuppressWarnings("all")
  public byte[] getMessage() {
    return this.message;
  }

  @java.lang.Override
  @java.lang.SuppressWarnings("all")
  public boolean equals(final java.lang.Object o) {
    if (o == this) return true;
    if (!(o instanceof SAActionMessage)) return false;
    final SAActionMessage other = (SAActionMessage) o;
    if (this.getType() != other.getType()) return false;
    if (this.getFlags() != other.getFlags()) return false;
    if (!java.util.Arrays.equals(this.getMessage(), other.getMessage())) return false;
    return true;
  }

  @java.lang.Override
  @java.lang.SuppressWarnings("all")
  public int hashCode() {
    final int PRIME = 59;
    int result = 1;
    result = result * PRIME + this.getType();
    result = result * PRIME + this.getFlags();
    result = result * PRIME + java.util.Arrays.hashCode(this.getMessage());
    return result;
  }

  @java.lang.Override
  @java.lang.SuppressWarnings("all")
  public java.lang.String toString() {
    return "SAActionMessage(type=" + this.getType() + ", flags=" + this.getFlags() + ", message=" + java.util.Arrays.toString(this.getMessage()) + ")";
  }
}
