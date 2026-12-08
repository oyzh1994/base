# legacy：已停用的驱动同名类补丁

这里的源码是 Java 驱动 4.7.2 的**同名类副本**（`com.mongodb.*`），曾经用于把 4.11 的
SOCKS5 代理能力反向移植进 4.7.2，并顺带修掉 `SocksSocket` 的 IPv6 ATYP bug
（`case IP_V6` 被写成了 `DOMAIN_NAME.getAddressTypeNumber()`）。

**已停用，不参与编译**（`src/legacy` 不是 Maven 的标准源码目录）。

## 为什么停用

同名类会随 base-mongodb.jar 进入应用类路径，并且**优先于驱动目录里的 jar** 被加载。
一旦用户在「驱动管理」里装 5.x（`ConnectionString#getMaxAdaptiveRetries` 是新增方法），
就会出现：

```
java.lang.NoSuchMethodError:
  'java.lang.Integer com.mongodb.ConnectionString.getMaxAdaptiveRetries()'
```

也就是说：这个补丁能救 4.7.2，却会**毒死**同进程里的新驱动，与「多版本线并存」直接冲突。

## 现在由谁取代

`cn.oyzh.mongodb.proxy`：

- `MongoProxySupport` 运行期探测驱动是否自带 `ProxySettings`，据此分派两条路径；
- 4.11+ 走官方入口（`MongoNativeProxy`，反射调 `applyToProxySettings`）；
- 4.11 之前走 `MongoLegacyProxy`，用自定义 `StreamFactoryFactory` 接管建连，
  不覆盖任何 `com.mongodb` 类，因此与任意驱动版本共存；
- 协议细节（SOCKS5 握手、HTTP CONNECT）复用 `base-common` 的 `ProxyUtil#createSocket`。

## 还剩什么价值

- 上游 `SocksSocket` 的 IPv6 ATYP bug 在 4.11.5 / 5.16.0 里仍未修复。若将来确实需要
  IPv6 目标 + SOCKS5 的组合，可以从这里的 `SocksSocket.java` 取修复写法，按目标驱动版本
  重新构建一个**独立的代理 socket 实现**（而不是覆盖驱动类）。

`src/legacy/test/java` 下的 `MongoCoreRegressionTest` 是当年为这些补丁类写的回归测试，
同样只作参考。
