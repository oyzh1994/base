package com.github.moaxcp.x11.protocol.xproto;

import com.github.moaxcp.x11.protocol.X11Input;
import com.github.moaxcp.x11.protocol.X11Output;
import com.github.moaxcp.x11.protocol.XReply;
import java.io.IOException;

public final class GetKeyboardControlReply implements XReply {
  public static final String PLUGIN_NAME = "xproto";
  private final byte globalAutoRepeat;
  private final short sequenceNumber;
  private final int ledMask;
  private final byte keyClickPercent;
  private final byte bellPercent;
  private final short bellPitch;
  private final short bellDuration;
  private final byte[] autoRepeats;

  /**
   * 读取GetKeyboard控件Reply
   *
   * @param globalAutoRepeat globalAutoRepeat
   * @param sequenceNumber sequence数值
   * @param in in
   * @return 处理结果
   * @throws IOException 异常
   */
  public static GetKeyboardControlReply readGetKeyboardControlReply(byte globalAutoRepeat, short sequenceNumber, X11Input in) throws IOException {
    GetKeyboardControlReply.GetKeyboardControlReplyBuilder javaBuilder = GetKeyboardControlReply.builder();
    int length = in.readCard32();
    int ledMask = in.readCard32();
    byte keyClickPercent = in.readCard8();
    byte bellPercent = in.readCard8();
    short bellPitch = in.readCard16();
    short bellDuration = in.readCard16();
    byte[] pad9 = in.readPad(2);
    byte[] autoRepeats = in.readCard8(32);
    javaBuilder.globalAutoRepeat(globalAutoRepeat);
    javaBuilder.sequenceNumber(sequenceNumber);
    javaBuilder.ledMask(ledMask);
    javaBuilder.keyClickPercent(keyClickPercent);
    javaBuilder.bellPercent(bellPercent);
    javaBuilder.bellPitch(bellPitch);
    javaBuilder.bellDuration(bellDuration);
    javaBuilder.autoRepeats(autoRepeats);
    if (javaBuilder.getSize() < 32) {
      in.readPad(32 - javaBuilder.getSize());
    }
    in.readPadAlign(javaBuilder.getSize());
    return javaBuilder.build();
  }

  @Override
  public void write(X11Output out) throws IOException {
    out.writeCard8(getResponseCode());
    out.writeByte(globalAutoRepeat);
    out.writeCard16(sequenceNumber);
    out.writeCard32(getLength());
    out.writeCard32(ledMask);
    out.writeCard8(keyClickPercent);
    out.writeCard8(bellPercent);
    out.writeCard16(bellPitch);
    out.writeCard16(bellDuration);
    out.writePad(2);
    out.writeCard8(autoRepeats);
    out.writePadAlign(getSize());
  }

  @Override
  public int getSize() {
    return 20 + 1 * autoRepeats.length;
  }

  /**
   * 获取Plugin名称
   *
   * @return 获取到的Plugin名称
   */
  public String getPluginName() {
    return PLUGIN_NAME;
  }


  public static class GetKeyboardControlReplyBuilder {
    @java.lang.SuppressWarnings("all")
    private byte globalAutoRepeat;
    @java.lang.SuppressWarnings("all")
    private short sequenceNumber;
    @java.lang.SuppressWarnings("all")
    private int ledMask;
    @java.lang.SuppressWarnings("all")
    private byte keyClickPercent;
    @java.lang.SuppressWarnings("all")
    private byte bellPercent;
    @java.lang.SuppressWarnings("all")
    private short bellPitch;
    @java.lang.SuppressWarnings("all")
    private short bellDuration;
    @java.lang.SuppressWarnings("all")
    private byte[] autoRepeats;

    /**
     * 获取globalAutoRepeat
     *
     * @param globalAutoRepeat globalAutoRepeat
     * @return 处理结果
     */
    public GetKeyboardControlReply.GetKeyboardControlReplyBuilder globalAutoRepeat(AutoRepeatMode globalAutoRepeat) {
      this.globalAutoRepeat = (byte) globalAutoRepeat.getValue();
      return this;
    }

    /**
     * 获取globalAutoRepeat
     *
     * @param globalAutoRepeat globalAutoRepeat
     * @return 处理结果
     */
    public GetKeyboardControlReply.GetKeyboardControlReplyBuilder globalAutoRepeat(byte globalAutoRepeat) {
      this.globalAutoRepeat = globalAutoRepeat;
      return this;
    }

    /**
     * 获取大小
     *
     * @return 获取到的大小
     */
    public int getSize() {
      return 20 + 1 * autoRepeats.length;
    }

    /**
     * 构造GetKeyboardControlReplyBuilder实例
     */
    @java.lang.SuppressWarnings("all")
    GetKeyboardControlReplyBuilder() {
    }

    /**
     *
     * @param sequenceNumber sequence数值
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public GetKeyboardControlReply.GetKeyboardControlReplyBuilder sequenceNumber(final short sequenceNumber) {
      this.sequenceNumber = sequenceNumber;
      return this;
    }

    /**
     *
     * @param ledMask ledMask
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public GetKeyboardControlReply.GetKeyboardControlReplyBuilder ledMask(final int ledMask) {
      this.ledMask = ledMask;
      return this;
    }

    /**
     *
     * @param keyClickPercent 键ClickPercent
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public GetKeyboardControlReply.GetKeyboardControlReplyBuilder keyClickPercent(final byte keyClickPercent) {
      this.keyClickPercent = keyClickPercent;
      return this;
    }

    /**
     *
     * @param bellPercent bellPercent
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public GetKeyboardControlReply.GetKeyboardControlReplyBuilder bellPercent(final byte bellPercent) {
      this.bellPercent = bellPercent;
      return this;
    }

    /**
     *
     * @param bellPitch bellPitch
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public GetKeyboardControlReply.GetKeyboardControlReplyBuilder bellPitch(final short bellPitch) {
      this.bellPitch = bellPitch;
      return this;
    }

    /**
     *
     * @param bellDuration bell时长
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public GetKeyboardControlReply.GetKeyboardControlReplyBuilder bellDuration(final short bellDuration) {
      this.bellDuration = bellDuration;
      return this;
    }

    /**
     *
     * @param autoRepeats autoRepeats
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public GetKeyboardControlReply.GetKeyboardControlReplyBuilder autoRepeats(final byte[] autoRepeats) {
      if (autoRepeats == null) {
        throw new java.lang.NullPointerException("autoRepeats is marked non-null but is null");
      }
      this.autoRepeats = autoRepeats;
      return this;
    }

    /**
     * 构建
     *
     * @return 处理结果
     */
    @java.lang.SuppressWarnings("all")
    public GetKeyboardControlReply build() {
      return new GetKeyboardControlReply(this.globalAutoRepeat, this.sequenceNumber, this.ledMask, this.keyClickPercent, this.bellPercent, this.bellPitch, this.bellDuration, this.autoRepeats);
    }

    @java.lang.Override
    @java.lang.SuppressWarnings("all")
    public java.lang.String toString() {
      return "GetKeyboardControlReply.GetKeyboardControlReplyBuilder(globalAutoRepeat=" + this.globalAutoRepeat + ", sequenceNumber=" + this.sequenceNumber + ", ledMask=" + this.ledMask + ", keyClickPercent=" + this.keyClickPercent + ", bellPercent=" + this.bellPercent + ", bellPitch=" + this.bellPitch + ", bellDuration=" + this.bellDuration + ", autoRepeats=" + java.util.Arrays.toString(this.autoRepeats) + ")";
    }
  }

  /**
   * 构造GetKeyboardControlReply实例
   *
   * @param globalAutoRepeat globalAutoRepeat
   * @param sequenceNumber sequence数值
   * @param ledMask ledMask
   * @param keyClickPercent 键ClickPercent
   * @param bellPercent bellPercent
   * @param bellPitch bellPitch
   * @param bellDuration bell时长
   * @param autoRepeats autoRepeats
   */
  @java.lang.SuppressWarnings("all")
  GetKeyboardControlReply(final byte globalAutoRepeat, final short sequenceNumber, final int ledMask, final byte keyClickPercent, final byte bellPercent, final short bellPitch, final short bellDuration, final byte[] autoRepeats) {
    if (autoRepeats == null) {
      throw new java.lang.NullPointerException("autoRepeats is marked non-null but is null");
    }
    this.globalAutoRepeat = globalAutoRepeat;
    this.sequenceNumber = sequenceNumber;
    this.ledMask = ledMask;
    this.keyClickPercent = keyClickPercent;
    this.bellPercent = bellPercent;
    this.bellPitch = bellPitch;
    this.bellDuration = bellDuration;
    this.autoRepeats = autoRepeats;
  }

  /**
   * 获取构建器
   *
   * @return 处理结果
   */
  @java.lang.SuppressWarnings("all")
  public static GetKeyboardControlReply.GetKeyboardControlReplyBuilder builder() {
    return new GetKeyboardControlReply.GetKeyboardControlReplyBuilder();
  }

  /**
   * 获取GlobalAutoRepeat
   *
   * @return 获取到的GlobalAutoRepeat
   */
  @java.lang.SuppressWarnings("all")
  public byte getGlobalAutoRepeat() {
    return this.globalAutoRepeat;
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
   * 获取LedMask
   *
   * @return 获取到的LedMask
   */
  @java.lang.SuppressWarnings("all")
  public int getLedMask() {
    return this.ledMask;
  }

  /**
   * 获取键ClickPercent
   *
   * @return 获取到的键ClickPercent
   */
  @java.lang.SuppressWarnings("all")
  public byte getKeyClickPercent() {
    return this.keyClickPercent;
  }

  /**
   * 获取BellPercent
   *
   * @return 获取到的BellPercent
   */
  @java.lang.SuppressWarnings("all")
  public byte getBellPercent() {
    return this.bellPercent;
  }

  /**
   * 获取BellPitch
   *
   * @return 获取到的BellPitch
   */
  @java.lang.SuppressWarnings("all")
  public short getBellPitch() {
    return this.bellPitch;
  }

  /**
   * 获取Bell时长
   *
   * @return 获取到的Bell时长
   */
  @java.lang.SuppressWarnings("all")
  public short getBellDuration() {
    return this.bellDuration;
  }

  /**
   * 获取AutoRepeats
   *
   * @return 获取到的AutoRepeats
   */
  @java.lang.SuppressWarnings("all")
  public byte[] getAutoRepeats() {
    return this.autoRepeats;
  }

  @java.lang.Override
  @java.lang.SuppressWarnings("all")
  public boolean equals(final java.lang.Object o) {
    if (o == this) return true;
    if (!(o instanceof GetKeyboardControlReply)) return false;
    final GetKeyboardControlReply other = (GetKeyboardControlReply) o;
    if (this.getGlobalAutoRepeat() != other.getGlobalAutoRepeat()) return false;
    if (this.getSequenceNumber() != other.getSequenceNumber()) return false;
    if (this.getLedMask() != other.getLedMask()) return false;
    if (this.getKeyClickPercent() != other.getKeyClickPercent()) return false;
    if (this.getBellPercent() != other.getBellPercent()) return false;
    if (this.getBellPitch() != other.getBellPitch()) return false;
    if (this.getBellDuration() != other.getBellDuration()) return false;
    if (!java.util.Arrays.equals(this.getAutoRepeats(), other.getAutoRepeats())) return false;
    return true;
  }

  @java.lang.Override
  @java.lang.SuppressWarnings("all")
  public int hashCode() {
    final int PRIME = 59;
    int result = 1;
    result = result * PRIME + this.getGlobalAutoRepeat();
    result = result * PRIME + this.getSequenceNumber();
    result = result * PRIME + this.getLedMask();
    result = result * PRIME + this.getKeyClickPercent();
    result = result * PRIME + this.getBellPercent();
    result = result * PRIME + this.getBellPitch();
    result = result * PRIME + this.getBellDuration();
    result = result * PRIME + java.util.Arrays.hashCode(this.getAutoRepeats());
    return result;
  }

  @java.lang.Override
  @java.lang.SuppressWarnings("all")
  public java.lang.String toString() {
    return "GetKeyboardControlReply(globalAutoRepeat=" + this.getGlobalAutoRepeat() + ", sequenceNumber=" + this.getSequenceNumber() + ", ledMask=" + this.getLedMask() + ", keyClickPercent=" + this.getKeyClickPercent() + ", bellPercent=" + this.getBellPercent() + ", bellPitch=" + this.getBellPitch() + ", bellDuration=" + this.getBellDuration() + ", autoRepeats=" + java.util.Arrays.toString(this.getAutoRepeats()) + ")";
  }
}
