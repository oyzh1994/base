package com.github.moaxcp.x11.protocol.xkb;

import java.util.ArrayList;
import java.util.List;
import com.github.moaxcp.x11.protocol.X11Input;
import com.github.moaxcp.x11.protocol.X11Output;
import com.github.moaxcp.x11.protocol.XObject;
import com.github.moaxcp.x11.protocol.XReply;
import java.io.IOException;

public final class GetDeviceInfoReply implements XReply {
  public static final String PLUGIN_NAME = "xkb";
  private final byte deviceID;
  private final short sequenceNumber;
  private final short present;
  private final short supported;
  private final short unsupported;
  private final byte firstBtnWanted;
  private final byte nBtnsWanted;
  private final byte firstBtnRtrn;
  private final byte totalBtns;
  private final boolean hasOwnState;
  private final short dfltKbdFB;
  private final short dfltLedFB;
  private final int devType;
  private final byte[] name;
  private final List<ActionUnion> btnActions;
  private final List<DeviceLedInfo> leds;

  /**
   * 读取GetDevice信息Reply
   *
   * @param deviceID device标识
   * @param sequenceNumber sequence数值
   * @param in in
   * @return 处理结果
   * @throws IOException 异常
   */
  public static GetDeviceInfoReply readGetDeviceInfoReply(byte deviceID, short sequenceNumber, X11Input in) throws IOException {
    GetDeviceInfoReply.GetDeviceInfoReplyBuilder javaBuilder = GetDeviceInfoReply.builder();
    int length = in.readCard32();
    short present = in.readCard16();
    short supported = in.readCard16();
    short unsupported = in.readCard16();
    short nDeviceLedFBs = in.readCard16();
    byte firstBtnWanted = in.readCard8();
    byte nBtnsWanted = in.readCard8();
    byte firstBtnRtrn = in.readCard8();
    byte nBtnsRtrn = in.readCard8();
    byte totalBtns = in.readCard8();
    boolean hasOwnState = in.readBool();
    short dfltKbdFB = in.readCard16();
    short dfltLedFB = in.readCard16();
    byte[] pad16 = in.readPad(2);
    int devType = in.readCard32();
    short nameLen = in.readCard16();
    byte[] name = in.readChar(Short.toUnsignedInt(nameLen));
    in.readPadAlign(Short.toUnsignedInt(nameLen));
    List<ActionUnion> btnActions = new ArrayList<>(Byte.toUnsignedInt(nBtnsRtrn));
    for (int i = 0; i < Byte.toUnsignedInt(nBtnsRtrn); i++) {
      btnActions.add(ActionUnion.readActionUnion(in));
    }
    List<DeviceLedInfo> leds = new ArrayList<>(Short.toUnsignedInt(nDeviceLedFBs));
    for (int i = 0; i < Short.toUnsignedInt(nDeviceLedFBs); i++) {
      leds.add(DeviceLedInfo.readDeviceLedInfo(in));
    }
    javaBuilder.deviceID(deviceID);
    javaBuilder.sequenceNumber(sequenceNumber);
    javaBuilder.present(present);
    javaBuilder.supported(supported);
    javaBuilder.unsupported(unsupported);
    javaBuilder.firstBtnWanted(firstBtnWanted);
    javaBuilder.nBtnsWanted(nBtnsWanted);
    javaBuilder.firstBtnRtrn(firstBtnRtrn);
    javaBuilder.totalBtns(totalBtns);
    javaBuilder.hasOwnState(hasOwnState);
    javaBuilder.dfltKbdFB(dfltKbdFB);
    javaBuilder.dfltLedFB(dfltLedFB);
    javaBuilder.devType(devType);
    javaBuilder.name(name);
    javaBuilder.btnActions(List.copyOf(btnActions));
    javaBuilder.leds(List.copyOf(leds));
    if (javaBuilder.getSize() < 32) {
      in.readPad(32 - javaBuilder.getSize());
    }
    in.readPadAlign(javaBuilder.getSize());
    return javaBuilder.build();
  }

  @Override
  public void write(X11Output out) throws IOException {
    out.writeCard8(getResponseCode());
    out.writeCard8(deviceID);
    out.writeCard16(sequenceNumber);
    out.writeCard32(getLength());
    out.writeCard16(present);
    out.writeCard16(supported);
    out.writeCard16(unsupported);
    short nDeviceLedFBs = (short) leds.size();
    out.writeCard16(nDeviceLedFBs);
    out.writeCard8(firstBtnWanted);
    out.writeCard8(nBtnsWanted);
    out.writeCard8(firstBtnRtrn);
    byte nBtnsRtrn = (byte) btnActions.size();
    out.writeCard8(nBtnsRtrn);
    out.writeCard8(totalBtns);
    out.writeBool(hasOwnState);
    out.writeCard16(dfltKbdFB);
    out.writeCard16(dfltLedFB);
    out.writePad(2);
    out.writeCard32(devType);
    short nameLen = (short) name.length;
    out.writeCard16(nameLen);
    out.writeChar(name);
    out.writePadAlign(Short.toUnsignedInt(nameLen));
    for (ActionUnion t : btnActions) {
      t.write(out);
    }
    for (DeviceLedInfo t : leds) {
      t.write(out);
    }
    out.writePadAlign(getSize());
  }

  /**
   * 判断是否为PresentEnabled
   *
   * @param maskEnums maskEnums
   * @return 是否满足条件
   */
  public boolean isPresentEnabled(XIFeature... maskEnums) {
    if (maskEnums == null) {
      throw new java.lang.NullPointerException("maskEnums is marked non-null but is null");
    }
    for (XIFeature m : maskEnums) {
      if (!m.isEnabled(present)) {
        return false;
      }
    }
    return true;
  }

  /**
   * 判断是否为SupportedEnabled
   *
   * @param maskEnums maskEnums
   * @return 是否满足条件
   */
  public boolean isSupportedEnabled(XIFeature... maskEnums) {
    if (maskEnums == null) {
      throw new java.lang.NullPointerException("maskEnums is marked non-null but is null");
    }
    for (XIFeature m : maskEnums) {
      if (!m.isEnabled(supported)) {
        return false;
      }
    }
    return true;
  }

  /**
   * 判断是否为UnsupportedEnabled
   *
   * @param maskEnums maskEnums
   * @return 是否满足条件
   */
  public boolean isUnsupportedEnabled(XIFeature... maskEnums) {
    if (maskEnums == null) {
      throw new java.lang.NullPointerException("maskEnums is marked non-null but is null");
    }
    for (XIFeature m : maskEnums) {
      if (!m.isEnabled(unsupported)) {
        return false;
      }
    }
    return true;
  }

  @Override
  public int getSize() {
    return 34 + 1 * name.length + XObject.getSizeForPadAlign(4, 1 * name.length) + XObject.sizeOf(btnActions) + XObject.sizeOf(leds);
  }

  /**
   * 获取Plugin名称
   *
   * @return 获取到的Plugin名称
   */
  public String getPluginName() {
    return PLUGIN_NAME;
  }


  public static class GetDeviceInfoReplyBuilder {
    @java.lang.SuppressWarnings("all")
    private byte deviceID;
    @java.lang.SuppressWarnings("all")
    private short sequenceNumber;
    @java.lang.SuppressWarnings("all")
    private short present;
    @java.lang.SuppressWarnings("all")
    private short supported;
    @java.lang.SuppressWarnings("all")
    private short unsupported;
    @java.lang.SuppressWarnings("all")
    private byte firstBtnWanted;
    @java.lang.SuppressWarnings("all")
    private byte nBtnsWanted;
    @java.lang.SuppressWarnings("all")
    private byte firstBtnRtrn;
    @java.lang.SuppressWarnings("all")
    private byte totalBtns;
    @java.lang.SuppressWarnings("all")
    private boolean hasOwnState;
    @java.lang.SuppressWarnings("all")
    private short dfltKbdFB;
    @java.lang.SuppressWarnings("all")
    private short dfltLedFB;
    @java.lang.SuppressWarnings("all")
    private int devType;
    @java.lang.SuppressWarnings("all")
    private byte[] name;
    @java.lang.SuppressWarnings("all")
    private List<ActionUnion> btnActions;
    @java.lang.SuppressWarnings("all")
    private List<DeviceLedInfo> leds;

    /**
     * 判断是否为PresentEnabled
     *
     * @param maskEnums maskEnums
     * @return 是否满足条件
     */
    public boolean isPresentEnabled(XIFeature... maskEnums) {
      if (maskEnums == null) {
        throw new java.lang.NullPointerException("maskEnums is marked non-null but is null");
      }
      for (XIFeature m : maskEnums) {
        if (!m.isEnabled(present)) {
          return false;
        }
      }
      return true;
    }

    /**
     * 获取presentEnable
     *
     * @param maskEnums maskEnums
     * @return 处理结果
     */
    public GetDeviceInfoReply.GetDeviceInfoReplyBuilder presentEnable(XIFeature... maskEnums) {
      for (XIFeature m : maskEnums) {
        present((short) m.enableFor(present));
      }
      return this;
    }

    /**
     * 获取presentDisable
     *
     * @param maskEnums maskEnums
     * @return 处理结果
     */
    public GetDeviceInfoReply.GetDeviceInfoReplyBuilder presentDisable(XIFeature... maskEnums) {
      for (XIFeature m : maskEnums) {
        present((short) m.disableFor(present));
      }
      return this;
    }

    /**
     * 判断是否为SupportedEnabled
     *
     * @param maskEnums maskEnums
     * @return 是否满足条件
     */
    public boolean isSupportedEnabled(XIFeature... maskEnums) {
      if (maskEnums == null) {
        throw new java.lang.NullPointerException("maskEnums is marked non-null but is null");
      }
      for (XIFeature m : maskEnums) {
        if (!m.isEnabled(supported)) {
          return false;
        }
      }
      return true;
    }

    /**
     * 获取supportedEnable
     *
     * @param maskEnums maskEnums
     * @return 处理结果
     */
    public GetDeviceInfoReply.GetDeviceInfoReplyBuilder supportedEnable(XIFeature... maskEnums) {
      for (XIFeature m : maskEnums) {
        supported((short) m.enableFor(supported));
      }
      return this;
    }

    /**
     * 获取supportedDisable
     *
     * @param maskEnums maskEnums
     * @return 处理结果
     */
    public GetDeviceInfoReply.GetDeviceInfoReplyBuilder supportedDisable(XIFeature... maskEnums) {
      for (XIFeature m : maskEnums) {
        supported((short) m.disableFor(supported));
      }
      return this;
    }

    /**
     * 判断是否为UnsupportedEnabled
     *
     * @param maskEnums maskEnums
     * @return 是否满足条件
     */
    public boolean isUnsupportedEnabled(XIFeature... maskEnums) {
      if (maskEnums == null) {
        throw new java.lang.NullPointerException("maskEnums is marked non-null but is null");
      }
      for (XIFeature m : maskEnums) {
        if (!m.isEnabled(unsupported)) {
          return false;
        }
      }
      return true;
    }

    /**
     * 获取unsupportedEnable
     *
     * @param maskEnums maskEnums
     * @return 处理结果
     */
    public GetDeviceInfoReply.GetDeviceInfoReplyBuilder unsupportedEnable(XIFeature... maskEnums) {
      for (XIFeature m : maskEnums) {
        unsupported((short) m.enableFor(unsupported));
      }
      return this;
    }

    /**
     * 获取unsupportedDisable
     *
     * @param maskEnums maskEnums
     * @return 处理结果
     */
    public GetDeviceInfoReply.GetDeviceInfoReplyBuilder unsupportedDisable(XIFeature... maskEnums) {
      for (XIFeature m : maskEnums) {
        unsupported((short) m.disableFor(unsupported));
      }
      return this;
    }

    /**
     * 获取大小
     *
     * @return 获取到的大小
     */
    public int getSize() {
      return 34 + 1 * name.length + XObject.getSizeForPadAlign(4, 1 * name.length) + XObject.sizeOf(btnActions) + XObject.sizeOf(leds);
    }

    /**
     * 构造GetDeviceInfoReplyBuilder实例
     */
    @java.lang.SuppressWarnings("all")
    GetDeviceInfoReplyBuilder() {
    }

    /**
     *
     * @param deviceID device标识
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public GetDeviceInfoReply.GetDeviceInfoReplyBuilder deviceID(final byte deviceID) {
      this.deviceID = deviceID;
      return this;
    }

    /**
     *
     * @param sequenceNumber sequence数值
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public GetDeviceInfoReply.GetDeviceInfoReplyBuilder sequenceNumber(final short sequenceNumber) {
      this.sequenceNumber = sequenceNumber;
      return this;
    }

    /**
     *
     * @param present 参数
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public GetDeviceInfoReply.GetDeviceInfoReplyBuilder present(final short present) {
      this.present = present;
      return this;
    }

    /**
     *
     * @param supported 参数
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public GetDeviceInfoReply.GetDeviceInfoReplyBuilder supported(final short supported) {
      this.supported = supported;
      return this;
    }

    /**
     *
     * @param unsupported 参数
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public GetDeviceInfoReply.GetDeviceInfoReplyBuilder unsupported(final short unsupported) {
      this.unsupported = unsupported;
      return this;
    }

    /**
     *
     * @param firstBtnWanted firstBtnWanted
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public GetDeviceInfoReply.GetDeviceInfoReplyBuilder firstBtnWanted(final byte firstBtnWanted) {
      this.firstBtnWanted = firstBtnWanted;
      return this;
    }

    /**
     *
     * @param nBtnsWanted nBtnsWanted
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public GetDeviceInfoReply.GetDeviceInfoReplyBuilder nBtnsWanted(final byte nBtnsWanted) {
      this.nBtnsWanted = nBtnsWanted;
      return this;
    }

    /**
     *
     * @param firstBtnRtrn firstBtnRtrn
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public GetDeviceInfoReply.GetDeviceInfoReplyBuilder firstBtnRtrn(final byte firstBtnRtrn) {
      this.firstBtnRtrn = firstBtnRtrn;
      return this;
    }

    /**
     *
     * @param totalBtns 总数Btns
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public GetDeviceInfoReply.GetDeviceInfoReplyBuilder totalBtns(final byte totalBtns) {
      this.totalBtns = totalBtns;
      return this;
    }

    /**
     *
     * @param hasOwnState hasOwn状态
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public GetDeviceInfoReply.GetDeviceInfoReplyBuilder hasOwnState(final boolean hasOwnState) {
      this.hasOwnState = hasOwnState;
      return this;
    }

    /**
     *
     * @param dfltKbdFB dfltKbdFB
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public GetDeviceInfoReply.GetDeviceInfoReplyBuilder dfltKbdFB(final short dfltKbdFB) {
      this.dfltKbdFB = dfltKbdFB;
      return this;
    }

    /**
     *
     * @param dfltLedFB dfltLedFB
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public GetDeviceInfoReply.GetDeviceInfoReplyBuilder dfltLedFB(final short dfltLedFB) {
      this.dfltLedFB = dfltLedFB;
      return this;
    }

    /**
     *
     * @param devType dev类型
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public GetDeviceInfoReply.GetDeviceInfoReplyBuilder devType(final int devType) {
      this.devType = devType;
      return this;
    }

    /**
     *
     * @param name 名称
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public GetDeviceInfoReply.GetDeviceInfoReplyBuilder name(final byte[] name) {
      if (name == null) {
        throw new java.lang.NullPointerException("name is marked non-null but is null");
      }
      this.name = name;
      return this;
    }

    /**
     *
     * @param btnActions btnActions
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public GetDeviceInfoReply.GetDeviceInfoReplyBuilder btnActions(final List<ActionUnion> btnActions) {
      if (btnActions == null) {
        throw new java.lang.NullPointerException("btnActions is marked non-null but is null");
      }
      this.btnActions = btnActions;
      return this;
    }

    /**
     *
     * @param leds 参数
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public GetDeviceInfoReply.GetDeviceInfoReplyBuilder leds(final List<DeviceLedInfo> leds) {
      if (leds == null) {
        throw new java.lang.NullPointerException("leds is marked non-null but is null");
      }
      this.leds = leds;
      return this;
    }

    /**
     * 构建
     *
     * @return 处理结果
     */
    @java.lang.SuppressWarnings("all")
    public GetDeviceInfoReply build() {
      return new GetDeviceInfoReply(this.deviceID, this.sequenceNumber, this.present, this.supported, this.unsupported, this.firstBtnWanted, this.nBtnsWanted, this.firstBtnRtrn, this.totalBtns, this.hasOwnState, this.dfltKbdFB, this.dfltLedFB, this.devType, this.name, this.btnActions, this.leds);
    }

    @java.lang.Override
    @java.lang.SuppressWarnings("all")
    public java.lang.String toString() {
      return "GetDeviceInfoReply.GetDeviceInfoReplyBuilder(deviceID=" + this.deviceID + ", sequenceNumber=" + this.sequenceNumber + ", present=" + this.present + ", supported=" + this.supported + ", unsupported=" + this.unsupported + ", firstBtnWanted=" + this.firstBtnWanted + ", nBtnsWanted=" + this.nBtnsWanted + ", firstBtnRtrn=" + this.firstBtnRtrn + ", totalBtns=" + this.totalBtns + ", hasOwnState=" + this.hasOwnState + ", dfltKbdFB=" + this.dfltKbdFB + ", dfltLedFB=" + this.dfltLedFB + ", devType=" + this.devType + ", name=" + java.util.Arrays.toString(this.name) + ", btnActions=" + this.btnActions + ", leds=" + this.leds + ")";
    }
  }

  /**
   * 构造GetDeviceInfoReply实例
   *
   * @param deviceID device标识
   * @param sequenceNumber sequence数值
   * @param present present
   * @param supported supported
   * @param unsupported unsupported
   * @param firstBtnWanted firstBtnWanted
   * @param nBtnsWanted nBtnsWanted
   * @param firstBtnRtrn firstBtnRtrn
   * @param totalBtns 总数Btns
   * @param hasOwnState hasOwn状态
   * @param dfltKbdFB dfltKbdFB
   * @param dfltLedFB dfltLedFB
   * @param devType dev类型
   * @param name 名称
   * @param btnActions btnActions
   * @param leds leds
   */
  @java.lang.SuppressWarnings("all")
  GetDeviceInfoReply(final byte deviceID, final short sequenceNumber, final short present, final short supported, final short unsupported, final byte firstBtnWanted, final byte nBtnsWanted, final byte firstBtnRtrn, final byte totalBtns, final boolean hasOwnState, final short dfltKbdFB, final short dfltLedFB, final int devType, final byte[] name, final List<ActionUnion> btnActions, final List<DeviceLedInfo> leds) {
    if (name == null) {
      throw new java.lang.NullPointerException("name is marked non-null but is null");
    }
    if (btnActions == null) {
      throw new java.lang.NullPointerException("btnActions is marked non-null but is null");
    }
    if (leds == null) {
      throw new java.lang.NullPointerException("leds is marked non-null but is null");
    }
    this.deviceID = deviceID;
    this.sequenceNumber = sequenceNumber;
    this.present = present;
    this.supported = supported;
    this.unsupported = unsupported;
    this.firstBtnWanted = firstBtnWanted;
    this.nBtnsWanted = nBtnsWanted;
    this.firstBtnRtrn = firstBtnRtrn;
    this.totalBtns = totalBtns;
    this.hasOwnState = hasOwnState;
    this.dfltKbdFB = dfltKbdFB;
    this.dfltLedFB = dfltLedFB;
    this.devType = devType;
    this.name = name;
    this.btnActions = btnActions;
    this.leds = leds;
  }

  /**
   * 获取构建器
   *
   * @return 处理结果
   */
  @java.lang.SuppressWarnings("all")
  public static GetDeviceInfoReply.GetDeviceInfoReplyBuilder builder() {
    return new GetDeviceInfoReply.GetDeviceInfoReplyBuilder();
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
   * 获取Sequence数值
   *
   * @return 获取到的Sequence数值
   */
  @java.lang.SuppressWarnings("all")
  public short getSequenceNumber() {
    return this.sequenceNumber;
  }

  /**
   * 获取Present
   *
   * @return 获取到的Present
   */
  @java.lang.SuppressWarnings("all")
  public short getPresent() {
    return this.present;
  }

  /**
   * 获取Supported
   *
   * @return 获取到的Supported
   */
  @java.lang.SuppressWarnings("all")
  public short getSupported() {
    return this.supported;
  }

  /**
   * 获取Unsupported
   *
   * @return 获取到的Unsupported
   */
  @java.lang.SuppressWarnings("all")
  public short getUnsupported() {
    return this.unsupported;
  }

  /**
   * 获取FirstBtnWanted
   *
   * @return 获取到的FirstBtnWanted
   */
  @java.lang.SuppressWarnings("all")
  public byte getFirstBtnWanted() {
    return this.firstBtnWanted;
  }

  /**
   * 获取NBtnsWanted
   *
   * @return 获取到的NBtnsWanted
   */
  @java.lang.SuppressWarnings("all")
  public byte getNBtnsWanted() {
    return this.nBtnsWanted;
  }

  /**
   * 获取FirstBtnRtrn
   *
   * @return 获取到的FirstBtnRtrn
   */
  @java.lang.SuppressWarnings("all")
  public byte getFirstBtnRtrn() {
    return this.firstBtnRtrn;
  }

  /**
   * 获取总数Btns
   *
   * @return 获取到的总数Btns
   */
  @java.lang.SuppressWarnings("all")
  public byte getTotalBtns() {
    return this.totalBtns;
  }

  /**
   * 判断是否为HasOwn状态
   *
   * @return 是否满足条件
   */
  @java.lang.SuppressWarnings("all")
  public boolean isHasOwnState() {
    return this.hasOwnState;
  }

  /**
   * 获取DfltKbdFB
   *
   * @return 获取到的DfltKbdFB
   */
  @java.lang.SuppressWarnings("all")
  public short getDfltKbdFB() {
    return this.dfltKbdFB;
  }

  /**
   * 获取DfltLedFB
   *
   * @return 获取到的DfltLedFB
   */
  @java.lang.SuppressWarnings("all")
  public short getDfltLedFB() {
    return this.dfltLedFB;
  }

  /**
   * 获取Dev类型
   *
   * @return 获取到的Dev类型
   */
  @java.lang.SuppressWarnings("all")
  public int getDevType() {
    return this.devType;
  }

  /**
   * 获取名称
   *
   * @return 获取到的名称
   */
  @java.lang.SuppressWarnings("all")
  public byte[] getName() {
    return this.name;
  }

  /**
   * 获取BtnActions
   *
   * @return 获取到的BtnActions
   */
  @java.lang.SuppressWarnings("all")
  public List<ActionUnion> getBtnActions() {
    return this.btnActions;
  }

  /**
   * 获取Leds
   *
   * @return 获取到的Leds
   */
  @java.lang.SuppressWarnings("all")
  public List<DeviceLedInfo> getLeds() {
    return this.leds;
  }

  @java.lang.Override
  @java.lang.SuppressWarnings("all")
  public boolean equals(final java.lang.Object o) {
    if (o == this) return true;
    if (!(o instanceof GetDeviceInfoReply)) return false;
    final GetDeviceInfoReply other = (GetDeviceInfoReply) o;
    if (this.getDeviceID() != other.getDeviceID()) return false;
    if (this.getSequenceNumber() != other.getSequenceNumber()) return false;
    if (this.getPresent() != other.getPresent()) return false;
    if (this.getSupported() != other.getSupported()) return false;
    if (this.getUnsupported() != other.getUnsupported()) return false;
    if (this.getFirstBtnWanted() != other.getFirstBtnWanted()) return false;
    if (this.getNBtnsWanted() != other.getNBtnsWanted()) return false;
    if (this.getFirstBtnRtrn() != other.getFirstBtnRtrn()) return false;
    if (this.getTotalBtns() != other.getTotalBtns()) return false;
    if (this.isHasOwnState() != other.isHasOwnState()) return false;
    if (this.getDfltKbdFB() != other.getDfltKbdFB()) return false;
    if (this.getDfltLedFB() != other.getDfltLedFB()) return false;
    if (this.getDevType() != other.getDevType()) return false;
    if (!java.util.Arrays.equals(this.getName(), other.getName())) return false;
    final java.lang.Object this$btnActions = this.getBtnActions();
    final java.lang.Object other$btnActions = other.getBtnActions();
    if (this$btnActions == null ? other$btnActions != null : !this$btnActions.equals(other$btnActions)) return false;
    final java.lang.Object this$leds = this.getLeds();
    final java.lang.Object other$leds = other.getLeds();
    if (this$leds == null ? other$leds != null : !this$leds.equals(other$leds)) return false;
    return true;
  }

  @java.lang.Override
  @java.lang.SuppressWarnings("all")
  public int hashCode() {
    final int PRIME = 59;
    int result = 1;
    result = result * PRIME + this.getDeviceID();
    result = result * PRIME + this.getSequenceNumber();
    result = result * PRIME + this.getPresent();
    result = result * PRIME + this.getSupported();
    result = result * PRIME + this.getUnsupported();
    result = result * PRIME + this.getFirstBtnWanted();
    result = result * PRIME + this.getNBtnsWanted();
    result = result * PRIME + this.getFirstBtnRtrn();
    result = result * PRIME + this.getTotalBtns();
    result = result * PRIME + (this.isHasOwnState() ? 79 : 97);
    result = result * PRIME + this.getDfltKbdFB();
    result = result * PRIME + this.getDfltLedFB();
    result = result * PRIME + this.getDevType();
    result = result * PRIME + java.util.Arrays.hashCode(this.getName());
    final java.lang.Object $btnActions = this.getBtnActions();
    result = result * PRIME + ($btnActions == null ? 43 : $btnActions.hashCode());
    final java.lang.Object $leds = this.getLeds();
    result = result * PRIME + ($leds == null ? 43 : $leds.hashCode());
    return result;
  }

  @java.lang.Override
  @java.lang.SuppressWarnings("all")
  public java.lang.String toString() {
    return "GetDeviceInfoReply(deviceID=" + this.getDeviceID() + ", sequenceNumber=" + this.getSequenceNumber() + ", present=" + this.getPresent() + ", supported=" + this.getSupported() + ", unsupported=" + this.getUnsupported() + ", firstBtnWanted=" + this.getFirstBtnWanted() + ", nBtnsWanted=" + this.getNBtnsWanted() + ", firstBtnRtrn=" + this.getFirstBtnRtrn() + ", totalBtns=" + this.getTotalBtns() + ", hasOwnState=" + this.isHasOwnState() + ", dfltKbdFB=" + this.getDfltKbdFB() + ", dfltLedFB=" + this.getDfltLedFB() + ", devType=" + this.getDevType() + ", name=" + java.util.Arrays.toString(this.getName()) + ", btnActions=" + this.getBtnActions() + ", leds=" + this.getLeds() + ")";
  }
}
