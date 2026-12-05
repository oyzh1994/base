package com.github.moaxcp.x11.protocol.present;

import com.github.moaxcp.x11.protocol.X11Input;
import com.github.moaxcp.x11.protocol.XError;
import com.github.moaxcp.x11.protocol.XEvent;
import com.github.moaxcp.x11.protocol.XGenericEvent;
import com.github.moaxcp.x11.protocol.XProtocolPlugin;
import com.github.moaxcp.x11.protocol.XRequest;
import java.io.IOException;
import java.util.Optional;

public class PresentPlugin implements XProtocolPlugin {
  private byte majorOpcode;
  private byte firstEvent;
  private byte firstError;

  /**
   * 获取Plugin名称
   *
   * @return 获取到的Plugin名称
   */
  public String getPluginName() {
    return "present";
  }

  /**
   * 获取ExtensionX名称
   *
   * @return 获取到的ExtensionX名称
   */
  public Optional<String> getExtensionXName() {
    return Optional.ofNullable("Present");
  }

  /**
   * 获取Extension名称
   *
   * @return 获取到的Extension名称
   */
  public Optional<String> getExtensionName() {
    return Optional.ofNullable("Present");
  }

  /**
   * 获取ExtensionMultiword
   *
   * @return 获取到的ExtensionMultiword
   */
  public Optional<Boolean> getExtensionMultiword() {
    return Optional.ofNullable(true);
  }

  /**
   * 获取Major版本
   *
   * @return 获取到的Major版本
   */
  public Optional<Byte> getMajorVersion() {
    return Optional.ofNullable((byte) 1);
  }

  /**
   * 获取Minor版本
   *
   * @return 获取到的Minor版本
   */
  public Optional<Byte> getMinorVersion() {
    return Optional.ofNullable((byte) 2);
  }

  @Override
  public boolean supportedRequest(XRequest request) {
    return request.getPluginName().equals(getPluginName());
  }

  @Override
  public boolean supportedRequest(byte majorOpcode, byte minorOpcode) {
    boolean isMajorOpcode = majorOpcode == getMajorOpcode();
    if (minorOpcode == 0) {
      return isMajorOpcode;
    }
    if (minorOpcode == 1) {
      return isMajorOpcode;
    }
    if (minorOpcode == 2) {
      return isMajorOpcode;
    }
    if (minorOpcode == 3) {
      return isMajorOpcode;
    }
    if (minorOpcode == 4) {
      return isMajorOpcode;
    }
    return false;
  }

  @Override
  public boolean supportedEvent(byte number) {
    if (number - firstEvent == 0) {
      return true;
    }
    return false;
  }

  @Override
  public boolean supportedError(byte code) {
    return false;
  }

  @Override
  public XRequest readRequest(byte majorOpcode, byte minorOpcode, X11Input in) throws IOException {
    if (minorOpcode == QueryVersion.OPCODE) {
      return QueryVersion.readQueryVersion(in);
    }
    if (minorOpcode == Pixmap.OPCODE) {
      return Pixmap.readPixmap(in);
    }
    if (minorOpcode == NotifyMSC.OPCODE) {
      return NotifyMSC.readNotifyMSC(in);
    }
    if (minorOpcode == SelectInput.OPCODE) {
      return SelectInput.readSelectInput(in);
    }
    if (minorOpcode == QueryCapabilities.OPCODE) {
      return QueryCapabilities.readQueryCapabilities(in);
    }
    throw new IllegalArgumentException("majorOpcode " + majorOpcode + ", minorOpcode " + minorOpcode + " is not supported");
  }

  @Override
  public XEvent readEvent(byte number, boolean sentEvent, X11Input in) throws IOException {
    if (number - firstEvent == 0) {
      return GenericEvent.readGenericEvent(firstEvent, sentEvent, in);
    }
    throw new IllegalArgumentException("number " + number + " is not supported");
  }

  @Override
  public XError readError(byte code, X11Input in) throws IOException {
    throw new IllegalArgumentException("code " + code + " is not supported");
  }

  @Override
  public XGenericEvent readGenericEvent(byte firstEventOffset, boolean sentEvent, byte extension, short sequenceNumber, int length, short eventType, X11Input in) throws IOException {
    if (eventType == 0) {
      return ConfigureNotifyEvent.readConfigureNotifyEvent(firstEventOffset, sentEvent, extension, sequenceNumber, length, eventType, in);
    }
    if (eventType == 1) {
      return CompleteNotifyEvent.readCompleteNotifyEvent(firstEventOffset, sentEvent, extension, sequenceNumber, length, eventType, in);
    }
    if (eventType == 2) {
      return IdleNotifyEvent.readIdleNotifyEvent(firstEventOffset, sentEvent, extension, sequenceNumber, length, eventType, in);
    }
    if (eventType == 3) {
      return RedirectNotifyEvent.readRedirectNotifyEvent(firstEventOffset, sentEvent, extension, sequenceNumber, length, eventType, in);
    }
    throw new IllegalArgumentException("eventType " + eventType + " is not supported");
  }

  /**
   * 获取MajorOpcode
   *
   * @return 获取到的MajorOpcode
   */
  @java.lang.SuppressWarnings("all")
  public byte getMajorOpcode() {
    return this.majorOpcode;
  }

  /**
   * 设置MajorOpcode
   *
   * @param majorOpcode majorOpcode
   */
  @java.lang.SuppressWarnings("all")
  public void setMajorOpcode(final byte majorOpcode) {
    this.majorOpcode = majorOpcode;
  }

  /**
   * 获取First事件
   *
   * @return 获取到的First事件
   */
  @java.lang.SuppressWarnings("all")
  public byte getFirstEvent() {
    return this.firstEvent;
  }

  /**
   * 设置First事件
   *
   * @param firstEvent first事件
   */
  @java.lang.SuppressWarnings("all")
  public void setFirstEvent(final byte firstEvent) {
    this.firstEvent = firstEvent;
  }

  /**
   * 获取First错误
   *
   * @return 获取到的First错误
   */
  @java.lang.SuppressWarnings("all")
  public byte getFirstError() {
    return this.firstError;
  }

  /**
   * 设置First错误
   *
   * @param firstError first错误
   */
  @java.lang.SuppressWarnings("all")
  public void setFirstError(final byte firstError) {
    this.firstError = firstError;
  }
}
