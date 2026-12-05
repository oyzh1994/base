package com.github.moaxcp.x11.protocol.xproto;

import java.util.ArrayList;
import java.util.List;
import com.github.moaxcp.x11.protocol.X11Input;
import com.github.moaxcp.x11.protocol.X11Output;
import com.github.moaxcp.x11.protocol.XObject;
import com.github.moaxcp.x11.protocol.XStruct;
import java.io.IOException;

public final class Setup implements XStruct {
  public static final String PLUGIN_NAME = "xproto";
  private final byte status;
  private final short protocolMajorVersion;
  private final short protocolMinorVersion;
  private final short length;
  private final int releaseNumber;
  private final int resourceIdBase;
  private final int resourceIdMask;
  private final int motionBufferSize;
  private final short maximumRequestLength;
  private final byte imageByteOrder;
  private final byte bitmapFormatBitOrder;
  private final byte bitmapFormatScanlineUnit;
  private final byte bitmapFormatScanlinePad;
  private final byte minKeycode;
  private final byte maxKeycode;
  private final byte[] vendor;
  private final List<Format> pixmapFormats;
  private final List<Screen> roots;

  /**
   * 读取Setup
   *
   * @param in in
   * @return 结果集合
   * @throws IOException 异常
   */
  public static Setup readSetup(X11Input in) throws IOException {
    Setup.SetupBuilder javaBuilder = Setup.builder();
    byte status = in.readCard8();
    byte[] pad1 = in.readPad(1);
    short protocolMajorVersion = in.readCard16();
    short protocolMinorVersion = in.readCard16();
    short length = in.readCard16();
    int releaseNumber = in.readCard32();
    int resourceIdBase = in.readCard32();
    int resourceIdMask = in.readCard32();
    int motionBufferSize = in.readCard32();
    short vendorLen = in.readCard16();
    short maximumRequestLength = in.readCard16();
    byte rootsLen = in.readCard8();
    byte pixmapFormatsLen = in.readCard8();
    byte imageByteOrder = in.readCard8();
    byte bitmapFormatBitOrder = in.readCard8();
    byte bitmapFormatScanlineUnit = in.readCard8();
    byte bitmapFormatScanlinePad = in.readCard8();
    byte minKeycode = in.readCard8();
    byte maxKeycode = in.readCard8();
    byte[] pad19 = in.readPad(4);
    byte[] vendor = in.readChar(Short.toUnsignedInt(vendorLen));
    in.readPadAlign(Short.toUnsignedInt(vendorLen));
    List<Format> pixmapFormats = new ArrayList<>(Byte.toUnsignedInt(pixmapFormatsLen));
    for (int i = 0; i < Byte.toUnsignedInt(pixmapFormatsLen); i++) {
      pixmapFormats.add(Format.readFormat(in));
    }
    List<Screen> roots = new ArrayList<>(Byte.toUnsignedInt(rootsLen));
    for (int i = 0; i < Byte.toUnsignedInt(rootsLen); i++) {
      roots.add(Screen.readScreen(in));
    }
    javaBuilder.status(status);
    javaBuilder.protocolMajorVersion(protocolMajorVersion);
    javaBuilder.protocolMinorVersion(protocolMinorVersion);
    javaBuilder.length(length);
    javaBuilder.releaseNumber(releaseNumber);
    javaBuilder.resourceIdBase(resourceIdBase);
    javaBuilder.resourceIdMask(resourceIdMask);
    javaBuilder.motionBufferSize(motionBufferSize);
    javaBuilder.maximumRequestLength(maximumRequestLength);
    javaBuilder.imageByteOrder(imageByteOrder);
    javaBuilder.bitmapFormatBitOrder(bitmapFormatBitOrder);
    javaBuilder.bitmapFormatScanlineUnit(bitmapFormatScanlineUnit);
    javaBuilder.bitmapFormatScanlinePad(bitmapFormatScanlinePad);
    javaBuilder.minKeycode(minKeycode);
    javaBuilder.maxKeycode(maxKeycode);
    javaBuilder.vendor(vendor);
    javaBuilder.pixmapFormats(List.copyOf(pixmapFormats));
    javaBuilder.roots(List.copyOf(roots));
    return javaBuilder.build();
  }

  @Override
  public void write(X11Output out) throws IOException {
    out.writeCard8(status);
    out.writePad(1);
    out.writeCard16(protocolMajorVersion);
    out.writeCard16(protocolMinorVersion);
    out.writeCard16(length);
    out.writeCard32(releaseNumber);
    out.writeCard32(resourceIdBase);
    out.writeCard32(resourceIdMask);
    out.writeCard32(motionBufferSize);
    short vendorLen = (short) vendor.length;
    out.writeCard16(vendorLen);
    out.writeCard16(maximumRequestLength);
    byte rootsLen = (byte) roots.size();
    out.writeCard8(rootsLen);
    byte pixmapFormatsLen = (byte) pixmapFormats.size();
    out.writeCard8(pixmapFormatsLen);
    out.writeCard8(imageByteOrder);
    out.writeCard8(bitmapFormatBitOrder);
    out.writeCard8(bitmapFormatScanlineUnit);
    out.writeCard8(bitmapFormatScanlinePad);
    out.writeCard8(minKeycode);
    out.writeCard8(maxKeycode);
    out.writePad(4);
    out.writeChar(vendor);
    out.writePadAlign(Short.toUnsignedInt(vendorLen));
    for (Format t : pixmapFormats) {
      t.write(out);
    }
    for (Screen t : roots) {
      t.write(out);
    }
  }

  @Override
  public int getSize() {
    return 40 + 1 * vendor.length + XObject.getSizeForPadAlign(4, 1 * vendor.length) + XObject.sizeOf(pixmapFormats) + XObject.sizeOf(roots);
  }

  /**
   * 获取Plugin名称
   *
   * @return 获取到的Plugin名称
   */
  public String getPluginName() {
    return PLUGIN_NAME;
  }


  public static class SetupBuilder {
    @java.lang.SuppressWarnings("all")
    private byte status;
    @java.lang.SuppressWarnings("all")
    private short protocolMajorVersion;
    @java.lang.SuppressWarnings("all")
    private short protocolMinorVersion;
    @java.lang.SuppressWarnings("all")
    private short length;
    @java.lang.SuppressWarnings("all")
    private int releaseNumber;
    @java.lang.SuppressWarnings("all")
    private int resourceIdBase;
    @java.lang.SuppressWarnings("all")
    private int resourceIdMask;
    @java.lang.SuppressWarnings("all")
    private int motionBufferSize;
    @java.lang.SuppressWarnings("all")
    private short maximumRequestLength;
    @java.lang.SuppressWarnings("all")
    private byte imageByteOrder;
    @java.lang.SuppressWarnings("all")
    private byte bitmapFormatBitOrder;
    @java.lang.SuppressWarnings("all")
    private byte bitmapFormatScanlineUnit;
    @java.lang.SuppressWarnings("all")
    private byte bitmapFormatScanlinePad;
    @java.lang.SuppressWarnings("all")
    private byte minKeycode;
    @java.lang.SuppressWarnings("all")
    private byte maxKeycode;
    @java.lang.SuppressWarnings("all")
    private byte[] vendor;
    @java.lang.SuppressWarnings("all")
    private List<Format> pixmapFormats;
    @java.lang.SuppressWarnings("all")
    private List<Screen> roots;

    /**
     * 获取图片字节Order
     *
     * @param imageByteOrder 图片字节Order
     * @return 结果集合
     */
    public Setup.SetupBuilder imageByteOrder(ImageOrder imageByteOrder) {
      this.imageByteOrder = (byte) imageByteOrder.getValue();
      return this;
    }

    /**
     * 获取图片字节Order
     *
     * @param imageByteOrder 图片字节Order
     * @return 结果集合
     */
    public Setup.SetupBuilder imageByteOrder(byte imageByteOrder) {
      this.imageByteOrder = imageByteOrder;
      return this;
    }

    /**
     * 获取bitmap格式BitOrder
     *
     * @param bitmapFormatBitOrder bitmap格式BitOrder
     * @return 结果集合
     */
    public Setup.SetupBuilder bitmapFormatBitOrder(ImageOrder bitmapFormatBitOrder) {
      this.bitmapFormatBitOrder = (byte) bitmapFormatBitOrder.getValue();
      return this;
    }

    /**
     * 获取bitmap格式BitOrder
     *
     * @param bitmapFormatBitOrder bitmap格式BitOrder
     * @return 结果集合
     */
    public Setup.SetupBuilder bitmapFormatBitOrder(byte bitmapFormatBitOrder) {
      this.bitmapFormatBitOrder = bitmapFormatBitOrder;
      return this;
    }

    /**
     * 获取大小
     *
     * @return 获取到的大小
     */
    public int getSize() {
      return 40 + 1 * vendor.length + XObject.getSizeForPadAlign(4, 1 * vendor.length) + XObject.sizeOf(pixmapFormats) + XObject.sizeOf(roots);
    }

    /**
     * 构造SetupBuilder实例
     */
    @java.lang.SuppressWarnings("all")
    SetupBuilder() {
    }

    /**
     *
     * @param status 状态
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public Setup.SetupBuilder status(final byte status) {
      this.status = status;
      return this;
    }

    /**
     *
     * @param protocolMajorVersion protocolMajor版本
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public Setup.SetupBuilder protocolMajorVersion(final short protocolMajorVersion) {
      this.protocolMajorVersion = protocolMajorVersion;
      return this;
    }

    /**
     *
     * @param protocolMinorVersion protocolMinor版本
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public Setup.SetupBuilder protocolMinorVersion(final short protocolMinorVersion) {
      this.protocolMinorVersion = protocolMinorVersion;
      return this;
    }

    /**
     *
     * @param length 长度
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public Setup.SetupBuilder length(final short length) {
      this.length = length;
      return this;
    }

    /**
     *
     * @param releaseNumber release数值
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public Setup.SetupBuilder releaseNumber(final int releaseNumber) {
      this.releaseNumber = releaseNumber;
      return this;
    }

    /**
     *
     * @param resourceIdBase resource标识Base
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public Setup.SetupBuilder resourceIdBase(final int resourceIdBase) {
      this.resourceIdBase = resourceIdBase;
      return this;
    }

    /**
     *
     * @param resourceIdMask resource标识Mask
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public Setup.SetupBuilder resourceIdMask(final int resourceIdMask) {
      this.resourceIdMask = resourceIdMask;
      return this;
    }

    /**
     *
     * @param motionBufferSize motion缓冲区大小
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public Setup.SetupBuilder motionBufferSize(final int motionBufferSize) {
      this.motionBufferSize = motionBufferSize;
      return this;
    }

    /**
     *
     * @param maximumRequestLength maximum请求长度
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public Setup.SetupBuilder maximumRequestLength(final short maximumRequestLength) {
      this.maximumRequestLength = maximumRequestLength;
      return this;
    }

    /**
     *
     * @param bitmapFormatScanlineUnit bitmap格式ScanlineUnit
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public Setup.SetupBuilder bitmapFormatScanlineUnit(final byte bitmapFormatScanlineUnit) {
      this.bitmapFormatScanlineUnit = bitmapFormatScanlineUnit;
      return this;
    }

    /**
     *
     * @param bitmapFormatScanlinePad bitmap格式ScanlinePad
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public Setup.SetupBuilder bitmapFormatScanlinePad(final byte bitmapFormatScanlinePad) {
      this.bitmapFormatScanlinePad = bitmapFormatScanlinePad;
      return this;
    }

    /**
     *
     * @param minKeycode 最小值Keycode
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public Setup.SetupBuilder minKeycode(final byte minKeycode) {
      this.minKeycode = minKeycode;
      return this;
    }

    /**
     *
     * @param maxKeycode 最大值Keycode
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public Setup.SetupBuilder maxKeycode(final byte maxKeycode) {
      this.maxKeycode = maxKeycode;
      return this;
    }

    /**
     *
     * @param vendor 参数
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public Setup.SetupBuilder vendor(final byte[] vendor) {
      if (vendor == null) {
        throw new java.lang.NullPointerException("vendor is marked non-null but is null");
      }
      this.vendor = vendor;
      return this;
    }

    /**
     *
     * @param pixmapFormats pixmapFormats
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public Setup.SetupBuilder pixmapFormats(final List<Format> pixmapFormats) {
      if (pixmapFormats == null) {
        throw new java.lang.NullPointerException("pixmapFormats is marked non-null but is null");
      }
      this.pixmapFormats = pixmapFormats;
      return this;
    }

    /**
     *
     * @param roots 参数
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public Setup.SetupBuilder roots(final List<Screen> roots) {
      if (roots == null) {
        throw new java.lang.NullPointerException("roots is marked non-null but is null");
      }
      this.roots = roots;
      return this;
    }

    /**
     * 构建
     *
     * @return 结果集合
     */
    @java.lang.SuppressWarnings("all")
    public Setup build() {
      return new Setup(this.status, this.protocolMajorVersion, this.protocolMinorVersion, this.length, this.releaseNumber, this.resourceIdBase, this.resourceIdMask, this.motionBufferSize, this.maximumRequestLength, this.imageByteOrder, this.bitmapFormatBitOrder, this.bitmapFormatScanlineUnit, this.bitmapFormatScanlinePad, this.minKeycode, this.maxKeycode, this.vendor, this.pixmapFormats, this.roots);
    }

    @java.lang.Override
    @java.lang.SuppressWarnings("all")
    public java.lang.String toString() {
      return "Setup.SetupBuilder(status=" + this.status + ", protocolMajorVersion=" + this.protocolMajorVersion + ", protocolMinorVersion=" + this.protocolMinorVersion + ", length=" + this.length + ", releaseNumber=" + this.releaseNumber + ", resourceIdBase=" + this.resourceIdBase + ", resourceIdMask=" + this.resourceIdMask + ", motionBufferSize=" + this.motionBufferSize + ", maximumRequestLength=" + this.maximumRequestLength + ", imageByteOrder=" + this.imageByteOrder + ", bitmapFormatBitOrder=" + this.bitmapFormatBitOrder + ", bitmapFormatScanlineUnit=" + this.bitmapFormatScanlineUnit + ", bitmapFormatScanlinePad=" + this.bitmapFormatScanlinePad + ", minKeycode=" + this.minKeycode + ", maxKeycode=" + this.maxKeycode + ", vendor=" + java.util.Arrays.toString(this.vendor) + ", pixmapFormats=" + this.pixmapFormats + ", roots=" + this.roots + ")";
    }
  }

  /**
   * 构造Setup实例
   *
   * @param status 状态
   * @param protocolMajorVersion protocolMajor版本
   * @param protocolMinorVersion protocolMinor版本
   * @param length 长度
   * @param releaseNumber release数值
   * @param resourceIdBase resource标识Base
   * @param resourceIdMask resource标识Mask
   * @param motionBufferSize motion缓冲区大小
   * @param maximumRequestLength maximum请求长度
   * @param imageByteOrder 图片字节Order
   * @param bitmapFormatBitOrder bitmap格式BitOrder
   * @param bitmapFormatScanlineUnit bitmap格式ScanlineUnit
   * @param bitmapFormatScanlinePad bitmap格式ScanlinePad
   * @param minKeycode 最小值Keycode
   * @param maxKeycode 最大值Keycode
   * @param vendor vendor
   * @param pixmapFormats pixmapFormats
   * @param roots roots
   */
  @java.lang.SuppressWarnings("all")
  Setup(final byte status, final short protocolMajorVersion, final short protocolMinorVersion, final short length, final int releaseNumber, final int resourceIdBase, final int resourceIdMask, final int motionBufferSize, final short maximumRequestLength, final byte imageByteOrder, final byte bitmapFormatBitOrder, final byte bitmapFormatScanlineUnit, final byte bitmapFormatScanlinePad, final byte minKeycode, final byte maxKeycode, final byte[] vendor, final List<Format> pixmapFormats, final List<Screen> roots) {
    if (vendor == null) {
      throw new java.lang.NullPointerException("vendor is marked non-null but is null");
    }
    if (pixmapFormats == null) {
      throw new java.lang.NullPointerException("pixmapFormats is marked non-null but is null");
    }
    if (roots == null) {
      throw new java.lang.NullPointerException("roots is marked non-null but is null");
    }
    this.status = status;
    this.protocolMajorVersion = protocolMajorVersion;
    this.protocolMinorVersion = protocolMinorVersion;
    this.length = length;
    this.releaseNumber = releaseNumber;
    this.resourceIdBase = resourceIdBase;
    this.resourceIdMask = resourceIdMask;
    this.motionBufferSize = motionBufferSize;
    this.maximumRequestLength = maximumRequestLength;
    this.imageByteOrder = imageByteOrder;
    this.bitmapFormatBitOrder = bitmapFormatBitOrder;
    this.bitmapFormatScanlineUnit = bitmapFormatScanlineUnit;
    this.bitmapFormatScanlinePad = bitmapFormatScanlinePad;
    this.minKeycode = minKeycode;
    this.maxKeycode = maxKeycode;
    this.vendor = vendor;
    this.pixmapFormats = pixmapFormats;
    this.roots = roots;
  }

  /**
   * 获取构建器
   *
   * @return 结果集合
   */
  @java.lang.SuppressWarnings("all")
  public static Setup.SetupBuilder builder() {
    return new Setup.SetupBuilder();
  }

  /**
   * 获取状态
   *
   * @return 获取到的状态
   */
  @java.lang.SuppressWarnings("all")
  public byte getStatus() {
    return this.status;
  }

  /**
   * 获取ProtocolMajor版本
   *
   * @return 获取到的ProtocolMajor版本
   */
  @java.lang.SuppressWarnings("all")
  public short getProtocolMajorVersion() {
    return this.protocolMajorVersion;
  }

  /**
   * 获取ProtocolMinor版本
   *
   * @return 获取到的ProtocolMinor版本
   */
  @java.lang.SuppressWarnings("all")
  public short getProtocolMinorVersion() {
    return this.protocolMinorVersion;
  }

  /**
   * 获取长度
   *
   * @return 获取到的长度
   */
  @java.lang.SuppressWarnings("all")
  public short getLength() {
    return this.length;
  }

  /**
   * 获取Release数值
   *
   * @return 获取到的Release数值
   */
  @java.lang.SuppressWarnings("all")
  public int getReleaseNumber() {
    return this.releaseNumber;
  }

  /**
   * 获取Resource标识Base
   *
   * @return 获取到的Resource标识Base
   */
  @java.lang.SuppressWarnings("all")
  public int getResourceIdBase() {
    return this.resourceIdBase;
  }

  /**
   * 获取Resource标识Mask
   *
   * @return 获取到的Resource标识Mask
   */
  @java.lang.SuppressWarnings("all")
  public int getResourceIdMask() {
    return this.resourceIdMask;
  }

  /**
   * 获取Motion缓冲区大小
   *
   * @return 获取到的Motion缓冲区大小
   */
  @java.lang.SuppressWarnings("all")
  public int getMotionBufferSize() {
    return this.motionBufferSize;
  }

  /**
   * 获取Maximum请求长度
   *
   * @return 获取到的Maximum请求长度
   */
  @java.lang.SuppressWarnings("all")
  public short getMaximumRequestLength() {
    return this.maximumRequestLength;
  }

  /**
   * 获取图片字节Order
   *
   * @return 获取到的图片字节Order
   */
  @java.lang.SuppressWarnings("all")
  public byte getImageByteOrder() {
    return this.imageByteOrder;
  }

  /**
   * 获取Bitmap格式BitOrder
   *
   * @return 获取到的Bitmap格式BitOrder
   */
  @java.lang.SuppressWarnings("all")
  public byte getBitmapFormatBitOrder() {
    return this.bitmapFormatBitOrder;
  }

  /**
   * 获取Bitmap格式ScanlineUnit
   *
   * @return 获取到的Bitmap格式ScanlineUnit
   */
  @java.lang.SuppressWarnings("all")
  public byte getBitmapFormatScanlineUnit() {
    return this.bitmapFormatScanlineUnit;
  }

  /**
   * 获取Bitmap格式ScanlinePad
   *
   * @return 获取到的Bitmap格式ScanlinePad
   */
  @java.lang.SuppressWarnings("all")
  public byte getBitmapFormatScanlinePad() {
    return this.bitmapFormatScanlinePad;
  }

  /**
   * 获取最小值Keycode
   *
   * @return 获取到的最小值Keycode
   */
  @java.lang.SuppressWarnings("all")
  public byte getMinKeycode() {
    return this.minKeycode;
  }

  /**
   * 获取最大值Keycode
   *
   * @return 获取到的最大值Keycode
   */
  @java.lang.SuppressWarnings("all")
  public byte getMaxKeycode() {
    return this.maxKeycode;
  }

  /**
   * 获取Vendor
   *
   * @return 获取到的Vendor
   */
  @java.lang.SuppressWarnings("all")
  public byte[] getVendor() {
    return this.vendor;
  }

  /**
   * 获取PixmapFormats
   *
   * @return 获取到的PixmapFormats
   */
  @java.lang.SuppressWarnings("all")
  public List<Format> getPixmapFormats() {
    return this.pixmapFormats;
  }

  /**
   * 获取Roots
   *
   * @return 获取到的Roots
   */
  @java.lang.SuppressWarnings("all")
  public List<Screen> getRoots() {
    return this.roots;
  }

  @java.lang.Override
  @java.lang.SuppressWarnings("all")
  public boolean equals(final java.lang.Object o) {
    if (o == this) return true;
    if (!(o instanceof Setup)) return false;
    final Setup other = (Setup) o;
    if (this.getStatus() != other.getStatus()) return false;
    if (this.getProtocolMajorVersion() != other.getProtocolMajorVersion()) return false;
    if (this.getProtocolMinorVersion() != other.getProtocolMinorVersion()) return false;
    if (this.getLength() != other.getLength()) return false;
    if (this.getReleaseNumber() != other.getReleaseNumber()) return false;
    if (this.getResourceIdBase() != other.getResourceIdBase()) return false;
    if (this.getResourceIdMask() != other.getResourceIdMask()) return false;
    if (this.getMotionBufferSize() != other.getMotionBufferSize()) return false;
    if (this.getMaximumRequestLength() != other.getMaximumRequestLength()) return false;
    if (this.getImageByteOrder() != other.getImageByteOrder()) return false;
    if (this.getBitmapFormatBitOrder() != other.getBitmapFormatBitOrder()) return false;
    if (this.getBitmapFormatScanlineUnit() != other.getBitmapFormatScanlineUnit()) return false;
    if (this.getBitmapFormatScanlinePad() != other.getBitmapFormatScanlinePad()) return false;
    if (this.getMinKeycode() != other.getMinKeycode()) return false;
    if (this.getMaxKeycode() != other.getMaxKeycode()) return false;
    if (!java.util.Arrays.equals(this.getVendor(), other.getVendor())) return false;
    final java.lang.Object this$pixmapFormats = this.getPixmapFormats();
    final java.lang.Object other$pixmapFormats = other.getPixmapFormats();
    if (this$pixmapFormats == null ? other$pixmapFormats != null : !this$pixmapFormats.equals(other$pixmapFormats)) return false;
    final java.lang.Object this$roots = this.getRoots();
    final java.lang.Object other$roots = other.getRoots();
    if (this$roots == null ? other$roots != null : !this$roots.equals(other$roots)) return false;
    return true;
  }

  @java.lang.Override
  @java.lang.SuppressWarnings("all")
  public int hashCode() {
    final int PRIME = 59;
    int result = 1;
    result = result * PRIME + this.getStatus();
    result = result * PRIME + this.getProtocolMajorVersion();
    result = result * PRIME + this.getProtocolMinorVersion();
    result = result * PRIME + this.getLength();
    result = result * PRIME + this.getReleaseNumber();
    result = result * PRIME + this.getResourceIdBase();
    result = result * PRIME + this.getResourceIdMask();
    result = result * PRIME + this.getMotionBufferSize();
    result = result * PRIME + this.getMaximumRequestLength();
    result = result * PRIME + this.getImageByteOrder();
    result = result * PRIME + this.getBitmapFormatBitOrder();
    result = result * PRIME + this.getBitmapFormatScanlineUnit();
    result = result * PRIME + this.getBitmapFormatScanlinePad();
    result = result * PRIME + this.getMinKeycode();
    result = result * PRIME + this.getMaxKeycode();
    result = result * PRIME + java.util.Arrays.hashCode(this.getVendor());
    final java.lang.Object $pixmapFormats = this.getPixmapFormats();
    result = result * PRIME + ($pixmapFormats == null ? 43 : $pixmapFormats.hashCode());
    final java.lang.Object $roots = this.getRoots();
    result = result * PRIME + ($roots == null ? 43 : $roots.hashCode());
    return result;
  }

  @java.lang.Override
  @java.lang.SuppressWarnings("all")
  public java.lang.String toString() {
    return "Setup(status=" + this.getStatus() + ", protocolMajorVersion=" + this.getProtocolMajorVersion() + ", protocolMinorVersion=" + this.getProtocolMinorVersion() + ", length=" + this.getLength() + ", releaseNumber=" + this.getReleaseNumber() + ", resourceIdBase=" + this.getResourceIdBase() + ", resourceIdMask=" + this.getResourceIdMask() + ", motionBufferSize=" + this.getMotionBufferSize() + ", maximumRequestLength=" + this.getMaximumRequestLength() + ", imageByteOrder=" + this.getImageByteOrder() + ", bitmapFormatBitOrder=" + this.getBitmapFormatBitOrder() + ", bitmapFormatScanlineUnit=" + this.getBitmapFormatScanlineUnit() + ", bitmapFormatScanlinePad=" + this.getBitmapFormatScanlinePad() + ", minKeycode=" + this.getMinKeycode() + ", maxKeycode=" + this.getMaxKeycode() + ", vendor=" + java.util.Arrays.toString(this.getVendor()) + ", pixmapFormats=" + this.getPixmapFormats() + ", roots=" + this.getRoots() + ")";
  }
}
