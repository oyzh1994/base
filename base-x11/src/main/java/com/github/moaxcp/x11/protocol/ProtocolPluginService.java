package com.github.moaxcp.x11.protocol;

import java.util.*;

import static java.util.stream.Collectors.toList;

public class ProtocolPluginService {
  private final ServiceLoader<XProtocolPlugin> loader = ServiceLoader.load(XProtocolPlugin.class);
  private final List<XProtocolPlugin> activatedPlugins = new ArrayList<>();

  /**
   * 构造ProtocolPluginService实例
   */
  public ProtocolPluginService() {
    for(XProtocolPlugin plugin : loader) {
      if(plugin.getPluginName().equals("xproto")) {
        activatedPlugins.add(plugin);
        break;
      }
    }
  }

  /**
   * 获取列表LoadedPlugins
   *
   * @return 结果字符串
   */
  public List<String> listLoadedPlugins() {
    List<String> result = new ArrayList<>();
    for(XProtocolPlugin plugin : loader) {
      result.add(plugin.getPluginName());
    }
    return Collections.unmodifiableList(result);
  }

  /**
   * 获取loadedPlugin
   *
   * @param name 名称
   * @return 处理结果
   */
  public Optional<XProtocolPlugin> loadedPlugin(String name) {
    for(XProtocolPlugin plugin : loader) {
      if(plugin.getPluginName().equals(name)) {
        return Optional.of(plugin);
      }
    }
    return Optional.empty();
  }

  /**
   * 获取列表ActivatedPlugins
   *
   * @return 结果字符串
   */
  public List<String> listActivatedPlugins() {
    return activatedPlugins.stream()
        .map(XProtocolPlugin::getPluginName)
        .collect(toList());
  }

  /**
   * 判断是否activatePlugin
   *
   * @param name 名称
   * @param majorOpcode majorOpcode
   * @param firstEvent first事件
   * @param firstError first错误
   * @return 是否满足条件
   */
  public boolean activatePlugin(String name, byte majorOpcode, byte firstEvent, byte firstError) {
    Optional<XProtocolPlugin> find = getActivatedPlugin(name);
    if(find.isPresent()) {
      throw new IllegalStateException("Plugin \"" + name + " \" is already activated.");
    }

    Optional<XProtocolPlugin> loaded = loadedPlugin(name);
    if(loaded.isPresent()) {
      XProtocolPlugin plugin = loaded.get();
      plugin.setMajorOpcode(majorOpcode);
      plugin.setFirstEvent(firstEvent);
      plugin.setFirstError(firstError);
      activatedPlugins.add(plugin);
      return true;
    }
    return false;
  }

  /**
   * 获取ActivatedPlugin
   *
   * @param name 名称
   * @return 获取到的ActivatedPlugin
   */
  private Optional<XProtocolPlugin> getActivatedPlugin(String name) {
    // 入参为插件名（如 randr），而 getExtensionXName() 是扩展 X 名（如 RANDR，xproto 为空），两者不能混用
    return activatedPlugins.stream()
        .filter(p -> p.getPluginName().equals(name))
        .findFirst();
  }

  /**
   * 判断是否activatedPlugin
   *
   * @param name 名称
   * @return 是否满足条件
   */
  public boolean activatedPlugin(String name) {
    return getActivatedPlugin(name).isPresent();
  }

  /**
   * 获取majorOpcodeFor请求
   *
   * @param request 请求
   * @return 处理结果
   */
  public byte majorOpcodeForRequest(XRequest request) {
    return activatedPlugins.stream()
        .filter(p -> p.supportedRequest(request))
        .findFirst()
        .map(p -> {
          if (p.getPluginName().equals("xproto")) { //xproto
            return request.getOpCode();
          }
          return p.getMajorOpcode();
        })
        .orElseThrow(() -> new UnsupportedOperationException("Plugin missing or not activated for request. Could not find majorOpcode for request: " + request));
  }

  /**
   * 获取activePluginForMajorOpcode
   *
   * @param majorOpcode majorOpcode
   * @return 处理结果
   */
  public Optional<XProtocolPlugin> activePluginForMajorOpcode(byte majorOpcode) {
    return activatedPlugins.stream()
        .filter(p -> p.getMajorOpcode() == majorOpcode)
        .findFirst();
  }

  /**
   * 获取activePluginFor
   *
   * @param majorOpcode majorOpcode
   * @param minorOpcode minorOpcode
   * @return 处理结果
   */
  public Optional<XProtocolPlugin> activePluginFor(byte majorOpcode, byte minorOpcode) {
    return activatedPlugins.stream()
        .filter(p -> p.supportedRequest(majorOpcode, minorOpcode))
        .findFirst();
  }

  /**
   * 获取activePluginFor错误
   *
   * @param code 代码
   * @return 处理结果
   */
  public Optional<XProtocolPlugin> activePluginForError(byte code) {
    return activatedPlugins.stream()
        .filter(p -> p.supportedError(code))
        .findFirst();
  }

  /**
   * 判断是否generic事件数值
   *
   * @param number 数值
   * @return 是否满足条件
   */
  public boolean genericEventNumber(byte number) {
    return number == 35; //see xproto.xml
  }

  /**
   * 获取activePluginFor事件
   *
   * @param number 数值
   * @return 处理结果
   */
  public Optional<XProtocolPlugin> activePluginForEvent(byte number) {
    return activatedPlugins.stream()
        .filter(p -> p.supportedEvent(number))
        .findFirst();
  }
}
