package com.github.moaxcp.x11.protocol.shm;

import com.github.moaxcp.x11.protocol.OneWayRequest;
import com.github.moaxcp.x11.protocol.X11Input;
import com.github.moaxcp.x11.protocol.X11Output;
import java.io.IOException;

public final class AttachFd implements OneWayRequest {
  public static final String PLUGIN_NAME = "shm";
  public static final byte OPCODE = 6;
  private final int shmseg;
  private final int shmFd;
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
   * 读取AttachFd
   *
   * @param in in
   * @return 处理结果
   * @throws IOException 异常
   */
  public static AttachFd readAttachFd(X11Input in) throws IOException {
    AttachFd.AttachFdBuilder javaBuilder = AttachFd.builder();
    byte majorOpcode = in.readCard8();
    short length = in.readCard16();
    int shmseg = in.readCard32();
    int shmFd = in.readInt32();
    boolean readOnly = in.readBool();
    byte[] pad6 = in.readPad(3);
    javaBuilder.shmseg(shmseg);
    javaBuilder.shmFd(shmFd);
    javaBuilder.readOnly(readOnly);
    return javaBuilder.build();
  }

  @Override
  public void write(byte majorOpcode, X11Output out) throws IOException {
    out.writeCard8(majorOpcode);
    out.writeCard8((byte) (Byte.toUnsignedInt(OPCODE)));
    out.writeCard16((short) getLength());
    out.writeCard32(shmseg);
    out.writeInt32(shmFd);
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


  public static class AttachFdBuilder {
    @java.lang.SuppressWarnings("all")
    private int shmseg;
    @java.lang.SuppressWarnings("all")
    private int shmFd;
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
     * 构造AttachFdBuilder实例
     */
    @java.lang.SuppressWarnings("all")
    AttachFdBuilder() {
    }

    /**
     *
     * @param shmseg 参数
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public AttachFd.AttachFdBuilder shmseg(final int shmseg) {
      this.shmseg = shmseg;
      return this;
    }

    /**
     *
     * @param shmFd shmFd
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public AttachFd.AttachFdBuilder shmFd(final int shmFd) {
      this.shmFd = shmFd;
      return this;
    }

    /**
     *
     * @param readOnly 读取Only
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public AttachFd.AttachFdBuilder readOnly(final boolean readOnly) {
      this.readOnly = readOnly;
      return this;
    }

    /**
     * 构建
     *
     * @return 处理结果
     */
    @java.lang.SuppressWarnings("all")
    public AttachFd build() {
      return new AttachFd(this.shmseg, this.shmFd, this.readOnly);
    }

    @java.lang.Override
    @java.lang.SuppressWarnings("all")
    public java.lang.String toString() {
      return "AttachFd.AttachFdBuilder(shmseg=" + this.shmseg + ", shmFd=" + this.shmFd + ", readOnly=" + this.readOnly + ")";
    }
  }

  /**
   * 构造AttachFd实例
   *
   * @param shmseg shmseg
   * @param shmFd shmFd
   * @param readOnly 读取Only
   */
  @java.lang.SuppressWarnings("all")
  AttachFd(final int shmseg, final int shmFd, final boolean readOnly) {
    this.shmseg = shmseg;
    this.shmFd = shmFd;
    this.readOnly = readOnly;
  }

  /**
   * 获取构建器
   *
   * @return 处理结果
   */
  @java.lang.SuppressWarnings("all")
  public static AttachFd.AttachFdBuilder builder() {
    return new AttachFd.AttachFdBuilder();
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
   * 获取ShmFd
   *
   * @return 获取到的ShmFd
   */
  @java.lang.SuppressWarnings("all")
  public int getShmFd() {
    return this.shmFd;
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
    if (!(o instanceof AttachFd)) return false;
    final AttachFd other = (AttachFd) o;
    if (this.getShmseg() != other.getShmseg()) return false;
    if (this.getShmFd() != other.getShmFd()) return false;
    if (this.isReadOnly() != other.isReadOnly()) return false;
    return true;
  }

  @java.lang.Override
  @java.lang.SuppressWarnings("all")
  public int hashCode() {
    final int PRIME = 59;
    int result = 1;
    result = result * PRIME + this.getShmseg();
    result = result * PRIME + this.getShmFd();
    result = result * PRIME + (this.isReadOnly() ? 79 : 97);
    return result;
  }

  @java.lang.Override
  @java.lang.SuppressWarnings("all")
  public java.lang.String toString() {
    return "AttachFd(shmseg=" + this.getShmseg() + ", shmFd=" + this.getShmFd() + ", readOnly=" + this.isReadOnly() + ")";
  }
}
