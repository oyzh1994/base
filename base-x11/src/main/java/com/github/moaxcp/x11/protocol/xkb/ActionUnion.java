package com.github.moaxcp.x11.protocol.xkb;

import com.github.moaxcp.x11.protocol.X11Input;
import com.github.moaxcp.x11.protocol.X11Output;
import com.github.moaxcp.x11.protocol.XObject;
import java.io.IOException;

public interface ActionUnion extends XObject {
  /**
   * 读取ActionUnion
   *
   * @param in in
   * @return 处理结果
   * @throws IOException 异常
   */
  static ActionUnion readActionUnion(X11Input in) throws IOException {
    return null;
  }

  /**
   * 写入
   *
   * @param out out
   * @throws IOException 异常
   */
  void write(X11Output out) throws IOException;
}
