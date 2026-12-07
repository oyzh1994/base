package com.github.moaxcp.x11.protocol;

import java.util.Locale;

import java.util.Objects;

/**
 * Class representing an X11 display name. A DisplayName may represent a network socket or a unix socket connection. The
 * convention is to use a unix socket if the hostName is null. If the connection is a unix socket the socket file is
 * "/tmp/.X11-unix/X" + displayNumber. If the connection is tcp the port is 6000 + displayNumber.
 */
public final class DisplayName {
  private final String hostName;
  private final int displayNumber;
  private final int screenNumber;

  /**
   * Returns the standard {@link DisplayName} based on the environment variable "DISPLAY".
   *
   * @return
   */
  public static DisplayName standard() {
    return new DisplayName(System.getenv("DISPLAY"));
  }

  /**
   * Returns the {@link DisplayName} represented by the provided string.
   *
   * @param displayName display名称
   * @return
   */
  public static DisplayName displayName(String displayName) {
    return new DisplayName(displayName);
  }

  /**
   * Creates a new display name. A network display name includes a hostName ("host:0.0"). A unix display name does not
   * have a hostName (":0"). The convention is "${hostName}:${displayNumber}.${screenNumber}".
   *
   * @param displayName conventional connection string for x11
   * @throws NullPointerException if displayName is null
   * @throws NumberFormatException if displayNumber or screenNumber is not a number
   */
  public DisplayName(String displayName) {
    if (displayName == null) {
      throw new java.lang.NullPointerException("displayName is marked non-null but is null");
    }
    ParametersCheck.requireNonBlank("displayName", displayName);
    int colonIndex = displayName.indexOf(':');
    if (colonIndex == -1) {
      hostName = displayName;
      displayNumber = 0;
      screenNumber = 0;
      return;
    }
    hostName = colonIndex == 0 ? null : displayName.substring(0, colonIndex);
    // 点号必须位于冒号之后；主机名本身可能含点（如 host.example.com:0）
    int dotIndex = displayName.indexOf('.', colonIndex + 1);
    if (dotIndex == -1) {
      displayNumber = Integer.parseInt(displayName.substring(colonIndex + 1));
      screenNumber = 0;
    } else {
      displayNumber = Integer.parseInt(displayName.substring(colonIndex + 1, dotIndex));
      screenNumber = Integer.parseInt(displayName.substring(dotIndex + 1));
    }
  }

  /**
   * Returns true if this is a conventional tcp network display name.
   *
   * @return
   */
  public boolean isForNetworkSocket() {
    return hostName != null;
  }

  /**
   * Returns conventional port used for network connections.
   *
   * @return port number
   */
  public int getPort() {
    return 6000 + displayNumber;
  }

  /**
   * Returns true if this is a conventional unix socket display name.
   *
   * @return
   */
  public boolean isForUnixSocket() {
    return !isForNetworkSocket();
  }

  /**
   * Returns the conventional socket file name used in unix socket connections. ("/tmp/.X11-unix/X${displayNumber}").
   *
   * @return
   */
  public String getSocketFileName() {
    return "/tmp/.X11-unix/X" + displayNumber;
  }

  /**
   * Returns string representation of this DisplayName in the conventional format:
   * "${hostName}:${displayNumber}.${screenNumber}".
   *
   * @return
   */
  public String toString() {
    return String.format(Locale.ROOT, "%s:%d.%d", Objects.toString(hostName, ""), displayNumber, screenNumber);
  }

  /**
   * 获取主机名称
   *
   * @return 获取到的主机名称
   */
  @java.lang.SuppressWarnings("all")
  public String getHostName() {
    return this.hostName;
  }

  /**
   * 获取Display数值
   *
   * @return 获取到的Display数值
   */
  @java.lang.SuppressWarnings("all")
  public int getDisplayNumber() {
    return this.displayNumber;
  }

  /**
   * 获取Screen数值
   *
   * @return 获取到的Screen数值
   */
  @java.lang.SuppressWarnings("all")
  public int getScreenNumber() {
    return this.screenNumber;
  }

  @java.lang.Override
  @java.lang.SuppressWarnings("all")
  public boolean equals(final java.lang.Object o) {
    if (o == this) return true;
    if (!(o instanceof DisplayName)) return false;
    final DisplayName other = (DisplayName) o;
    if (this.getDisplayNumber() != other.getDisplayNumber()) return false;
    if (this.getScreenNumber() != other.getScreenNumber()) return false;
    final java.lang.Object this$hostName = this.getHostName();
    final java.lang.Object other$hostName = other.getHostName();
    if (this$hostName == null ? other$hostName != null : !this$hostName.equals(other$hostName)) return false;
    return true;
  }

  @java.lang.Override
  @java.lang.SuppressWarnings("all")
  public int hashCode() {
    final int PRIME = 59;
    int result = 1;
    result = result * PRIME + this.getDisplayNumber();
    result = result * PRIME + this.getScreenNumber();
    final java.lang.Object $hostName = this.getHostName();
    result = result * PRIME + ($hostName == null ? 43 : $hostName.hashCode());
    return result;
  }
}
