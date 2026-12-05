package com.github.moaxcp.x11.protocol.xkb;

import com.github.moaxcp.x11.protocol.X11Input;
import com.github.moaxcp.x11.protocol.X11Output;
import com.github.moaxcp.x11.protocol.XEvent;
import com.github.moaxcp.x11.protocol.xproto.ModMask;
import java.io.IOException;

public final class ActionMessageEvent implements XEvent {
  public static final String PLUGIN_NAME = "xkb";
  public static final byte NUMBER = 9;
  private final byte firstEventOffset;
  private final boolean sentEvent;
  private final byte xkbType;
  private final short sequenceNumber;
  private final int time;
  private final byte deviceID;
  private final byte keycode;
  private final boolean press;
  private final boolean keyEventFollows;
  private final byte mods;
  private final byte group;
  private final byte[] message;

  @Override
  public byte getResponseCode() {
    return (byte) (firstEventOffset + NUMBER);
  }

  @Override
  public byte getNumber() {
    return NUMBER;
  }

  /**
   * 读取Action消息事件
   *
   * @param firstEventOffset first事件偏移量
   * @param sentEvent sent事件
   * @param in in
   * @return 处理结果
   * @throws IOException 异常
   */
  public static ActionMessageEvent readActionMessageEvent(byte firstEventOffset, boolean sentEvent, X11Input in) throws IOException {
    ActionMessageEvent.ActionMessageEventBuilder javaBuilder = ActionMessageEvent.builder();
    byte xkbType = in.readCard8();
    short sequenceNumber = in.readCard16();
    int time = in.readCard32();
    byte deviceID = in.readCard8();
    byte keycode = in.readCard8();
    boolean press = in.readBool();
    boolean keyEventFollows = in.readBool();
    byte mods = in.readCard8();
    byte group = in.readCard8();
    byte[] message = in.readChar(8);
    byte[] pad11 = in.readPad(10);
    javaBuilder.xkbType(xkbType);
    javaBuilder.sequenceNumber(sequenceNumber);
    javaBuilder.time(time);
    javaBuilder.deviceID(deviceID);
    javaBuilder.keycode(keycode);
    javaBuilder.press(press);
    javaBuilder.keyEventFollows(keyEventFollows);
    javaBuilder.mods(mods);
    javaBuilder.group(group);
    javaBuilder.message(message);
    javaBuilder.sentEvent(sentEvent);
    javaBuilder.firstEventOffset(firstEventOffset);
    if (javaBuilder.getSize() < 32) {
      in.readPad(32 - javaBuilder.getSize());
    }
    return javaBuilder.build();
  }

  @Override
  public void write(X11Output out) throws IOException {
    out.writeCard8(sentEvent ? (byte) (128 | getResponseCode()) : getResponseCode());
    out.writeCard8(xkbType);
    out.writeCard16(sequenceNumber);
    out.writeCard32(time);
    out.writeCard8(deviceID);
    out.writeCard8(keycode);
    out.writeBool(press);
    out.writeBool(keyEventFollows);
    out.writeCard8(mods);
    out.writeCard8(group);
    out.writeChar(message);
    out.writePad(10);
    out.writePadAlign(getSize());
  }

  /**
   * 判断是否为ModsEnabled
   *
   * @param maskEnums maskEnums
   * @return 是否满足条件
   */
  public boolean isModsEnabled(ModMask... maskEnums) {
    if (maskEnums == null) {
      throw new java.lang.NullPointerException("maskEnums is marked non-null but is null");
    }
    for (ModMask m : maskEnums) {
      if (!m.isEnabled(mods)) {
        return false;
      }
    }
    return true;
  }

  @Override
  public int getSize() {
    return 24 + 1 * message.length;
  }

  /**
   * 获取Plugin名称
   *
   * @return 获取到的Plugin名称
   */
  public String getPluginName() {
    return PLUGIN_NAME;
  }


  public static class ActionMessageEventBuilder {
    @java.lang.SuppressWarnings("all")
    private byte firstEventOffset;
    @java.lang.SuppressWarnings("all")
    private boolean sentEvent;
    @java.lang.SuppressWarnings("all")
    private byte xkbType;
    @java.lang.SuppressWarnings("all")
    private short sequenceNumber;
    @java.lang.SuppressWarnings("all")
    private int time;
    @java.lang.SuppressWarnings("all")
    private byte deviceID;
    @java.lang.SuppressWarnings("all")
    private byte keycode;
    @java.lang.SuppressWarnings("all")
    private boolean press;
    @java.lang.SuppressWarnings("all")
    private boolean keyEventFollows;
    @java.lang.SuppressWarnings("all")
    private byte mods;
    @java.lang.SuppressWarnings("all")
    private byte group;
    @java.lang.SuppressWarnings("all")
    private byte[] message;

    /**
     * 判断是否为ModsEnabled
     *
     * @param maskEnums maskEnums
     * @return 是否满足条件
     */
    public boolean isModsEnabled(ModMask... maskEnums) {
      if (maskEnums == null) {
        throw new java.lang.NullPointerException("maskEnums is marked non-null but is null");
      }
      for (ModMask m : maskEnums) {
        if (!m.isEnabled(mods)) {
          return false;
        }
      }
      return true;
    }

    /**
     * 获取modsEnable
     *
     * @param maskEnums maskEnums
     * @return 处理结果
     */
    public ActionMessageEvent.ActionMessageEventBuilder modsEnable(ModMask... maskEnums) {
      for (ModMask m : maskEnums) {
        mods((byte) m.enableFor(mods));
      }
      return this;
    }

    /**
     * 获取modsDisable
     *
     * @param maskEnums maskEnums
     * @return 处理结果
     */
    public ActionMessageEvent.ActionMessageEventBuilder modsDisable(ModMask... maskEnums) {
      for (ModMask m : maskEnums) {
        mods((byte) m.disableFor(mods));
      }
      return this;
    }

    /**
     * 获取组
     *
     * @param group 组
     * @return 处理结果
     */
    public ActionMessageEvent.ActionMessageEventBuilder group(Group group) {
      this.group = (byte) group.getValue();
      return this;
    }

    /**
     * 获取组
     *
     * @param group 组
     * @return 处理结果
     */
    public ActionMessageEvent.ActionMessageEventBuilder group(byte group) {
      this.group = group;
      return this;
    }

    /**
     * 获取大小
     *
     * @return 获取到的大小
     */
    public int getSize() {
      return 24 + 1 * message.length;
    }

    /**
     * 构造ActionMessageEventBuilder实例
     */
    @java.lang.SuppressWarnings("all")
    ActionMessageEventBuilder() {
    }

    /**
     *
     * @param firstEventOffset first事件偏移量
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public ActionMessageEvent.ActionMessageEventBuilder firstEventOffset(final byte firstEventOffset) {
      this.firstEventOffset = firstEventOffset;
      return this;
    }

    /**
     *
     * @param sentEvent sent事件
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public ActionMessageEvent.ActionMessageEventBuilder sentEvent(final boolean sentEvent) {
      this.sentEvent = sentEvent;
      return this;
    }

    /**
     *
     * @param xkbType xkb类型
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public ActionMessageEvent.ActionMessageEventBuilder xkbType(final byte xkbType) {
      this.xkbType = xkbType;
      return this;
    }

    /**
     *
     * @param sequenceNumber sequence数值
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public ActionMessageEvent.ActionMessageEventBuilder sequenceNumber(final short sequenceNumber) {
      this.sequenceNumber = sequenceNumber;
      return this;
    }

    /**
     *
     * @param time 时间
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public ActionMessageEvent.ActionMessageEventBuilder time(final int time) {
      this.time = time;
      return this;
    }

    /**
     *
     * @param deviceID device标识
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public ActionMessageEvent.ActionMessageEventBuilder deviceID(final byte deviceID) {
      this.deviceID = deviceID;
      return this;
    }

    /**
     *
     * @param keycode 参数
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public ActionMessageEvent.ActionMessageEventBuilder keycode(final byte keycode) {
      this.keycode = keycode;
      return this;
    }

    /**
     *
     * @param press 参数
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public ActionMessageEvent.ActionMessageEventBuilder press(final boolean press) {
      this.press = press;
      return this;
    }

    /**
     *
     * @param keyEventFollows 键事件Follows
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public ActionMessageEvent.ActionMessageEventBuilder keyEventFollows(final boolean keyEventFollows) {
      this.keyEventFollows = keyEventFollows;
      return this;
    }

    /**
     *
     * @param mods 参数
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public ActionMessageEvent.ActionMessageEventBuilder mods(final byte mods) {
      this.mods = mods;
      return this;
    }

    /**
     *
     * @param message 消息
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public ActionMessageEvent.ActionMessageEventBuilder message(final byte[] message) {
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
    public ActionMessageEvent build() {
      return new ActionMessageEvent(this.firstEventOffset, this.sentEvent, this.xkbType, this.sequenceNumber, this.time, this.deviceID, this.keycode, this.press, this.keyEventFollows, this.mods, this.group, this.message);
    }

    @java.lang.Override
    @java.lang.SuppressWarnings("all")
    public java.lang.String toString() {
      return "ActionMessageEvent.ActionMessageEventBuilder(firstEventOffset=" + this.firstEventOffset + ", sentEvent=" + this.sentEvent + ", xkbType=" + this.xkbType + ", sequenceNumber=" + this.sequenceNumber + ", time=" + this.time + ", deviceID=" + this.deviceID + ", keycode=" + this.keycode + ", press=" + this.press + ", keyEventFollows=" + this.keyEventFollows + ", mods=" + this.mods + ", group=" + this.group + ", message=" + java.util.Arrays.toString(this.message) + ")";
    }
  }

  /**
   * 构造ActionMessageEvent实例
   *
   * @param firstEventOffset first事件偏移量
   * @param sentEvent sent事件
   * @param xkbType xkb类型
   * @param sequenceNumber sequence数值
   * @param time 时间
   * @param deviceID device标识
   * @param keycode keycode
   * @param press press
   * @param keyEventFollows 键事件Follows
   * @param mods mods
   * @param group 组
   * @param message 消息
   */
  @java.lang.SuppressWarnings("all")
  ActionMessageEvent(final byte firstEventOffset, final boolean sentEvent, final byte xkbType, final short sequenceNumber, final int time, final byte deviceID, final byte keycode, final boolean press, final boolean keyEventFollows, final byte mods, final byte group, final byte[] message) {
    if (message == null) {
      throw new java.lang.NullPointerException("message is marked non-null but is null");
    }
    this.firstEventOffset = firstEventOffset;
    this.sentEvent = sentEvent;
    this.xkbType = xkbType;
    this.sequenceNumber = sequenceNumber;
    this.time = time;
    this.deviceID = deviceID;
    this.keycode = keycode;
    this.press = press;
    this.keyEventFollows = keyEventFollows;
    this.mods = mods;
    this.group = group;
    this.message = message;
  }

  /**
   * 获取构建器
   *
   * @return 处理结果
   */
  @java.lang.SuppressWarnings("all")
  public static ActionMessageEvent.ActionMessageEventBuilder builder() {
    return new ActionMessageEvent.ActionMessageEventBuilder();
  }

  /**
   * 获取First事件偏移量
   *
   * @return 获取到的First事件偏移量
   */
  @java.lang.SuppressWarnings("all")
  public byte getFirstEventOffset() {
    return this.firstEventOffset;
  }

  /**
   * 判断是否为Sent事件
   *
   * @return 是否满足条件
   */
  @java.lang.SuppressWarnings("all")
  public boolean isSentEvent() {
    return this.sentEvent;
  }

  /**
   * 获取Xkb类型
   *
   * @return 获取到的Xkb类型
   */
  @java.lang.SuppressWarnings("all")
  public byte getXkbType() {
    return this.xkbType;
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
   * 获取时间
   *
   * @return 获取到的时间
   */
  @java.lang.SuppressWarnings("all")
  public int getTime() {
    return this.time;
  }

  /**
   * 获取Device标识
   *
   * @return 获取到的Device标识
   */
  @java.lang.SuppressWarnings("all")
  public byte getDeviceID() {
    return this.deviceID;
  }

  /**
   * 获取Keycode
   *
   * @return 获取到的Keycode
   */
  @java.lang.SuppressWarnings("all")
  public byte getKeycode() {
    return this.keycode;
  }

  /**
   * 判断是否为Press
   *
   * @return 是否满足条件
   */
  @java.lang.SuppressWarnings("all")
  public boolean isPress() {
    return this.press;
  }

  /**
   * 判断是否为键事件Follows
   *
   * @return 是否满足条件
   */
  @java.lang.SuppressWarnings("all")
  public boolean isKeyEventFollows() {
    return this.keyEventFollows;
  }

  /**
   * 获取Mods
   *
   * @return 获取到的Mods
   */
  @java.lang.SuppressWarnings("all")
  public byte getMods() {
    return this.mods;
  }

  /**
   * 获取组
   *
   * @return 获取到的组
   */
  @java.lang.SuppressWarnings("all")
  public byte getGroup() {
    return this.group;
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
    if (!(o instanceof ActionMessageEvent)) return false;
    final ActionMessageEvent other = (ActionMessageEvent) o;
    if (this.getFirstEventOffset() != other.getFirstEventOffset()) return false;
    if (this.isSentEvent() != other.isSentEvent()) return false;
    if (this.getXkbType() != other.getXkbType()) return false;
    if (this.getSequenceNumber() != other.getSequenceNumber()) return false;
    if (this.getTime() != other.getTime()) return false;
    if (this.getDeviceID() != other.getDeviceID()) return false;
    if (this.getKeycode() != other.getKeycode()) return false;
    if (this.isPress() != other.isPress()) return false;
    if (this.isKeyEventFollows() != other.isKeyEventFollows()) return false;
    if (this.getMods() != other.getMods()) return false;
    if (this.getGroup() != other.getGroup()) return false;
    if (!java.util.Arrays.equals(this.getMessage(), other.getMessage())) return false;
    return true;
  }

  @java.lang.Override
  @java.lang.SuppressWarnings("all")
  public int hashCode() {
    final int PRIME = 59;
    int result = 1;
    result = result * PRIME + this.getFirstEventOffset();
    result = result * PRIME + (this.isSentEvent() ? 79 : 97);
    result = result * PRIME + this.getXkbType();
    result = result * PRIME + this.getSequenceNumber();
    result = result * PRIME + this.getTime();
    result = result * PRIME + this.getDeviceID();
    result = result * PRIME + this.getKeycode();
    result = result * PRIME + (this.isPress() ? 79 : 97);
    result = result * PRIME + (this.isKeyEventFollows() ? 79 : 97);
    result = result * PRIME + this.getMods();
    result = result * PRIME + this.getGroup();
    result = result * PRIME + java.util.Arrays.hashCode(this.getMessage());
    return result;
  }

  @java.lang.Override
  @java.lang.SuppressWarnings("all")
  public java.lang.String toString() {
    return "ActionMessageEvent(firstEventOffset=" + this.getFirstEventOffset() + ", sentEvent=" + this.isSentEvent() + ", xkbType=" + this.getXkbType() + ", sequenceNumber=" + this.getSequenceNumber() + ", time=" + this.getTime() + ", deviceID=" + this.getDeviceID() + ", keycode=" + this.getKeycode() + ", press=" + this.isPress() + ", keyEventFollows=" + this.isKeyEventFollows() + ", mods=" + this.getMods() + ", group=" + this.getGroup() + ", message=" + java.util.Arrays.toString(this.getMessage()) + ")";
  }
}
