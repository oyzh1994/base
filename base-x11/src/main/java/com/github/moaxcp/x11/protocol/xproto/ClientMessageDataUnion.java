package com.github.moaxcp.x11.protocol.xproto;

import com.github.moaxcp.x11.protocol.X11Input;
import com.github.moaxcp.x11.protocol.X11Output;
import com.github.moaxcp.x11.protocol.XObject;
import java.io.IOException;

public interface ClientMessageDataUnion extends XObject {
  /**
   * 读取客户端消息数据Union
   *
   * @param in in
   * @param format 格式
   * @return 处理结果
   * @throws IOException 异常
   */
  static ClientMessageDataUnion readClientMessageDataUnion(X11Input in, byte format) throws
      IOException {
    switch(format) {
      case 8:
        return new ClientMessageData8(in.readCard8(20));
      case 16:
        return new ClientMessageData16(in.readCard16(10));
      case 32:
        return new ClientMessageData32(in.readCard32(5));
      default:
        throw new IllegalArgumentException("format must be 8, 16, or 32. Got: " + format + ".");
    }
  }

  /**
   * 写入
   *
   * @param in in
   * @throws IOException 异常
   */
  void write(X11Output in) throws IOException;

  /**
   * 获取格式
   *
   * @return 获取到的格式
   */
  byte getFormat();
}
