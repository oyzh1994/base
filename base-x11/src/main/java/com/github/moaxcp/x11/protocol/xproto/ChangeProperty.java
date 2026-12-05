package com.github.moaxcp.x11.protocol.xproto;

import com.github.moaxcp.x11.protocol.OneWayRequest;
import com.github.moaxcp.x11.protocol.X11Input;
import com.github.moaxcp.x11.protocol.X11Output;
import java.io.IOException;

public final class ChangeProperty implements OneWayRequest {
  public static final String PLUGIN_NAME = "xproto";
  public static final byte OPCODE = 18;
  private final byte mode;
  private final int window;
  private final int property;
  private final int type;
  private final byte format;
  private final int dataLen;
  private final byte[] data;

  /**
   * 获取操作代码
   *
   * @return 获取到的操作代码
   */
  public byte getOpCode() {
    return OPCODE;
  }

  /**
   * 读取Change属性
   *
   * @param in in
   * @return 处理结果
   * @throws IOException 异常
   */
  public static ChangeProperty readChangeProperty(X11Input in) throws IOException {
    ChangeProperty.ChangePropertyBuilder javaBuilder = ChangeProperty.builder();
    byte mode = in.readCard8();
    short length = in.readCard16();
    int window = in.readCard32();
    int property = in.readCard32();
    int type = in.readCard32();
    byte format = in.readCard8();
    byte[] pad7 = in.readPad(3);
    int dataLen = in.readCard32();
    byte[] data = in.readVoid((int) ((Integer.toUnsignedLong(dataLen) * Byte.toUnsignedInt(format)) / 8));
    javaBuilder.mode(mode);
    javaBuilder.window(window);
    javaBuilder.property(property);
    javaBuilder.type(type);
    javaBuilder.format(format);
    javaBuilder.dataLen(dataLen);
    javaBuilder.data(data);
    in.readPadAlign(javaBuilder.getSize());
    return javaBuilder.build();
  }

  @Override
  public void write(byte majorOpcode, X11Output out) throws IOException {
    out.writeCard8((byte) (Byte.toUnsignedInt(OPCODE)));
    out.writeCard8(mode);
    out.writeCard16((short) getLength());
    out.writeCard32(window);
    out.writeCard32(property);
    out.writeCard32(type);
    out.writeCard8(format);
    out.writePad(3);
    out.writeCard32(dataLen);
    out.writeVoid(data);
    out.writePadAlign(getSize());
  }

  @Override
  public int getSize() {
    return 24 + 1 * data.length;
  }

  /**
   * 获取Plugin名称
   *
   * @return 获取到的Plugin名称
   */
  public String getPluginName() {
    return PLUGIN_NAME;
  }


  public static class ChangePropertyBuilder {
    @java.lang.SuppressWarnings("all")
    private byte mode;
    @java.lang.SuppressWarnings("all")
    private int window;
    @java.lang.SuppressWarnings("all")
    private int property;
    @java.lang.SuppressWarnings("all")
    private int type;
    @java.lang.SuppressWarnings("all")
    private byte format;
    @java.lang.SuppressWarnings("all")
    private int dataLen;
    @java.lang.SuppressWarnings("all")
    private byte[] data;

    /**
     * 获取模式
     *
     * @param mode 模式
     * @return 处理结果
     */
    public ChangeProperty.ChangePropertyBuilder mode(PropMode mode) {
      this.mode = (byte) mode.getValue();
      return this;
    }

    /**
     * 获取模式
     *
     * @param mode 模式
     * @return 处理结果
     */
    public ChangeProperty.ChangePropertyBuilder mode(byte mode) {
      this.mode = mode;
      return this;
    }

    /**
     * 获取大小
     *
     * @return 获取到的大小
     */
    public int getSize() {
      return 24 + 1 * data.length;
    }

    /**
     * 构造ChangePropertyBuilder实例
     */
    @java.lang.SuppressWarnings("all")
    ChangePropertyBuilder() {
    }

    /**
     *
     * @param window 窗口
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public ChangeProperty.ChangePropertyBuilder window(final int window) {
      this.window = window;
      return this;
    }

    /**
     *
     * @param property 属性
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public ChangeProperty.ChangePropertyBuilder property(final int property) {
      this.property = property;
      return this;
    }

    /**
     *
     * @param type 类型
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public ChangeProperty.ChangePropertyBuilder type(final int type) {
      this.type = type;
      return this;
    }

    /**
     *
     * @param format 格式
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public ChangeProperty.ChangePropertyBuilder format(final byte format) {
      this.format = format;
      return this;
    }

    /**
     *
     * @param dataLen 数据Len
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public ChangeProperty.ChangePropertyBuilder dataLen(final int dataLen) {
      this.dataLen = dataLen;
      return this;
    }

    /**
     *
     * @param data 数据
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public ChangeProperty.ChangePropertyBuilder data(final byte[] data) {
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
    public ChangeProperty build() {
      return new ChangeProperty(this.mode, this.window, this.property, this.type, this.format, this.dataLen, this.data);
    }

    @java.lang.Override
    @java.lang.SuppressWarnings("all")
    public java.lang.String toString() {
      return "ChangeProperty.ChangePropertyBuilder(mode=" + this.mode + ", window=" + this.window + ", property=" + this.property + ", type=" + this.type + ", format=" + this.format + ", dataLen=" + this.dataLen + ", data=" + java.util.Arrays.toString(this.data) + ")";
    }
  }

  /**
   * 构造ChangeProperty实例
   *
   * @param mode 模式
   * @param window 窗口
   * @param property 属性
   * @param type 类型
   * @param format 格式
   * @param dataLen 数据Len
   * @param data 数据
   */
  @java.lang.SuppressWarnings("all")
  ChangeProperty(final byte mode, final int window, final int property, final int type, final byte format, final int dataLen, final byte[] data) {
    if (data == null) {
      throw new java.lang.NullPointerException("data is marked non-null but is null");
    }
    this.mode = mode;
    this.window = window;
    this.property = property;
    this.type = type;
    this.format = format;
    this.dataLen = dataLen;
    this.data = data;
  }

  /**
   * 获取构建器
   *
   * @return 处理结果
   */
  @java.lang.SuppressWarnings("all")
  public static ChangeProperty.ChangePropertyBuilder builder() {
    return new ChangeProperty.ChangePropertyBuilder();
  }

  /**
   * 获取模式
   *
   * @return 获取到的模式
   */
  @java.lang.SuppressWarnings("all")
  public byte getMode() {
    return this.mode;
  }

  /**
   * 获取窗口
   *
   * @return 获取到的窗口
   */
  @java.lang.SuppressWarnings("all")
  public int getWindow() {
    return this.window;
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
   * 获取格式
   *
   * @return 获取到的格式
   */
  @java.lang.SuppressWarnings("all")
  public byte getFormat() {
    return this.format;
  }

  /**
   * 获取数据Len
   *
   * @return 获取到的数据Len
   */
  @java.lang.SuppressWarnings("all")
  public int getDataLen() {
    return this.dataLen;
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
    if (!(o instanceof ChangeProperty)) return false;
    final ChangeProperty other = (ChangeProperty) o;
    if (this.getMode() != other.getMode()) return false;
    if (this.getWindow() != other.getWindow()) return false;
    if (this.getProperty() != other.getProperty()) return false;
    if (this.getType() != other.getType()) return false;
    if (this.getFormat() != other.getFormat()) return false;
    if (this.getDataLen() != other.getDataLen()) return false;
    if (!java.util.Arrays.equals(this.getData(), other.getData())) return false;
    return true;
  }

  @java.lang.Override
  @java.lang.SuppressWarnings("all")
  public int hashCode() {
    final int PRIME = 59;
    int result = 1;
    result = result * PRIME + this.getMode();
    result = result * PRIME + this.getWindow();
    result = result * PRIME + this.getProperty();
    result = result * PRIME + this.getType();
    result = result * PRIME + this.getFormat();
    result = result * PRIME + this.getDataLen();
    result = result * PRIME + java.util.Arrays.hashCode(this.getData());
    return result;
  }

  @java.lang.Override
  @java.lang.SuppressWarnings("all")
  public java.lang.String toString() {
    return "ChangeProperty(mode=" + this.getMode() + ", window=" + this.getWindow() + ", property=" + this.getProperty() + ", type=" + this.getType() + ", format=" + this.getFormat() + ", dataLen=" + this.getDataLen() + ", data=" + java.util.Arrays.toString(this.getData()) + ")";
  }
}
