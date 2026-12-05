package com.github.moaxcp.x11.protocol.xproto;

import java.util.ArrayList;
import java.util.List;
import com.github.moaxcp.x11.protocol.X11Input;
import com.github.moaxcp.x11.protocol.X11Output;
import com.github.moaxcp.x11.protocol.XObject;
import com.github.moaxcp.x11.protocol.XReply;
import java.io.IOException;

public final class GetFontPathReply implements XReply {
  public static final String PLUGIN_NAME = "xproto";
  private final short sequenceNumber;
  private final List<Str> path;

  /**
   * 读取Get字体路径Reply
   *
   * @param pad1 pad1
   * @param sequenceNumber sequence数值
   * @param in in
   * @return 处理结果
   * @throws IOException 异常
   */
  public static GetFontPathReply readGetFontPathReply(byte pad1, short sequenceNumber, X11Input in) throws IOException {
    GetFontPathReply.GetFontPathReplyBuilder javaBuilder = GetFontPathReply.builder();
    int length = in.readCard32();
    short pathLen = in.readCard16();
    byte[] pad5 = in.readPad(22);
    List<Str> path = new ArrayList<>(Short.toUnsignedInt(pathLen));
    for (int i = 0; i < Short.toUnsignedInt(pathLen); i++) {
      path.add(Str.readStr(in));
    }
    javaBuilder.sequenceNumber(sequenceNumber);
    javaBuilder.path(List.copyOf(path));
    if (javaBuilder.getSize() < 32) {
      in.readPad(32 - javaBuilder.getSize());
    }
    in.readPadAlign(javaBuilder.getSize());
    return javaBuilder.build();
  }

  @Override
  public void write(X11Output out) throws IOException {
    out.writeCard8(getResponseCode());
    out.writePad(1);
    out.writeCard16(sequenceNumber);
    out.writeCard32(getLength());
    short pathLen = (short) path.size();
    out.writeCard16(pathLen);
    out.writePad(22);
    for (Str t : path) {
      t.write(out);
    }
    out.writePadAlign(getSize());
  }

  @Override
  public int getSize() {
    return 32 + XObject.sizeOf(path);
  }

  /**
   * 获取Plugin名称
   *
   * @return 获取到的Plugin名称
   */
  public String getPluginName() {
    return PLUGIN_NAME;
  }


  public static class GetFontPathReplyBuilder {
    @java.lang.SuppressWarnings("all")
    private short sequenceNumber;
    @java.lang.SuppressWarnings("all")
    private List<Str> path;

    /**
     * 获取大小
     *
     * @return 获取到的大小
     */
    public int getSize() {
      return 32 + XObject.sizeOf(path);
    }

    /**
     * 构造GetFontPathReplyBuilder实例
     */
    @java.lang.SuppressWarnings("all")
    GetFontPathReplyBuilder() {
    }

    /**
     *
     * @param sequenceNumber sequence数值
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public GetFontPathReply.GetFontPathReplyBuilder sequenceNumber(final short sequenceNumber) {
      this.sequenceNumber = sequenceNumber;
      return this;
    }

    /**
     *
     * @param path 路径
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public GetFontPathReply.GetFontPathReplyBuilder path(final List<Str> path) {
      if (path == null) {
        throw new java.lang.NullPointerException("path is marked non-null but is null");
      }
      this.path = path;
      return this;
    }

    /**
     * 构建
     *
     * @return 处理结果
     */
    @java.lang.SuppressWarnings("all")
    public GetFontPathReply build() {
      return new GetFontPathReply(this.sequenceNumber, this.path);
    }

    @java.lang.Override
    @java.lang.SuppressWarnings("all")
    public java.lang.String toString() {
      return "GetFontPathReply.GetFontPathReplyBuilder(sequenceNumber=" + this.sequenceNumber + ", path=" + this.path + ")";
    }
  }

  /**
   * 构造GetFontPathReply实例
   *
   * @param sequenceNumber sequence数值
   * @param path 路径
   */
  @java.lang.SuppressWarnings("all")
  GetFontPathReply(final short sequenceNumber, final List<Str> path) {
    if (path == null) {
      throw new java.lang.NullPointerException("path is marked non-null but is null");
    }
    this.sequenceNumber = sequenceNumber;
    this.path = path;
  }

  /**
   * 获取构建器
   *
   * @return 处理结果
   */
  @java.lang.SuppressWarnings("all")
  public static GetFontPathReply.GetFontPathReplyBuilder builder() {
    return new GetFontPathReply.GetFontPathReplyBuilder();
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
   * 获取路径
   *
   * @return 获取到的路径
   */
  @java.lang.SuppressWarnings("all")
  public List<Str> getPath() {
    return this.path;
  }

  @java.lang.Override
  @java.lang.SuppressWarnings("all")
  public boolean equals(final java.lang.Object o) {
    if (o == this) return true;
    if (!(o instanceof GetFontPathReply)) return false;
    final GetFontPathReply other = (GetFontPathReply) o;
    if (this.getSequenceNumber() != other.getSequenceNumber()) return false;
    final java.lang.Object this$path = this.getPath();
    final java.lang.Object other$path = other.getPath();
    if (this$path == null ? other$path != null : !this$path.equals(other$path)) return false;
    return true;
  }

  @java.lang.Override
  @java.lang.SuppressWarnings("all")
  public int hashCode() {
    final int PRIME = 59;
    int result = 1;
    result = result * PRIME + this.getSequenceNumber();
    final java.lang.Object $path = this.getPath();
    result = result * PRIME + ($path == null ? 43 : $path.hashCode());
    return result;
  }

  @java.lang.Override
  @java.lang.SuppressWarnings("all")
  public java.lang.String toString() {
    return "GetFontPathReply(sequenceNumber=" + this.getSequenceNumber() + ", path=" + this.getPath() + ")";
  }
}
