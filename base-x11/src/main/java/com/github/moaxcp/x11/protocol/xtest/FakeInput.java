package com.github.moaxcp.x11.protocol.xtest;

import com.github.moaxcp.x11.protocol.OneWayRequest;
import com.github.moaxcp.x11.protocol.X11Input;
import com.github.moaxcp.x11.protocol.X11Output;
import java.io.IOException;

public final class FakeInput implements OneWayRequest {
  public static final String PLUGIN_NAME = "xtest";
  public static final byte OPCODE = 2;
  private final byte type;
  private final byte detail;
  private final int time;
  private final int root;
  private final short rootX;
  private final short rootY;
  private final byte deviceid;

  /**
   * 获取操作代码
   *
   * @return 获取到的操作代码
   */
  public byte getOpCode() {
    return OPCODE;
  }

  /**
   * 读取Fake输入
   *
   * @param in in
   * @return 处理结果
   * @throws IOException 异常
   */
  public static FakeInput readFakeInput(X11Input in) throws IOException {
    FakeInput.FakeInputBuilder javaBuilder = FakeInput.builder();
    byte majorOpcode = in.readCard8();
    short length = in.readCard16();
    byte type = in.readByte();
    byte detail = in.readByte();
    byte[] pad5 = in.readPad(2);
    int time = in.readCard32();
    int root = in.readCard32();
    byte[] pad8 = in.readPad(8);
    short rootX = in.readInt16();
    short rootY = in.readInt16();
    byte[] pad11 = in.readPad(7);
    byte deviceid = in.readCard8();
    javaBuilder.type(type);
    javaBuilder.detail(detail);
    javaBuilder.time(time);
    javaBuilder.root(root);
    javaBuilder.rootX(rootX);
    javaBuilder.rootY(rootY);
    javaBuilder.deviceid(deviceid);
    return javaBuilder.build();
  }

  @Override
  public void write(byte majorOpcode, X11Output out) throws IOException {
    out.writeCard8(majorOpcode);
    out.writeCard8((byte) (Byte.toUnsignedInt(OPCODE)));
    out.writeCard16((short) getLength());
    out.writeByte(type);
    out.writeByte(detail);
    out.writePad(2);
    out.writeCard32(time);
    out.writeCard32(root);
    out.writePad(8);
    out.writeInt16(rootX);
    out.writeInt16(rootY);
    out.writePad(7);
    out.writeCard8(deviceid);
  }

  @Override
  public int getSize() {
    return 36;
  }

  /**
   * 获取Plugin名称
   *
   * @return 获取到的Plugin名称
   */
  public String getPluginName() {
    return PLUGIN_NAME;
  }


  public static class FakeInputBuilder {
    @java.lang.SuppressWarnings("all")
    private byte type;
    @java.lang.SuppressWarnings("all")
    private byte detail;
    @java.lang.SuppressWarnings("all")
    private int time;
    @java.lang.SuppressWarnings("all")
    private int root;
    @java.lang.SuppressWarnings("all")
    private short rootX;
    @java.lang.SuppressWarnings("all")
    private short rootY;
    @java.lang.SuppressWarnings("all")
    private byte deviceid;

    /**
     * 获取大小
     *
     * @return 获取到的大小
     */
    public int getSize() {
      return 36;
    }

    /**
     * 构造FakeInputBuilder实例
     */
    @java.lang.SuppressWarnings("all")
    FakeInputBuilder() {
    }

    /**
     *
     * @param type 类型
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public FakeInput.FakeInputBuilder type(final byte type) {
      this.type = type;
      return this;
    }

    /**
     *
     * @param detail 参数
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public FakeInput.FakeInputBuilder detail(final byte detail) {
      this.detail = detail;
      return this;
    }

    /**
     *
     * @param time 时间
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public FakeInput.FakeInputBuilder time(final int time) {
      this.time = time;
      return this;
    }

    /**
     *
     * @param root 根
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public FakeInput.FakeInputBuilder root(final int root) {
      this.root = root;
      return this;
    }

    /**
     *
     * @param rootX 根X
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public FakeInput.FakeInputBuilder rootX(final short rootX) {
      this.rootX = rootX;
      return this;
    }

    /**
     *
     * @param rootY 根Y
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public FakeInput.FakeInputBuilder rootY(final short rootY) {
      this.rootY = rootY;
      return this;
    }

    /**
     *
     * @param deviceid 参数
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public FakeInput.FakeInputBuilder deviceid(final byte deviceid) {
      this.deviceid = deviceid;
      return this;
    }

    /**
     * 构建
     *
     * @return 处理结果
     */
    @java.lang.SuppressWarnings("all")
    public FakeInput build() {
      return new FakeInput(this.type, this.detail, this.time, this.root, this.rootX, this.rootY, this.deviceid);
    }

    @java.lang.Override
    @java.lang.SuppressWarnings("all")
    public java.lang.String toString() {
      return "FakeInput.FakeInputBuilder(type=" + this.type + ", detail=" + this.detail + ", time=" + this.time + ", root=" + this.root + ", rootX=" + this.rootX + ", rootY=" + this.rootY + ", deviceid=" + this.deviceid + ")";
    }
  }

  /**
   * 构造FakeInput实例
   *
   * @param type 类型
   * @param detail detail
   * @param time 时间
   * @param root 根
   * @param rootX 根X
   * @param rootY 根Y
   * @param deviceid deviceid
   */
  @java.lang.SuppressWarnings("all")
  FakeInput(final byte type, final byte detail, final int time, final int root, final short rootX, final short rootY, final byte deviceid) {
    this.type = type;
    this.detail = detail;
    this.time = time;
    this.root = root;
    this.rootX = rootX;
    this.rootY = rootY;
    this.deviceid = deviceid;
  }

  /**
   * 获取构建器
   *
   * @return 处理结果
   */
  @java.lang.SuppressWarnings("all")
  public static FakeInput.FakeInputBuilder builder() {
    return new FakeInput.FakeInputBuilder();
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
   * 获取Detail
   *
   * @return 获取到的Detail
   */
  @java.lang.SuppressWarnings("all")
  public byte getDetail() {
    return this.detail;
  }

  /**
   * 获取时间
   *
   * @return 获取到的时间
   */
  @java.lang.SuppressWarnings("all")
  public int getTime() {
    return this.time;
  }

  /**
   * 获取根
   *
   * @return 获取到的根
   */
  @java.lang.SuppressWarnings("all")
  public int getRoot() {
    return this.root;
  }

  /**
   * 获取根X
   *
   * @return 获取到的根X
   */
  @java.lang.SuppressWarnings("all")
  public short getRootX() {
    return this.rootX;
  }

  /**
   * 获取根Y
   *
   * @return 获取到的根Y
   */
  @java.lang.SuppressWarnings("all")
  public short getRootY() {
    return this.rootY;
  }

  /**
   * 获取Deviceid
   *
   * @return 获取到的Deviceid
   */
  @java.lang.SuppressWarnings("all")
  public byte getDeviceid() {
    return this.deviceid;
  }

  @java.lang.Override
  @java.lang.SuppressWarnings("all")
  public boolean equals(final java.lang.Object o) {
    if (o == this) return true;
    if (!(o instanceof FakeInput)) return false;
    final FakeInput other = (FakeInput) o;
    if (this.getType() != other.getType()) return false;
    if (this.getDetail() != other.getDetail()) return false;
    if (this.getTime() != other.getTime()) return false;
    if (this.getRoot() != other.getRoot()) return false;
    if (this.getRootX() != other.getRootX()) return false;
    if (this.getRootY() != other.getRootY()) return false;
    if (this.getDeviceid() != other.getDeviceid()) return false;
    return true;
  }

  @java.lang.Override
  @java.lang.SuppressWarnings("all")
  public int hashCode() {
    final int PRIME = 59;
    int result = 1;
    result = result * PRIME + this.getType();
    result = result * PRIME + this.getDetail();
    result = result * PRIME + this.getTime();
    result = result * PRIME + this.getRoot();
    result = result * PRIME + this.getRootX();
    result = result * PRIME + this.getRootY();
    result = result * PRIME + this.getDeviceid();
    return result;
  }

  @java.lang.Override
  @java.lang.SuppressWarnings("all")
  public java.lang.String toString() {
    return "FakeInput(type=" + this.getType() + ", detail=" + this.getDetail() + ", time=" + this.getTime() + ", root=" + this.getRoot() + ", rootX=" + this.getRootX() + ", rootY=" + this.getRootY() + ", deviceid=" + this.getDeviceid() + ")";
  }
}
