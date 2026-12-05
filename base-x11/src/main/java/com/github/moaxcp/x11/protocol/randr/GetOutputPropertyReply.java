package com.github.moaxcp.x11.protocol.randr;

import com.github.moaxcp.x11.protocol.X11Input;
import com.github.moaxcp.x11.protocol.X11Output;
import com.github.moaxcp.x11.protocol.XReply;
import java.io.IOException;

public final class GetOutputPropertyReply implements XReply {
  public static final String PLUGIN_NAME = "randr";
  private final byte format;
  private final short sequenceNumber;
  private final int type;
  private final int bytesAfter;
  private final int numItems;
  private final byte[] data;

  /**
   * 读取Get输出属性Reply
   *
   * @param format 格式
   * @param sequenceNumber sequence数值
   * @param in in
   * @return 处理结果
   * @throws IOException 异常
   */
  public static GetOutputPropertyReply readGetOutputPropertyReply(byte format, short sequenceNumber, X11Input in) throws IOException {
    GetOutputPropertyReply.GetOutputPropertyReplyBuilder javaBuilder = GetOutputPropertyReply.builder();
    int length = in.readCard32();
    int type = in.readCard32();
    int bytesAfter = in.readCard32();
    int numItems = in.readCard32();
    byte[] pad7 = in.readPad(12);
    byte[] data = in.readByte((int) (Integer.toUnsignedLong(numItems) * (Byte.toUnsignedInt(format) / 8)));
    javaBuilder.format(format);
    javaBuilder.sequenceNumber(sequenceNumber);
    javaBuilder.type(type);
    javaBuilder.bytesAfter(bytesAfter);
    javaBuilder.numItems(numItems);
    javaBuilder.data(data);
    if (javaBuilder.getSize() < 32) {
      in.readPad(32 - javaBuilder.getSize());
    }
    in.readPadAlign(javaBuilder.getSize());
    return javaBuilder.build();
  }

  @Override
  public void write(X11Output out) throws IOException {
    out.writeCard8(getResponseCode());
    out.writeCard8(format);
    out.writeCard16(sequenceNumber);
    out.writeCard32(getLength());
    out.writeCard32(type);
    out.writeCard32(bytesAfter);
    out.writeCard32(numItems);
    out.writePad(12);
    out.writeByte(data);
    out.writePadAlign(getSize());
  }

  @Override
  public int getSize() {
    return 32 + 1 * data.length;
  }

  /**
   * 获取Plugin名称
   *
   * @return 获取到的Plugin名称
   */
  public String getPluginName() {
    return PLUGIN_NAME;
  }


  public static class GetOutputPropertyReplyBuilder {
    @java.lang.SuppressWarnings("all")
    private byte format;
    @java.lang.SuppressWarnings("all")
    private short sequenceNumber;
    @java.lang.SuppressWarnings("all")
    private int type;
    @java.lang.SuppressWarnings("all")
    private int bytesAfter;
    @java.lang.SuppressWarnings("all")
    private int numItems;
    @java.lang.SuppressWarnings("all")
    private byte[] data;

    /**
     * 获取大小
     *
     * @return 获取到的大小
     */
    public int getSize() {
      return 32 + 1 * data.length;
    }

    /**
     * 构造GetOutputPropertyReplyBuilder实例
     */
    @java.lang.SuppressWarnings("all")
    GetOutputPropertyReplyBuilder() {
    }

    /**
     *
     * @param format 格式
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public GetOutputPropertyReply.GetOutputPropertyReplyBuilder format(final byte format) {
      this.format = format;
      return this;
    }

    /**
     *
     * @param sequenceNumber sequence数值
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public GetOutputPropertyReply.GetOutputPropertyReplyBuilder sequenceNumber(final short sequenceNumber) {
      this.sequenceNumber = sequenceNumber;
      return this;
    }

    /**
     *
     * @param type 类型
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public GetOutputPropertyReply.GetOutputPropertyReplyBuilder type(final int type) {
      this.type = type;
      return this;
    }

    /**
     *
     * @param bytesAfter 字节数组After
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public GetOutputPropertyReply.GetOutputPropertyReplyBuilder bytesAfter(final int bytesAfter) {
      this.bytesAfter = bytesAfter;
      return this;
    }

    /**
     *
     * @param numItems 数值Items
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public GetOutputPropertyReply.GetOutputPropertyReplyBuilder numItems(final int numItems) {
      this.numItems = numItems;
      return this;
    }

    /**
     *
     * @param data 数据
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public GetOutputPropertyReply.GetOutputPropertyReplyBuilder data(final byte[] data) {
      if (data == null) {
        throw new java.lang.NullPointerException("data is marked non-null but is null");
      }
      this.data = data;
      return this;
    }

    /**
     * 构建
     *
     * @return 处理结果
     */
    @java.lang.SuppressWarnings("all")
    public GetOutputPropertyReply build() {
      return new GetOutputPropertyReply(this.format, this.sequenceNumber, this.type, this.bytesAfter, this.numItems, this.data);
    }

    @java.lang.Override
    @java.lang.SuppressWarnings("all")
    public java.lang.String toString() {
      return "GetOutputPropertyReply.GetOutputPropertyReplyBuilder(format=" + this.format + ", sequenceNumber=" + this.sequenceNumber + ", type=" + this.type + ", bytesAfter=" + this.bytesAfter + ", numItems=" + this.numItems + ", data=" + java.util.Arrays.toString(this.data) + ")";
    }
  }

  /**
   * 构造GetOutputPropertyReply实例
   *
   * @param format 格式
   * @param sequenceNumber sequence数值
   * @param type 类型
   * @param bytesAfter 字节数组After
   * @param numItems 数值Items
   * @param data 数据
   */
  @java.lang.SuppressWarnings("all")
  GetOutputPropertyReply(final byte format, final short sequenceNumber, final int type, final int bytesAfter, final int numItems, final byte[] data) {
    if (data == null) {
      throw new java.lang.NullPointerException("data is marked non-null but is null");
    }
    this.format = format;
    this.sequenceNumber = sequenceNumber;
    this.type = type;
    this.bytesAfter = bytesAfter;
    this.numItems = numItems;
    this.data = data;
  }

  /**
   * 获取构建器
   *
   * @return 处理结果
   */
  @java.lang.SuppressWarnings("all")
  public static GetOutputPropertyReply.GetOutputPropertyReplyBuilder builder() {
    return new GetOutputPropertyReply.GetOutputPropertyReplyBuilder();
  }

  /**
   * 获取格式
   *
   * @return 获取到的格式
   */
  @java.lang.SuppressWarnings("all")
  public byte getFormat() {
    return this.format;
  }

  /**
   * 获取Sequence数值
   *
   * @return 获取到的Sequence数值
   */
  @java.lang.SuppressWarnings("all")
  public short getSequenceNumber() {
    return this.sequenceNumber;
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
   * 获取字节数组After
   *
   * @return 获取到的字节数组After
   */
  @java.lang.SuppressWarnings("all")
  public int getBytesAfter() {
    return this.bytesAfter;
  }

  /**
   * 获取数值Items
   *
   * @return 获取到的数值Items
   */
  @java.lang.SuppressWarnings("all")
  public int getNumItems() {
    return this.numItems;
  }

  /**
   * 获取数据
   *
   * @return 获取到的数据
   */
  @java.lang.SuppressWarnings("all")
  public byte[] getData() {
    return this.data;
  }

  @java.lang.Override
  @java.lang.SuppressWarnings("all")
  public boolean equals(final java.lang.Object o) {
    if (o == this) return true;
    if (!(o instanceof GetOutputPropertyReply)) return false;
    final GetOutputPropertyReply other = (GetOutputPropertyReply) o;
    if (this.getFormat() != other.getFormat()) return false;
    if (this.getSequenceNumber() != other.getSequenceNumber()) return false;
    if (this.getType() != other.getType()) return false;
    if (this.getBytesAfter() != other.getBytesAfter()) return false;
    if (this.getNumItems() != other.getNumItems()) return false;
    if (!java.util.Arrays.equals(this.getData(), other.getData())) return false;
    return true;
  }

  @java.lang.Override
  @java.lang.SuppressWarnings("all")
  public int hashCode() {
    final int PRIME = 59;
    int result = 1;
    result = result * PRIME + this.getFormat();
    result = result * PRIME + this.getSequenceNumber();
    result = result * PRIME + this.getType();
    result = result * PRIME + this.getBytesAfter();
    result = result * PRIME + this.getNumItems();
    result = result * PRIME + java.util.Arrays.hashCode(this.getData());
    return result;
  }

  @java.lang.Override
  @java.lang.SuppressWarnings("all")
  public java.lang.String toString() {
    return "GetOutputPropertyReply(format=" + this.getFormat() + ", sequenceNumber=" + this.getSequenceNumber() + ", type=" + this.getType() + ", bytesAfter=" + this.getBytesAfter() + ", numItems=" + this.getNumItems() + ", data=" + java.util.Arrays.toString(this.getData()) + ")";
  }
}
