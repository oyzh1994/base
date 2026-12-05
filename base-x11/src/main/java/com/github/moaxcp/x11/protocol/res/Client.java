package com.github.moaxcp.x11.protocol.res;

import com.github.moaxcp.x11.protocol.X11Input;
import com.github.moaxcp.x11.protocol.X11Output;
import com.github.moaxcp.x11.protocol.XStruct;
import java.io.IOException;

public final class Client implements XStruct {
  public static final String PLUGIN_NAME = "res";
  private final int resourceBase;
  private final int resourceMask;

  /**
   * 读取客户端
   *
   * @param in in
   * @return 处理结果
   * @throws IOException 异常
   */
  public static Client readClient(X11Input in) throws IOException {
    Client.ClientBuilder javaBuilder = Client.builder();
    int resourceBase = in.readCard32();
    int resourceMask = in.readCard32();
    javaBuilder.resourceBase(resourceBase);
    javaBuilder.resourceMask(resourceMask);
    return javaBuilder.build();
  }

  @Override
  public void write(X11Output out) throws IOException {
    out.writeCard32(resourceBase);
    out.writeCard32(resourceMask);
  }

  @Override
  public int getSize() {
    return 8;
  }

  /**
   * 获取Plugin名称
   *
   * @return 获取到的Plugin名称
   */
  public String getPluginName() {
    return PLUGIN_NAME;
  }


  public static class ClientBuilder {
    @java.lang.SuppressWarnings("all")
    private int resourceBase;
    @java.lang.SuppressWarnings("all")
    private int resourceMask;

    /**
     * 获取大小
     *
     * @return 获取到的大小
     */
    public int getSize() {
      return 8;
    }

    /**
     * 构造ClientBuilder实例
     */
    @java.lang.SuppressWarnings("all")
    ClientBuilder() {
    }

    /**
     *
     * @param resourceBase resourceBase
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public Client.ClientBuilder resourceBase(final int resourceBase) {
      this.resourceBase = resourceBase;
      return this;
    }

    /**
     *
     * @param resourceMask resourceMask
     * @return {@code this}.
     */
    @java.lang.SuppressWarnings("all")
    public Client.ClientBuilder resourceMask(final int resourceMask) {
      this.resourceMask = resourceMask;
      return this;
    }

    /**
     * 构建
     *
     * @return 处理结果
     */
    @java.lang.SuppressWarnings("all")
    public Client build() {
      return new Client(this.resourceBase, this.resourceMask);
    }

    @java.lang.Override
    @java.lang.SuppressWarnings("all")
    public java.lang.String toString() {
      return "Client.ClientBuilder(resourceBase=" + this.resourceBase + ", resourceMask=" + this.resourceMask + ")";
    }
  }

  /**
   * 构造Client实例
   *
   * @param resourceBase resourceBase
   * @param resourceMask resourceMask
   */
  @java.lang.SuppressWarnings("all")
  Client(final int resourceBase, final int resourceMask) {
    this.resourceBase = resourceBase;
    this.resourceMask = resourceMask;
  }

  /**
   * 获取构建器
   *
   * @return 处理结果
   */
  @java.lang.SuppressWarnings("all")
  public static Client.ClientBuilder builder() {
    return new Client.ClientBuilder();
  }

  /**
   * 获取ResourceBase
   *
   * @return 获取到的ResourceBase
   */
  @java.lang.SuppressWarnings("all")
  public int getResourceBase() {
    return this.resourceBase;
  }

  /**
   * 获取ResourceMask
   *
   * @return 获取到的ResourceMask
   */
  @java.lang.SuppressWarnings("all")
  public int getResourceMask() {
    return this.resourceMask;
  }

  @java.lang.Override
  @java.lang.SuppressWarnings("all")
  public boolean equals(final java.lang.Object o) {
    if (o == this) return true;
    if (!(o instanceof Client)) return false;
    final Client other = (Client) o;
    if (this.getResourceBase() != other.getResourceBase()) return false;
    if (this.getResourceMask() != other.getResourceMask()) return false;
    return true;
  }

  @java.lang.Override
  @java.lang.SuppressWarnings("all")
  public int hashCode() {
    final int PRIME = 59;
    int result = 1;
    result = result * PRIME + this.getResourceBase();
    result = result * PRIME + this.getResourceMask();
    return result;
  }

  @java.lang.Override
  @java.lang.SuppressWarnings("all")
  public java.lang.String toString() {
    return "Client(resourceBase=" + this.getResourceBase() + ", resourceMask=" + this.getResourceMask() + ")";
  }
}
