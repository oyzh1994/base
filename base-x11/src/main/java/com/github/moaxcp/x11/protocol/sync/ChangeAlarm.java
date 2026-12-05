package com.github.moaxcp.x11.protocol.sync;

import com.github.moaxcp.x11.protocol.OneWayRequest;
import com.github.moaxcp.x11.protocol.X11Input;
import com.github.moaxcp.x11.protocol.X11Output;
import java.io.IOException;

public final class ChangeAlarm implements OneWayRequest {
  public static final String PLUGIN_NAME = "sync";
  public static final byte OPCODE = 9;
  private final int id;
  private final int valueMask;
  private final int counter;
  private final int valueType;
  private final Int64 value;
  private final int testType;
  private final Int64 delta;
  private final int events;

  /**
   * 获取操作代码
   *
   * @return 获取到的操作代码
   */
  public byte getOpCode() {
    return OPCODE;
  }

  /**
   * 读取ChangeAlarm
   *
   * @param in in
   * @return 处理结果
   * @throws IOException 异常
   */
  public static ChangeAlarm readChangeAlarm(X11Input in) throws IOException {
    ChangeAlarm.ChangeAlarmBuilder javaBuilder = ChangeAlarm.builder();
    byte majorOpcode = in.readCard8();
    short length = in.readCard16();
    int id = in.readCard32();
    int valueMask = in.readCard32();
    int counter = 0;
    int valueType = 0;
    Int64 value = null;
    int testType = 0;
    Int64 delta = null;
    int events = 0;
    javaBuilder.id(id);
    javaBuilder.valueMask(valueMask);
    if (Ca.COUNTER.isEnabled((int) (Integer.toUnsignedLong(valueMask)))) {
      counter = in.readCard32();
      javaBuilder.counter(counter);
    }
    if (Ca.VALUE_TYPE.isEnabled((int) (Integer.toUnsignedLong(valueMask)))) {
      valueType = in.readCard32();
      javaBuilder.valueType(valueType);
    }
    if (Ca.VALUE.isEnabled((int) (Integer.toUnsignedLong(valueMask)))) {
      value = Int64.readInt64(in);
      javaBuilder.value(value);
    }
    if (Ca.TEST_TYPE.isEnabled((int) (Integer.toUnsignedLong(valueMask)))) {
      testType = in.readCard32();
      javaBuilder.testType(testType);
    }
    if (Ca.DELTA.isEnabled((int) (Integer.toUnsignedLong(valueMask)))) {
      delta = Int64.readInt64(in);
      javaBuilder.delta(delta);
    }
    if (Ca.EVENTS.isEnabled((int) (Integer.toUnsignedLong(valueMask)))) {
      events = in.readCard32();
      javaBuilder.events(events);
    }
    in.readPadAlign(javaBuilder.getSize());
    return javaBuilder.build();
  }

  @Override
  public void write(byte majorOpcode, X11Output out) throws IOException {
    out.writeCard8(majorOpcode);
    out.writeCard8((byte) (Byte.toUnsignedInt(OPCODE)));
    out.writeCard16((short) getLength());
    out.writeCard32(id);
    out.writeCard32(valueMask);
    if (Ca.COUNTER.isEnabled((int) (Integer.toUnsignedLong(valueMask)))) {
      out.writeCard32(counter);
    }
    if (Ca.VALUE_TYPE.isEnabled((int) (Integer.toUnsignedLong(valueMask)))) {
      out.writeCard32(valueType);
    }
    if (Ca.VALUE.isEnabled((int) (Integer.toUnsignedLong(valueMask)))) {
      value.write(out);
    }
    if (Ca.TEST_TYPE.isEnabled((int) (Integer.toUnsignedLong(valueMask)))) {
      out.writeCard32(testType);
    }
    if (Ca.DELTA.isEnabled((int) (Integer.toUnsignedLong(valueMask)))) {
      delta.write(out);
    }
    if (Ca.EVENTS.isEnabled((int) (Integer.toUnsignedLong(valueMask)))) {
      out.writeCard32(events);
    }
    out.writePadAlign(getSize());
  }

  /**
   * 判断是否为值MaskEnabled
   *
   * @param maskEnums maskEnums
   * @return 是否满足条件
   */
  public boolean isValueMaskEnabled(Ca... maskEnums) {
    if (maskEnums == null) {
      throw new java.lang.NullPointerException("maskEnums is marked non-null but is null");
    }
    for (Ca m : maskEnums) {
      if (!m.isEnabled(valueMask)) {
        return false;
      }
    }
    return true;
  }

  @Override
  public int getSize() {
    return 28 + (Ca.COUNTER.isEnabled((int) (Integer.toUnsignedLong(valueMask))) ? 4 : 0) + (Ca.VALUE_TYPE.isEnabled((int) (Integer.toUnsignedLong(valueMask))) ? 4 : 0) + (Ca.TEST_TYPE.isEnabled((int) (Integer.toUnsignedLong(valueMask))) ? 4 : 0) + (Ca.EVENTS.isEnabled((int) (Integer.toUnsignedLong(valueMask))) ? 4 : 0);
  }

  /**
   * 获取Plugin名称
   *
   * @return 获取到的Plugin名称
   */
  public String getPluginName() {
    return PLUGIN_NAME;
  }


  public static class ChangeAlarmBuilder {
    @java.lang.SuppressWarnings("all")
    private int id;
    @java.lang.SuppressWarnings("all")
    private int valueMask;
    @java.lang.SuppressWarnings("all")
    private int counter;
    @java.lang.SuppressWarnings("all")
    private int valueType;
    @java.lang.SuppressWarnings("all")
    private Int64 value;
    @java.lang.SuppressWarnings("all")
    private int testType;
    @java.lang.SuppressWarnings("all")
    private Int64 delta;
    @java.lang.SuppressWarnings("all")
    private int events;

    /**
     * 获取值Mask
     *
     * @param valueMask 值Mask
     * @return 处理结果
     */
    private ChangeAlarm.ChangeAlarmBuilder valueMask(int valueMask) {
      this.valueMask = valueMask;
      return this;
    }

    /**
     * 判断是否为值MaskEnabled
     *
     * @param maskEnums maskEnums
     * @return 是否满足条件
     */
    public boolean isValueMaskEnabled(Ca... maskEnums) {
      if (maskEnums == null) {
        throw new java.lang.NullPointerException("maskEnums is marked non-null but is null");
      }
      for (Ca m : maskEnums) {
        if (!m.isEnabled(valueMask)) {
          return false;
        }
      }
      return true;
    }

    /**
     * 获取值MaskEnable
     *
     * @param maskEnums maskEnums
     * @return 处理结果
     */
    private ChangeAlarm.ChangeAlarmBuilder valueMaskEnable(Ca... maskEnums) {
      for (Ca m : maskEnums) {
        valueMask((int) m.enableFor(valueMask));
      }
      return this;
    }

    /**
     * 获取值MaskDisable
     *
     * @param maskEnums maskEnums
     * @return 处理结果
     */
    private ChangeAlarm.ChangeAlarmBuilder valueMaskDisable(Ca... maskEnums) {
      for (Ca m : maskEnums) {
        valueMask((int) m.disableFor(valueMask));
      }
      return this;
    }

    /**
     * 获取计数器
     *
     * @param counter 计数器
     * @return 处理结果
     */
    public ChangeAlarm.ChangeAlarmBuilder counter(int counter) {
      this.counter = counter;
      valueMaskEnable(Ca.COUNTER);
      return this;
    }

    /**
     * 获取值类型
     *
     * @param valueType 值类型
     * @return 处理结果
     */
    public ChangeAlarm.ChangeAlarmBuilder valueType(int valueType) {
      this.valueType = valueType;
      valueMaskEnable(Ca.VALUE_TYPE);
      return this;
    }

    /**
     * 获取值类型
     *
     * @param valueType 值类型
     * @return 处理结果
     */
    public ChangeAlarm.ChangeAlarmBuilder valueType(Valuetype valueType) {
      this.valueType = (int) valueType.getValue();
      valueMaskEnable(Ca.VALUE_TYPE);
      return this;
    }

    /**
     * 获取值
     *
     * @param value 值
     * @return 处理结果
     */
    public ChangeAlarm.ChangeAlarmBuilder value(Int64 value) {
      this.value = value;
      valueMaskEnable(Ca.VALUE);
      return this;
    }

    /**
     * 测试类型
     *
     * @param testType test类型
     * @return 处理结果
     */
    public ChangeAlarm.ChangeAlarmBuilder testType(int testType) {
      this.testType = testType;
      valueMaskEnable(Ca.TEST_TYPE);
      return this;
    }

    /**
     * 测试类型
     *
     * @param testType test类型
     * @return 处理结果
     */
    public ChangeAlarm.ChangeAlarmBuilder testType(Testtype testType) {
      this.testType = (int) testType.getValue();
      valueMaskEnable(Ca.TEST_TYPE);
      return this;
    }

    /**
     * 获取delta
     *
     * @param delta delta
     * @return 处理结果
     */
    public ChangeAlarm.ChangeAlarmBuilder delta(Int64 delta) {
      this.delta = delta;
      valueMaskEnable(Ca.DELTA);
      return this;
    }

    /**
     * 获取events
     *
     * @param events events
     * @return 处理结果
     */
    public ChangeAlarm.ChangeAlarmBuilder events(int events) {
      this.events = events;
      valueMaskEnable(Ca.EVENTS);
      return this;
    }

    /**
     * 获取大小
     *
     * @return 获取到的大小
     */
    public int getSize() {
      return 28 + (Ca.COUNTER.isEnabled((int) (Integer.toUnsignedLong(valueMask))) ? 4 : 0) + (Ca.VALUE_TYPE.isEnabled((int) (Integer.toUnsignedLong(valueMask))) ? 4 : 0) + (Ca.TEST_TYPE.isEnabled((int) (Integer.toUnsignedLong(valueMask))) ? 4 : 0) + (Ca.EVENTS.isEnabled((int) (Integer.toUnsignedLong(valueMask))) ? 4 : 0);
    }

    /**
     * 构造ChangeAlarmBuilder实例
     */
    @java.lang.SuppressWarnings("all")
    ChangeAlarmBuilder() {
    }

    /**
     *
     * @param id 标识
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public ChangeAlarm.ChangeAlarmBuilder id(final int id) {
      this.id = id;
      return this;
    }

    /**
     * 构建
     *
     * @return 处理结果
     */
    @java.lang.SuppressWarnings("all")
    public ChangeAlarm build() {
      return new ChangeAlarm(this.id, this.valueMask, this.counter, this.valueType, this.value, this.testType, this.delta, this.events);
    }

    @java.lang.Override
    @java.lang.SuppressWarnings("all")
    public java.lang.String toString() {
      return "ChangeAlarm.ChangeAlarmBuilder(id=" + this.id + ", valueMask=" + this.valueMask + ", counter=" + this.counter + ", valueType=" + this.valueType + ", value=" + this.value + ", testType=" + this.testType + ", delta=" + this.delta + ", events=" + this.events + ")";
    }
  }

  /**
   * 构造ChangeAlarm实例
   *
   * @param id 标识
   * @param valueMask 值Mask
   * @param counter 计数器
   * @param valueType 值类型
   * @param value 值
   * @param testType test类型
   * @param delta delta
   * @param events events
   */
  @java.lang.SuppressWarnings("all")
  ChangeAlarm(final int id, final int valueMask, final int counter, final int valueType, final Int64 value, final int testType, final Int64 delta, final int events) {
    this.id = id;
    this.valueMask = valueMask;
    this.counter = counter;
    this.valueType = valueType;
    this.value = value;
    this.testType = testType;
    this.delta = delta;
    this.events = events;
  }

  /**
   * 获取构建器
   *
   * @return 处理结果
   */
  @java.lang.SuppressWarnings("all")
  public static ChangeAlarm.ChangeAlarmBuilder builder() {
    return new ChangeAlarm.ChangeAlarmBuilder();
  }

  /**
   * 获取标识
   *
   * @return 获取到的标识
   */
  @java.lang.SuppressWarnings("all")
  public int getId() {
    return this.id;
  }

  /**
   * 获取值Mask
   *
   * @return 获取到的值Mask
   */
  @java.lang.SuppressWarnings("all")
  public int getValueMask() {
    return this.valueMask;
  }

  /**
   * 获取计数器
   *
   * @return 获取到的计数器
   */
  @java.lang.SuppressWarnings("all")
  public int getCounter() {
    return this.counter;
  }

  /**
   * 获取值类型
   *
   * @return 获取到的值类型
   */
  @java.lang.SuppressWarnings("all")
  public int getValueType() {
    return this.valueType;
  }

  /**
   * 获取值
   *
   * @return 获取到的值
   */
  @java.lang.SuppressWarnings("all")
  public Int64 getValue() {
    return this.value;
  }

  /**
   * 获取Test类型
   *
   * @return 获取到的Test类型
   */
  @java.lang.SuppressWarnings("all")
  public int getTestType() {
    return this.testType;
  }

  /**
   * 获取Delta
   *
   * @return 获取到的Delta
   */
  @java.lang.SuppressWarnings("all")
  public Int64 getDelta() {
    return this.delta;
  }

  /**
   * 获取Events
   *
   * @return 获取到的Events
   */
  @java.lang.SuppressWarnings("all")
  public int getEvents() {
    return this.events;
  }

  @java.lang.Override
  @java.lang.SuppressWarnings("all")
  public boolean equals(final java.lang.Object o) {
    if (o == this) return true;
    if (!(o instanceof ChangeAlarm)) return false;
    final ChangeAlarm other = (ChangeAlarm) o;
    if (this.getId() != other.getId()) return false;
    if (this.getValueMask() != other.getValueMask()) return false;
    if (this.getCounter() != other.getCounter()) return false;
    if (this.getValueType() != other.getValueType()) return false;
    if (this.getTestType() != other.getTestType()) return false;
    if (this.getEvents() != other.getEvents()) return false;
    final java.lang.Object this$value = this.getValue();
    final java.lang.Object other$value = other.getValue();
    if (this$value == null ? other$value != null : !this$value.equals(other$value)) return false;
    final java.lang.Object this$delta = this.getDelta();
    final java.lang.Object other$delta = other.getDelta();
    if (this$delta == null ? other$delta != null : !this$delta.equals(other$delta)) return false;
    return true;
  }

  @java.lang.Override
  @java.lang.SuppressWarnings("all")
  public int hashCode() {
    final int PRIME = 59;
    int result = 1;
    result = result * PRIME + this.getId();
    result = result * PRIME + this.getValueMask();
    result = result * PRIME + this.getCounter();
    result = result * PRIME + this.getValueType();
    result = result * PRIME + this.getTestType();
    result = result * PRIME + this.getEvents();
    final java.lang.Object $value = this.getValue();
    result = result * PRIME + ($value == null ? 43 : $value.hashCode());
    final java.lang.Object $delta = this.getDelta();
    result = result * PRIME + ($delta == null ? 43 : $delta.hashCode());
    return result;
  }

  @java.lang.Override
  @java.lang.SuppressWarnings("all")
  public java.lang.String toString() {
    return "ChangeAlarm(id=" + this.getId() + ", valueMask=" + this.getValueMask() + ", counter=" + this.getCounter() + ", valueType=" + this.getValueType() + ", value=" + this.getValue() + ", testType=" + this.getTestType() + ", delta=" + this.getDelta() + ", events=" + this.getEvents() + ")";
  }
}
