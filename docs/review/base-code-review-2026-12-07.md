# base 仓库代码审查记录（2026-12-07）

## 1. 审查范围与基线

- 审查对象：`/Users/oyzh/IdeaProjects/oyzh/base` 仓库全部 10 个 Maven 模块。
- 重点审查：`base-common`、`base-event`、`base-i18n`、`base-pkg`、`base-ssh`、`base-store` 中的自有代码（`cn.oyzh.*`，约 380 个 Java 文件），以及模块级 POM/i18n 资源一致性。
- `base-mongodb`、`base-zookeeper` 为内联的第三方源码（如 `com.mongodb.*`、`org.apache.zookeeper.*`），第五轮按用户要求纳入审查，仅修确定性与规范化问题（详见第 2 节）。
- `base-mosh`、`base-x11` 经用户确认是自有实现（非第三方内联），本轮纳入审查与修复；x11 中 894 个手写/生成协议类仅针对确定性 bug 修复，不逐类重构。
- 基线：`mvn -o -q -DskipTests compile` 在改动前后均通过；i18n 8 种语言的 `base_i18n_*.properties` / `base_compound_*.properties` 键集合一致，无重复键。

## 2. 已修复的明确问题

| 模块/文件 | 位置 | 问题描述 | 修复方式 |
|---|---|---|---|
| base-common | `CollectionUtil.indexOf` | 条件写成 `index > 0`，索引 0 永远返回 null，与同类 `get` 方法不一致 | 改为 `index >= 0` |
| base-common | `CollectionUtil.split` | `limit <= 0` 时循环步长为 0，死循环；循环内重复复制原集合 | 抛 `IllegalArgumentException`，循环前只复制一次集合 |
| base-common | `CollectionUtil.removeRandom(List)` | 用 `list.remove(value)` 按值删除，重复元素时删除的不是随机索引位置的对象 | 改为 `list.get(index)` + `list.remove(index)` |
| base-common | `ArrayUtil.indexOf` | 数组为 null 时 NPE，与文档“越界返回 null”不符 | 增加 null 判断 |
| base-common | `ArrayUtil.contains` | 数组中含 null 元素时 `t.equals(obj)` 抛 NPE | 改为用非 null 的 `obj.equals(t)` |
| base-common | `ArrayUtil.join` | 用 `substring(1)` 去掉前缀，多字符分隔符会残留字符 | 按 `separator.length()` 截断；null/空数组返回空串 |
| base-common | `StringUtil.deleteLast(StringBuilder,String)` | 只 `deleteCharAt(lastIndexOf(str))`，删除多字符子串时残留 | 按完整子串区间删除 |
| base-common | `StringUtil.deleteLast(StringBuilder)` | 空 builder 抛 `StringIndexOutOfBoundsException` | 增加空判断 |
| base-common | `StringUtil.startWith` | 对 target 调 `toLowerCase()`，导致大小写敏感方法实际行为错乱（另有 `startWithIgnoreCase`） | 改为直接 `source.startsWith(target)` |
| base-common | `StringUtil.join` | 空集合时 `substring(space.length())` 抛异常；null 元素 NPE | 空集合返回空串；null 分隔符按空串处理；`append(o)` 支持 null 元素 |
| base-common | `StringUtil.count(String,String)` | 子串为空时 `indexOf("", index)` 不返回 -1，死循环 | 空子串返回 0 |
| base-common | `StringUtil.similarity` | 两串均为空时 `0/0` 得到 NaN | 返回 1.0 |
| base-common | `StringUtil.replaceNTimes` | `original` 为 null 时 NPE | 提前返回 null |
| base-common | `IOUtil.readBytes(String)` | `FileInputStream` 未关闭，文件描述符泄漏 | try-with-resources |
| base-common | `IOUtil.saveToFile` | 读取/写入异常时 `FileOutputStream` 未关闭 | try-with-resources |
| base-common | `PropertiesFile(String)` | 资源不存在时 `Properties.load(null)` NPE；流未关闭 | 抛带资源名的 `IOException`，并关闭流 |
| base-common | `ClassUtil.getInterfaces` | 接口或 Object 传入时 `getSuperclass()` 为 null，`do...while` 再次调用导致 NPE | 改为 null 安全的 `while` 循环 |
| base-common | `ClassUtil.scanClasses` | jar 分支判断 `name.charAt(0) != '/'` 跳过全部条目；目录项/`lastIndexOf('.')` 处理错误 | 过滤 `.class` 条目，按 `包名 + "/"` 计算类名 |
| base-common | `ReflectUtil.getField/getMethod` | 父类同名成员会覆盖子类已找到的结果 | 找到后立即终止向上查找 |
| base-common | `Competitor.tryLock/release` | 先判断容量再同步添加，存在竞态可超过 max；release 不唤醒等待线程 | 在 synchronized 内用 `wait(5)` 等待、`notifyAll()` 唤醒，中断返回 false |
| base-common | `Pool.borrowObject/returnObject` | 等待借用时持有 `listLock` 自旋，导致 `returnObject` 永远拿不到锁，形成活锁 | 改用 `wait(5)` 释放锁，归还时 `notifyAll()` |
| base-common | `TextUtil.isBinaryStr` | 正则 `\\+$` 只匹配以 `+` 结尾的字符串，无法识别二进制 | 检测 NUL、U+FFFD 与非文本控制字符 |
| base-common | `TextUtil.getDisplayLen/beautifyFormat` | 中文按 1.5 宽截断、组合符未处理、无条件追加 tab 和行尾空格，与既有 `TextUtilFormatTest` 期望不符 | 按 code point 计算终端宽度（CJK/补充平面=2、组合符=0），改用空格对齐且末列不留尾随空格 |
| base-common | `H2Test` / `CompressTest` / `base-common/pom.xml` | 测试硬编码 Windows `d://` 路径、开发者桌面路径，且缺少 JDBC 驱动；全量测试必然失败 | 改用临时目录并补 `h2`、`sqlite-jdbc` 测试依赖，测试内自带建表/写入/断言 |
| base-i18n | `I18nResourceBundle` 三个资源缓存 | 全局单例使用普通 `HashMap`，多线程切换/读取区域时存在数据竞争 | 改为 `ConcurrentHashMap` |
| base-i18n | `HttpGet.get` | 定义了 `SOCKET_TIMEOUT` 但只设置连接超时，读取可能无限阻塞 | 同时设置 `readTimeout` |
| base-store | `JdbcUtil.toBytes` | 对同一个 Blob 调用两次 `getBinaryStream()`，第二个流未关闭 | 复用同一个流并 try-with-resources 关闭 |
| base-common | `Const.DATE_FORMAT` / `DATE_TIME_FORMAT` | 两个常量格式与命名相反，且与 `DateHelper` 的同名常量冲突；easyshell 8 处调用实际需要完整日期时间 | 按 `DateHelper` 语义统一：`DATE_FORMAT=yyyy-MM-dd`、`DATE_TIME_FORMAT=yyyy-MM-dd HH:mm:ss.SSS`，新增 `TIME_FORMAT=HH:mm:ss.SSS`；easyshell 调用改为 `DATE_TIME_FORMAT`，fx-base 无引用 |
| base-common | `ClassUtil.scanClasses` | `JarURLConnection.getJarFile()` 句柄未关闭；直接关闭共享缓存对象又会影响 URLClassLoader | `setUseCaches(false)` 取独立 JarFile 后 try-with-resources 关闭，并用 jar 扫描回归测试验证关闭后类加载仍正常 |
| base-i18n | `I18nLocales` | 未知区域固定回退到首项简体中文，可能掩盖配置错误 | 未知区域按 JVM 默认 Locale 解析（精确匹配 + 语言级匹配），默认环境也不支持时才用首项兜底 |
| base / fx-base / easyshell | 无参 `toLowerCase()` / `toUpperCase()` | 默认 Locale 下土耳其语 `i`→`İ`，影响 SQL 关键字、文件后缀、i18n 拼接等 | 自有代码 443 处改为 `Locale.ROOT`（base 39 / fx-base 31 / easyshell 373），跳过内联第三方模块与注释 |
| base-common | `Const` / `DateHelper` 静态 `SimpleDateFormat` | `public static final` 字段被多线程并发 format/parse，内部 Calendar/NumberFormat 状态可能错乱 | 新增 `ThreadSafeSimpleDateFormat`（同步 format/parse/clone/时区/宽松模式）替换全部静态实例，字段类型与 API 保持不变，补 8 线程并发回归测试 |
| base-common | `NumberUtil.checkBound` | 端点相交返回 false，且同起点区间（如 `[0,10]` 与 `[0,5]`）误判不相交 | 改为标准闭区间相交判断，先归一化端点顺序，再 `max(low) <= min(high)` |
| base-common | `TextUtil.detectType(byte[])` | `new String(bytes)` 依赖平台默认字符集，误判文本/二进制 | 严格 UTF-8 解码（跳过 BOM），失败再试 GB18030，仍失败直接返回二进制类型 2 |
| base-i18n | `I18nResourceBundle.getKeys()` | 返回 `nextElement()` 为 null 的空枚举，违反 `Enumeration` 契约 | 汇总当前区域 `base_i18n`/`base_compound`/`i18n` 三个资源包的键返回枚举，缺失资源包跳过 |
| base-i18n | `I18nGenerator` / `cn.oyzh.i18n.baidu.*` | 仅被测试使用的百度翻译与资源生成器打进主产物，且 `HttpGet` 信任所有 TLS 证书 | 四个类整体移到 `base-i18n/src/test/java`，主产物不再包含；生成器用例加 `@Ignore`，不再随测试运行改写源码资源 |
| base / fx-base / easyshell | `String.format(...)` | 未显式 Locale，数字/十六进制/小数点格式依赖默认环境 | 自有代码 167 处补 `Locale.ROOT`（base 19 / fx-base 75 / easyshell 73），已显式 Locale 的调用保持不变 |
| base-x11 | `DisplayName(String)` | `indexOf('.')` 从串首查找，主机名含点（如 `127.0.0.1:2.3`）时索引落在冒号前，`substring` 越界 | 从冒号之后开始查找点号 |
| base-x11 | `ProtocolPluginService.getActivatedPlugin` | 用 `getExtensionXName()`（如 `RANDR`/空串）与插件名（如 `randr`）比较，导致已激活插件永远查不到、可重复激活 | 改为比较 `getPluginName()` |
| base-x11 | `XAuthority.getAuthority` | 同一 Xauthority 文件按 family+地址匹配，完全忽略 displayNumber，可能取错 cookie | 非 WILD 分支增加 displayNumber 相等判断 |
| base-x11 | `X11BigEndianInputStream.readString8/readPad` | 单次 `read()` 允许短读，网络流下截断；`readPad` 首次返回 -1 时 `sum=-1` 会错误循环 | 改用 `readFully` 读满指定长度 |
| base-x11 | `X11LittleEndianInputStream.readInt16/32/64/readFloat/readDouble/readString8/readPad` | `readNBytes` 忽略返回值，数据不足时继续使用上次 buffer 残留内容 | 检查返回值，不足抛 `EOFException` |
| base-mosh | `MoshServerSession` 构造函数 | 构造中途抛异常时 `DatagramSocket` 未关闭（客户端同类代码已关闭） | try/catch 中关闭 socket 后重抛 |
| base-event | `EventBus.post` async 分支 | 异步路径调用语义为“同步执行”的 `TaskManager.startSync` | 改为 `TaskManager.startAsync`，补异步线程回归测试 |
| base-common / base-store / base-ssh / base-mosh | 手写判空 | `x == null \|\| x.isEmpty()`、`x == null \|\| x.length == 0` 等重复实现，与 base-common 工具类职责重复 | 业务代码统一改用 `StringUtil.isEmpty/isNotEmpty`、`CollectionUtil.isEmpty/isNotEmpty`、`ArrayUtil.isEmpty/isNotEmpty`；工具类自身实现保留；`ArrayUtil` 补 `byte[]/int[]/char[]/long[]` 原始类型重载 |
| base-mongodb | `SocksSocket.sendConnect` | IPv6 分支把 SOCKS5 ATYP 写成 `DOMAIN_NAME`(0x03)，但随后发送的是 16 字节裸 IPv6 地址；代理会把首字节误当域名长度，IPv6 目标经 SOCKS 代理必失败（该 bug 上游 4.11.5/5.0.0 亦存在） | 改为 `IP_V6.getAddressTypeNumber()`(0x04)；用本地假 SOCKS 代理回归测试断言 CONNECT 请求 ATYP 字节 |
| base-zookeeper | `ZooKeeper.ZKWatchManager.materialize` (`NodeDeleted`) | `Set<Watcher> list = existWatches.remove(path)` 后，if 内又调用 `existWatches.remove(path)`（返回 null），导致删除节点时 exists watcher 永远丢失（注入式 bug，与上游 3.5.7 `addTo(list, result)` 不符） | 改为 `addTo(list, result)`；反射构造 existWatches 的回归测试验证 watcher 被触发，并验证回退后测试确实失败 |
| base-mongodb / base-zookeeper | Locale 敏感操作 | 内联源码中存在无 Locale 的 `toLowerCase()/toUpperCase()` 与 `String.format(...)`（如 `participant`/`true` 比较、C 宏生成）；土耳其语环境下 `i→İ/ı` 会破坏协议选项与代码生成 | 26 个文件补 `Locale.ROOT`；已有 `Locale.ENGLISH` 的调用保持不变 |
| base-mongodb / base-zookeeper | 手写判空 | `x == null \|\| x.isEmpty()` / `x.length == 0` 与 base-common 工具类职责重复 | 8 处改为 `ArrayUtil.isEmpty` / `CollectionUtil.isEmpty`；base-mongodb 新增 base-common 依赖 |
| base-common | `IOUtil.closeAsync` | 无条件用虚拟线程关闭任意 `AutoCloseable`，线程绑定资源（JavaFX/部分 JDBC）可能在错误线程关闭 | 智能分流：新增 `ThreadAffineCloseable` 标记接口，声明 `closeExecutor()` 的资源投递到指定执行器；执行器拒绝时同步兜底；普通资源维持虚拟线程。easyshell 26 个调用点经核查安全，零改动 |
| base-x11 | `X11BigEndianInputStream` / `X11LittleEndianInputStream.peekByte/peekWith` | 读取或 consumer 抛异常时未 `reset()`，流位置停留在 peek 消耗后，污染后续读取 | try-finally 保证复位；补 consumer 抛异常后流位置正确的回归测试 |
| fx-db / easyshell（第八轮，拉取新提交后补漏） | `DBTrigger` / `DBRoutineParam` / `DBIndex` / `MariadbEventSqlGenerator` / `MysqlEventSqlGenerator` | 拉取上游新提交后带入的无 Locale `toUpperCase()`：`f6bd7f8f18`（19:19）引入 2 处源码（Event SQL 的 `status.toUpperCase()`），fx-db 旧代码另有 4 处漏网；默认 Locale 下土耳其语 `i→İ` 破坏 SQL 关键字/枚举匹配 | 6 处统一补 `Locale.ROOT`；三仓库源码遗留无参大小写降为 0 |
| base-common | `DateUtil` / `LocalDateTimeUtil` | `new SimpleDateFormat(format)` / `ofPattern(format)` 未显式 Locale，泰语环境 `yyyy` 变佛历 +543、阿拉伯语用本地数字 | 补 `Locale.ROOT`；HTTP 日期 `EEE/MMM` 场景 ROOT 下等价英文缩写，不破坏解析 |
| fx-rdp | `NTLMState` / `Secure` / `ISO` / `FxRdpInput` / `FixedClipChannel` 等 | NTLM 密码/用户名大写、hex 字符串、os.name/clipboard 格式名用默认 Locale，土耳其语 `i→İ` 破坏哈希与匹配；大量 `String.format` 无 Locale | 协议级大小写与格式化统一 `Locale.ROOT` |
| easyshell | SQL/ISO/文件日期格式化 | Oracle/DB2/H2/SQLite/Mongo 数据导入导出的 `DateTimeFormatter`/`SimpleDateFormat` 无 Locale，非数字环境下产生本地化数字/历法破坏机器解析 | 机器消费的日期格式补 `Locale.ROOT`；UI 展示控件保留默认 Locale |

## 3. 回归测试与验证

- 本轮新增测试：
  - `base-event/src/test/java/cn/oyzh/event/test/EventBusAsyncTest.java`（1 用例）：验证 `EventConfig.ASYNC` 分支在后台线程执行且不在调用线程同步运行。
  - `base-x11/src/test/java/com/github/moaxcp/x11/protocol/X11CoreRegressionTest.java`（7 用例）：覆盖含点主机名解析、小端流截断/完整读取、字节序、Authority 按 displayNumber 匹配。
  - `base-mosh/src/test/java/org/mosh4j/core/MoshCoreRegressionTest.java`（6 用例）：覆盖 nonce 方向/序号、重放窗口、分片编解码（单/多分片）、密钥 Base64、帧缓冲状态往返。
- 第五轮新增：`base-mongodb/src/test/java/com/mongodb/internal/connection/MongoCoreRegressionTest.java`（2 用例，SOCKS5 IPv6 ATYP + 连接串解析 Locale 独立）、`base-zookeeper/src/test/java/org/apache/zookeeper/ZookeeperCoreRegressionTest.java`（1 用例，NodeDeleted 触发 exists watcher，已验证可捕获注入 bug）。
- 新增 `base-common/src/test/java/cn/oyzh/common/test/CodeReviewRegressionTest.java`，覆盖集合/数组/字符串边界、IO、反射、类扫描、并发竞争器与对象池等待、二进制文本检测、资源缺失报错、日期常量语义、Locale 大小写、jar 句柄关闭、闭区间相交、字节编码探测、共享日期格式并发安全共 18 个用例。第六轮新增 3 个 `closeAsync` 智能分流用例（线程绑定资源走声明执行器、执行器拒绝时同步兜底、普通资源维持虚拟线程），现共 21 用例。
- 新增 `base-i18n/src/test/java/cn/oyzh/i18n/test/I18nLocalesTest.java`（2 用例）与 `I18nResourceBundleTest.java`（1 用例），覆盖区域回退与 `getKeys()` 枚举契约。
- `I18nGeneratorTest` 加 `@Ignore`，全量测试显示为 1 skipped，不再改写源码 properties。
- 修改 `TextUtilFormatTest`、`H2Test`、`CompressTest` 所暴露的实现/测试环境问题，使原有用例可执行。
- 第八轮（提交前审查，拉取新提交后）：
  - 核对三仓库 reflog：base/fx-base/easyshell 均有 `merge origin/master: Fast-forward`，确认存在拉取新提交；逐一核对第 2 节全部关键修复点 `ThreadAffineCloseable`、`ThreadSafeSimpleDateFormat`、SOCKS5 IPv6 ATYP、ZK exists watcher、X11 peek try-finally、`EventBus.startAsync` 及 8 个新增回归测试类，均完整保留，未被覆盖。
  - 发现 easyshell 新提交 `f6bd7f8f18` 带入 2 处无 Locale `toUpperCase()`（Event SQL generator），fx-db 旧代码另有 4 处漏网，共 6 处补齐 `Locale.ROOT`；三仓库源码无参大小写/无 Locale `String.format`/日期格式遗留均为 0。
  - 还原 easyshell 6 个 `i18n_*.properties` 的纯时间戳改动（生成器副作用，非业务改动）。
  - 用户确认问题 11 标记为不处理。
- 第七轮验证结果：
  - `base-x11`：`X11CoreRegressionTest` 9/9 通过（含新增 `peekWithResetsStreamWhenConsumerThrows`）。
  - 问题15 补齐：base-common 日期工具类、x11/zookeeper 动态格式串、fx-rdp 协议大小写 + 27 文件 `String.format`、easyshell 14 文件机器消费日期格式，全部编译通过。
  - base 全量 `mvn -o test` **BUILD SUCCESS**；base/fx-base install；easyshell `compile`/`test-compile` **BUILD SUCCESS**；三仓库 `git diff --check` 通过。
- 第六轮验证结果：
  - `CodeReviewRegressionTest` 21/21 通过（含 3 个 `closeAsync` 智能分流新用例）。
  - 复核问题15：mongodb/zookeeper 源码已无无参 `toLowerCase()/toUpperCase()`、`String.format("...")` 残留；问题16：两个 X11 输入流构造时均在底层不支持 mark 时垫 `BufferedInputStream`。
  - easyshell 26 个 `closeAsync(this.client)` 调用点扫描：`Shell*Client.close()` 方法体内 0 处直接 UI 操作，状态变更经 `FXEventBus`（默认 `async+fxThread`）切回 FX 线程，维持虚拟线程关闭安全。
- 第五轮验证结果：
  - `base-mongodb`：`MongoCoreRegressionTest` 2/2 通过（SOCKS5 IPv6 ATYP、Locale 独立解析）。
  - `base-zookeeper`：`ZookeeperCoreRegressionTest` 1/1 通过，且回退修复后测试确实失败（Failures: 1）。
  - `base-x11`：`X11CoreRegressionTest` 含新增 `peekWorksOnNonMarkableStream`，通过。
  - 三轮 `mvn -o test` 全仓库通过；三仓库 `git diff --check` 通过。
- 第四轮验证结果：
  - `mvn -o test`（base 全仓库）：**BUILD SUCCESS**，base-event 1/1、base-i18n 4/4（1 skipped）、base-mosh 6/6、base-x11 7/7、base-pkg 64/64、base-store 34/34（1 skipped）。
  - base / fx-base 依次 install 后，easyshell `compile` 与 `test-compile` 通过（见第 5 节备注）。
- 第三轮验证结果：
  - `mvn -o -q -pl base-common -Dtest=CodeReviewRegressionTest test`：18/18 通过。
  - `mvn -o -q -pl base-i18n -Dtest=I18nLocalesTest,I18nResourceBundleTest test`：3/3 通过。
  - `mvn -o test`：全仓库 BUILD SUCCESS；i18n 生成器 1 skipped，properties 无改动。
  - base / fx-base 依次 install 后，easyshell `compile` 与 `test-compile` 通过。
- 第二轮验证结果：
  - `mvn -o -q -pl base-common -Dtest=CodeReviewRegressionTest test`：通过（15/15）。
  - `mvn -o -q -pl base-i18n -Dtest=I18nLocalesTest test`：通过（2/2）。
  - `mvn -o -q test`：全仓库通过。
  - `mvn -o -q -DskipTests install`：base 产物已安装，供 fx-base / easyshell 编译使用。
- 首轮验证结果：
  - `mvn -o -q -DskipTests compile`：通过（改动前后均通过）。
  - `mvn -o -pl base-common -Dtest=TextUtilFormatTest,CodeReviewRegressionTest test`：14/14 通过。
  - `mvn -o -pl base-common test`：修复后 114/114 通过（修复前为 2 failures + 3 errors）。
  - 安装 `base-common`/`base-i18n` 后运行 `base-event`、`base-pkg`、`base-store`、`base-ssh`：全部通过（`base-store` 34 个用例、1 skipped）。
  - 最终 `mvn -o -q test`：全仓库 11 个模块全部通过。

## 4. 存疑 / 待确认事项（未修改）

1. ~~**`Const.DATE_FORMAT` 与 `Const.DATE_TIME_FORMAT` 命名和格式相反**~~：**本轮已处理**，按 `DateHelper` 语义统一并同步 easyshell 下游调用，见第 2 节。
2. ~~**静态 `SimpleDateFormat` 线程安全隐患**~~：**已处理**，静态实例改为线程安全的 `ThreadSafeSimpleDateFormat`，公开字段类型不变，见第 2 节。
3. ~~**`NumberUtil.checkBound` 端点是否算相交**~~：**已处理**，统一为闭区间相交（含端点），见第 2 节。
4. ~~**`TextUtil.detectType(byte[])` 使用平台默认字符集解码**~~：**已处理**，改为 UTF-8/BOM + GB18030 严格解码，失败判为二进制，见第 2 节。
5. ~~**`StringUtil.upperFirst/lowerFirst/toUpperCase/toLowerCase` 使用默认 Locale**~~：**本轮已处理**，统一为 `Locale.ROOT`，并覆盖三个仓库自有代码中的同类调用，见第 2 节。
6. ~~**`I18nLocales` 未知区域回退到首项（简体中文）**~~：**本轮已处理**，改为回退用户默认 Locale，仅默认环境也不支持时用首项兜底，见第 2 节。
7. ~~**`I18nResourceBundle.getKeys().nextElement()` 返回 null**~~：**已处理**，返回三个资源包键集合的枚举，见第 2 节。
8. ~~**`HttpGet` 信任所有 TLS 证书**~~：**已处理**，生成器与 `baidu` 包整体移到测试源码并忽略生成器用例，主产物不再包含该实现，见第 2 节。
9. ~~**`ClassUtil.scanClasses` 的 JarFile 未关闭**~~：**本轮已处理**，用 `setUseCaches(false)` 取得独立句柄后关闭，并用回归测试验证不影响 URLClassLoader，见第 2 节。
10. ~~**`EventBus.post` 的 async 分支调用 `TaskManager.startSync`**~~：**已处理**，显式改为 `startAsync`，补异步线程回归测试，见第 2 节。
11. ~~**`base-pkg` 缓存管理器大量空 catch + sleep**~~：**用户确认不处理**，是 jar 启动器的 best-effort 设计（异常抛出也无法处理），保持原样。
12. ~~**`IOUtil.closeAsync` 用虚拟线程关闭任意 `AutoCloseable`**~~：**第六轮已处理**，改为智能分流——普通资源维持虚拟线程异步关闭（避免阻塞 UI 线程）；新增 `ThreadAffineCloseable` 标记接口，线程绑定资源声明 `closeExecutor()` 后投递到指定线程关闭，执行器拒绝任务时同步兜底。经核查 easyshell 现有 26 个调用点关闭的 `Shell*Client.close()` 不直接操作 UI（状态事件经 `FXEventBus` 切回 FX 线程），保持原行为且零改动，见第 2 节。
13. ~~**`base-mongodb`、`base-zookeeper` 内联第三方模块未审查**~~：**第五轮已处理**，对上游源码做去注释 diff 定位并完成确定性修复（SOCKS5 IPv6 ATYP、ZK exists watcher 丢失），其余差异均为版本漂移/日志本地化，见第 2 节。

16. ~~**x11 `peekWith` 依赖底层流 mark/reset**~~：**第五轮 wrap + 第七轮异常安全**：两个流构造函数在底层不支持 mark 时自动包 `BufferedInputStream`；第七轮进一步用 try-finally 保证 `peekByte`/`peekWith` 在读取或 consumer 抛异常时也复位，避免流位置污染，补 `peekWithResetsStreamWhenConsumerThrows` 回归测试。
17. **`LittleEndian.write(double)` 将 NaN 规范化**：`write(double)` 用 `Double.doubleToLongBits`（会折叠 NaN），而 `write(float)` 用 `floatToRawIntBits` 保留原始位；X11 协议基本不传 NaN，属低风险不对称，记录待确认。
18. **`FragmentCodec.decode` 每个新指令 id 清空其他 assembly**：收到新的 instruction id 时 `assemblies.keySet().removeIf(k -> k != currentId)`，多线程/乱序到达的多指令分片会互相挤掉；当前发送端每条指令用单分片（encodeSingle），未触发，记录待确认。
14. ~~**i18n 生成器测试会改写资源文件头部时间戳**~~：**已处理**，生成器用例加 `@Ignore` 仅手工执行，全量测试不再改写 properties，见第 2 节。
15. ~~**`String.format` 等格式化未显式 Locale**~~：**已处理 + 第七轮补齐遗漏**，自有代码 167 处补 `Locale.ROOT`；第七轮扩大扫描新覆盖：fx-rdp 协议级大小写（`NTLM` 哈希、`workstation`、hex、`os.name`、clipboard 格式名）、动态格式串 `String.format(message,args)`、`SimpleDateFormat`/`DateTimeFormatter` 无 Locale（base 日期工具类、X11/zookeeper、easyshell 机器消费的 SQL/ISO/文件日期），共 3 仓库约 100 处。UI 日期控件（`DateTextField` 等）按本地化展示语义保留默认 Locale；已带 `Locale.US/ENGLISH` 的 HTTP 日期格式保持不变。

## 5. 备注

- 第八轮用户已授权提交：base / fx-base / easyshell 三仓库分别提交，审查文档与各仓工作日志随对应改动纳入。
- 拉取新提交后已复核全部关键修复与回归测试均未被覆盖，并补齐新提交带入的 6 处 Locale 遗漏、还原 properties 时间戳噪音。

## 6. 本轮未处理项（按用户指示或待确认）

| 编号 | 问题 | 状态 |
|---|---|---|
| ~~11~~ | ~~`base-pkg` 缓存管理器大量空 catch + sleep~~ | **用户明确不处理**（jar 启动器 best-effort 设计） |
| ~~12~~ | ~~`IOUtil.closeAsync` 用虚拟线程关闭任意 `AutoCloseable`~~ | 第六轮已处理：智能分流 + `ThreadAffineCloseable` 标记接口 |
| 17 | `LittleEndian.write(double)` NaN 规范化不对称 | X11 协议基本不传 NaN，低风险，待确认 |
| 18 | `FragmentCodec.decode` 新 id 清空其他 assembly | 当前单分片发送不触发，多分片乱序场景待确认 |

其余编号（1–10、13–16）均已处理，详见第 2 节。
