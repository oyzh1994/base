// [DISABLED 2026-12-10] Linux 中文输入 javaagent 兜底方案已弃用。
// 现行方案：base-common 的 cn.oyzh.common.system.ImeEnv / ImeNative，
// 由应用启动类（EasyShellBootstrap）在 JavaFX 初始化前调用 ImeEnv.install()。
// 本文件全文注释保留，仅作历史记录，不参与编译与打包。
//
// package cn.oyzh.pkg.ime;
//
// import cn.oyzh.common.log.JulLog;
// import cn.oyzh.common.system.OSUtil;
// import cn.oyzh.common.util.StringUtil;
// import cn.oyzh.pkg.config.PackConfig;
// import cn.oyzh.pkg.jlink.JLinkConfig;
// import cn.oyzh.pkg.jpackage.JPackageConfig;
//
// import java.io.File;
// import java.io.InputStream;
// import java.nio.file.Files;
// import java.nio.file.Path;
// import java.util.Set;
// import java.util.jar.Attributes;
// import java.util.jar.JarEntry;
// import java.util.jar.JarOutputStream;
// import java.util.jar.Manifest;
//
// /**
//  * Linux 中文输入修复工具：在 jpackage 输入目录生成 Java agent jar，
//  * 并把 {@code -javaagent} 参数加入 jpackage 的 JavaOptions。
//  *
//  * @author oyzh
//  * @since 2026-12-10
//  */
// public final class ImeAgentUtil {
//
//     /**
//      * agent jar 在应用目录中的文件名。
//      */
//     public static final String AGENT_JAR = "easyshell-ime-agent.jar";
//
//     private static final String AGENT_CLASS = "cn/oyzh/pkg/ime/ImeAgent.class";
//
//     private static final String NATIVE_CLASS = "cn/oyzh/pkg/ime/ImeNative.class";
//
//     private static final String BUS_INFO_CLASS = "cn/oyzh/pkg/ime/ImeAgent$BusInfo.class";
//
//     private static final String AGENT_CLASS_NAME = "cn.oyzh.pkg.ime.ImeAgent";
//
//     private ImeAgentUtil() {
//     }
//
//     /**
//      * 为 jlink 配置补齐 IME agent 所需的 java.instrument 模块。只在 Linux 下生效。
//      *
//      * <p>javaagent 机制依赖 java.instrument，而常见的 jdeps 排除表会移除它。
//      * 必须在 jlink 生成裁剪运行时之前补回，否则打包产物启动时报错
//      * "Module java.instrument may be missing from runtime image"。</p>
//      *
//      * @param jLinkConfig jlink 配置
//      */
//     public static void prepareJLink(JLinkConfig jLinkConfig) {
//         // 默认改由 EasyShellBootstrap 调用 ShellImeEnv.install()，不再需要 javaagent。
//         // 保留开关 -Deasyshell.ime.agent.enabled=true 作为兜底，避免默认引入 java.instrument。
//         if (!Boolean.getBoolean("easyshell.ime.agent.enabled")) {
//             return;
//         }
//         if (!OSUtil.isLinux() || jLinkConfig == null || !jLinkConfig.isEnable()) {
//             return;
//         }
//         Set<String> addModules = jLinkConfig.getAddModules();
//         if (addModules == null) {
//             addModules = new java.util.LinkedHashSet<>();
//             jLinkConfig.setAddModules(addModules);
//         }
//         if (addModules.add("java.instrument")) {
//             JulLog.info("已为 jlink 添加 java.instrument 模块以支持 Linux 中文输入 agent");
//         }
//     }
//
//     /**
//      * 为 jpackage 配置补齐 IME agent。只在 Linux 下生效。
//      *
//      * @param packConfig     打包配置
//      * @param jPackageConfig jpackage 配置
//      * @throws Exception 写 jar 失败时抛出
//      */
//     public static void prepare(PackConfig packConfig, JPackageConfig jPackageConfig) throws Exception {
//         // 默认改由 EasyShellBootstrap 调用 ShellImeEnv.install()，不再需要 javaagent。
//         // 保留开关 -Deasyshell.ime.agent.enabled=true 作为兜底，避免默认注入 agent 参数。
//         if (!Boolean.getBoolean("easyshell.ime.agent.enabled")) {
//             return;
//         }
//         if (!OSUtil.isLinux() || jPackageConfig == null || !jPackageConfig.isEnable()) {
//             return;
//         }
//         String input = jPackageConfig.getInput();
//         if (StringUtil.isBlank(input)) {
//             JulLog.warn("jpackage input 为空，已跳过 Linux 中文输入 agent");
//             return;
//         }
//         Path agentJar = new File(input, AGENT_JAR).toPath();
//         writeAgentJar(agentJar);
//
//         Set<String> options = jPackageConfig.getJavaOptions();
//         if (options == null) {
//             options = new java.util.HashSet<>();
//             jPackageConfig.setJavaOptions(options);
//         }
//         String agentOption = "-javaagent:$APPDIR/" + AGENT_JAR;
//         boolean agentExists = options.stream().anyMatch(option -> option.contains(AGENT_JAR));
//         if (!agentExists) {
//             options.add(agentOption);
//         }
//         boolean nativeAccessExists = options.stream().anyMatch(option ->
//                 option.equals("--enable-native-access=ALL-UNNAMED")
//                         || option.equals("--enable-native-access")
//                         || option.startsWith("--enable-native-access="));
//         if (!nativeAccessExists) {
//             options.add("--enable-native-access=ALL-UNNAMED");
//         }
//         JulLog.info("已启用 Linux 中文输入 agent: {}", agentJar);
//     }
//
//     /**
//      * 把编译好的 ImeAgent.class 打成带 Premain-Class 的 jar。
//      *
//      * @param target 目标 jar 路径
//      * @throws Exception 写 jar 失败时抛出
//      */
//     private static void writeAgentJar(Path target) throws Exception {
//         Files.createDirectories(target.getParent());
//         Manifest manifest = new Manifest();
//         Attributes attributes = manifest.getMainAttributes();
//         attributes.put(Attributes.Name.MANIFEST_VERSION, "1.0");
//         attributes.putValue("Premain-Class", AGENT_CLASS_NAME);
//         attributes.putValue("Agent-Class", AGENT_CLASS_NAME);
//         attributes.putValue("Can-Redefine-Classes", "false");
//         attributes.putValue("Can-Retransform-Classes", "false");
//
//         try (JarOutputStream output = new JarOutputStream(Files.newOutputStream(target), manifest)) {
//             addClass(output, AGENT_CLASS);
//             addClass(output, BUS_INFO_CLASS);
//             addClass(output, NATIVE_CLASS);
//         }
//
//     }
//
//     private static void addClass(JarOutputStream output, String resource) throws Exception {
//         try (InputStream input = ImeAgent.class.getResourceAsStream("/" + resource)) {
//             if (input == null) {
//                 throw new IllegalStateException("找不到 " + resource);
//             }
//             output.putNextEntry(new JarEntry(resource));
//             input.transferTo(output);
//             output.closeEntry();
//         }
//     }
// }
