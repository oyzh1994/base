package com.github.moaxcp.x11.protocol.render;

import com.github.moaxcp.x11.protocol.OneWayRequest;
import com.github.moaxcp.x11.protocol.X11Input;
import com.github.moaxcp.x11.protocol.X11Output;
import com.github.moaxcp.x11.protocol.xproto.SubwindowMode;
import java.io.IOException;

public final class CreatePicture implements OneWayRequest {
  public static final String PLUGIN_NAME = "render";
  public static final byte OPCODE = 4;
  private final int pid;
  private final int drawable;
  private final int format;
  private final int valueMask;
  private final int repeat;
  private final int alphamap;
  private final int alphaxorigin;
  private final int alphayorigin;
  private final int clipxorigin;
  private final int clipyorigin;
  private final int clipmask;
  private final int graphicsexposure;
  private final int subwindowmode;
  private final int polyedge;
  private final int polymode;
  private final int dither;
  private final int componentalpha;

  /**
   * 获取操作代码
   *
   * @return 获取到的操作代码
   */
  public byte getOpCode() {
    return OPCODE;
  }

  /**
   * 读取创建Picture
   *
   * @param in in
   * @return 处理结果
   * @throws IOException 异常
   */
  public static CreatePicture readCreatePicture(X11Input in) throws IOException {
    CreatePicture.CreatePictureBuilder javaBuilder = CreatePicture.builder();
    byte majorOpcode = in.readCard8();
    short length = in.readCard16();
    int pid = in.readCard32();
    int drawable = in.readCard32();
    int format = in.readCard32();
    int valueMask = in.readCard32();
    int repeat = 0;
    int alphamap = 0;
    int alphaxorigin = 0;
    int alphayorigin = 0;
    int clipxorigin = 0;
    int clipyorigin = 0;
    int clipmask = 0;
    int graphicsexposure = 0;
    int subwindowmode = 0;
    int polyedge = 0;
    int polymode = 0;
    int dither = 0;
    int componentalpha = 0;
    javaBuilder.pid(pid);
    javaBuilder.drawable(drawable);
    javaBuilder.format(format);
    javaBuilder.valueMask(valueMask);
    if (Cp.REPEAT.isEnabled((int) (Integer.toUnsignedLong(valueMask)))) {
      repeat = in.readCard32();
      javaBuilder.repeat(repeat);
    }
    if (Cp.ALPHA_MAP.isEnabled((int) (Integer.toUnsignedLong(valueMask)))) {
      alphamap = in.readCard32();
      javaBuilder.alphamap(alphamap);
    }
    if (Cp.ALPHA_X_ORIGIN.isEnabled((int) (Integer.toUnsignedLong(valueMask)))) {
      alphaxorigin = in.readInt32();
      javaBuilder.alphaxorigin(alphaxorigin);
    }
    if (Cp.ALPHA_Y_ORIGIN.isEnabled((int) (Integer.toUnsignedLong(valueMask)))) {
      alphayorigin = in.readInt32();
      javaBuilder.alphayorigin(alphayorigin);
    }
    if (Cp.CLIP_X_ORIGIN.isEnabled((int) (Integer.toUnsignedLong(valueMask)))) {
      clipxorigin = in.readInt32();
      javaBuilder.clipxorigin(clipxorigin);
    }
    if (Cp.CLIP_Y_ORIGIN.isEnabled((int) (Integer.toUnsignedLong(valueMask)))) {
      clipyorigin = in.readInt32();
      javaBuilder.clipyorigin(clipyorigin);
    }
    if (Cp.CLIP_MASK.isEnabled((int) (Integer.toUnsignedLong(valueMask)))) {
      clipmask = in.readCard32();
      javaBuilder.clipmask(clipmask);
    }
    if (Cp.GRAPHICS_EXPOSURE.isEnabled((int) (Integer.toUnsignedLong(valueMask)))) {
      graphicsexposure = in.readCard32();
      javaBuilder.graphicsexposure(graphicsexposure);
    }
    if (Cp.SUBWINDOW_MODE.isEnabled((int) (Integer.toUnsignedLong(valueMask)))) {
      subwindowmode = in.readCard32();
      javaBuilder.subwindowmode(subwindowmode);
    }
    if (Cp.POLY_EDGE.isEnabled((int) (Integer.toUnsignedLong(valueMask)))) {
      polyedge = in.readCard32();
      javaBuilder.polyedge(polyedge);
    }
    if (Cp.POLY_MODE.isEnabled((int) (Integer.toUnsignedLong(valueMask)))) {
      polymode = in.readCard32();
      javaBuilder.polymode(polymode);
    }
    if (Cp.DITHER.isEnabled((int) (Integer.toUnsignedLong(valueMask)))) {
      dither = in.readCard32();
      javaBuilder.dither(dither);
    }
    if (Cp.COMPONENT_ALPHA.isEnabled((int) (Integer.toUnsignedLong(valueMask)))) {
      componentalpha = in.readCard32();
      javaBuilder.componentalpha(componentalpha);
    }
    in.readPadAlign(javaBuilder.getSize());
    return javaBuilder.build();
  }

  @Override
  public void write(byte majorOpcode, X11Output out) throws IOException {
    out.writeCard8(majorOpcode);
    out.writeCard8((byte) (Byte.toUnsignedInt(OPCODE)));
    out.writeCard16((short) getLength());
    out.writeCard32(pid);
    out.writeCard32(drawable);
    out.writeCard32(format);
    out.writeCard32(valueMask);
    if (Cp.REPEAT.isEnabled((int) (Integer.toUnsignedLong(valueMask)))) {
      out.writeCard32(repeat);
    }
    if (Cp.ALPHA_MAP.isEnabled((int) (Integer.toUnsignedLong(valueMask)))) {
      out.writeCard32(alphamap);
    }
    if (Cp.ALPHA_X_ORIGIN.isEnabled((int) (Integer.toUnsignedLong(valueMask)))) {
      out.writeInt32(alphaxorigin);
    }
    if (Cp.ALPHA_Y_ORIGIN.isEnabled((int) (Integer.toUnsignedLong(valueMask)))) {
      out.writeInt32(alphayorigin);
    }
    if (Cp.CLIP_X_ORIGIN.isEnabled((int) (Integer.toUnsignedLong(valueMask)))) {
      out.writeInt32(clipxorigin);
    }
    if (Cp.CLIP_Y_ORIGIN.isEnabled((int) (Integer.toUnsignedLong(valueMask)))) {
      out.writeInt32(clipyorigin);
    }
    if (Cp.CLIP_MASK.isEnabled((int) (Integer.toUnsignedLong(valueMask)))) {
      out.writeCard32(clipmask);
    }
    if (Cp.GRAPHICS_EXPOSURE.isEnabled((int) (Integer.toUnsignedLong(valueMask)))) {
      out.writeCard32(graphicsexposure);
    }
    if (Cp.SUBWINDOW_MODE.isEnabled((int) (Integer.toUnsignedLong(valueMask)))) {
      out.writeCard32(subwindowmode);
    }
    if (Cp.POLY_EDGE.isEnabled((int) (Integer.toUnsignedLong(valueMask)))) {
      out.writeCard32(polyedge);
    }
    if (Cp.POLY_MODE.isEnabled((int) (Integer.toUnsignedLong(valueMask)))) {
      out.writeCard32(polymode);
    }
    if (Cp.DITHER.isEnabled((int) (Integer.toUnsignedLong(valueMask)))) {
      out.writeCard32(dither);
    }
    if (Cp.COMPONENT_ALPHA.isEnabled((int) (Integer.toUnsignedLong(valueMask)))) {
      out.writeCard32(componentalpha);
    }
    out.writePadAlign(getSize());
  }

  /**
   * 判断是否为值MaskEnabled
   *
   * @param maskEnums maskEnums
   * @return 是否满足条件
   */
  public boolean isValueMaskEnabled(Cp... maskEnums) {
    if (maskEnums == null) {
      throw new java.lang.NullPointerException("maskEnums is marked non-null but is null");
    }
    for (Cp m : maskEnums) {
      if (!m.isEnabled(valueMask)) {
        return false;
      }
    }
    return true;
  }

  @Override
  public int getSize() {
    return 20 + (Cp.REPEAT.isEnabled((int) (Integer.toUnsignedLong(valueMask))) ? 4 : 0) + (Cp.ALPHA_MAP.isEnabled((int) (Integer.toUnsignedLong(valueMask))) ? 4 : 0) + (Cp.ALPHA_X_ORIGIN.isEnabled((int) (Integer.toUnsignedLong(valueMask))) ? 4 : 0) + (Cp.ALPHA_Y_ORIGIN.isEnabled((int) (Integer.toUnsignedLong(valueMask))) ? 4 : 0) + (Cp.CLIP_X_ORIGIN.isEnabled((int) (Integer.toUnsignedLong(valueMask))) ? 4 : 0) + (Cp.CLIP_Y_ORIGIN.isEnabled((int) (Integer.toUnsignedLong(valueMask))) ? 4 : 0) + (Cp.CLIP_MASK.isEnabled((int) (Integer.toUnsignedLong(valueMask))) ? 4 : 0) + (Cp.GRAPHICS_EXPOSURE.isEnabled((int) (Integer.toUnsignedLong(valueMask))) ? 4 : 0) + (Cp.SUBWINDOW_MODE.isEnabled((int) (Integer.toUnsignedLong(valueMask))) ? 4 : 0) + (Cp.POLY_EDGE.isEnabled((int) (Integer.toUnsignedLong(valueMask))) ? 4 : 0) + (Cp.POLY_MODE.isEnabled((int) (Integer.toUnsignedLong(valueMask))) ? 4 : 0) + (Cp.DITHER.isEnabled((int) (Integer.toUnsignedLong(valueMask))) ? 4 : 0) + (Cp.COMPONENT_ALPHA.isEnabled((int) (Integer.toUnsignedLong(valueMask))) ? 4 : 0);
  }

  /**
   * 获取Plugin名称
   *
   * @return 获取到的Plugin名称
   */
  public String getPluginName() {
    return PLUGIN_NAME;
  }


  public static class CreatePictureBuilder {
    @java.lang.SuppressWarnings("all")
    private int pid;
    @java.lang.SuppressWarnings("all")
    private int drawable;
    @java.lang.SuppressWarnings("all")
    private int format;
    @java.lang.SuppressWarnings("all")
    private int valueMask;
    @java.lang.SuppressWarnings("all")
    private int repeat;
    @java.lang.SuppressWarnings("all")
    private int alphamap;
    @java.lang.SuppressWarnings("all")
    private int alphaxorigin;
    @java.lang.SuppressWarnings("all")
    private int alphayorigin;
    @java.lang.SuppressWarnings("all")
    private int clipxorigin;
    @java.lang.SuppressWarnings("all")
    private int clipyorigin;
    @java.lang.SuppressWarnings("all")
    private int clipmask;
    @java.lang.SuppressWarnings("all")
    private int graphicsexposure;
    @java.lang.SuppressWarnings("all")
    private int subwindowmode;
    @java.lang.SuppressWarnings("all")
    private int polyedge;
    @java.lang.SuppressWarnings("all")
    private int polymode;
    @java.lang.SuppressWarnings("all")
    private int dither;
    @java.lang.SuppressWarnings("all")
    private int componentalpha;

    /**
     * 获取值Mask
     *
     * @param valueMask 值Mask
     * @return 处理结果
     */
    private CreatePicture.CreatePictureBuilder valueMask(int valueMask) {
      this.valueMask = valueMask;
      return this;
    }

    /**
     * 判断是否为值MaskEnabled
     *
     * @param maskEnums maskEnums
     * @return 是否满足条件
     */
    public boolean isValueMaskEnabled(Cp... maskEnums) {
      if (maskEnums == null) {
        throw new java.lang.NullPointerException("maskEnums is marked non-null but is null");
      }
      for (Cp m : maskEnums) {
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
    private CreatePicture.CreatePictureBuilder valueMaskEnable(Cp... maskEnums) {
      for (Cp m : maskEnums) {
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
    private CreatePicture.CreatePictureBuilder valueMaskDisable(Cp... maskEnums) {
      for (Cp m : maskEnums) {
        valueMask((int) m.disableFor(valueMask));
      }
      return this;
    }

    /**
     * 获取repeat
     *
     * @param repeat repeat
     * @return 处理结果
     */
    public CreatePicture.CreatePictureBuilder repeat(int repeat) {
      this.repeat = repeat;
      valueMaskEnable(Cp.REPEAT);
      return this;
    }

    /**
     * 获取repeat
     *
     * @param repeat repeat
     * @return 处理结果
     */
    public CreatePicture.CreatePictureBuilder repeat(Repeat repeat) {
      this.repeat = (int) repeat.getValue();
      valueMaskEnable(Cp.REPEAT);
      return this;
    }

    /**
     * 获取alphamap
     *
     * @param alphamap alphamap
     * @return 处理结果
     */
    public CreatePicture.CreatePictureBuilder alphamap(int alphamap) {
      this.alphamap = alphamap;
      valueMaskEnable(Cp.ALPHA_MAP);
      return this;
    }

    /**
     * 获取alphaxorigin
     *
     * @param alphaxorigin alphaxorigin
     * @return 处理结果
     */
    public CreatePicture.CreatePictureBuilder alphaxorigin(int alphaxorigin) {
      this.alphaxorigin = alphaxorigin;
      valueMaskEnable(Cp.ALPHA_X_ORIGIN);
      return this;
    }

    /**
     * 获取alphayorigin
     *
     * @param alphayorigin alphayorigin
     * @return 处理结果
     */
    public CreatePicture.CreatePictureBuilder alphayorigin(int alphayorigin) {
      this.alphayorigin = alphayorigin;
      valueMaskEnable(Cp.ALPHA_Y_ORIGIN);
      return this;
    }

    /**
     * 获取clipxorigin
     *
     * @param clipxorigin clipxorigin
     * @return 处理结果
     */
    public CreatePicture.CreatePictureBuilder clipxorigin(int clipxorigin) {
      this.clipxorigin = clipxorigin;
      valueMaskEnable(Cp.CLIP_X_ORIGIN);
      return this;
    }

    /**
     * 获取clipyorigin
     *
     * @param clipyorigin clipyorigin
     * @return 处理结果
     */
    public CreatePicture.CreatePictureBuilder clipyorigin(int clipyorigin) {
      this.clipyorigin = clipyorigin;
      valueMaskEnable(Cp.CLIP_Y_ORIGIN);
      return this;
    }

    /**
     * 获取clipmask
     *
     * @param clipmask clipmask
     * @return 处理结果
     */
    public CreatePicture.CreatePictureBuilder clipmask(int clipmask) {
      this.clipmask = clipmask;
      valueMaskEnable(Cp.CLIP_MASK);
      return this;
    }

    /**
     * 获取graphicsexposure
     *
     * @param graphicsexposure graphicsexposure
     * @return 处理结果
     */
    public CreatePicture.CreatePictureBuilder graphicsexposure(int graphicsexposure) {
      this.graphicsexposure = graphicsexposure;
      valueMaskEnable(Cp.GRAPHICS_EXPOSURE);
      return this;
    }

    /**
     * 获取subwindowmode
     *
     * @param subwindowmode subwindowmode
     * @return 处理结果
     */
    public CreatePicture.CreatePictureBuilder subwindowmode(int subwindowmode) {
      this.subwindowmode = subwindowmode;
      valueMaskEnable(Cp.SUBWINDOW_MODE);
      return this;
    }

    /**
     * 获取subwindowmode
     *
     * @param subwindowmode subwindowmode
     * @return 处理结果
     */
    public CreatePicture.CreatePictureBuilder subwindowmode(SubwindowMode subwindowmode) {
      this.subwindowmode = (int) subwindowmode.getValue();
      valueMaskEnable(Cp.SUBWINDOW_MODE);
      return this;
    }

    /**
     * 获取polyedge
     *
     * @param polyedge polyedge
     * @return 处理结果
     */
    public CreatePicture.CreatePictureBuilder polyedge(int polyedge) {
      this.polyedge = polyedge;
      valueMaskEnable(Cp.POLY_EDGE);
      return this;
    }

    /**
     * 获取polyedge
     *
     * @param polyedge polyedge
     * @return 处理结果
     */
    public CreatePicture.CreatePictureBuilder polyedge(PolyEdge polyedge) {
      this.polyedge = (int) polyedge.getValue();
      valueMaskEnable(Cp.POLY_EDGE);
      return this;
    }

    /**
     * 获取polymode
     *
     * @param polymode polymode
     * @return 处理结果
     */
    public CreatePicture.CreatePictureBuilder polymode(int polymode) {
      this.polymode = polymode;
      valueMaskEnable(Cp.POLY_MODE);
      return this;
    }

    /**
     * 获取polymode
     *
     * @param polymode polymode
     * @return 处理结果
     */
    public CreatePicture.CreatePictureBuilder polymode(PolyMode polymode) {
      this.polymode = (int) polymode.getValue();
      valueMaskEnable(Cp.POLY_MODE);
      return this;
    }

    /**
     * 获取dither
     *
     * @param dither dither
     * @return 处理结果
     */
    public CreatePicture.CreatePictureBuilder dither(int dither) {
      this.dither = dither;
      valueMaskEnable(Cp.DITHER);
      return this;
    }

    /**
     * 获取componentalpha
     *
     * @param componentalpha componentalpha
     * @return 处理结果
     */
    public CreatePicture.CreatePictureBuilder componentalpha(int componentalpha) {
      this.componentalpha = componentalpha;
      valueMaskEnable(Cp.COMPONENT_ALPHA);
      return this;
    }

    /**
     * 获取大小
     *
     * @return 获取到的大小
     */
    public int getSize() {
      return 20 + (Cp.REPEAT.isEnabled((int) (Integer.toUnsignedLong(valueMask))) ? 4 : 0) + (Cp.ALPHA_MAP.isEnabled((int) (Integer.toUnsignedLong(valueMask))) ? 4 : 0) + (Cp.ALPHA_X_ORIGIN.isEnabled((int) (Integer.toUnsignedLong(valueMask))) ? 4 : 0) + (Cp.ALPHA_Y_ORIGIN.isEnabled((int) (Integer.toUnsignedLong(valueMask))) ? 4 : 0) + (Cp.CLIP_X_ORIGIN.isEnabled((int) (Integer.toUnsignedLong(valueMask))) ? 4 : 0) + (Cp.CLIP_Y_ORIGIN.isEnabled((int) (Integer.toUnsignedLong(valueMask))) ? 4 : 0) + (Cp.CLIP_MASK.isEnabled((int) (Integer.toUnsignedLong(valueMask))) ? 4 : 0) + (Cp.GRAPHICS_EXPOSURE.isEnabled((int) (Integer.toUnsignedLong(valueMask))) ? 4 : 0) + (Cp.SUBWINDOW_MODE.isEnabled((int) (Integer.toUnsignedLong(valueMask))) ? 4 : 0) + (Cp.POLY_EDGE.isEnabled((int) (Integer.toUnsignedLong(valueMask))) ? 4 : 0) + (Cp.POLY_MODE.isEnabled((int) (Integer.toUnsignedLong(valueMask))) ? 4 : 0) + (Cp.DITHER.isEnabled((int) (Integer.toUnsignedLong(valueMask))) ? 4 : 0) + (Cp.COMPONENT_ALPHA.isEnabled((int) (Integer.toUnsignedLong(valueMask))) ? 4 : 0);
    }

    /**
     * 构造CreatePictureBuilder实例
     */
    @java.lang.SuppressWarnings("all")
    CreatePictureBuilder() {
    }

    /**
     *
     * @param pid 参数
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public CreatePicture.CreatePictureBuilder pid(final int pid) {
      this.pid = pid;
      return this;
    }

    /**
     *
     * @param drawable 参数
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public CreatePicture.CreatePictureBuilder drawable(final int drawable) {
      this.drawable = drawable;
      return this;
    }

    /**
     *
     * @param format 格式
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public CreatePicture.CreatePictureBuilder format(final int format) {
      this.format = format;
      return this;
    }

    /**
     * 构建
     *
     * @return 处理结果
     */
    @java.lang.SuppressWarnings("all")
    public CreatePicture build() {
      return new CreatePicture(this.pid, this.drawable, this.format, this.valueMask, this.repeat, this.alphamap, this.alphaxorigin, this.alphayorigin, this.clipxorigin, this.clipyorigin, this.clipmask, this.graphicsexposure, this.subwindowmode, this.polyedge, this.polymode, this.dither, this.componentalpha);
    }

    @java.lang.Override
    @java.lang.SuppressWarnings("all")
    public java.lang.String toString() {
      return "CreatePicture.CreatePictureBuilder(pid=" + this.pid + ", drawable=" + this.drawable + ", format=" + this.format + ", valueMask=" + this.valueMask + ", repeat=" + this.repeat + ", alphamap=" + this.alphamap + ", alphaxorigin=" + this.alphaxorigin + ", alphayorigin=" + this.alphayorigin + ", clipxorigin=" + this.clipxorigin + ", clipyorigin=" + this.clipyorigin + ", clipmask=" + this.clipmask + ", graphicsexposure=" + this.graphicsexposure + ", subwindowmode=" + this.subwindowmode + ", polyedge=" + this.polyedge + ", polymode=" + this.polymode + ", dither=" + this.dither + ", componentalpha=" + this.componentalpha + ")";
    }
  }

  /**
   * 构造CreatePicture实例
   *
   * @param pid pid
   * @param drawable drawable
   * @param format 格式
   * @param valueMask 值Mask
   * @param repeat repeat
   * @param alphamap alphamap
   * @param alphaxorigin alphaxorigin
   * @param alphayorigin alphayorigin
   * @param clipxorigin clipxorigin
   * @param clipyorigin clipyorigin
   * @param clipmask clipmask
   * @param graphicsexposure graphicsexposure
   * @param subwindowmode subwindowmode
   * @param polyedge polyedge
   * @param polymode polymode
   * @param dither dither
   * @param componentalpha componentalpha
   */
  @java.lang.SuppressWarnings("all")
  CreatePicture(final int pid, final int drawable, final int format, final int valueMask, final int repeat, final int alphamap, final int alphaxorigin, final int alphayorigin, final int clipxorigin, final int clipyorigin, final int clipmask, final int graphicsexposure, final int subwindowmode, final int polyedge, final int polymode, final int dither, final int componentalpha) {
    this.pid = pid;
    this.drawable = drawable;
    this.format = format;
    this.valueMask = valueMask;
    this.repeat = repeat;
    this.alphamap = alphamap;
    this.alphaxorigin = alphaxorigin;
    this.alphayorigin = alphayorigin;
    this.clipxorigin = clipxorigin;
    this.clipyorigin = clipyorigin;
    this.clipmask = clipmask;
    this.graphicsexposure = graphicsexposure;
    this.subwindowmode = subwindowmode;
    this.polyedge = polyedge;
    this.polymode = polymode;
    this.dither = dither;
    this.componentalpha = componentalpha;
  }

  /**
   * 获取构建器
   *
   * @return 处理结果
   */
  @java.lang.SuppressWarnings("all")
  public static CreatePicture.CreatePictureBuilder builder() {
    return new CreatePicture.CreatePictureBuilder();
  }

  /**
   * 获取Pid
   *
   * @return 获取到的Pid
   */
  @java.lang.SuppressWarnings("all")
  public int getPid() {
    return this.pid;
  }

  /**
   * 获取Drawable
   *
   * @return 获取到的Drawable
   */
  @java.lang.SuppressWarnings("all")
  public int getDrawable() {
    return this.drawable;
  }

  /**
   * 获取格式
   *
   * @return 获取到的格式
   */
  @java.lang.SuppressWarnings("all")
  public int getFormat() {
    return this.format;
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
   * 获取Repeat
   *
   * @return 获取到的Repeat
   */
  @java.lang.SuppressWarnings("all")
  public int getRepeat() {
    return this.repeat;
  }

  /**
   * 获取Alphamap
   *
   * @return 获取到的Alphamap
   */
  @java.lang.SuppressWarnings("all")
  public int getAlphamap() {
    return this.alphamap;
  }

  /**
   * 获取Alphaxorigin
   *
   * @return 获取到的Alphaxorigin
   */
  @java.lang.SuppressWarnings("all")
  public int getAlphaxorigin() {
    return this.alphaxorigin;
  }

  /**
   * 获取Alphayorigin
   *
   * @return 获取到的Alphayorigin
   */
  @java.lang.SuppressWarnings("all")
  public int getAlphayorigin() {
    return this.alphayorigin;
  }

  /**
   * 获取Clipxorigin
   *
   * @return 获取到的Clipxorigin
   */
  @java.lang.SuppressWarnings("all")
  public int getClipxorigin() {
    return this.clipxorigin;
  }

  /**
   * 获取Clipyorigin
   *
   * @return 获取到的Clipyorigin
   */
  @java.lang.SuppressWarnings("all")
  public int getClipyorigin() {
    return this.clipyorigin;
  }

  /**
   * 获取Clipmask
   *
   * @return 获取到的Clipmask
   */
  @java.lang.SuppressWarnings("all")
  public int getClipmask() {
    return this.clipmask;
  }

  /**
   * 获取Graphicsexposure
   *
   * @return 获取到的Graphicsexposure
   */
  @java.lang.SuppressWarnings("all")
  public int getGraphicsexposure() {
    return this.graphicsexposure;
  }

  /**
   * 获取Subwindowmode
   *
   * @return 获取到的Subwindowmode
   */
  @java.lang.SuppressWarnings("all")
  public int getSubwindowmode() {
    return this.subwindowmode;
  }

  /**
   * 获取Polyedge
   *
   * @return 获取到的Polyedge
   */
  @java.lang.SuppressWarnings("all")
  public int getPolyedge() {
    return this.polyedge;
  }

  /**
   * 获取Polymode
   *
   * @return 获取到的Polymode
   */
  @java.lang.SuppressWarnings("all")
  public int getPolymode() {
    return this.polymode;
  }

  /**
   * 获取Dither
   *
   * @return 获取到的Dither
   */
  @java.lang.SuppressWarnings("all")
  public int getDither() {
    return this.dither;
  }

  /**
   * 获取Componentalpha
   *
   * @return 获取到的Componentalpha
   */
  @java.lang.SuppressWarnings("all")
  public int getComponentalpha() {
    return this.componentalpha;
  }

  @java.lang.Override
  @java.lang.SuppressWarnings("all")
  public boolean equals(final java.lang.Object o) {
    if (o == this) return true;
    if (!(o instanceof CreatePicture)) return false;
    final CreatePicture other = (CreatePicture) o;
    if (this.getPid() != other.getPid()) return false;
    if (this.getDrawable() != other.getDrawable()) return false;
    if (this.getFormat() != other.getFormat()) return false;
    if (this.getValueMask() != other.getValueMask()) return false;
    if (this.getRepeat() != other.getRepeat()) return false;
    if (this.getAlphamap() != other.getAlphamap()) return false;
    if (this.getAlphaxorigin() != other.getAlphaxorigin()) return false;
    if (this.getAlphayorigin() != other.getAlphayorigin()) return false;
    if (this.getClipxorigin() != other.getClipxorigin()) return false;
    if (this.getClipyorigin() != other.getClipyorigin()) return false;
    if (this.getClipmask() != other.getClipmask()) return false;
    if (this.getGraphicsexposure() != other.getGraphicsexposure()) return false;
    if (this.getSubwindowmode() != other.getSubwindowmode()) return false;
    if (this.getPolyedge() != other.getPolyedge()) return false;
    if (this.getPolymode() != other.getPolymode()) return false;
    if (this.getDither() != other.getDither()) return false;
    if (this.getComponentalpha() != other.getComponentalpha()) return false;
    return true;
  }

  @java.lang.Override
  @java.lang.SuppressWarnings("all")
  public int hashCode() {
    final int PRIME = 59;
    int result = 1;
    result = result * PRIME + this.getPid();
    result = result * PRIME + this.getDrawable();
    result = result * PRIME + this.getFormat();
    result = result * PRIME + this.getValueMask();
    result = result * PRIME + this.getRepeat();
    result = result * PRIME + this.getAlphamap();
    result = result * PRIME + this.getAlphaxorigin();
    result = result * PRIME + this.getAlphayorigin();
    result = result * PRIME + this.getClipxorigin();
    result = result * PRIME + this.getClipyorigin();
    result = result * PRIME + this.getClipmask();
    result = result * PRIME + this.getGraphicsexposure();
    result = result * PRIME + this.getSubwindowmode();
    result = result * PRIME + this.getPolyedge();
    result = result * PRIME + this.getPolymode();
    result = result * PRIME + this.getDither();
    result = result * PRIME + this.getComponentalpha();
    return result;
  }

  @java.lang.Override
  @java.lang.SuppressWarnings("all")
  public java.lang.String toString() {
    return "CreatePicture(pid=" + this.getPid() + ", drawable=" + this.getDrawable() + ", format=" + this.getFormat() + ", valueMask=" + this.getValueMask() + ", repeat=" + this.getRepeat() + ", alphamap=" + this.getAlphamap() + ", alphaxorigin=" + this.getAlphaxorigin() + ", alphayorigin=" + this.getAlphayorigin() + ", clipxorigin=" + this.getClipxorigin() + ", clipyorigin=" + this.getClipyorigin() + ", clipmask=" + this.getClipmask() + ", graphicsexposure=" + this.getGraphicsexposure() + ", subwindowmode=" + this.getSubwindowmode() + ", polyedge=" + this.getPolyedge() + ", polymode=" + this.getPolymode() + ", dither=" + this.getDither() + ", componentalpha=" + this.getComponentalpha() + ")";
  }
}
