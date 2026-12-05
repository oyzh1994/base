package com.github.moaxcp.x11.protocol.xkb;

import java.util.ArrayList;
import java.util.List;
import com.github.moaxcp.x11.protocol.X11Input;
import com.github.moaxcp.x11.protocol.X11Output;
import com.github.moaxcp.x11.protocol.XObject;
import com.github.moaxcp.x11.protocol.XStruct;
import java.io.IOException;

public final class Overlay implements XStruct {
  public static final String PLUGIN_NAME = "xkb";
  private final int name;
  private final List<OverlayRow> rows;

  /**
   * 读取Overlay
   *
   * @param in in
   * @return 处理结果
   * @throws IOException 异常
   */
  public static Overlay readOverlay(X11Input in) throws IOException {
    Overlay.OverlayBuilder javaBuilder = Overlay.builder();
    int name = in.readCard32();
    byte nRows = in.readCard8();
    byte[] pad2 = in.readPad(3);
    List<OverlayRow> rows = new ArrayList<>(Byte.toUnsignedInt(nRows));
    for (int i = 0; i < Byte.toUnsignedInt(nRows); i++) {
      rows.add(OverlayRow.readOverlayRow(in));
    }
    javaBuilder.name(name);
    javaBuilder.rows(List.copyOf(rows));
    return javaBuilder.build();
  }

  @Override
  public void write(X11Output out) throws IOException {
    out.writeCard32(name);
    byte nRows = (byte) rows.size();
    out.writeCard8(nRows);
    out.writePad(3);
    for (OverlayRow t : rows) {
      t.write(out);
    }
  }

  @Override
  public int getSize() {
    return 8 + XObject.sizeOf(rows);
  }

  /**
   * 获取Plugin名称
   *
   * @return 获取到的Plugin名称
   */
  public String getPluginName() {
    return PLUGIN_NAME;
  }


  public static class OverlayBuilder {
    @java.lang.SuppressWarnings("all")
    private int name;
    @java.lang.SuppressWarnings("all")
    private List<OverlayRow> rows;

    /**
     * 获取大小
     *
     * @return 获取到的大小
     */
    public int getSize() {
      return 8 + XObject.sizeOf(rows);
    }

    /**
     * 构造OverlayBuilder实例
     */
    @java.lang.SuppressWarnings("all")
    OverlayBuilder() {
    }

    /**
     *
     * @param name 名称
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public Overlay.OverlayBuilder name(final int name) {
      this.name = name;
      return this;
    }

    /**
     *
     * @param rows 参数
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public Overlay.OverlayBuilder rows(final List<OverlayRow> rows) {
      if (rows == null) {
        throw new java.lang.NullPointerException("rows is marked non-null but is null");
      }
      this.rows = rows;
      return this;
    }

    /**
     * 构建
     *
     * @return 处理结果
     */
    @java.lang.SuppressWarnings("all")
    public Overlay build() {
      return new Overlay(this.name, this.rows);
    }

    @java.lang.Override
    @java.lang.SuppressWarnings("all")
    public java.lang.String toString() {
      return "Overlay.OverlayBuilder(name=" + this.name + ", rows=" + this.rows + ")";
    }
  }

  /**
   * 构造Overlay实例
   *
   * @param name 名称
   * @param rows rows
   */
  @java.lang.SuppressWarnings("all")
  Overlay(final int name, final List<OverlayRow> rows) {
    if (rows == null) {
      throw new java.lang.NullPointerException("rows is marked non-null but is null");
    }
    this.name = name;
    this.rows = rows;
  }

  /**
   * 获取构建器
   *
   * @return 处理结果
   */
  @java.lang.SuppressWarnings("all")
  public static Overlay.OverlayBuilder builder() {
    return new Overlay.OverlayBuilder();
  }

  /**
   * 获取名称
   *
   * @return 获取到的名称
   */
  @java.lang.SuppressWarnings("all")
  public int getName() {
    return this.name;
  }

  /**
   * 获取Rows
   *
   * @return 获取到的Rows
   */
  @java.lang.SuppressWarnings("all")
  public List<OverlayRow> getRows() {
    return this.rows;
  }

  @java.lang.Override
  @java.lang.SuppressWarnings("all")
  public boolean equals(final java.lang.Object o) {
    if (o == this) return true;
    if (!(o instanceof Overlay)) return false;
    final Overlay other = (Overlay) o;
    if (this.getName() != other.getName()) return false;
    final java.lang.Object this$rows = this.getRows();
    final java.lang.Object other$rows = other.getRows();
    if (this$rows == null ? other$rows != null : !this$rows.equals(other$rows)) return false;
    return true;
  }

  @java.lang.Override
  @java.lang.SuppressWarnings("all")
  public int hashCode() {
    final int PRIME = 59;
    int result = 1;
    result = result * PRIME + this.getName();
    final java.lang.Object $rows = this.getRows();
    result = result * PRIME + ($rows == null ? 43 : $rows.hashCode());
    return result;
  }

  @java.lang.Override
  @java.lang.SuppressWarnings("all")
  public java.lang.String toString() {
    return "Overlay(name=" + this.getName() + ", rows=" + this.getRows() + ")";
  }
}
