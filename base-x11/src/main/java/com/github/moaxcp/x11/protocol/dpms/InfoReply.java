package com.github.moaxcp.x11.protocol.dpms;

import com.github.moaxcp.x11.protocol.X11Input;
import com.github.moaxcp.x11.protocol.X11Output;
import com.github.moaxcp.x11.protocol.XReply;
import java.io.IOException;

public final class InfoReply implements XReply {
  public static final String PLUGIN_NAME = "dpms";
  private final short sequenceNumber;
  private final short powerLevel;
  private final boolean state;

  /**
   * 读取信息Reply
   *
   * @param pad1 pad1
   * @param sequenceNumber sequence数值
   * @param in in
   * @return 处理结果
   * @throws IOException 异常
   */
  public static InfoReply readInfoReply(byte pad1, short sequenceNumber, X11Input in) throws IOException {
    InfoReply.InfoReplyBuilder javaBuilder = InfoReply.builder();
    int length = in.readCard32();
    short powerLevel = in.readCard16();
    boolean state = in.readBool();
    byte[] pad6 = in.readPad(21);
    javaBuilder.sequenceNumber(sequenceNumber);
    javaBuilder.powerLevel(powerLevel);
    javaBuilder.state(state);
    return javaBuilder.build();
  }

  @Override
  public void write(X11Output out) throws IOException {
    out.writeCard8(getResponseCode());
    out.writePad(1);
    out.writeCard16(sequenceNumber);
    out.writeCard32(getLength());
    out.writeCard16(powerLevel);
    out.writeBool(state);
    out.writePad(21);
  }

  @Override
  public int getSize() {
    return 32;
  }

  /**
   * 获取Plugin名称
   *
   * @return 获取到的Plugin名称
   */
  public String getPluginName() {
    return PLUGIN_NAME;
  }


  public static class InfoReplyBuilder {
    @java.lang.SuppressWarnings("all")
    private short sequenceNumber;
    @java.lang.SuppressWarnings("all")
    private short powerLevel;
    @java.lang.SuppressWarnings("all")
    private boolean state;

    /**
     * 获取power级别
     *
     * @param powerLevel power级别
     * @return 处理结果
     */
    public InfoReply.InfoReplyBuilder powerLevel(DPMSMode powerLevel) {
      this.powerLevel = (short) powerLevel.getValue();
      return this;
    }

    /**
     * 获取power级别
     *
     * @param powerLevel power级别
     * @return 处理结果
     */
    public InfoReply.InfoReplyBuilder powerLevel(short powerLevel) {
      this.powerLevel = powerLevel;
      return this;
    }

    /**
     * 获取大小
     *
     * @return 获取到的大小
     */
    public int getSize() {
      return 32;
    }

    /**
     * 构造InfoReplyBuilder实例
     */
    @java.lang.SuppressWarnings("all")
    InfoReplyBuilder() {
    }

    /**
     *
     * @param sequenceNumber sequence数值
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public InfoReply.InfoReplyBuilder sequenceNumber(final short sequenceNumber) {
      this.sequenceNumber = sequenceNumber;
      return this;
    }

    /**
     *
     * @param state 状态
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public InfoReply.InfoReplyBuilder state(final boolean state) {
      this.state = state;
      return this;
    }

    /**
     * 构建
     *
     * @return 处理结果
     */
    @java.lang.SuppressWarnings("all")
    public InfoReply build() {
      return new InfoReply(this.sequenceNumber, this.powerLevel, this.state);
    }

    @java.lang.Override
    @java.lang.SuppressWarnings("all")
    public java.lang.String toString() {
      return "InfoReply.InfoReplyBuilder(sequenceNumber=" + this.sequenceNumber + ", powerLevel=" + this.powerLevel + ", state=" + this.state + ")";
    }
  }

  /**
   * 构造InfoReply实例
   *
   * @param sequenceNumber sequence数值
   * @param powerLevel power级别
   * @param state 状态
   */
  @java.lang.SuppressWarnings("all")
  InfoReply(final short sequenceNumber, final short powerLevel, final boolean state) {
    this.sequenceNumber = sequenceNumber;
    this.powerLevel = powerLevel;
    this.state = state;
  }

  /**
   * 获取构建器
   *
   * @return 处理结果
   */
  @java.lang.SuppressWarnings("all")
  public static InfoReply.InfoReplyBuilder builder() {
    return new InfoReply.InfoReplyBuilder();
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
   * 获取Power级别
   *
   * @return 获取到的Power级别
   */
  @java.lang.SuppressWarnings("all")
  public short getPowerLevel() {
    return this.powerLevel;
  }

  /**
   * 判断是否为状态
   *
   * @return 是否满足条件
   */
  @java.lang.SuppressWarnings("all")
  public boolean isState() {
    return this.state;
  }

  @java.lang.Override
  @java.lang.SuppressWarnings("all")
  public boolean equals(final java.lang.Object o) {
    if (o == this) return true;
    if (!(o instanceof InfoReply)) return false;
    final InfoReply other = (InfoReply) o;
    if (this.getSequenceNumber() != other.getSequenceNumber()) return false;
    if (this.getPowerLevel() != other.getPowerLevel()) return false;
    if (this.isState() != other.isState()) return false;
    return true;
  }

  @java.lang.Override
  @java.lang.SuppressWarnings("all")
  public int hashCode() {
    final int PRIME = 59;
    int result = 1;
    result = result * PRIME + this.getSequenceNumber();
    result = result * PRIME + this.getPowerLevel();
    result = result * PRIME + (this.isState() ? 79 : 97);
    return result;
  }

  @java.lang.Override
  @java.lang.SuppressWarnings("all")
  public java.lang.String toString() {
    return "InfoReply(sequenceNumber=" + this.getSequenceNumber() + ", powerLevel=" + this.getPowerLevel() + ", state=" + this.isState() + ")";
  }
}
