package com.github.moaxcp.x11.protocol.shm;

import com.github.moaxcp.x11.protocol.OneWayRequest;
import com.github.moaxcp.x11.protocol.X11Input;
import com.github.moaxcp.x11.protocol.X11Output;
import java.io.IOException;

public final class Attach implements OneWayRequest {
  public static final String PLUGIN_NAME = "shm";
  public static final byte OPCODE = 1;
  private final int shmseg;
  private final int shmid;
  private final boolean readOnly;

  /**
   * 获取操作代码
   *
   * @return 获取到的操作代码
   */
  public byte getOpCode() {
    return OPCODE;
  }

  /**
   * 读取Attach
   *
   * @param in in
   * @return 处理结果
   * @throws IOException 异常
   */
  public static Attach readAttach(X11Input in) throws IOException {
    Attach.AttachBuilder javaBuilder = Attach.builder();
    byte majorOpcode = in.readCard8();
    short length = in.readCard16();
    int shmseg = in.readCard32();
    int shmid = in.readCard32();
    boolean readOnly = in.readBool();
    byte[] pad6 = in.readPad(3);
    javaBuilder.shmseg(shmseg);
    javaBuilder.shmid(shmid);
    javaBuilder.readOnly(readOnly);
    return javaBuilder.build();
  }

  @Override
  public void write(byte majorOpcode, X11Output out) throws IOException {
    out.writeCard8(majorOpcode);
    out.writeCard8((byte) (Byte.toUnsignedInt(OPCODE)));
    out.writeCard16((short) getLength());
    out.writeCard32(shmseg);
    out.writeCard32(shmid);
    out.writeBool(readOnly);
    out.writePad(3);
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


  public static class AttachBuilder {
    @java.lang.SuppressWarnings("all")
    private int shmseg;
    @java.lang.SuppressWarnings("all")
    private int shmid;
    @java.lang.SuppressWarnings("all")
    private boolean readOnly;

    /**
     * 获取大小
     *
     * @return 获取到的大小
     */
    public int getSize() {
      return 16;
    }

    /**
     * 构造AttachBuilder实例
     */
    @java.lang.SuppressWarnings("all")
    AttachBuilder() {
    }

    /**
     *
     * @param shmseg 参数
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public Attach.AttachBuilder shmseg(final int shmseg) {
      this.shmseg = shmseg;
      return this;
    }

    /**
     *
     * @param shmid 参数
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public Attach.AttachBuilder shmid(final int shmid) {
      this.shmid = shmid;
      return this;
    }

    /**
     *
     * @param readOnly 读取Only
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public Attach.AttachBuilder readOnly(final boolean readOnly) {
      this.readOnly = readOnly;
      return this;
    }

    /**
     * 构建
     *
     * @return 处理结果
     */
    @java.lang.SuppressWarnings("all")
    public Attach build() {
      return new Attach(this.shmseg, this.shmid, this.readOnly);
    }

    @java.lang.Override
    @java.lang.SuppressWarnings("all")
    public java.lang.String toString() {
      return "Attach.AttachBuilder(shmseg=" + this.shmseg + ", shmid=" + this.shmid + ", readOnly=" + this.readOnly + ")";
    }
  }

  /**
   * 构造Attach实例
   *
   * @param shmseg shmseg
   * @param shmid shmid
   * @param readOnly 读取Only
   */
  @java.lang.SuppressWarnings("all")
  Attach(final int shmseg, final int shmid, final boolean readOnly) {
    this.shmseg = shmseg;
    this.shmid = shmid;
    this.readOnly = readOnly;
  }

  /**
   * 获取构建器
   *
   * @return 处理结果
   */
  @java.lang.SuppressWarnings("all")
  public static Attach.AttachBuilder builder() {
    return new Attach.AttachBuilder();
  }

  /**
   * 获取Shmseg
   *
   * @return 获取到的Shmseg
   */
  @java.lang.SuppressWarnings("all")
  public int getShmseg() {
    return this.shmseg;
  }

  /**
   * 获取Shmid
   *
   * @return 获取到的Shmid
   */
  @java.lang.SuppressWarnings("all")
  public int getShmid() {
    return this.shmid;
  }

  /**
   * 判断是否为读取Only
   *
   * @return 是否满足条件
   */
  @java.lang.SuppressWarnings("all")
  public boolean isReadOnly() {
    return this.readOnly;
  }

  @java.lang.Override
  @java.lang.SuppressWarnings("all")
  public boolean equals(final java.lang.Object o) {
    if (o == this) return true;
    if (!(o instanceof Attach)) return false;
    final Attach other = (Attach) o;
    if (this.getShmseg() != other.getShmseg()) return false;
    if (this.getShmid() != other.getShmid()) return false;
    if (this.isReadOnly() != other.isReadOnly()) return false;
    return true;
  }

  @java.lang.Override
  @java.lang.SuppressWarnings("all")
  public int hashCode() {
    final int PRIME = 59;
    int result = 1;
    result = result * PRIME + this.getShmseg();
    result = result * PRIME + this.getShmid();
    result = result * PRIME + (this.isReadOnly() ? 79 : 97);
    return result;
  }

  @java.lang.Override
  @java.lang.SuppressWarnings("all")
  public java.lang.String toString() {
    return "Attach(shmseg=" + this.getShmseg() + ", shmid=" + this.getShmid() + ", readOnly=" + this.isReadOnly() + ")";
  }
}
