package com.github.moaxcp.x11.protocol.xproto;

import com.github.moaxcp.x11.protocol.X11Input;
import com.github.moaxcp.x11.protocol.X11Output;
import com.github.moaxcp.x11.protocol.XStruct;
import java.io.IOException;

public final class Charinfo implements XStruct {
  public static final String PLUGIN_NAME = "xproto";
  private final short leftSideBearing;
  private final short rightSideBearing;
  private final short characterWidth;
  private final short ascent;
  private final short descent;
  private final short attributes;

  /**
   * 读取Charinfo
   *
   * @param in in
   * @return 处理结果
   * @throws IOException 异常
   */
  public static Charinfo readCharinfo(X11Input in) throws IOException {
    Charinfo.CharinfoBuilder javaBuilder = Charinfo.builder();
    short leftSideBearing = in.readInt16();
    short rightSideBearing = in.readInt16();
    short characterWidth = in.readInt16();
    short ascent = in.readInt16();
    short descent = in.readInt16();
    short attributes = in.readCard16();
    javaBuilder.leftSideBearing(leftSideBearing);
    javaBuilder.rightSideBearing(rightSideBearing);
    javaBuilder.characterWidth(characterWidth);
    javaBuilder.ascent(ascent);
    javaBuilder.descent(descent);
    javaBuilder.attributes(attributes);
    return javaBuilder.build();
  }

  @Override
  public void write(X11Output out) throws IOException {
    out.writeInt16(leftSideBearing);
    out.writeInt16(rightSideBearing);
    out.writeInt16(characterWidth);
    out.writeInt16(ascent);
    out.writeInt16(descent);
    out.writeCard16(attributes);
  }

  @Override
  public int getSize() {
    return 12;
  }

  /**
   * 获取Plugin名称
   *
   * @return 获取到的Plugin名称
   */
  public String getPluginName() {
    return PLUGIN_NAME;
  }


  public static class CharinfoBuilder {
    @java.lang.SuppressWarnings("all")
    private short leftSideBearing;
    @java.lang.SuppressWarnings("all")
    private short rightSideBearing;
    @java.lang.SuppressWarnings("all")
    private short characterWidth;
    @java.lang.SuppressWarnings("all")
    private short ascent;
    @java.lang.SuppressWarnings("all")
    private short descent;
    @java.lang.SuppressWarnings("all")
    private short attributes;

    /**
     * 获取大小
     *
     * @return 获取到的大小
     */
    public int getSize() {
      return 12;
    }

    /**
     * 构造CharinfoBuilder实例
     */
    @java.lang.SuppressWarnings("all")
    CharinfoBuilder() {
    }

    /**
     *
     * @param leftSideBearing leftSideBearing
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public Charinfo.CharinfoBuilder leftSideBearing(final short leftSideBearing) {
      this.leftSideBearing = leftSideBearing;
      return this;
    }

    /**
     *
     * @param rightSideBearing rightSideBearing
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public Charinfo.CharinfoBuilder rightSideBearing(final short rightSideBearing) {
      this.rightSideBearing = rightSideBearing;
      return this;
    }

    /**
     *
     * @param characterWidth character宽度
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public Charinfo.CharinfoBuilder characterWidth(final short characterWidth) {
      this.characterWidth = characterWidth;
      return this;
    }

    /**
     *
     * @param ascent 参数
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public Charinfo.CharinfoBuilder ascent(final short ascent) {
      this.ascent = ascent;
      return this;
    }

    /**
     *
     * @param descent 参数
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public Charinfo.CharinfoBuilder descent(final short descent) {
      this.descent = descent;
      return this;
    }

    /**
     *
     * @param attributes 属性
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public Charinfo.CharinfoBuilder attributes(final short attributes) {
      this.attributes = attributes;
      return this;
    }

    /**
     * 构建
     *
     * @return 处理结果
     */
    @java.lang.SuppressWarnings("all")
    public Charinfo build() {
      return new Charinfo(this.leftSideBearing, this.rightSideBearing, this.characterWidth, this.ascent, this.descent, this.attributes);
    }

    @java.lang.Override
    @java.lang.SuppressWarnings("all")
    public java.lang.String toString() {
      return "Charinfo.CharinfoBuilder(leftSideBearing=" + this.leftSideBearing + ", rightSideBearing=" + this.rightSideBearing + ", characterWidth=" + this.characterWidth + ", ascent=" + this.ascent + ", descent=" + this.descent + ", attributes=" + this.attributes + ")";
    }
  }

  /**
   * 构造Charinfo实例
   *
   * @param leftSideBearing leftSideBearing
   * @param rightSideBearing rightSideBearing
   * @param characterWidth character宽度
   * @param ascent ascent
   * @param descent descent
   * @param attributes 属性
   */
  @java.lang.SuppressWarnings("all")
  Charinfo(final short leftSideBearing, final short rightSideBearing, final short characterWidth, final short ascent, final short descent, final short attributes) {
    this.leftSideBearing = leftSideBearing;
    this.rightSideBearing = rightSideBearing;
    this.characterWidth = characterWidth;
    this.ascent = ascent;
    this.descent = descent;
    this.attributes = attributes;
  }

  /**
   * 获取构建器
   *
   * @return 处理结果
   */
  @java.lang.SuppressWarnings("all")
  public static Charinfo.CharinfoBuilder builder() {
    return new Charinfo.CharinfoBuilder();
  }

  /**
   * 获取LeftSideBearing
   *
   * @return 获取到的LeftSideBearing
   */
  @java.lang.SuppressWarnings("all")
  public short getLeftSideBearing() {
    return this.leftSideBearing;
  }

  /**
   * 获取RightSideBearing
   *
   * @return 获取到的RightSideBearing
   */
  @java.lang.SuppressWarnings("all")
  public short getRightSideBearing() {
    return this.rightSideBearing;
  }

  /**
   * 获取Character宽度
   *
   * @return 获取到的Character宽度
   */
  @java.lang.SuppressWarnings("all")
  public short getCharacterWidth() {
    return this.characterWidth;
  }

  /**
   * 获取Ascent
   *
   * @return 获取到的Ascent
   */
  @java.lang.SuppressWarnings("all")
  public short getAscent() {
    return this.ascent;
  }

  /**
   * 获取Descent
   *
   * @return 获取到的Descent
   */
  @java.lang.SuppressWarnings("all")
  public short getDescent() {
    return this.descent;
  }

  /**
   * 获取属性
   *
   * @return 获取到的属性
   */
  @java.lang.SuppressWarnings("all")
  public short getAttributes() {
    return this.attributes;
  }

  @java.lang.Override
  @java.lang.SuppressWarnings("all")
  public boolean equals(final java.lang.Object o) {
    if (o == this) return true;
    if (!(o instanceof Charinfo)) return false;
    final Charinfo other = (Charinfo) o;
    if (this.getLeftSideBearing() != other.getLeftSideBearing()) return false;
    if (this.getRightSideBearing() != other.getRightSideBearing()) return false;
    if (this.getCharacterWidth() != other.getCharacterWidth()) return false;
    if (this.getAscent() != other.getAscent()) return false;
    if (this.getDescent() != other.getDescent()) return false;
    if (this.getAttributes() != other.getAttributes()) return false;
    return true;
  }

  @java.lang.Override
  @java.lang.SuppressWarnings("all")
  public int hashCode() {
    final int PRIME = 59;
    int result = 1;
    result = result * PRIME + this.getLeftSideBearing();
    result = result * PRIME + this.getRightSideBearing();
    result = result * PRIME + this.getCharacterWidth();
    result = result * PRIME + this.getAscent();
    result = result * PRIME + this.getDescent();
    result = result * PRIME + this.getAttributes();
    return result;
  }

  @java.lang.Override
  @java.lang.SuppressWarnings("all")
  public java.lang.String toString() {
    return "Charinfo(leftSideBearing=" + this.getLeftSideBearing() + ", rightSideBearing=" + this.getRightSideBearing() + ", characterWidth=" + this.getCharacterWidth() + ", ascent=" + this.getAscent() + ", descent=" + this.getDescent() + ", attributes=" + this.getAttributes() + ")";
  }
}
