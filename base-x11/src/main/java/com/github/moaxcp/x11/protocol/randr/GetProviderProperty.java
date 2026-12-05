package com.github.moaxcp.x11.protocol.randr;

import com.github.moaxcp.x11.protocol.TwoWayRequest;
import com.github.moaxcp.x11.protocol.X11Input;
import com.github.moaxcp.x11.protocol.X11Output;
import com.github.moaxcp.x11.protocol.XReplyFunction;
import java.io.IOException;

public final class GetProviderProperty implements TwoWayRequest<GetProviderPropertyReply> {
  public static final String PLUGIN_NAME = "randr";
  public static final byte OPCODE = 41;
  private final int provider;
  private final int property;
  private final int type;
  private final int longOffset;
  private final int longLength;
  private final boolean delete;
  private final boolean pending;

  /**
   * 获取ReplyFunction
   *
   * @return 获取到的ReplyFunction
   */
  public XReplyFunction<GetProviderPropertyReply> getReplyFunction() {
    return (field, sequenceNumber, in) -> GetProviderPropertyReply.readGetProviderPropertyReply(field, sequenceNumber, in);
  }

  /**
   * 获取操作代码
   *
   * @return 获取到的操作代码
   */
  public byte getOpCode() {
    return OPCODE;
  }

  /**
   * 读取GetProvider属性
   *
   * @param in in
   * @return 处理结果
   * @throws IOException 异常
   */
  public static GetProviderProperty readGetProviderProperty(X11Input in) throws IOException {
    GetProviderProperty.GetProviderPropertyBuilder javaBuilder = GetProviderProperty.builder();
    byte majorOpcode = in.readCard8();
    short length = in.readCard16();
    int provider = in.readCard32();
    int property = in.readCard32();
    int type = in.readCard32();
    int longOffset = in.readCard32();
    int longLength = in.readCard32();
    boolean delete = in.readBool();
    boolean pending = in.readBool();
    byte[] pad10 = in.readPad(2);
    javaBuilder.provider(provider);
    javaBuilder.property(property);
    javaBuilder.type(type);
    javaBuilder.longOffset(longOffset);
    javaBuilder.longLength(longLength);
    javaBuilder.delete(delete);
    javaBuilder.pending(pending);
    return javaBuilder.build();
  }

  @Override
  public void write(byte majorOpcode, X11Output out) throws IOException {
    out.writeCard8(majorOpcode);
    out.writeCard8((byte) (Byte.toUnsignedInt(OPCODE)));
    out.writeCard16((short) getLength());
    out.writeCard32(provider);
    out.writeCard32(property);
    out.writeCard32(type);
    out.writeCard32(longOffset);
    out.writeCard32(longLength);
    out.writeBool(delete);
    out.writeBool(pending);
    out.writePad(2);
  }

  @Override
  public int getSize() {
    return 28;
  }

  /**
   * 获取Plugin名称
   *
   * @return 获取到的Plugin名称
   */
  public String getPluginName() {
    return PLUGIN_NAME;
  }


  public static class GetProviderPropertyBuilder {
    @java.lang.SuppressWarnings("all")
    private int provider;
    @java.lang.SuppressWarnings("all")
    private int property;
    @java.lang.SuppressWarnings("all")
    private int type;
    @java.lang.SuppressWarnings("all")
    private int longOffset;
    @java.lang.SuppressWarnings("all")
    private int longLength;
    @java.lang.SuppressWarnings("all")
    private boolean delete;
    @java.lang.SuppressWarnings("all")
    private boolean pending;

    /**
     * 获取大小
     *
     * @return 获取到的大小
     */
    public int getSize() {
      return 28;
    }

    /**
     * 构造GetProviderPropertyBuilder实例
     */
    @java.lang.SuppressWarnings("all")
    GetProviderPropertyBuilder() {
    }

    /**
     *
     * @param provider 参数
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public GetProviderProperty.GetProviderPropertyBuilder provider(final int provider) {
      this.provider = provider;
      return this;
    }

    /**
     *
     * @param property 属性
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public GetProviderProperty.GetProviderPropertyBuilder property(final int property) {
      this.property = property;
      return this;
    }

    /**
     *
     * @param type 类型
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public GetProviderProperty.GetProviderPropertyBuilder type(final int type) {
      this.type = type;
      return this;
    }

    /**
     *
     * @param longOffset long偏移量
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public GetProviderProperty.GetProviderPropertyBuilder longOffset(final int longOffset) {
      this.longOffset = longOffset;
      return this;
    }

    /**
     *
     * @param longLength long长度
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public GetProviderProperty.GetProviderPropertyBuilder longLength(final int longLength) {
      this.longLength = longLength;
      return this;
    }

    /**
     *
     * @param delete 删除
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public GetProviderProperty.GetProviderPropertyBuilder delete(final boolean delete) {
      this.delete = delete;
      return this;
    }

    /**
     *
     * @param pending 参数
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public GetProviderProperty.GetProviderPropertyBuilder pending(final boolean pending) {
      this.pending = pending;
      return this;
    }

    /**
     * 构建
     *
     * @return 处理结果
     */
    @java.lang.SuppressWarnings("all")
    public GetProviderProperty build() {
      return new GetProviderProperty(this.provider, this.property, this.type, this.longOffset, this.longLength, this.delete, this.pending);
    }

    @java.lang.Override
    @java.lang.SuppressWarnings("all")
    public java.lang.String toString() {
      return "GetProviderProperty.GetProviderPropertyBuilder(provider=" + this.provider + ", property=" + this.property + ", type=" + this.type + ", longOffset=" + this.longOffset + ", longLength=" + this.longLength + ", delete=" + this.delete + ", pending=" + this.pending + ")";
    }
  }

  /**
   * 构造GetProviderProperty实例
   *
   * @param provider provider
   * @param property 属性
   * @param type 类型
   * @param longOffset long偏移量
   * @param longLength long长度
   * @param delete 删除
   * @param pending pending
   */
  @java.lang.SuppressWarnings("all")
  GetProviderProperty(final int provider, final int property, final int type, final int longOffset, final int longLength, final boolean delete, final boolean pending) {
    this.provider = provider;
    this.property = property;
    this.type = type;
    this.longOffset = longOffset;
    this.longLength = longLength;
    this.delete = delete;
    this.pending = pending;
  }

  /**
   * 获取构建器
   *
   * @return 处理结果
   */
  @java.lang.SuppressWarnings("all")
  public static GetProviderProperty.GetProviderPropertyBuilder builder() {
    return new GetProviderProperty.GetProviderPropertyBuilder();
  }

  /**
   * 获取Provider
   *
   * @return 获取到的Provider
   */
  @java.lang.SuppressWarnings("all")
  public int getProvider() {
    return this.provider;
  }

  /**
   * 获取属性
   *
   * @return 获取到的属性
   */
  @java.lang.SuppressWarnings("all")
  public int getProperty() {
    return this.property;
  }

  /**
   * 获取类型
   *
   * @return 获取到的类型
   */
  @java.lang.SuppressWarnings("all")
  public int getType() {
    return this.type;
  }

  /**
   * 获取Long偏移量
   *
   * @return 获取到的Long偏移量
   */
  @java.lang.SuppressWarnings("all")
  public int getLongOffset() {
    return this.longOffset;
  }

  /**
   * 获取Long长度
   *
   * @return 获取到的Long长度
   */
  @java.lang.SuppressWarnings("all")
  public int getLongLength() {
    return this.longLength;
  }

  /**
   * 判断是否为删除
   *
   * @return 是否满足条件
   */
  @java.lang.SuppressWarnings("all")
  public boolean isDelete() {
    return this.delete;
  }

  /**
   * 判断是否为Pending
   *
   * @return 是否满足条件
   */
  @java.lang.SuppressWarnings("all")
  public boolean isPending() {
    return this.pending;
  }

  @java.lang.Override
  @java.lang.SuppressWarnings("all")
  public boolean equals(final java.lang.Object o) {
    if (o == this) return true;
    if (!(o instanceof GetProviderProperty)) return false;
    final GetProviderProperty other = (GetProviderProperty) o;
    if (this.getProvider() != other.getProvider()) return false;
    if (this.getProperty() != other.getProperty()) return false;
    if (this.getType() != other.getType()) return false;
    if (this.getLongOffset() != other.getLongOffset()) return false;
    if (this.getLongLength() != other.getLongLength()) return false;
    if (this.isDelete() != other.isDelete()) return false;
    if (this.isPending() != other.isPending()) return false;
    return true;
  }

  @java.lang.Override
  @java.lang.SuppressWarnings("all")
  public int hashCode() {
    final int PRIME = 59;
    int result = 1;
    result = result * PRIME + this.getProvider();
    result = result * PRIME + this.getProperty();
    result = result * PRIME + this.getType();
    result = result * PRIME + this.getLongOffset();
    result = result * PRIME + this.getLongLength();
    result = result * PRIME + (this.isDelete() ? 79 : 97);
    result = result * PRIME + (this.isPending() ? 79 : 97);
    return result;
  }

  @java.lang.Override
  @java.lang.SuppressWarnings("all")
  public java.lang.String toString() {
    return "GetProviderProperty(provider=" + this.getProvider() + ", property=" + this.getProperty() + ", type=" + this.getType() + ", longOffset=" + this.getLongOffset() + ", longLength=" + this.getLongLength() + ", delete=" + this.isDelete() + ", pending=" + this.isPending() + ")";
  }
}
