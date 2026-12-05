package com.github.moaxcp.x11.protocol.xproto;

import com.github.moaxcp.x11.protocol.OneWayRequest;
import com.github.moaxcp.x11.protocol.X11Input;
import com.github.moaxcp.x11.protocol.X11Output;
import java.io.IOException;

public final class CreateWindow implements OneWayRequest {
  public static final String PLUGIN_NAME = "xproto";
  public static final byte OPCODE = 1;
  private final byte depth;
  private final int wid;
  private final int parent;
  private final short x;
  private final short y;
  private final short width;
  private final short height;
  private final short borderWidth;
  private final short clazz;
  private final int visual;
  private final int valueMask;
  private final int backgroundPixmap;
  private final int backgroundPixel;
  private final int borderPixmap;
  private final int borderPixel;
  private final int bitGravity;
  private final int winGravity;
  private final int backingStore;
  private final int backingPlanes;
  private final int backingPixel;
  private final int overrideRedirect;
  private final int saveUnder;
  private final int eventMask;
  private final int doNotPropogateMask;
  private final int colormap;
  private final int cursor;

  /**
   * 获取操作代码
   *
   * @return 获取到的操作代码
   */
  public byte getOpCode() {
    return OPCODE;
  }

  /**
   * 读取创建窗口
   *
   * @param in in
   * @return 处理结果
   * @throws IOException 异常
   */
  public static CreateWindow readCreateWindow(X11Input in) throws IOException {
    CreateWindow.CreateWindowBuilder javaBuilder = CreateWindow.builder();
    byte depth = in.readCard8();
    short length = in.readCard16();
    int wid = in.readCard32();
    int parent = in.readCard32();
    short x = in.readInt16();
    short y = in.readInt16();
    short width = in.readCard16();
    short height = in.readCard16();
    short borderWidth = in.readCard16();
    short clazz = in.readCard16();
    int visual = in.readCard32();
    int valueMask = in.readCard32();
    int backgroundPixmap = 0;
    int backgroundPixel = 0;
    int borderPixmap = 0;
    int borderPixel = 0;
    int bitGravity = 0;
    int winGravity = 0;
    int backingStore = 0;
    int backingPlanes = 0;
    int backingPixel = 0;
    int overrideRedirect = 0;
    int saveUnder = 0;
    int eventMask = 0;
    int doNotPropogateMask = 0;
    int colormap = 0;
    int cursor = 0;
    javaBuilder.depth(depth);
    javaBuilder.wid(wid);
    javaBuilder.parent(parent);
    javaBuilder.x(x);
    javaBuilder.y(y);
    javaBuilder.width(width);
    javaBuilder.height(height);
    javaBuilder.borderWidth(borderWidth);
    javaBuilder.clazz(clazz);
    javaBuilder.visual(visual);
    javaBuilder.valueMask(valueMask);
    if (Cw.BACK_PIXMAP.isEnabled((int) (Integer.toUnsignedLong(valueMask)))) {
      backgroundPixmap = in.readCard32();
      javaBuilder.backgroundPixmap(backgroundPixmap);
    }
    if (Cw.BACK_PIXEL.isEnabled((int) (Integer.toUnsignedLong(valueMask)))) {
      backgroundPixel = in.readCard32();
      javaBuilder.backgroundPixel(backgroundPixel);
    }
    if (Cw.BORDER_PIXMAP.isEnabled((int) (Integer.toUnsignedLong(valueMask)))) {
      borderPixmap = in.readCard32();
      javaBuilder.borderPixmap(borderPixmap);
    }
    if (Cw.BORDER_PIXEL.isEnabled((int) (Integer.toUnsignedLong(valueMask)))) {
      borderPixel = in.readCard32();
      javaBuilder.borderPixel(borderPixel);
    }
    if (Cw.BIT_GRAVITY.isEnabled((int) (Integer.toUnsignedLong(valueMask)))) {
      bitGravity = in.readCard32();
      javaBuilder.bitGravity(bitGravity);
    }
    if (Cw.WIN_GRAVITY.isEnabled((int) (Integer.toUnsignedLong(valueMask)))) {
      winGravity = in.readCard32();
      javaBuilder.winGravity(winGravity);
    }
    if (Cw.BACKING_STORE.isEnabled((int) (Integer.toUnsignedLong(valueMask)))) {
      backingStore = in.readCard32();
      javaBuilder.backingStore(backingStore);
    }
    if (Cw.BACKING_PLANES.isEnabled((int) (Integer.toUnsignedLong(valueMask)))) {
      backingPlanes = in.readCard32();
      javaBuilder.backingPlanes(backingPlanes);
    }
    if (Cw.BACKING_PIXEL.isEnabled((int) (Integer.toUnsignedLong(valueMask)))) {
      backingPixel = in.readCard32();
      javaBuilder.backingPixel(backingPixel);
    }
    if (Cw.OVERRIDE_REDIRECT.isEnabled((int) (Integer.toUnsignedLong(valueMask)))) {
      overrideRedirect = in.readCard32();
      javaBuilder.overrideRedirect(overrideRedirect);
    }
    if (Cw.SAVE_UNDER.isEnabled((int) (Integer.toUnsignedLong(valueMask)))) {
      saveUnder = in.readCard32();
      javaBuilder.saveUnder(saveUnder);
    }
    if (Cw.EVENT_MASK.isEnabled((int) (Integer.toUnsignedLong(valueMask)))) {
      eventMask = in.readCard32();
      javaBuilder.eventMask(eventMask);
    }
    if (Cw.DONT_PROPAGATE.isEnabled((int) (Integer.toUnsignedLong(valueMask)))) {
      doNotPropogateMask = in.readCard32();
      javaBuilder.doNotPropogateMask(doNotPropogateMask);
    }
    if (Cw.COLORMAP.isEnabled((int) (Integer.toUnsignedLong(valueMask)))) {
      colormap = in.readCard32();
      javaBuilder.colormap(colormap);
    }
    if (Cw.CURSOR.isEnabled((int) (Integer.toUnsignedLong(valueMask)))) {
      cursor = in.readCard32();
      javaBuilder.cursor(cursor);
    }
    in.readPadAlign(javaBuilder.getSize());
    return javaBuilder.build();
  }

  @Override
  public void write(byte majorOpcode, X11Output out) throws IOException {
    out.writeCard8((byte) (Byte.toUnsignedInt(OPCODE)));
    out.writeCard8(depth);
    out.writeCard16((short) getLength());
    out.writeCard32(wid);
    out.writeCard32(parent);
    out.writeInt16(x);
    out.writeInt16(y);
    out.writeCard16(width);
    out.writeCard16(height);
    out.writeCard16(borderWidth);
    out.writeCard16(clazz);
    out.writeCard32(visual);
    out.writeCard32(valueMask);
    if (Cw.BACK_PIXMAP.isEnabled((int) (Integer.toUnsignedLong(valueMask)))) {
      out.writeCard32(backgroundPixmap);
    }
    if (Cw.BACK_PIXEL.isEnabled((int) (Integer.toUnsignedLong(valueMask)))) {
      out.writeCard32(backgroundPixel);
    }
    if (Cw.BORDER_PIXMAP.isEnabled((int) (Integer.toUnsignedLong(valueMask)))) {
      out.writeCard32(borderPixmap);
    }
    if (Cw.BORDER_PIXEL.isEnabled((int) (Integer.toUnsignedLong(valueMask)))) {
      out.writeCard32(borderPixel);
    }
    if (Cw.BIT_GRAVITY.isEnabled((int) (Integer.toUnsignedLong(valueMask)))) {
      out.writeCard32(bitGravity);
    }
    if (Cw.WIN_GRAVITY.isEnabled((int) (Integer.toUnsignedLong(valueMask)))) {
      out.writeCard32(winGravity);
    }
    if (Cw.BACKING_STORE.isEnabled((int) (Integer.toUnsignedLong(valueMask)))) {
      out.writeCard32(backingStore);
    }
    if (Cw.BACKING_PLANES.isEnabled((int) (Integer.toUnsignedLong(valueMask)))) {
      out.writeCard32(backingPlanes);
    }
    if (Cw.BACKING_PIXEL.isEnabled((int) (Integer.toUnsignedLong(valueMask)))) {
      out.writeCard32(backingPixel);
    }
    if (Cw.OVERRIDE_REDIRECT.isEnabled((int) (Integer.toUnsignedLong(valueMask)))) {
      out.writeCard32(overrideRedirect);
    }
    if (Cw.SAVE_UNDER.isEnabled((int) (Integer.toUnsignedLong(valueMask)))) {
      out.writeCard32(saveUnder);
    }
    if (Cw.EVENT_MASK.isEnabled((int) (Integer.toUnsignedLong(valueMask)))) {
      out.writeCard32(eventMask);
    }
    if (Cw.DONT_PROPAGATE.isEnabled((int) (Integer.toUnsignedLong(valueMask)))) {
      out.writeCard32(doNotPropogateMask);
    }
    if (Cw.COLORMAP.isEnabled((int) (Integer.toUnsignedLong(valueMask)))) {
      out.writeCard32(colormap);
    }
    if (Cw.CURSOR.isEnabled((int) (Integer.toUnsignedLong(valueMask)))) {
      out.writeCard32(cursor);
    }
    out.writePadAlign(getSize());
  }

  /**
   * 判断是否为值MaskEnabled
   *
   * @param maskEnums maskEnums
   * @return 是否满足条件
   */
  public boolean isValueMaskEnabled(Cw... maskEnums) {
    if (maskEnums == null) {
      throw new java.lang.NullPointerException("maskEnums is marked non-null but is null");
    }
    for (Cw m : maskEnums) {
      if (!m.isEnabled(valueMask)) {
        return false;
      }
    }
    return true;
  }

  /**
   * 判断是否为事件MaskEnabled
   *
   * @param maskEnums maskEnums
   * @return 是否满足条件
   */
  public boolean isEventMaskEnabled(EventMask... maskEnums) {
    if (maskEnums == null) {
      throw new java.lang.NullPointerException("maskEnums is marked non-null but is null");
    }
    for (EventMask m : maskEnums) {
      if (!m.isEnabled(eventMask)) {
        return false;
      }
    }
    return true;
  }

  /**
   * 判断是否为DoNotPropogateMaskEnabled
   *
   * @param maskEnums maskEnums
   * @return 是否满足条件
   */
  public boolean isDoNotPropogateMaskEnabled(EventMask... maskEnums) {
    if (maskEnums == null) {
      throw new java.lang.NullPointerException("maskEnums is marked non-null but is null");
    }
    for (EventMask m : maskEnums) {
      if (!m.isEnabled(doNotPropogateMask)) {
        return false;
      }
    }
    return true;
  }

  @Override
  public int getSize() {
    return 32 + (Cw.BACK_PIXMAP.isEnabled((int) (Integer.toUnsignedLong(valueMask))) ? 4 : 0) + (Cw.BACK_PIXEL.isEnabled((int) (Integer.toUnsignedLong(valueMask))) ? 4 : 0) + (Cw.BORDER_PIXMAP.isEnabled((int) (Integer.toUnsignedLong(valueMask))) ? 4 : 0) + (Cw.BORDER_PIXEL.isEnabled((int) (Integer.toUnsignedLong(valueMask))) ? 4 : 0) + (Cw.BIT_GRAVITY.isEnabled((int) (Integer.toUnsignedLong(valueMask))) ? 4 : 0) + (Cw.WIN_GRAVITY.isEnabled((int) (Integer.toUnsignedLong(valueMask))) ? 4 : 0) + (Cw.BACKING_STORE.isEnabled((int) (Integer.toUnsignedLong(valueMask))) ? 4 : 0) + (Cw.BACKING_PLANES.isEnabled((int) (Integer.toUnsignedLong(valueMask))) ? 4 : 0) + (Cw.BACKING_PIXEL.isEnabled((int) (Integer.toUnsignedLong(valueMask))) ? 4 : 0) + (Cw.OVERRIDE_REDIRECT.isEnabled((int) (Integer.toUnsignedLong(valueMask))) ? 4 : 0) + (Cw.SAVE_UNDER.isEnabled((int) (Integer.toUnsignedLong(valueMask))) ? 4 : 0) + (Cw.EVENT_MASK.isEnabled((int) (Integer.toUnsignedLong(valueMask))) ? 4 : 0) + (Cw.DONT_PROPAGATE.isEnabled((int) (Integer.toUnsignedLong(valueMask))) ? 4 : 0) + (Cw.COLORMAP.isEnabled((int) (Integer.toUnsignedLong(valueMask))) ? 4 : 0) + (Cw.CURSOR.isEnabled((int) (Integer.toUnsignedLong(valueMask))) ? 4 : 0);
  }

  /**
   * 获取Plugin名称
   *
   * @return 获取到的Plugin名称
   */
  public String getPluginName() {
    return PLUGIN_NAME;
  }


  public static class CreateWindowBuilder {
    @java.lang.SuppressWarnings("all")
    private byte depth;
    @java.lang.SuppressWarnings("all")
    private int wid;
    @java.lang.SuppressWarnings("all")
    private int parent;
    @java.lang.SuppressWarnings("all")
    private short x;
    @java.lang.SuppressWarnings("all")
    private short y;
    @java.lang.SuppressWarnings("all")
    private short width;
    @java.lang.SuppressWarnings("all")
    private short height;
    @java.lang.SuppressWarnings("all")
    private short borderWidth;
    @java.lang.SuppressWarnings("all")
    private short clazz;
    @java.lang.SuppressWarnings("all")
    private int visual;
    @java.lang.SuppressWarnings("all")
    private int valueMask;
    @java.lang.SuppressWarnings("all")
    private int backgroundPixmap;
    @java.lang.SuppressWarnings("all")
    private int backgroundPixel;
    @java.lang.SuppressWarnings("all")
    private int borderPixmap;
    @java.lang.SuppressWarnings("all")
    private int borderPixel;
    @java.lang.SuppressWarnings("all")
    private int bitGravity;
    @java.lang.SuppressWarnings("all")
    private int winGravity;
    @java.lang.SuppressWarnings("all")
    private int backingStore;
    @java.lang.SuppressWarnings("all")
    private int backingPlanes;
    @java.lang.SuppressWarnings("all")
    private int backingPixel;
    @java.lang.SuppressWarnings("all")
    private int overrideRedirect;
    @java.lang.SuppressWarnings("all")
    private int saveUnder;
    @java.lang.SuppressWarnings("all")
    private int eventMask;
    @java.lang.SuppressWarnings("all")
    private int doNotPropogateMask;
    @java.lang.SuppressWarnings("all")
    private int colormap;
    @java.lang.SuppressWarnings("all")
    private int cursor;

    /**
     * 获取clazz
     *
     * @param clazz clazz
     * @return 处理结果
     */
    public CreateWindow.CreateWindowBuilder clazz(WindowClass clazz) {
      this.clazz = (short) clazz.getValue();
      return this;
    }

    /**
     * 获取clazz
     *
     * @param clazz clazz
     * @return 处理结果
     */
    public CreateWindow.CreateWindowBuilder clazz(short clazz) {
      this.clazz = clazz;
      return this;
    }

    /**
     * 获取值Mask
     *
     * @param valueMask 值Mask
     * @return 处理结果
     */
    private CreateWindow.CreateWindowBuilder valueMask(int valueMask) {
      this.valueMask = valueMask;
      return this;
    }

    /**
     * 判断是否为值MaskEnabled
     *
     * @param maskEnums maskEnums
     * @return 是否满足条件
     */
    public boolean isValueMaskEnabled(Cw... maskEnums) {
      if (maskEnums == null) {
        throw new java.lang.NullPointerException("maskEnums is marked non-null but is null");
      }
      for (Cw m : maskEnums) {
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
    private CreateWindow.CreateWindowBuilder valueMaskEnable(Cw... maskEnums) {
      for (Cw m : maskEnums) {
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
    private CreateWindow.CreateWindowBuilder valueMaskDisable(Cw... maskEnums) {
      for (Cw m : maskEnums) {
        valueMask((int) m.disableFor(valueMask));
      }
      return this;
    }

    /**
     * 获取backgroundPixmap
     *
     * @param backgroundPixmap backgroundPixmap
     * @return 处理结果
     */
    public CreateWindow.CreateWindowBuilder backgroundPixmap(int backgroundPixmap) {
      this.backgroundPixmap = backgroundPixmap;
      valueMaskEnable(Cw.BACK_PIXMAP);
      return this;
    }

    /**
     * 获取backgroundPixel
     *
     * @param backgroundPixel backgroundPixel
     * @return 处理结果
     */
    public CreateWindow.CreateWindowBuilder backgroundPixel(int backgroundPixel) {
      this.backgroundPixel = backgroundPixel;
      valueMaskEnable(Cw.BACK_PIXEL);
      return this;
    }

    /**
     * 获取borderPixmap
     *
     * @param borderPixmap borderPixmap
     * @return 处理结果
     */
    public CreateWindow.CreateWindowBuilder borderPixmap(int borderPixmap) {
      this.borderPixmap = borderPixmap;
      valueMaskEnable(Cw.BORDER_PIXMAP);
      return this;
    }

    /**
     * 获取borderPixel
     *
     * @param borderPixel borderPixel
     * @return 处理结果
     */
    public CreateWindow.CreateWindowBuilder borderPixel(int borderPixel) {
      this.borderPixel = borderPixel;
      valueMaskEnable(Cw.BORDER_PIXEL);
      return this;
    }

    /**
     * 获取bitGravity
     *
     * @param bitGravity bitGravity
     * @return 处理结果
     */
    public CreateWindow.CreateWindowBuilder bitGravity(int bitGravity) {
      this.bitGravity = bitGravity;
      valueMaskEnable(Cw.BIT_GRAVITY);
      return this;
    }

    /**
     * 获取bitGravity
     *
     * @param bitGravity bitGravity
     * @return 处理结果
     */
    public CreateWindow.CreateWindowBuilder bitGravity(Gravity bitGravity) {
      this.bitGravity = (int) bitGravity.getValue();
      valueMaskEnable(Cw.BIT_GRAVITY);
      return this;
    }

    /**
     * 获取winGravity
     *
     * @param winGravity winGravity
     * @return 处理结果
     */
    public CreateWindow.CreateWindowBuilder winGravity(int winGravity) {
      this.winGravity = winGravity;
      valueMaskEnable(Cw.WIN_GRAVITY);
      return this;
    }

    /**
     * 获取winGravity
     *
     * @param winGravity winGravity
     * @return 处理结果
     */
    public CreateWindow.CreateWindowBuilder winGravity(Gravity winGravity) {
      this.winGravity = (int) winGravity.getValue();
      valueMaskEnable(Cw.WIN_GRAVITY);
      return this;
    }

    /**
     * 获取backingStore
     *
     * @param backingStore backingStore
     * @return 处理结果
     */
    public CreateWindow.CreateWindowBuilder backingStore(int backingStore) {
      this.backingStore = backingStore;
      valueMaskEnable(Cw.BACKING_STORE);
      return this;
    }

    /**
     * 获取backingStore
     *
     * @param backingStore backingStore
     * @return 处理结果
     */
    public CreateWindow.CreateWindowBuilder backingStore(BackingStore backingStore) {
      this.backingStore = (int) backingStore.getValue();
      valueMaskEnable(Cw.BACKING_STORE);
      return this;
    }

    /**
     * 获取backingPlanes
     *
     * @param backingPlanes backingPlanes
     * @return 处理结果
     */
    public CreateWindow.CreateWindowBuilder backingPlanes(int backingPlanes) {
      this.backingPlanes = backingPlanes;
      valueMaskEnable(Cw.BACKING_PLANES);
      return this;
    }

    /**
     * 获取backingPixel
     *
     * @param backingPixel backingPixel
     * @return 处理结果
     */
    public CreateWindow.CreateWindowBuilder backingPixel(int backingPixel) {
      this.backingPixel = backingPixel;
      valueMaskEnable(Cw.BACKING_PIXEL);
      return this;
    }

    /**
     * 获取overrideRedirect
     *
     * @param overrideRedirect overrideRedirect
     * @return 处理结果
     */
    public CreateWindow.CreateWindowBuilder overrideRedirect(int overrideRedirect) {
      this.overrideRedirect = overrideRedirect;
      valueMaskEnable(Cw.OVERRIDE_REDIRECT);
      return this;
    }

    /**
     * 保存Under
     *
     * @param saveUnder 保存Under
     * @return 处理结果
     */
    public CreateWindow.CreateWindowBuilder saveUnder(int saveUnder) {
      this.saveUnder = saveUnder;
      valueMaskEnable(Cw.SAVE_UNDER);
      return this;
    }

    /**
     * 获取事件Mask
     *
     * @param eventMask 事件Mask
     * @return 处理结果
     */
    public CreateWindow.CreateWindowBuilder eventMask(int eventMask) {
      this.eventMask = eventMask;
      valueMaskEnable(Cw.EVENT_MASK);
      return this;
    }

    /**
     * 判断是否为事件MaskEnabled
     *
     * @param maskEnums maskEnums
     * @return 是否满足条件
     */
    public boolean isEventMaskEnabled(EventMask... maskEnums) {
      if (maskEnums == null) {
        throw new java.lang.NullPointerException("maskEnums is marked non-null but is null");
      }
      for (EventMask m : maskEnums) {
        if (!m.isEnabled(eventMask)) {
          return false;
        }
      }
      return true;
    }

    /**
     * 获取事件MaskEnable
     *
     * @param maskEnums maskEnums
     * @return 处理结果
     */
    public CreateWindow.CreateWindowBuilder eventMaskEnable(EventMask... maskEnums) {
      for (EventMask m : maskEnums) {
        eventMask((int) m.enableFor(eventMask));
      }
      return this;
    }

    /**
     * 获取事件MaskDisable
     *
     * @param maskEnums maskEnums
     * @return 处理结果
     */
    public CreateWindow.CreateWindowBuilder eventMaskDisable(EventMask... maskEnums) {
      for (EventMask m : maskEnums) {
        eventMask((int) m.disableFor(eventMask));
      }
      return this;
    }

    /**
     * 执行NotPropogateMask
     *
     * @param doNotPropogateMask doNotPropogateMask
     * @return 处理结果
     */
    public CreateWindow.CreateWindowBuilder doNotPropogateMask(int doNotPropogateMask) {
      this.doNotPropogateMask = doNotPropogateMask;
      valueMaskEnable(Cw.DONT_PROPAGATE);
      return this;
    }

    /**
     * 判断是否为DoNotPropogateMaskEnabled
     *
     * @param maskEnums maskEnums
     * @return 是否满足条件
     */
    public boolean isDoNotPropogateMaskEnabled(EventMask... maskEnums) {
      if (maskEnums == null) {
        throw new java.lang.NullPointerException("maskEnums is marked non-null but is null");
      }
      for (EventMask m : maskEnums) {
        if (!m.isEnabled(doNotPropogateMask)) {
          return false;
        }
      }
      return true;
    }

    /**
     * 执行NotPropogateMaskEnable
     *
     * @param maskEnums maskEnums
     * @return 处理结果
     */
    public CreateWindow.CreateWindowBuilder doNotPropogateMaskEnable(EventMask... maskEnums) {
      for (EventMask m : maskEnums) {
        doNotPropogateMask((int) m.enableFor(doNotPropogateMask));
      }
      return this;
    }

    /**
     * 执行NotPropogateMaskDisable
     *
     * @param maskEnums maskEnums
     * @return 处理结果
     */
    public CreateWindow.CreateWindowBuilder doNotPropogateMaskDisable(EventMask... maskEnums) {
      for (EventMask m : maskEnums) {
        doNotPropogateMask((int) m.disableFor(doNotPropogateMask));
      }
      return this;
    }

    /**
     * 获取colormap
     *
     * @param colormap colormap
     * @return 处理结果
     */
    public CreateWindow.CreateWindowBuilder colormap(int colormap) {
      this.colormap = colormap;
      valueMaskEnable(Cw.COLORMAP);
      return this;
    }

    /**
     * 获取cursor
     *
     * @param cursor cursor
     * @return 处理结果
     */
    public CreateWindow.CreateWindowBuilder cursor(int cursor) {
      this.cursor = cursor;
      valueMaskEnable(Cw.CURSOR);
      return this;
    }

    /**
     * 获取大小
     *
     * @return 获取到的大小
     */
    public int getSize() {
      return 32 + (Cw.BACK_PIXMAP.isEnabled((int) (Integer.toUnsignedLong(valueMask))) ? 4 : 0) + (Cw.BACK_PIXEL.isEnabled((int) (Integer.toUnsignedLong(valueMask))) ? 4 : 0) + (Cw.BORDER_PIXMAP.isEnabled((int) (Integer.toUnsignedLong(valueMask))) ? 4 : 0) + (Cw.BORDER_PIXEL.isEnabled((int) (Integer.toUnsignedLong(valueMask))) ? 4 : 0) + (Cw.BIT_GRAVITY.isEnabled((int) (Integer.toUnsignedLong(valueMask))) ? 4 : 0) + (Cw.WIN_GRAVITY.isEnabled((int) (Integer.toUnsignedLong(valueMask))) ? 4 : 0) + (Cw.BACKING_STORE.isEnabled((int) (Integer.toUnsignedLong(valueMask))) ? 4 : 0) + (Cw.BACKING_PLANES.isEnabled((int) (Integer.toUnsignedLong(valueMask))) ? 4 : 0) + (Cw.BACKING_PIXEL.isEnabled((int) (Integer.toUnsignedLong(valueMask))) ? 4 : 0) + (Cw.OVERRIDE_REDIRECT.isEnabled((int) (Integer.toUnsignedLong(valueMask))) ? 4 : 0) + (Cw.SAVE_UNDER.isEnabled((int) (Integer.toUnsignedLong(valueMask))) ? 4 : 0) + (Cw.EVENT_MASK.isEnabled((int) (Integer.toUnsignedLong(valueMask))) ? 4 : 0) + (Cw.DONT_PROPAGATE.isEnabled((int) (Integer.toUnsignedLong(valueMask))) ? 4 : 0) + (Cw.COLORMAP.isEnabled((int) (Integer.toUnsignedLong(valueMask))) ? 4 : 0) + (Cw.CURSOR.isEnabled((int) (Integer.toUnsignedLong(valueMask))) ? 4 : 0);
    }

    /**
     * 构造CreateWindowBuilder实例
     */
    @java.lang.SuppressWarnings("all")
    CreateWindowBuilder() {
    }

    /**
     *
     * @param depth 参数
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public CreateWindow.CreateWindowBuilder depth(final byte depth) {
      this.depth = depth;
      return this;
    }

    /**
     *
     * @param wid 参数
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public CreateWindow.CreateWindowBuilder wid(final int wid) {
      this.wid = wid;
      return this;
    }

    /**
     *
     * @param parent 父级
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public CreateWindow.CreateWindowBuilder parent(final int parent) {
      this.parent = parent;
      return this;
    }

    /**
     *
     * @param x 参数
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public CreateWindow.CreateWindowBuilder x(final short x) {
      this.x = x;
      return this;
    }

    /**
     *
     * @param y 参数
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public CreateWindow.CreateWindowBuilder y(final short y) {
      this.y = y;
      return this;
    }

    /**
     *
     * @param width 宽度
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public CreateWindow.CreateWindowBuilder width(final short width) {
      this.width = width;
      return this;
    }

    /**
     *
     * @param height 高度
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public CreateWindow.CreateWindowBuilder height(final short height) {
      this.height = height;
      return this;
    }

    /**
     *
     * @param borderWidth border宽度
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public CreateWindow.CreateWindowBuilder borderWidth(final short borderWidth) {
      this.borderWidth = borderWidth;
      return this;
    }

    /**
     *
     * @param visual 参数
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public CreateWindow.CreateWindowBuilder visual(final int visual) {
      this.visual = visual;
      return this;
    }

    /**
     * 构建
     *
     * @return 处理结果
     */
    @java.lang.SuppressWarnings("all")
    public CreateWindow build() {
      return new CreateWindow(this.depth, this.wid, this.parent, this.x, this.y, this.width, this.height, this.borderWidth, this.clazz, this.visual, this.valueMask, this.backgroundPixmap, this.backgroundPixel, this.borderPixmap, this.borderPixel, this.bitGravity, this.winGravity, this.backingStore, this.backingPlanes, this.backingPixel, this.overrideRedirect, this.saveUnder, this.eventMask, this.doNotPropogateMask, this.colormap, this.cursor);
    }

    @java.lang.Override
    @java.lang.SuppressWarnings("all")
    public java.lang.String toString() {
      return "CreateWindow.CreateWindowBuilder(depth=" + this.depth + ", wid=" + this.wid + ", parent=" + this.parent + ", x=" + this.x + ", y=" + this.y + ", width=" + this.width + ", height=" + this.height + ", borderWidth=" + this.borderWidth + ", clazz=" + this.clazz + ", visual=" + this.visual + ", valueMask=" + this.valueMask + ", backgroundPixmap=" + this.backgroundPixmap + ", backgroundPixel=" + this.backgroundPixel + ", borderPixmap=" + this.borderPixmap + ", borderPixel=" + this.borderPixel + ", bitGravity=" + this.bitGravity + ", winGravity=" + this.winGravity + ", backingStore=" + this.backingStore + ", backingPlanes=" + this.backingPlanes + ", backingPixel=" + this.backingPixel + ", overrideRedirect=" + this.overrideRedirect + ", saveUnder=" + this.saveUnder + ", eventMask=" + this.eventMask + ", doNotPropogateMask=" + this.doNotPropogateMask + ", colormap=" + this.colormap + ", cursor=" + this.cursor + ")";
    }
  }

  /**
   * 构造CreateWindow实例
   *
   * @param depth depth
   * @param wid wid
   * @param parent 父级
   * @param x 参数
   * @param y 参数
   * @param width 宽度
   * @param height 高度
   * @param borderWidth border宽度
   * @param clazz clazz
   * @param visual visual
   * @param valueMask 值Mask
   * @param backgroundPixmap backgroundPixmap
   * @param backgroundPixel backgroundPixel
   * @param borderPixmap borderPixmap
   * @param borderPixel borderPixel
   * @param bitGravity bitGravity
   * @param winGravity winGravity
   * @param backingStore backingStore
   * @param backingPlanes backingPlanes
   * @param backingPixel backingPixel
   * @param overrideRedirect overrideRedirect
   * @param saveUnder 保存Under
   * @param eventMask 事件Mask
   * @param doNotPropogateMask doNotPropogateMask
   * @param colormap colormap
   * @param cursor cursor
   */
  @java.lang.SuppressWarnings("all")
  CreateWindow(final byte depth, final int wid, final int parent, final short x, final short y, final short width, final short height, final short borderWidth, final short clazz, final int visual, final int valueMask, final int backgroundPixmap, final int backgroundPixel, final int borderPixmap, final int borderPixel, final int bitGravity, final int winGravity, final int backingStore, final int backingPlanes, final int backingPixel, final int overrideRedirect, final int saveUnder, final int eventMask, final int doNotPropogateMask, final int colormap, final int cursor) {
    this.depth = depth;
    this.wid = wid;
    this.parent = parent;
    this.x = x;
    this.y = y;
    this.width = width;
    this.height = height;
    this.borderWidth = borderWidth;
    this.clazz = clazz;
    this.visual = visual;
    this.valueMask = valueMask;
    this.backgroundPixmap = backgroundPixmap;
    this.backgroundPixel = backgroundPixel;
    this.borderPixmap = borderPixmap;
    this.borderPixel = borderPixel;
    this.bitGravity = bitGravity;
    this.winGravity = winGravity;
    this.backingStore = backingStore;
    this.backingPlanes = backingPlanes;
    this.backingPixel = backingPixel;
    this.overrideRedirect = overrideRedirect;
    this.saveUnder = saveUnder;
    this.eventMask = eventMask;
    this.doNotPropogateMask = doNotPropogateMask;
    this.colormap = colormap;
    this.cursor = cursor;
  }

  /**
   * 获取构建器
   *
   * @return 处理结果
   */
  @java.lang.SuppressWarnings("all")
  public static CreateWindow.CreateWindowBuilder builder() {
    return new CreateWindow.CreateWindowBuilder();
  }

  /**
   * 获取Depth
   *
   * @return 获取到的Depth
   */
  @java.lang.SuppressWarnings("all")
  public byte getDepth() {
    return this.depth;
  }

  /**
   * 获取Wid
   *
   * @return 获取到的Wid
   */
  @java.lang.SuppressWarnings("all")
  public int getWid() {
    return this.wid;
  }

  /**
   * 获取父级
   *
   * @return 获取到的父级
   */
  @java.lang.SuppressWarnings("all")
  public int getParent() {
    return this.parent;
  }

  /**
   * 获取X
   *
   * @return 获取到的X
   */
  @java.lang.SuppressWarnings("all")
  public short getX() {
    return this.x;
  }

  /**
   * 获取Y
   *
   * @return 获取到的Y
   */
  @java.lang.SuppressWarnings("all")
  public short getY() {
    return this.y;
  }

  /**
   * 获取宽度
   *
   * @return 获取到的宽度
   */
  @java.lang.SuppressWarnings("all")
  public short getWidth() {
    return this.width;
  }

  /**
   * 获取高度
   *
   * @return 获取到的高度
   */
  @java.lang.SuppressWarnings("all")
  public short getHeight() {
    return this.height;
  }

  /**
   * 获取Border宽度
   *
   * @return 获取到的Border宽度
   */
  @java.lang.SuppressWarnings("all")
  public short getBorderWidth() {
    return this.borderWidth;
  }

  /**
   * 获取Clazz
   *
   * @return 获取到的Clazz
   */
  @java.lang.SuppressWarnings("all")
  public short getClazz() {
    return this.clazz;
  }

  /**
   * 获取Visual
   *
   * @return 获取到的Visual
   */
  @java.lang.SuppressWarnings("all")
  public int getVisual() {
    return this.visual;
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
   * 获取BackgroundPixmap
   *
   * @return 获取到的BackgroundPixmap
   */
  @java.lang.SuppressWarnings("all")
  public int getBackgroundPixmap() {
    return this.backgroundPixmap;
  }

  /**
   * 获取BackgroundPixel
   *
   * @return 获取到的BackgroundPixel
   */
  @java.lang.SuppressWarnings("all")
  public int getBackgroundPixel() {
    return this.backgroundPixel;
  }

  /**
   * 获取BorderPixmap
   *
   * @return 获取到的BorderPixmap
   */
  @java.lang.SuppressWarnings("all")
  public int getBorderPixmap() {
    return this.borderPixmap;
  }

  /**
   * 获取BorderPixel
   *
   * @return 获取到的BorderPixel
   */
  @java.lang.SuppressWarnings("all")
  public int getBorderPixel() {
    return this.borderPixel;
  }

  /**
   * 获取BitGravity
   *
   * @return 获取到的BitGravity
   */
  @java.lang.SuppressWarnings("all")
  public int getBitGravity() {
    return this.bitGravity;
  }

  /**
   * 获取WinGravity
   *
   * @return 获取到的WinGravity
   */
  @java.lang.SuppressWarnings("all")
  public int getWinGravity() {
    return this.winGravity;
  }

  /**
   * 获取BackingStore
   *
   * @return 获取到的BackingStore
   */
  @java.lang.SuppressWarnings("all")
  public int getBackingStore() {
    return this.backingStore;
  }

  /**
   * 获取BackingPlanes
   *
   * @return 获取到的BackingPlanes
   */
  @java.lang.SuppressWarnings("all")
  public int getBackingPlanes() {
    return this.backingPlanes;
  }

  /**
   * 获取BackingPixel
   *
   * @return 获取到的BackingPixel
   */
  @java.lang.SuppressWarnings("all")
  public int getBackingPixel() {
    return this.backingPixel;
  }

  /**
   * 获取OverrideRedirect
   *
   * @return 获取到的OverrideRedirect
   */
  @java.lang.SuppressWarnings("all")
  public int getOverrideRedirect() {
    return this.overrideRedirect;
  }

  /**
   * 获取保存Under
   *
   * @return 获取到的保存Under
   */
  @java.lang.SuppressWarnings("all")
  public int getSaveUnder() {
    return this.saveUnder;
  }

  /**
   * 获取事件Mask
   *
   * @return 获取到的事件Mask
   */
  @java.lang.SuppressWarnings("all")
  public int getEventMask() {
    return this.eventMask;
  }

  /**
   * 获取DoNotPropogateMask
   *
   * @return 获取到的DoNotPropogateMask
   */
  @java.lang.SuppressWarnings("all")
  public int getDoNotPropogateMask() {
    return this.doNotPropogateMask;
  }

  /**
   * 获取Colormap
   *
   * @return 获取到的Colormap
   */
  @java.lang.SuppressWarnings("all")
  public int getColormap() {
    return this.colormap;
  }

  /**
   * 获取Cursor
   *
   * @return 获取到的Cursor
   */
  @java.lang.SuppressWarnings("all")
  public int getCursor() {
    return this.cursor;
  }

  @java.lang.Override
  @java.lang.SuppressWarnings("all")
  public boolean equals(final java.lang.Object o) {
    if (o == this) return true;
    if (!(o instanceof CreateWindow)) return false;
    final CreateWindow other = (CreateWindow) o;
    if (this.getDepth() != other.getDepth()) return false;
    if (this.getWid() != other.getWid()) return false;
    if (this.getParent() != other.getParent()) return false;
    if (this.getX() != other.getX()) return false;
    if (this.getY() != other.getY()) return false;
    if (this.getWidth() != other.getWidth()) return false;
    if (this.getHeight() != other.getHeight()) return false;
    if (this.getBorderWidth() != other.getBorderWidth()) return false;
    if (this.getClazz() != other.getClazz()) return false;
    if (this.getVisual() != other.getVisual()) return false;
    if (this.getValueMask() != other.getValueMask()) return false;
    if (this.getBackgroundPixmap() != other.getBackgroundPixmap()) return false;
    if (this.getBackgroundPixel() != other.getBackgroundPixel()) return false;
    if (this.getBorderPixmap() != other.getBorderPixmap()) return false;
    if (this.getBorderPixel() != other.getBorderPixel()) return false;
    if (this.getBitGravity() != other.getBitGravity()) return false;
    if (this.getWinGravity() != other.getWinGravity()) return false;
    if (this.getBackingStore() != other.getBackingStore()) return false;
    if (this.getBackingPlanes() != other.getBackingPlanes()) return false;
    if (this.getBackingPixel() != other.getBackingPixel()) return false;
    if (this.getOverrideRedirect() != other.getOverrideRedirect()) return false;
    if (this.getSaveUnder() != other.getSaveUnder()) return false;
    if (this.getEventMask() != other.getEventMask()) return false;
    if (this.getDoNotPropogateMask() != other.getDoNotPropogateMask()) return false;
    if (this.getColormap() != other.getColormap()) return false;
    if (this.getCursor() != other.getCursor()) return false;
    return true;
  }

  @java.lang.Override
  @java.lang.SuppressWarnings("all")
  public int hashCode() {
    final int PRIME = 59;
    int result = 1;
    result = result * PRIME + this.getDepth();
    result = result * PRIME + this.getWid();
    result = result * PRIME + this.getParent();
    result = result * PRIME + this.getX();
    result = result * PRIME + this.getY();
    result = result * PRIME + this.getWidth();
    result = result * PRIME + this.getHeight();
    result = result * PRIME + this.getBorderWidth();
    result = result * PRIME + this.getClazz();
    result = result * PRIME + this.getVisual();
    result = result * PRIME + this.getValueMask();
    result = result * PRIME + this.getBackgroundPixmap();
    result = result * PRIME + this.getBackgroundPixel();
    result = result * PRIME + this.getBorderPixmap();
    result = result * PRIME + this.getBorderPixel();
    result = result * PRIME + this.getBitGravity();
    result = result * PRIME + this.getWinGravity();
    result = result * PRIME + this.getBackingStore();
    result = result * PRIME + this.getBackingPlanes();
    result = result * PRIME + this.getBackingPixel();
    result = result * PRIME + this.getOverrideRedirect();
    result = result * PRIME + this.getSaveUnder();
    result = result * PRIME + this.getEventMask();
    result = result * PRIME + this.getDoNotPropogateMask();
    result = result * PRIME + this.getColormap();
    result = result * PRIME + this.getCursor();
    return result;
  }

  @java.lang.Override
  @java.lang.SuppressWarnings("all")
  public java.lang.String toString() {
    return "CreateWindow(depth=" + this.getDepth() + ", wid=" + this.getWid() + ", parent=" + this.getParent() + ", x=" + this.getX() + ", y=" + this.getY() + ", width=" + this.getWidth() + ", height=" + this.getHeight() + ", borderWidth=" + this.getBorderWidth() + ", clazz=" + this.getClazz() + ", visual=" + this.getVisual() + ", valueMask=" + this.getValueMask() + ", backgroundPixmap=" + this.getBackgroundPixmap() + ", backgroundPixel=" + this.getBackgroundPixel() + ", borderPixmap=" + this.getBorderPixmap() + ", borderPixel=" + this.getBorderPixel() + ", bitGravity=" + this.getBitGravity() + ", winGravity=" + this.getWinGravity() + ", backingStore=" + this.getBackingStore() + ", backingPlanes=" + this.getBackingPlanes() + ", backingPixel=" + this.getBackingPixel() + ", overrideRedirect=" + this.getOverrideRedirect() + ", saveUnder=" + this.getSaveUnder() + ", eventMask=" + this.getEventMask() + ", doNotPropogateMask=" + this.getDoNotPropogateMask() + ", colormap=" + this.getColormap() + ", cursor=" + this.getCursor() + ")";
  }
}
