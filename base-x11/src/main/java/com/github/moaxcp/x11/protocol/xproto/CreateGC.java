package com.github.moaxcp.x11.protocol.xproto;

import com.github.moaxcp.x11.protocol.OneWayRequest;
import com.github.moaxcp.x11.protocol.X11Input;
import com.github.moaxcp.x11.protocol.X11Output;
import java.io.IOException;

public final class CreateGC implements OneWayRequest {
  public static final String PLUGIN_NAME = "xproto";
  public static final byte OPCODE = 55;
  private final int cid;
  private final int drawable;
  private final int valueMask;
  private final int function;
  private final int planeMask;
  private final int foreground;
  private final int background;
  private final int lineWidth;
  private final int lineStyle;
  private final int capStyle;
  private final int joinStyle;
  private final int fillStyle;
  private final int fillRule;
  private final int tile;
  private final int stipple;
  private final int tileStippleXOrigin;
  private final int tileStippleYOrigin;
  private final int font;
  private final int subwindowMode;
  private final int graphicsExposures;
  private final int clipXOrigin;
  private final int clipYOrigin;
  private final int clipMask;
  private final int dashOffset;
  private final int dashes;
  private final int arcMode;

  /**
   * 获取操作代码
   *
   * @return 获取到的操作代码
   */
  public byte getOpCode() {
    return OPCODE;
  }

  /**
   * 读取创建GC
   *
   * @param in in
   * @return 处理结果
   * @throws IOException 异常
   */
  public static CreateGC readCreateGC(X11Input in) throws IOException {
    CreateGC.CreateGCBuilder javaBuilder = CreateGC.builder();
    byte[] pad1 = in.readPad(1);
    short length = in.readCard16();
    int cid = in.readCard32();
    int drawable = in.readCard32();
    int valueMask = in.readCard32();
    int function = 0;
    int planeMask = 0;
    int foreground = 0;
    int background = 0;
    int lineWidth = 0;
    int lineStyle = 0;
    int capStyle = 0;
    int joinStyle = 0;
    int fillStyle = 0;
    int fillRule = 0;
    int tile = 0;
    int stipple = 0;
    int tileStippleXOrigin = 0;
    int tileStippleYOrigin = 0;
    int font = 0;
    int subwindowMode = 0;
    int graphicsExposures = 0;
    int clipXOrigin = 0;
    int clipYOrigin = 0;
    int clipMask = 0;
    int dashOffset = 0;
    int dashes = 0;
    int arcMode = 0;
    javaBuilder.cid(cid);
    javaBuilder.drawable(drawable);
    javaBuilder.valueMask(valueMask);
    if (Gc.FUNCTION.isEnabled((int) (Integer.toUnsignedLong(valueMask)))) {
      function = in.readCard32();
      javaBuilder.function(function);
    }
    if (Gc.PLANE_MASK.isEnabled((int) (Integer.toUnsignedLong(valueMask)))) {
      planeMask = in.readCard32();
      javaBuilder.planeMask(planeMask);
    }
    if (Gc.FOREGROUND.isEnabled((int) (Integer.toUnsignedLong(valueMask)))) {
      foreground = in.readCard32();
      javaBuilder.foreground(foreground);
    }
    if (Gc.BACKGROUND.isEnabled((int) (Integer.toUnsignedLong(valueMask)))) {
      background = in.readCard32();
      javaBuilder.background(background);
    }
    if (Gc.LINE_WIDTH.isEnabled((int) (Integer.toUnsignedLong(valueMask)))) {
      lineWidth = in.readCard32();
      javaBuilder.lineWidth(lineWidth);
    }
    if (Gc.LINE_STYLE.isEnabled((int) (Integer.toUnsignedLong(valueMask)))) {
      lineStyle = in.readCard32();
      javaBuilder.lineStyle(lineStyle);
    }
    if (Gc.CAP_STYLE.isEnabled((int) (Integer.toUnsignedLong(valueMask)))) {
      capStyle = in.readCard32();
      javaBuilder.capStyle(capStyle);
    }
    if (Gc.JOIN_STYLE.isEnabled((int) (Integer.toUnsignedLong(valueMask)))) {
      joinStyle = in.readCard32();
      javaBuilder.joinStyle(joinStyle);
    }
    if (Gc.FILL_STYLE.isEnabled((int) (Integer.toUnsignedLong(valueMask)))) {
      fillStyle = in.readCard32();
      javaBuilder.fillStyle(fillStyle);
    }
    if (Gc.FILL_RULE.isEnabled((int) (Integer.toUnsignedLong(valueMask)))) {
      fillRule = in.readCard32();
      javaBuilder.fillRule(fillRule);
    }
    if (Gc.TILE.isEnabled((int) (Integer.toUnsignedLong(valueMask)))) {
      tile = in.readCard32();
      javaBuilder.tile(tile);
    }
    if (Gc.STIPPLE.isEnabled((int) (Integer.toUnsignedLong(valueMask)))) {
      stipple = in.readCard32();
      javaBuilder.stipple(stipple);
    }
    if (Gc.TILE_STIPPLE_ORIGIN_X.isEnabled((int) (Integer.toUnsignedLong(valueMask)))) {
      tileStippleXOrigin = in.readInt32();
      javaBuilder.tileStippleXOrigin(tileStippleXOrigin);
    }
    if (Gc.TILE_STIPPLE_ORIGIN_Y.isEnabled((int) (Integer.toUnsignedLong(valueMask)))) {
      tileStippleYOrigin = in.readInt32();
      javaBuilder.tileStippleYOrigin(tileStippleYOrigin);
    }
    if (Gc.FONT.isEnabled((int) (Integer.toUnsignedLong(valueMask)))) {
      font = in.readCard32();
      javaBuilder.font(font);
    }
    if (Gc.SUBWINDOW_MODE.isEnabled((int) (Integer.toUnsignedLong(valueMask)))) {
      subwindowMode = in.readCard32();
      javaBuilder.subwindowMode(subwindowMode);
    }
    if (Gc.GRAPHICS_EXPOSURES.isEnabled((int) (Integer.toUnsignedLong(valueMask)))) {
      graphicsExposures = in.readCard32();
      javaBuilder.graphicsExposures(graphicsExposures);
    }
    if (Gc.CLIP_ORIGIN_X.isEnabled((int) (Integer.toUnsignedLong(valueMask)))) {
      clipXOrigin = in.readInt32();
      javaBuilder.clipXOrigin(clipXOrigin);
    }
    if (Gc.CLIP_ORIGIN_Y.isEnabled((int) (Integer.toUnsignedLong(valueMask)))) {
      clipYOrigin = in.readInt32();
      javaBuilder.clipYOrigin(clipYOrigin);
    }
    if (Gc.CLIP_MASK.isEnabled((int) (Integer.toUnsignedLong(valueMask)))) {
      clipMask = in.readCard32();
      javaBuilder.clipMask(clipMask);
    }
    if (Gc.DASH_OFFSET.isEnabled((int) (Integer.toUnsignedLong(valueMask)))) {
      dashOffset = in.readCard32();
      javaBuilder.dashOffset(dashOffset);
    }
    if (Gc.DASH_LIST.isEnabled((int) (Integer.toUnsignedLong(valueMask)))) {
      dashes = in.readCard32();
      javaBuilder.dashes(dashes);
    }
    if (Gc.ARC_MODE.isEnabled((int) (Integer.toUnsignedLong(valueMask)))) {
      arcMode = in.readCard32();
      javaBuilder.arcMode(arcMode);
    }
    in.readPadAlign(javaBuilder.getSize());
    return javaBuilder.build();
  }

  @Override
  public void write(byte majorOpcode, X11Output out) throws IOException {
    out.writeCard8((byte) (Byte.toUnsignedInt(OPCODE)));
    out.writePad(1);
    out.writeCard16((short) getLength());
    out.writeCard32(cid);
    out.writeCard32(drawable);
    out.writeCard32(valueMask);
    if (Gc.FUNCTION.isEnabled((int) (Integer.toUnsignedLong(valueMask)))) {
      out.writeCard32(function);
    }
    if (Gc.PLANE_MASK.isEnabled((int) (Integer.toUnsignedLong(valueMask)))) {
      out.writeCard32(planeMask);
    }
    if (Gc.FOREGROUND.isEnabled((int) (Integer.toUnsignedLong(valueMask)))) {
      out.writeCard32(foreground);
    }
    if (Gc.BACKGROUND.isEnabled((int) (Integer.toUnsignedLong(valueMask)))) {
      out.writeCard32(background);
    }
    if (Gc.LINE_WIDTH.isEnabled((int) (Integer.toUnsignedLong(valueMask)))) {
      out.writeCard32(lineWidth);
    }
    if (Gc.LINE_STYLE.isEnabled((int) (Integer.toUnsignedLong(valueMask)))) {
      out.writeCard32(lineStyle);
    }
    if (Gc.CAP_STYLE.isEnabled((int) (Integer.toUnsignedLong(valueMask)))) {
      out.writeCard32(capStyle);
    }
    if (Gc.JOIN_STYLE.isEnabled((int) (Integer.toUnsignedLong(valueMask)))) {
      out.writeCard32(joinStyle);
    }
    if (Gc.FILL_STYLE.isEnabled((int) (Integer.toUnsignedLong(valueMask)))) {
      out.writeCard32(fillStyle);
    }
    if (Gc.FILL_RULE.isEnabled((int) (Integer.toUnsignedLong(valueMask)))) {
      out.writeCard32(fillRule);
    }
    if (Gc.TILE.isEnabled((int) (Integer.toUnsignedLong(valueMask)))) {
      out.writeCard32(tile);
    }
    if (Gc.STIPPLE.isEnabled((int) (Integer.toUnsignedLong(valueMask)))) {
      out.writeCard32(stipple);
    }
    if (Gc.TILE_STIPPLE_ORIGIN_X.isEnabled((int) (Integer.toUnsignedLong(valueMask)))) {
      out.writeInt32(tileStippleXOrigin);
    }
    if (Gc.TILE_STIPPLE_ORIGIN_Y.isEnabled((int) (Integer.toUnsignedLong(valueMask)))) {
      out.writeInt32(tileStippleYOrigin);
    }
    if (Gc.FONT.isEnabled((int) (Integer.toUnsignedLong(valueMask)))) {
      out.writeCard32(font);
    }
    if (Gc.SUBWINDOW_MODE.isEnabled((int) (Integer.toUnsignedLong(valueMask)))) {
      out.writeCard32(subwindowMode);
    }
    if (Gc.GRAPHICS_EXPOSURES.isEnabled((int) (Integer.toUnsignedLong(valueMask)))) {
      out.writeCard32(graphicsExposures);
    }
    if (Gc.CLIP_ORIGIN_X.isEnabled((int) (Integer.toUnsignedLong(valueMask)))) {
      out.writeInt32(clipXOrigin);
    }
    if (Gc.CLIP_ORIGIN_Y.isEnabled((int) (Integer.toUnsignedLong(valueMask)))) {
      out.writeInt32(clipYOrigin);
    }
    if (Gc.CLIP_MASK.isEnabled((int) (Integer.toUnsignedLong(valueMask)))) {
      out.writeCard32(clipMask);
    }
    if (Gc.DASH_OFFSET.isEnabled((int) (Integer.toUnsignedLong(valueMask)))) {
      out.writeCard32(dashOffset);
    }
    if (Gc.DASH_LIST.isEnabled((int) (Integer.toUnsignedLong(valueMask)))) {
      out.writeCard32(dashes);
    }
    if (Gc.ARC_MODE.isEnabled((int) (Integer.toUnsignedLong(valueMask)))) {
      out.writeCard32(arcMode);
    }
    out.writePadAlign(getSize());
  }

  /**
   * 判断是否为值MaskEnabled
   *
   * @param maskEnums maskEnums
   * @return 是否满足条件
   */
  public boolean isValueMaskEnabled(Gc... maskEnums) {
    if (maskEnums == null) {
      throw new java.lang.NullPointerException("maskEnums is marked non-null but is null");
    }
    for (Gc m : maskEnums) {
      if (!m.isEnabled(valueMask)) {
        return false;
      }
    }
    return true;
  }

  @Override
  public int getSize() {
    return 16 + (Gc.FUNCTION.isEnabled((int) (Integer.toUnsignedLong(valueMask))) ? 4 : 0) + (Gc.PLANE_MASK.isEnabled((int) (Integer.toUnsignedLong(valueMask))) ? 4 : 0) + (Gc.FOREGROUND.isEnabled((int) (Integer.toUnsignedLong(valueMask))) ? 4 : 0) + (Gc.BACKGROUND.isEnabled((int) (Integer.toUnsignedLong(valueMask))) ? 4 : 0) + (Gc.LINE_WIDTH.isEnabled((int) (Integer.toUnsignedLong(valueMask))) ? 4 : 0) + (Gc.LINE_STYLE.isEnabled((int) (Integer.toUnsignedLong(valueMask))) ? 4 : 0) + (Gc.CAP_STYLE.isEnabled((int) (Integer.toUnsignedLong(valueMask))) ? 4 : 0) + (Gc.JOIN_STYLE.isEnabled((int) (Integer.toUnsignedLong(valueMask))) ? 4 : 0) + (Gc.FILL_STYLE.isEnabled((int) (Integer.toUnsignedLong(valueMask))) ? 4 : 0) + (Gc.FILL_RULE.isEnabled((int) (Integer.toUnsignedLong(valueMask))) ? 4 : 0) + (Gc.TILE.isEnabled((int) (Integer.toUnsignedLong(valueMask))) ? 4 : 0) + (Gc.STIPPLE.isEnabled((int) (Integer.toUnsignedLong(valueMask))) ? 4 : 0) + (Gc.TILE_STIPPLE_ORIGIN_X.isEnabled((int) (Integer.toUnsignedLong(valueMask))) ? 4 : 0) + (Gc.TILE_STIPPLE_ORIGIN_Y.isEnabled((int) (Integer.toUnsignedLong(valueMask))) ? 4 : 0) + (Gc.FONT.isEnabled((int) (Integer.toUnsignedLong(valueMask))) ? 4 : 0) + (Gc.SUBWINDOW_MODE.isEnabled((int) (Integer.toUnsignedLong(valueMask))) ? 4 : 0) + (Gc.GRAPHICS_EXPOSURES.isEnabled((int) (Integer.toUnsignedLong(valueMask))) ? 4 : 0) + (Gc.CLIP_ORIGIN_X.isEnabled((int) (Integer.toUnsignedLong(valueMask))) ? 4 : 0) + (Gc.CLIP_ORIGIN_Y.isEnabled((int) (Integer.toUnsignedLong(valueMask))) ? 4 : 0) + (Gc.CLIP_MASK.isEnabled((int) (Integer.toUnsignedLong(valueMask))) ? 4 : 0) + (Gc.DASH_OFFSET.isEnabled((int) (Integer.toUnsignedLong(valueMask))) ? 4 : 0) + (Gc.DASH_LIST.isEnabled((int) (Integer.toUnsignedLong(valueMask))) ? 4 : 0) + (Gc.ARC_MODE.isEnabled((int) (Integer.toUnsignedLong(valueMask))) ? 4 : 0);
  }

  /**
   * 获取Plugin名称
   *
   * @return 获取到的Plugin名称
   */
  public String getPluginName() {
    return PLUGIN_NAME;
  }


  public static class CreateGCBuilder {
    @java.lang.SuppressWarnings("all")
    private int cid;
    @java.lang.SuppressWarnings("all")
    private int drawable;
    @java.lang.SuppressWarnings("all")
    private int valueMask;
    @java.lang.SuppressWarnings("all")
    private int function;
    @java.lang.SuppressWarnings("all")
    private int planeMask;
    @java.lang.SuppressWarnings("all")
    private int foreground;
    @java.lang.SuppressWarnings("all")
    private int background;
    @java.lang.SuppressWarnings("all")
    private int lineWidth;
    @java.lang.SuppressWarnings("all")
    private int lineStyle;
    @java.lang.SuppressWarnings("all")
    private int capStyle;
    @java.lang.SuppressWarnings("all")
    private int joinStyle;
    @java.lang.SuppressWarnings("all")
    private int fillStyle;
    @java.lang.SuppressWarnings("all")
    private int fillRule;
    @java.lang.SuppressWarnings("all")
    private int tile;
    @java.lang.SuppressWarnings("all")
    private int stipple;
    @java.lang.SuppressWarnings("all")
    private int tileStippleXOrigin;
    @java.lang.SuppressWarnings("all")
    private int tileStippleYOrigin;
    @java.lang.SuppressWarnings("all")
    private int font;
    @java.lang.SuppressWarnings("all")
    private int subwindowMode;
    @java.lang.SuppressWarnings("all")
    private int graphicsExposures;
    @java.lang.SuppressWarnings("all")
    private int clipXOrigin;
    @java.lang.SuppressWarnings("all")
    private int clipYOrigin;
    @java.lang.SuppressWarnings("all")
    private int clipMask;
    @java.lang.SuppressWarnings("all")
    private int dashOffset;
    @java.lang.SuppressWarnings("all")
    private int dashes;
    @java.lang.SuppressWarnings("all")
    private int arcMode;

    /**
     * 获取值Mask
     *
     * @param valueMask 值Mask
     * @return 处理结果
     */
    private CreateGC.CreateGCBuilder valueMask(int valueMask) {
      this.valueMask = valueMask;
      return this;
    }

    /**
     * 判断是否为值MaskEnabled
     *
     * @param maskEnums maskEnums
     * @return 是否满足条件
     */
    public boolean isValueMaskEnabled(Gc... maskEnums) {
      if (maskEnums == null) {
        throw new java.lang.NullPointerException("maskEnums is marked non-null but is null");
      }
      for (Gc m : maskEnums) {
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
    private CreateGC.CreateGCBuilder valueMaskEnable(Gc... maskEnums) {
      for (Gc m : maskEnums) {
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
    private CreateGC.CreateGCBuilder valueMaskDisable(Gc... maskEnums) {
      for (Gc m : maskEnums) {
        valueMask((int) m.disableFor(valueMask));
      }
      return this;
    }

    /**
     * 获取function
     *
     * @param function function
     * @return 处理结果
     */
    public CreateGC.CreateGCBuilder function(int function) {
      this.function = function;
      valueMaskEnable(Gc.FUNCTION);
      return this;
    }

    /**
     * 获取function
     *
     * @param function function
     * @return 处理结果
     */
    public CreateGC.CreateGCBuilder function(Gx function) {
      this.function = (int) function.getValue();
      valueMaskEnable(Gc.FUNCTION);
      return this;
    }

    /**
     * 获取planeMask
     *
     * @param planeMask planeMask
     * @return 处理结果
     */
    public CreateGC.CreateGCBuilder planeMask(int planeMask) {
      this.planeMask = planeMask;
      valueMaskEnable(Gc.PLANE_MASK);
      return this;
    }

    /**
     * 获取foreground
     *
     * @param foreground foreground
     * @return 处理结果
     */
    public CreateGC.CreateGCBuilder foreground(int foreground) {
      this.foreground = foreground;
      valueMaskEnable(Gc.FOREGROUND);
      return this;
    }

    /**
     * 获取background
     *
     * @param background background
     * @return 处理结果
     */
    public CreateGC.CreateGCBuilder background(int background) {
      this.background = background;
      valueMaskEnable(Gc.BACKGROUND);
      return this;
    }

    /**
     * 获取行宽度
     *
     * @param lineWidth 行宽度
     * @return 处理结果
     */
    public CreateGC.CreateGCBuilder lineWidth(int lineWidth) {
      this.lineWidth = lineWidth;
      valueMaskEnable(Gc.LINE_WIDTH);
      return this;
    }

    /**
     * 获取行Style
     *
     * @param lineStyle 行Style
     * @return 处理结果
     */
    public CreateGC.CreateGCBuilder lineStyle(int lineStyle) {
      this.lineStyle = lineStyle;
      valueMaskEnable(Gc.LINE_STYLE);
      return this;
    }

    /**
     * 获取行Style
     *
     * @param lineStyle 行Style
     * @return 处理结果
     */
    public CreateGC.CreateGCBuilder lineStyle(LineStyle lineStyle) {
      this.lineStyle = (int) lineStyle.getValue();
      valueMaskEnable(Gc.LINE_STYLE);
      return this;
    }

    /**
     * 获取capStyle
     *
     * @param capStyle capStyle
     * @return 处理结果
     */
    public CreateGC.CreateGCBuilder capStyle(int capStyle) {
      this.capStyle = capStyle;
      valueMaskEnable(Gc.CAP_STYLE);
      return this;
    }

    /**
     * 获取capStyle
     *
     * @param capStyle capStyle
     * @return 处理结果
     */
    public CreateGC.CreateGCBuilder capStyle(CapStyle capStyle) {
      this.capStyle = (int) capStyle.getValue();
      valueMaskEnable(Gc.CAP_STYLE);
      return this;
    }

    /**
     * 拼接Style
     *
     * @param joinStyle joinStyle
     * @return 处理结果
     */
    public CreateGC.CreateGCBuilder joinStyle(int joinStyle) {
      this.joinStyle = joinStyle;
      valueMaskEnable(Gc.JOIN_STYLE);
      return this;
    }

    /**
     * 拼接Style
     *
     * @param joinStyle joinStyle
     * @return 处理结果
     */
    public CreateGC.CreateGCBuilder joinStyle(JoinStyle joinStyle) {
      this.joinStyle = (int) joinStyle.getValue();
      valueMaskEnable(Gc.JOIN_STYLE);
      return this;
    }

    /**
     * 获取fillStyle
     *
     * @param fillStyle fillStyle
     * @return 处理结果
     */
    public CreateGC.CreateGCBuilder fillStyle(int fillStyle) {
      this.fillStyle = fillStyle;
      valueMaskEnable(Gc.FILL_STYLE);
      return this;
    }

    /**
     * 获取fillStyle
     *
     * @param fillStyle fillStyle
     * @return 处理结果
     */
    public CreateGC.CreateGCBuilder fillStyle(FillStyle fillStyle) {
      this.fillStyle = (int) fillStyle.getValue();
      valueMaskEnable(Gc.FILL_STYLE);
      return this;
    }

    /**
     * 获取fill规则
     *
     * @param fillRule fill规则
     * @return 处理结果
     */
    public CreateGC.CreateGCBuilder fillRule(int fillRule) {
      this.fillRule = fillRule;
      valueMaskEnable(Gc.FILL_RULE);
      return this;
    }

    /**
     * 获取fill规则
     *
     * @param fillRule fill规则
     * @return 处理结果
     */
    public CreateGC.CreateGCBuilder fillRule(FillRule fillRule) {
      this.fillRule = (int) fillRule.getValue();
      valueMaskEnable(Gc.FILL_RULE);
      return this;
    }

    /**
     * 获取tile
     *
     * @param tile tile
     * @return 处理结果
     */
    public CreateGC.CreateGCBuilder tile(int tile) {
      this.tile = tile;
      valueMaskEnable(Gc.TILE);
      return this;
    }

    /**
     * 获取stipple
     *
     * @param stipple stipple
     * @return 处理结果
     */
    public CreateGC.CreateGCBuilder stipple(int stipple) {
      this.stipple = stipple;
      valueMaskEnable(Gc.STIPPLE);
      return this;
    }

    /**
     * 获取tileStippleX原始值
     *
     * @param tileStippleXOrigin tileStippleX原始值
     * @return 处理结果
     */
    public CreateGC.CreateGCBuilder tileStippleXOrigin(int tileStippleXOrigin) {
      this.tileStippleXOrigin = tileStippleXOrigin;
      valueMaskEnable(Gc.TILE_STIPPLE_ORIGIN_X);
      return this;
    }

    /**
     * 获取tileStippleY原始值
     *
     * @param tileStippleYOrigin tileStippleY原始值
     * @return 处理结果
     */
    public CreateGC.CreateGCBuilder tileStippleYOrigin(int tileStippleYOrigin) {
      this.tileStippleYOrigin = tileStippleYOrigin;
      valueMaskEnable(Gc.TILE_STIPPLE_ORIGIN_Y);
      return this;
    }

    /**
     * 获取字体
     *
     * @param font 字体
     * @return 处理结果
     */
    public CreateGC.CreateGCBuilder font(int font) {
      this.font = font;
      valueMaskEnable(Gc.FONT);
      return this;
    }

    /**
     * 获取subwindow模式
     *
     * @param subwindowMode subwindow模式
     * @return 处理结果
     */
    public CreateGC.CreateGCBuilder subwindowMode(int subwindowMode) {
      this.subwindowMode = subwindowMode;
      valueMaskEnable(Gc.SUBWINDOW_MODE);
      return this;
    }

    /**
     * 获取subwindow模式
     *
     * @param subwindowMode subwindow模式
     * @return 处理结果
     */
    public CreateGC.CreateGCBuilder subwindowMode(SubwindowMode subwindowMode) {
      this.subwindowMode = (int) subwindowMode.getValue();
      valueMaskEnable(Gc.SUBWINDOW_MODE);
      return this;
    }

    /**
     * 获取graphicsExposures
     *
     * @param graphicsExposures graphicsExposures
     * @return 处理结果
     */
    public CreateGC.CreateGCBuilder graphicsExposures(int graphicsExposures) {
      this.graphicsExposures = graphicsExposures;
      valueMaskEnable(Gc.GRAPHICS_EXPOSURES);
      return this;
    }

    /**
     * 获取clipX原始值
     *
     * @param clipXOrigin clipX原始值
     * @return 处理结果
     */
    public CreateGC.CreateGCBuilder clipXOrigin(int clipXOrigin) {
      this.clipXOrigin = clipXOrigin;
      valueMaskEnable(Gc.CLIP_ORIGIN_X);
      return this;
    }

    /**
     * 获取clipY原始值
     *
     * @param clipYOrigin clipY原始值
     * @return 处理结果
     */
    public CreateGC.CreateGCBuilder clipYOrigin(int clipYOrigin) {
      this.clipYOrigin = clipYOrigin;
      valueMaskEnable(Gc.CLIP_ORIGIN_Y);
      return this;
    }

    /**
     * 获取clipMask
     *
     * @param clipMask clipMask
     * @return 处理结果
     */
    public CreateGC.CreateGCBuilder clipMask(int clipMask) {
      this.clipMask = clipMask;
      valueMaskEnable(Gc.CLIP_MASK);
      return this;
    }

    /**
     * 获取dash偏移量
     *
     * @param dashOffset dash偏移量
     * @return 处理结果
     */
    public CreateGC.CreateGCBuilder dashOffset(int dashOffset) {
      this.dashOffset = dashOffset;
      valueMaskEnable(Gc.DASH_OFFSET);
      return this;
    }

    /**
     * 获取dashes
     *
     * @param dashes dashes
     * @return 处理结果
     */
    public CreateGC.CreateGCBuilder dashes(int dashes) {
      this.dashes = dashes;
      valueMaskEnable(Gc.DASH_LIST);
      return this;
    }

    /**
     * 获取arc模式
     *
     * @param arcMode arc模式
     * @return 处理结果
     */
    public CreateGC.CreateGCBuilder arcMode(int arcMode) {
      this.arcMode = arcMode;
      valueMaskEnable(Gc.ARC_MODE);
      return this;
    }

    /**
     * 获取arc模式
     *
     * @param arcMode arc模式
     * @return 处理结果
     */
    public CreateGC.CreateGCBuilder arcMode(ArcMode arcMode) {
      this.arcMode = (int) arcMode.getValue();
      valueMaskEnable(Gc.ARC_MODE);
      return this;
    }

    /**
     * 获取大小
     *
     * @return 获取到的大小
     */
    public int getSize() {
      return 16 + (Gc.FUNCTION.isEnabled((int) (Integer.toUnsignedLong(valueMask))) ? 4 : 0) + (Gc.PLANE_MASK.isEnabled((int) (Integer.toUnsignedLong(valueMask))) ? 4 : 0) + (Gc.FOREGROUND.isEnabled((int) (Integer.toUnsignedLong(valueMask))) ? 4 : 0) + (Gc.BACKGROUND.isEnabled((int) (Integer.toUnsignedLong(valueMask))) ? 4 : 0) + (Gc.LINE_WIDTH.isEnabled((int) (Integer.toUnsignedLong(valueMask))) ? 4 : 0) + (Gc.LINE_STYLE.isEnabled((int) (Integer.toUnsignedLong(valueMask))) ? 4 : 0) + (Gc.CAP_STYLE.isEnabled((int) (Integer.toUnsignedLong(valueMask))) ? 4 : 0) + (Gc.JOIN_STYLE.isEnabled((int) (Integer.toUnsignedLong(valueMask))) ? 4 : 0) + (Gc.FILL_STYLE.isEnabled((int) (Integer.toUnsignedLong(valueMask))) ? 4 : 0) + (Gc.FILL_RULE.isEnabled((int) (Integer.toUnsignedLong(valueMask))) ? 4 : 0) + (Gc.TILE.isEnabled((int) (Integer.toUnsignedLong(valueMask))) ? 4 : 0) + (Gc.STIPPLE.isEnabled((int) (Integer.toUnsignedLong(valueMask))) ? 4 : 0) + (Gc.TILE_STIPPLE_ORIGIN_X.isEnabled((int) (Integer.toUnsignedLong(valueMask))) ? 4 : 0) + (Gc.TILE_STIPPLE_ORIGIN_Y.isEnabled((int) (Integer.toUnsignedLong(valueMask))) ? 4 : 0) + (Gc.FONT.isEnabled((int) (Integer.toUnsignedLong(valueMask))) ? 4 : 0) + (Gc.SUBWINDOW_MODE.isEnabled((int) (Integer.toUnsignedLong(valueMask))) ? 4 : 0) + (Gc.GRAPHICS_EXPOSURES.isEnabled((int) (Integer.toUnsignedLong(valueMask))) ? 4 : 0) + (Gc.CLIP_ORIGIN_X.isEnabled((int) (Integer.toUnsignedLong(valueMask))) ? 4 : 0) + (Gc.CLIP_ORIGIN_Y.isEnabled((int) (Integer.toUnsignedLong(valueMask))) ? 4 : 0) + (Gc.CLIP_MASK.isEnabled((int) (Integer.toUnsignedLong(valueMask))) ? 4 : 0) + (Gc.DASH_OFFSET.isEnabled((int) (Integer.toUnsignedLong(valueMask))) ? 4 : 0) + (Gc.DASH_LIST.isEnabled((int) (Integer.toUnsignedLong(valueMask))) ? 4 : 0) + (Gc.ARC_MODE.isEnabled((int) (Integer.toUnsignedLong(valueMask))) ? 4 : 0);
    }

    /**
     * 构造CreateGCBuilder实例
     */
    @java.lang.SuppressWarnings("all")
    CreateGCBuilder() {
    }

    /**
     *
     * @param cid 参数
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public CreateGC.CreateGCBuilder cid(final int cid) {
      this.cid = cid;
      return this;
    }

    /**
     *
     * @param drawable 参数
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public CreateGC.CreateGCBuilder drawable(final int drawable) {
      this.drawable = drawable;
      return this;
    }

    /**
     * 构建
     *
     * @return 处理结果
     */
    @java.lang.SuppressWarnings("all")
    public CreateGC build() {
      return new CreateGC(this.cid, this.drawable, this.valueMask, this.function, this.planeMask, this.foreground, this.background, this.lineWidth, this.lineStyle, this.capStyle, this.joinStyle, this.fillStyle, this.fillRule, this.tile, this.stipple, this.tileStippleXOrigin, this.tileStippleYOrigin, this.font, this.subwindowMode, this.graphicsExposures, this.clipXOrigin, this.clipYOrigin, this.clipMask, this.dashOffset, this.dashes, this.arcMode);
    }

    @java.lang.Override
    @java.lang.SuppressWarnings("all")
    public java.lang.String toString() {
      return "CreateGC.CreateGCBuilder(cid=" + this.cid + ", drawable=" + this.drawable + ", valueMask=" + this.valueMask + ", function=" + this.function + ", planeMask=" + this.planeMask + ", foreground=" + this.foreground + ", background=" + this.background + ", lineWidth=" + this.lineWidth + ", lineStyle=" + this.lineStyle + ", capStyle=" + this.capStyle + ", joinStyle=" + this.joinStyle + ", fillStyle=" + this.fillStyle + ", fillRule=" + this.fillRule + ", tile=" + this.tile + ", stipple=" + this.stipple + ", tileStippleXOrigin=" + this.tileStippleXOrigin + ", tileStippleYOrigin=" + this.tileStippleYOrigin + ", font=" + this.font + ", subwindowMode=" + this.subwindowMode + ", graphicsExposures=" + this.graphicsExposures + ", clipXOrigin=" + this.clipXOrigin + ", clipYOrigin=" + this.clipYOrigin + ", clipMask=" + this.clipMask + ", dashOffset=" + this.dashOffset + ", dashes=" + this.dashes + ", arcMode=" + this.arcMode + ")";
    }
  }

  /**
   * 构造CreateGC实例
   *
   * @param cid cid
   * @param drawable drawable
   * @param valueMask 值Mask
   * @param function function
   * @param planeMask planeMask
   * @param foreground foreground
   * @param background background
   * @param lineWidth 行宽度
   * @param lineStyle 行Style
   * @param capStyle capStyle
   * @param joinStyle joinStyle
   * @param fillStyle fillStyle
   * @param fillRule fill规则
   * @param tile tile
   * @param stipple stipple
   * @param tileStippleXOrigin tileStippleX原始值
   * @param tileStippleYOrigin tileStippleY原始值
   * @param font 字体
   * @param subwindowMode subwindow模式
   * @param graphicsExposures graphicsExposures
   * @param clipXOrigin clipX原始值
   * @param clipYOrigin clipY原始值
   * @param clipMask clipMask
   * @param dashOffset dash偏移量
   * @param dashes dashes
   * @param arcMode arc模式
   */
  @java.lang.SuppressWarnings("all")
  CreateGC(final int cid, final int drawable, final int valueMask, final int function, final int planeMask, final int foreground, final int background, final int lineWidth, final int lineStyle, final int capStyle, final int joinStyle, final int fillStyle, final int fillRule, final int tile, final int stipple, final int tileStippleXOrigin, final int tileStippleYOrigin, final int font, final int subwindowMode, final int graphicsExposures, final int clipXOrigin, final int clipYOrigin, final int clipMask, final int dashOffset, final int dashes, final int arcMode) {
    this.cid = cid;
    this.drawable = drawable;
    this.valueMask = valueMask;
    this.function = function;
    this.planeMask = planeMask;
    this.foreground = foreground;
    this.background = background;
    this.lineWidth = lineWidth;
    this.lineStyle = lineStyle;
    this.capStyle = capStyle;
    this.joinStyle = joinStyle;
    this.fillStyle = fillStyle;
    this.fillRule = fillRule;
    this.tile = tile;
    this.stipple = stipple;
    this.tileStippleXOrigin = tileStippleXOrigin;
    this.tileStippleYOrigin = tileStippleYOrigin;
    this.font = font;
    this.subwindowMode = subwindowMode;
    this.graphicsExposures = graphicsExposures;
    this.clipXOrigin = clipXOrigin;
    this.clipYOrigin = clipYOrigin;
    this.clipMask = clipMask;
    this.dashOffset = dashOffset;
    this.dashes = dashes;
    this.arcMode = arcMode;
  }

  /**
   * 获取构建器
   *
   * @return 处理结果
   */
  @java.lang.SuppressWarnings("all")
  public static CreateGC.CreateGCBuilder builder() {
    return new CreateGC.CreateGCBuilder();
  }

  /**
   * 获取Cid
   *
   * @return 获取到的Cid
   */
  @java.lang.SuppressWarnings("all")
  public int getCid() {
    return this.cid;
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
   * 获取值Mask
   *
   * @return 获取到的值Mask
   */
  @java.lang.SuppressWarnings("all")
  public int getValueMask() {
    return this.valueMask;
  }

  /**
   * 获取Function
   *
   * @return 获取到的Function
   */
  @java.lang.SuppressWarnings("all")
  public int getFunction() {
    return this.function;
  }

  /**
   * 获取PlaneMask
   *
   * @return 获取到的PlaneMask
   */
  @java.lang.SuppressWarnings("all")
  public int getPlaneMask() {
    return this.planeMask;
  }

  /**
   * 获取Foreground
   *
   * @return 获取到的Foreground
   */
  @java.lang.SuppressWarnings("all")
  public int getForeground() {
    return this.foreground;
  }

  /**
   * 获取Background
   *
   * @return 获取到的Background
   */
  @java.lang.SuppressWarnings("all")
  public int getBackground() {
    return this.background;
  }

  /**
   * 获取行宽度
   *
   * @return 获取到的行宽度
   */
  @java.lang.SuppressWarnings("all")
  public int getLineWidth() {
    return this.lineWidth;
  }

  /**
   * 获取行Style
   *
   * @return 获取到的行Style
   */
  @java.lang.SuppressWarnings("all")
  public int getLineStyle() {
    return this.lineStyle;
  }

  /**
   * 获取CapStyle
   *
   * @return 获取到的CapStyle
   */
  @java.lang.SuppressWarnings("all")
  public int getCapStyle() {
    return this.capStyle;
  }

  /**
   * 获取JoinStyle
   *
   * @return 获取到的JoinStyle
   */
  @java.lang.SuppressWarnings("all")
  public int getJoinStyle() {
    return this.joinStyle;
  }

  /**
   * 获取FillStyle
   *
   * @return 获取到的FillStyle
   */
  @java.lang.SuppressWarnings("all")
  public int getFillStyle() {
    return this.fillStyle;
  }

  /**
   * 获取Fill规则
   *
   * @return 获取到的Fill规则
   */
  @java.lang.SuppressWarnings("all")
  public int getFillRule() {
    return this.fillRule;
  }

  /**
   * 获取Tile
   *
   * @return 获取到的Tile
   */
  @java.lang.SuppressWarnings("all")
  public int getTile() {
    return this.tile;
  }

  /**
   * 获取Stipple
   *
   * @return 获取到的Stipple
   */
  @java.lang.SuppressWarnings("all")
  public int getStipple() {
    return this.stipple;
  }

  /**
   * 获取TileStippleX原始值
   *
   * @return 获取到的TileStippleX原始值
   */
  @java.lang.SuppressWarnings("all")
  public int getTileStippleXOrigin() {
    return this.tileStippleXOrigin;
  }

  /**
   * 获取TileStippleY原始值
   *
   * @return 获取到的TileStippleY原始值
   */
  @java.lang.SuppressWarnings("all")
  public int getTileStippleYOrigin() {
    return this.tileStippleYOrigin;
  }

  /**
   * 获取字体
   *
   * @return 获取到的字体
   */
  @java.lang.SuppressWarnings("all")
  public int getFont() {
    return this.font;
  }

  /**
   * 获取Subwindow模式
   *
   * @return 获取到的Subwindow模式
   */
  @java.lang.SuppressWarnings("all")
  public int getSubwindowMode() {
    return this.subwindowMode;
  }

  /**
   * 获取GraphicsExposures
   *
   * @return 获取到的GraphicsExposures
   */
  @java.lang.SuppressWarnings("all")
  public int getGraphicsExposures() {
    return this.graphicsExposures;
  }

  /**
   * 获取ClipX原始值
   *
   * @return 获取到的ClipX原始值
   */
  @java.lang.SuppressWarnings("all")
  public int getClipXOrigin() {
    return this.clipXOrigin;
  }

  /**
   * 获取ClipY原始值
   *
   * @return 获取到的ClipY原始值
   */
  @java.lang.SuppressWarnings("all")
  public int getClipYOrigin() {
    return this.clipYOrigin;
  }

  /**
   * 获取ClipMask
   *
   * @return 获取到的ClipMask
   */
  @java.lang.SuppressWarnings("all")
  public int getClipMask() {
    return this.clipMask;
  }

  /**
   * 获取Dash偏移量
   *
   * @return 获取到的Dash偏移量
   */
  @java.lang.SuppressWarnings("all")
  public int getDashOffset() {
    return this.dashOffset;
  }

  /**
   * 获取Dashes
   *
   * @return 获取到的Dashes
   */
  @java.lang.SuppressWarnings("all")
  public int getDashes() {
    return this.dashes;
  }

  /**
   * 获取Arc模式
   *
   * @return 获取到的Arc模式
   */
  @java.lang.SuppressWarnings("all")
  public int getArcMode() {
    return this.arcMode;
  }

  @java.lang.Override
  @java.lang.SuppressWarnings("all")
  public boolean equals(final java.lang.Object o) {
    if (o == this) return true;
    if (!(o instanceof CreateGC)) return false;
    final CreateGC other = (CreateGC) o;
    if (this.getCid() != other.getCid()) return false;
    if (this.getDrawable() != other.getDrawable()) return false;
    if (this.getValueMask() != other.getValueMask()) return false;
    if (this.getFunction() != other.getFunction()) return false;
    if (this.getPlaneMask() != other.getPlaneMask()) return false;
    if (this.getForeground() != other.getForeground()) return false;
    if (this.getBackground() != other.getBackground()) return false;
    if (this.getLineWidth() != other.getLineWidth()) return false;
    if (this.getLineStyle() != other.getLineStyle()) return false;
    if (this.getCapStyle() != other.getCapStyle()) return false;
    if (this.getJoinStyle() != other.getJoinStyle()) return false;
    if (this.getFillStyle() != other.getFillStyle()) return false;
    if (this.getFillRule() != other.getFillRule()) return false;
    if (this.getTile() != other.getTile()) return false;
    if (this.getStipple() != other.getStipple()) return false;
    if (this.getTileStippleXOrigin() != other.getTileStippleXOrigin()) return false;
    if (this.getTileStippleYOrigin() != other.getTileStippleYOrigin()) return false;
    if (this.getFont() != other.getFont()) return false;
    if (this.getSubwindowMode() != other.getSubwindowMode()) return false;
    if (this.getGraphicsExposures() != other.getGraphicsExposures()) return false;
    if (this.getClipXOrigin() != other.getClipXOrigin()) return false;
    if (this.getClipYOrigin() != other.getClipYOrigin()) return false;
    if (this.getClipMask() != other.getClipMask()) return false;
    if (this.getDashOffset() != other.getDashOffset()) return false;
    if (this.getDashes() != other.getDashes()) return false;
    if (this.getArcMode() != other.getArcMode()) return false;
    return true;
  }

  @java.lang.Override
  @java.lang.SuppressWarnings("all")
  public int hashCode() {
    final int PRIME = 59;
    int result = 1;
    result = result * PRIME + this.getCid();
    result = result * PRIME + this.getDrawable();
    result = result * PRIME + this.getValueMask();
    result = result * PRIME + this.getFunction();
    result = result * PRIME + this.getPlaneMask();
    result = result * PRIME + this.getForeground();
    result = result * PRIME + this.getBackground();
    result = result * PRIME + this.getLineWidth();
    result = result * PRIME + this.getLineStyle();
    result = result * PRIME + this.getCapStyle();
    result = result * PRIME + this.getJoinStyle();
    result = result * PRIME + this.getFillStyle();
    result = result * PRIME + this.getFillRule();
    result = result * PRIME + this.getTile();
    result = result * PRIME + this.getStipple();
    result = result * PRIME + this.getTileStippleXOrigin();
    result = result * PRIME + this.getTileStippleYOrigin();
    result = result * PRIME + this.getFont();
    result = result * PRIME + this.getSubwindowMode();
    result = result * PRIME + this.getGraphicsExposures();
    result = result * PRIME + this.getClipXOrigin();
    result = result * PRIME + this.getClipYOrigin();
    result = result * PRIME + this.getClipMask();
    result = result * PRIME + this.getDashOffset();
    result = result * PRIME + this.getDashes();
    result = result * PRIME + this.getArcMode();
    return result;
  }

  @java.lang.Override
  @java.lang.SuppressWarnings("all")
  public java.lang.String toString() {
    return "CreateGC(cid=" + this.getCid() + ", drawable=" + this.getDrawable() + ", valueMask=" + this.getValueMask() + ", function=" + this.getFunction() + ", planeMask=" + this.getPlaneMask() + ", foreground=" + this.getForeground() + ", background=" + this.getBackground() + ", lineWidth=" + this.getLineWidth() + ", lineStyle=" + this.getLineStyle() + ", capStyle=" + this.getCapStyle() + ", joinStyle=" + this.getJoinStyle() + ", fillStyle=" + this.getFillStyle() + ", fillRule=" + this.getFillRule() + ", tile=" + this.getTile() + ", stipple=" + this.getStipple() + ", tileStippleXOrigin=" + this.getTileStippleXOrigin() + ", tileStippleYOrigin=" + this.getTileStippleYOrigin() + ", font=" + this.getFont() + ", subwindowMode=" + this.getSubwindowMode() + ", graphicsExposures=" + this.getGraphicsExposures() + ", clipXOrigin=" + this.getClipXOrigin() + ", clipYOrigin=" + this.getClipYOrigin() + ", clipMask=" + this.getClipMask() + ", dashOffset=" + this.getDashOffset() + ", dashes=" + this.getDashes() + ", arcMode=" + this.getArcMode() + ")";
  }
}
