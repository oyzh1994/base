# Windows ARM64 JavaFX Media Native 构建与打包方案

本文记录 `base-pkg` 如何在 Windows ARM64（WinARM64 / woa64）环境下为 `javafx.media` 提供可用的 native 实现，以及这套方案为什么绕开了官方 JDK 中“API 存在、native 为空/不可用”的问题。

本文只描述通用机制，不绑定任何具体业务项目。最终交付物是 5 个 ARM64 DLL，放在 base-pkg 的资源目录中，由 WinARM 打包流程在 JDK jmod 没有 native 库时自动回退使用。

## 1. 结论摘要

JavaFX 的 `javafx.media` 在 Windows ARM64 上通常只有 Java API，缺少真正可加载的 native 后端：

- `new Media(uri)` 有时能构造成功，只能说明 classes 可用；
- `new MediaPlayer(media)` 会触发 native 加载，随后出现 `UnsatisfiedLinkError`、`no ... in java.library.path`，或 `glib-lite.dll` 相关启动失败；
- 官方分发中 `javafx.media` 的 WinARM64 native 长期缺失或不完整，单纯 Maven/Gradle 编译通过并不代表功能可用。

本方案的做法是：

1. 在 WinARM64 真机上用 MSVC ARM64 工具链编译 OpenJFX media 的 native 层；
2. 不强行编译 OpenJFX 内置的 libffi，而是使用 GStreamer ARM64 SDK 自带的 `ffi.lib` 和头文件；
3. 仅编译 JavaFX 自己的 glib-lite、gstreamer-lite、fxplugins、jfxmedia 胶水层；
4. 得到 5 个 PE Machine 为 `0xaa64` 的 DLL；
5. 把它们作为 base-pkg 的通用内置资源，在 WinARM 打包时自动回退；
6. 用 jlink runtime + `MediaPlayer` 播放冒烟验证，而不是只验证 API 编译。

最终 5 个 DLL：

| DLL | 大小 | PE Machine |
|---|---:|---|
| `jfxmedia.dll` | 127,488 | `0xaa64` |
| `fxplugins.dll` | 140,800 | `0xaa64` |
| `gstreamer-lite.dll` | 1,095,680 | `0xaa64` |
| `glib-lite.dll` | 367,616 | `0xaa64` |
| `ffi-7.dll` | 47,616 | `0xaa64` |

对应 SHA-256：

```text
d1532b3116500a600fcddbd6104b62bcb07c94547e5602485e7e5c3f8131bdcd  ffi-7.dll
300adce0a65ab656fe4e1eb990c8b01dd7655fe09ab5e11fc96bc14fdc0e427c  fxplugins.dll
2bc4421a4e38196a5d9b531ee71bc41d4e1e08a1fed0a1a11a471785e5a3f95c  glib-lite.dll
7ec09cdeccec1eb8a7cfb177de96dfc16a5909b2fa7a7eb2c45cdc4df6eeae6d  gstreamer-lite.dll
2947589db1b60aec64d78eb3a7e2141ca14408892c9621740c2553c32fc29e90  jfxmedia.dll
```

## 2. 架构背景

`javafx.media` 的 native 栈不是单个 DLL，而是一组互相依赖的库：

```text
Java API (javafx.media classes)
        |
   jfxmedia.dll            JNI 入口
        |
   fxplugins.dll           插件封装
        |
 gstreamer-lite.dll        GStreamer 裁剪运行时
        |
   glib-lite.dll           GLib/GObject 裁剪运行时
        |
     ffi-7.dll             libffi，GObject 闭包依赖
        |
 VCRUNTIME140.dll / MSVCP140.dll / api-ms-win-crt-*.dll
```

因此“能编译 Java 层”与“MediaPlayer 能播放”是两件完全不同的事。必须让整条 DLL 链在 Windows 的 DLL 搜索路径中可用，并且每个 DLL 的 ABI、架构、导入符号都一致。

## 3. 编译环境

实际成功环境：

- 主机：Windows ARM64
- OpenJFX 源码：JavaFX 27.0.1
- 构建 JDK：BellSoft Liberica JDK 25 ARM64（Gradle 9.2 可用）
- 目标 JDK：BellSoft Liberica JDK 27+36 full ARM64
- MSVC：`14.44.35207`，ARM64 target
- Windows SDK：`26100`
- Cygwin：`make`、`cygpath`、`makedepend`
- GStreamer SDK：`1.28.9` MSVC ARM64

典型构建命令：

```bat
set JAVA_HOME=C:\path\to\bellsoft-jdk25-arm64
set PATH=C:\cygwin64\bin;%JAVA_HOME%\bin;%PATH%
cd /d C:\path\to\openjfx
call gradlew.bat ^
  -PCOMPILE_MEDIA=true ^
  -PCOMPILE_TARGETS=win ^
  -PCOMPILE_WEBKIT=false ^
  --no-daemon ^
  :media:buildNative :media:jar
```

成功日志应包含：

```text
> Task :media:buildNativeTargets
BUILD SUCCESSFUL
GRADLE_EXIT=0
```

## 4. 根因分析

### 4.1 官方 JDK 的 media native 缺口

WinARM64 JDK 中 `javafx.media` 通常只有 API classes。解压 jmod 后，`lib` 目录可能不存在，或者没有可用的 native 库。

这会导致：

```text
no glib-lite in java.library.path
```

或者加载 `jfxmedia.dll` 后继续加载依赖时失败。

### 4.2 OpenJFX 构建脚本没有完整覆盖 WinARM64

需要修正的点包括：

1. `buildSrc/win.gradle` 中 `CPU_BITS` 只区分 x64/x86，没有 arm64；
2. native Makefile 默认链接 `-MACHINE:x64`；
3. Cygwin/Git Bash 混用导致 `cygpath`、`cp`、绝对路径语义不一致；
4. jfxmedia 构建找不到 `Depend.mak`；
5. 链接器会调用 GNU `link` 而不是 MSVC `link.exe`；
6. `ColorConverter.c` 的 SSE2 分支在 ARM64 上仍然启用，包含只适用于 x86/x64 的头文件；
7. glib/gobject 错误引用 x64 的 libffi include 目录，导致 `ffi_cif` / `ffi_closure` 结构体布局与 ARM64 `ffi-7.dll` 不一致；
8. GStreamer/fxplugins 子 Makefile 的目标路径与 `.PHONY` 用法导致 `No rule to make target libgstreamer.lib`。

### 4.3 内置 libffi 不适合直接硬编

OpenJFX 自带的 libffi 源码走 aarch64 时缺 Windows ARM64 后端，尝试硬编会遇到连锁问题：

- `ffi_closure` 没有 `ftramp`；
- `ffi_cif` 没有 `is_variadic`；
- 编出来的是 SYSV ABI 符号，如 `ffi_call_SYSV`、`ffi_closure_SYSV`；
- 与 Windows ARM64 SDK 的 `ffi-7.dll` ABI 不匹配。

最终崩溃点表现为：

```text
Exception code: 0xc0000409
Faulting module: glib-lite.dll
Fault offset: brk #0xF003
```

这是典型的栈/GS cookie 或 ABI 不一致失败，不是 Java 层问题。

## 5. 采用的编译路线

原则：**只编译 JavaFX 自己的胶水层，libffi 直接复用 GStreamer ARM64 SDK 的二进制和头文件。**

### 5.1 关键补丁清单

以下补丁是在 OpenJFX 源码上做的，用于产出 DLL；它们不是 base-pkg 运行时代码的一部分。

#### `buildSrc/win.gradle`

```groovy
def CPU_BITS = IS_AARCH64 ? "arm64" : (IS_64 ? "x64" : "x86")
```

编码问题：

```groovy
CL="/utf-8"
```

PATH 需要让 Cygwin 工具优先，避免 Git Bash 的 `cygpath` / `cp` 语义混入：

```groovy
"PATH" : "C:/cygwin64/bin;" + WINDOWS_VS_PATH + ";C:/Program Files/Git/usr/bin",
```

#### `build.gradle`

Win 目标 native 构建传：

```groovy
LINKER=msvc-link
```

避免 Makefile 调用到 GNU coreutils 的 `link`。

`msvc-link` 是 Cygwin bin 下的 shell wrapper：

```sh
#!/bin/sh
exec "C:/Program Files (x86)/Microsoft Visual Studio/2022/BuildTools/VC/Tools/MSVC/14.44.35207/bin/Hostarm64/arm64/link.exe" "$@"
```

#### `modules/javafx.media/src/main/native/jfxmedia/projects/win/Makefile`

依赖目录加入对象目录：

```make
DEP_DIRS = $(BUILD_DIR) $(OBJBASE_DIR) $(OBJ_DIRS)
```

链接架构：

```make
LDFLAGS += -MACHINE:ARM64
```

#### `modules/javafx.media/src/main/native/jfxmedia/Utils/ColorConverter.c`

ARM64 禁用 SSE2：

```c
#if defined(TARGET_OS_MAC_ARM64) || defined(_M_ARM64)
#define ENABLE_SIMD_SSE2 0
#endif
```

#### `modules/javafx.media/src/main/native/gstreamer/projects/win/glib-lite/Makefile`

`FFI_TARGET` 改用 GStreamer SDK ARM64 的 `ffi.lib`。

#### `modules/javafx.media/src/main/native/gstreamer/projects/win/glib-lite/Makefile.gobject`

ARM64 include 必须指向：

```make
INCLUDES += -I$(LIBFFI_DIR)/include/win/arm64
```

不能再使用 `include/win/x64`，否则 ABI 会错位。

同时从 glib/gmodule/gobject/gthread 相关 Makefile 中删除：

```text
-DFFI_STATIC_BUILD
```

否则 SDK `ffi-7.dll` 的导出符号会被当成静态 extern，链接时出现大量 `ffi_type_*` unresolved。

#### GStreamer/fxplugins Makefile

把目标改成绝对路径，并避免把真实文件目标标成 `.PHONY`：

```make
MODULES = $(addprefix $(BUILD_DIR)/,$(GSTREAMER_TARGET) $(GSTPLUGINS_TARGET))
$(BUILD_DIR)/$(GSTREAMER_TARGET):
	$(MAKE) TARGET=$@ -f Makefile.gstreamer
```

`LIBS` 直接使用 `$(MODULES)`，不要再额外 `addprefix $(BUILD_DIR)/`，否则会出现双重路径：

```text
.../Release//cygdrive/c/.../libgstreamer.lib
```

### 5.2 为什么不用 patched jmod 作为长期方案

构建过程中可以生成一个 patched `javafx.media.jmod`，把 5 个 DLL 注入 `lib/`，用于验证 jlink 路径。

但 base-pkg 最终不采用这个方案，原因是：

- jmod 与 JDK 版本强耦合；
- 分发 patched jmod 会增加维护成本；
- graphics 已经在用“资源目录回退”的模式，media 与它保持一致更简单；
- stock jmod + 外部 DLL 目录已经通过真机播放验证。

## 6. base-pkg 集成方案

### 6.1 资源布局

```text
base-pkg/src/main/resources/jfx/libs/windows_arm64/javafx-graphics/
base-pkg/src/main/resources/jfx/libs/windows_arm64/javafx-media/
```

media 目录包含：

```text
jfxmedia.dll
fxplugins.dll
gstreamer-lite.dll
glib-lite.dll
ffi-7.dll
```

### 6.2 回退逻辑

`WoaUtil.getJfxLibPath(mod, jdkPath)` 的策略与 `javafx.graphics` 对齐：

1. 先解压 JDK 的 `jmod`；
2. 如果 jmod 的 `lib` 中有 native 库，直接使用；
3. WinARM 下如果 jmod 没有 native 库，则读取 base-pkg 内置资源：
   `/jfx/libs/windows_arm64/<module-name>`
4. 将资源复制到临时目录：
   `<tmp>/_jfx_libs/<module-name>`
5. 复制前清理旧目录，避免残留 DLL 混入。

临时目录按模块隔离，避免多个模块共享 `_jfx_libs` 时互相污染。

### 6.3 jar 内资源枚举修复

`base-common ResourceUtil.listFiles()` 在 jar 协议下需要去掉资源前缀的前导 `/`：

```java
String rawPrefix = resourceDir.endsWith("/") ? resourceDir : resourceDir + "/";
String prefix = rawPrefix.startsWith("/") ? rawPrefix.substring(1) : rawPrefix;
```

jar 内部条目名不带前导斜杠。没有这个修复，fat jar 运行时 `/jfx/...` 前缀匹配不到任何资源，回退会静默失效。

这是通用 bug 修复，也同时修复 macOS x64 的同类资源枚举。

### 6.4 自动化测试

`WoaMediaResourceTest` 覆盖：

- 5 个 media DLL 必须齐全；
- media DLL 必须是 ARM64；
- `javafx-graphics` + `javafx-media` 两个内置目录下所有 DLL 都必须是 PE Machine `0xaa64`。

定向运行：

```bash
mvn -o -f base/pom.xml -pl base-pkg -am \
  -Dtest=WoaMediaResourceTest \
  -Dsurefire.failIfNoSpecifiedTests=false \
  clean test
```

## 7. 关键运行细节

### 7.1 必须使用 jlink runtime 的 java.exe 验证

打包后的验证方式：

1. 使用 stock JDK jmods 做 jlink：
   `java.base,java.desktop,javafx.base,javafx.graphics,javafx.media`
2. 把 5 个 DLL 放进 `runtime/bin`；
3. 用 `runtime/bin/java.exe` 运行 MediaSmoke。

不要直接用 JDK 的 `java.exe` 跑 stock jmods + 外部 DLL 目录。这样很可能找不到 `glib-lite.dll` 或其依赖。

### 7.2 java.library.path 不等于 Windows DLL 搜索路径

开发 classpath 模式下，单纯设置：

```text
-Djava.library.path=<media dll dir>
```

可能只能让 Java 找到 `glib-lite.dll`，但 Windows 继续加载它的传递依赖时会失败：

```text
glib-lite.dll: Can't find dependent libraries
```

因为 `ffi-7.dll`、VC 运行库等需要在：

- 与 `java.exe` 同目录；或
- Windows `PATH` 中。

开发环境下最稳妥的方式是把 5 个 DLL 放到运行 JDK 的 `bin` 目录。打包产物中它们自然与 runtime 的 `java.exe`/启动器同目录，因此没有问题。

### 7.3 vcruntime140_1.dll 不是 ARM64 依赖

Windows ARM64 没有、也不需要 ARM64 版 `vcruntime140_1.dll`：

- System32 中的 `vcruntime140.dll`、`msvcp140*.dll` 是 `0xaa64`；
- `vcruntime140_1.dll` 是 AMD64 `0x8664`，连 VS ARM64 redist 目录中的同名文件也是 x64；
- 扫描全部 ARM64 JavaFX graphics/media DLL 的导入表，没有任何一个导入 `VCRUNTIME140_1.dll`；
- 它们只导入 `VCRUNTIME140.dll`、`MSVCP140.dll`、`api-ms-win-crt-*.dll`。

所以 base-pkg 中历史遗留的 x64 `javafx-graphics/vcruntime140_1.dll` 已删除。上游 `javafx-graphics-27.0.1-win.jar` 自身仍带有该文件，OpenJFX cache 中可能还会看到，但它不会被 ARM64 DLL 加载，打包时也会被 `JFXUtil.msLibNames()` 过滤。

## 8. 冒烟测试

最小 Java 冒烟程序逻辑：

```java
String uri = System.getProperty("smoke.uri");
Media media = new Media(uri);
MediaPlayer player = new MediaPlayer(media);
player.setOnReady(() -> {
    System.out.println("MEDIA_READY duration=" + media.getDuration());
    player.play();
});
player.setOnPlaying(() -> {
    System.out.println("MEDIA_PLAYING");
    latch.countDown();
});
player.setOnError(() -> {
    System.out.println("MEDIA_ERROR=" + player.getError());
    latch.countDown();
});
player.play();
latch.await(30, TimeUnit.SECONDS);
System.out.println("MEDIA_STATUS=" + player.getStatus());
```

PowerShell 中传 JVM 参数要作为单个参数：

```powershell
"-Dsmoke.uri=$uri"
```

成功输出：

```text
MEDIA_READY duration=1000.0 ms
MEDIA_PLAYING
MEDIA_STATUS=PLAYING
RUN_EXIT=0
```

## 9. 维护与升级

### 9.1 替换内置 DLL

替换 base-pkg 资源目录中的 5 个 DLL 后必须：

1. 检查每个 DLL 的 PE Machine 为 `0xaa64`；
2. 运行 `WoaMediaResourceTest`；
3. 重新 `mvn -o -f base/pom.xml -pl base-pkg -am -DskipTests clean install`；
4. 将新的 `base-common-1.0.5.jar` 和 `base-pkg-1.0.5.jar` 同步到目标打包机的 Maven 本地仓库；
5. 用新 jar 做一次真机 jlink/jpackage 播放冒烟。

如果目标打包机 Maven 本地仓库仍是旧 jar，打包时会继续拿到旧资源，这是一类很容易误判的失败。

### 9.2 JavaFX 版本升级

这套 DLL 对应 JavaFX 27.0.1 / BellSoft JDK 27+36 基线。升级 JavaFX 大版本时：

- 重新编译 native；
- 重新验证 `javac/media` API 与 JNI 符号；
- 重新跑 5 个 DLL 的架构和哈希校验；
- 重新跑完整播放冒烟。

不要用旧 DLL 直接跨大版本混搭。

## 10. 经验教训

1. **API 编译通过不等于 native 可用。** 必须验证 `MediaPlayer` 创建、READY、PLAYING。
2. **先看 PE Machine。** x64 DLL 混入 ARM64 包是最常见的低级错误。
3. **ABI 比符号存在更重要。** `ffi_type_*` 能链接不代表 `ffi_cif` 布局正确；错误布局会直接触发 `0xc0000409`。
4. **依赖链必须整链可见。** `java.library.path` 只解决第一层，Windows 传递依赖靠 `PATH` 或同目录。
5. **资源回退要在 jar 协议下验证。** 开发目录能列出资源，不代表 fat jar 能列出。
6. **与已有模式保持一致。** media 复用 graphics 的资源回退模式，比引入外部 jmod 覆盖链更容易维护。
7. **不带业务项目信息。** base-pkg 是独立基础库，资源路径、配置名、文档都应保持通用。
