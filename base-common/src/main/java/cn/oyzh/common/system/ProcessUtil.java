package cn.oyzh.common.system;

import cn.oyzh.common.SysConst;
import cn.oyzh.common.file.FileNameUtil;
import cn.oyzh.common.file.FileUtil;
import cn.oyzh.common.log.JulLog;
import cn.oyzh.common.thread.TaskManager;
import cn.oyzh.common.util.StringUtil;

import java.io.BufferedReader;
import java.io.File;
import java.io.IOException;
import java.io.InputStreamReader;
import java.lang.management.ManagementFactory;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;

/**
 * 进程工具类
 *
 * @author oyzh
 * @since 2024-12-18
 */
public class ProcessUtil {
/**
 * 私有构造，禁止实例化
 */
private ProcessUtil() {
}

//    /**
//     * 重启应用
//     *
//     * @param mainClass  主类
//     * @param timeout    超时时间
//     * @param exitAction 退出操作
//     */
//    @Deprecated
//    public static void restartApplication(Class<?> mainClass, int timeout, Runnable exitAction) {
//        restartApplication(mainClass.getName(), timeout, exitAction);
//    }
//
//    /**
//     * 重启应用
//     *
//     * @param mainClassName 主类
//     * @param timeout       超时时间
//     * @param exitAction    退出操作
//     */
//    @Deprecated
//    public static void restartApplication(String mainClassName, int timeout, Runnable exitAction) {
//        // 获取当前Java程序的路径和classpath
//        String javaPath = System.getProperty("java.home");
//        if (OSUtil.isWindows()) {
//            if (!FileUtil.exist(javaPath + "/bin/javaw.exe")) {
//                javaPath += "/bin/java.exe";
//            } else {
//                javaPath += "/bin/javaw.exe";
//            }
//            String classPath = System.getProperty("java.class.path");
//            String restartCommand = javaPath + " -jar " + classPath;
//            // String restartCommand = javaPath + " -cp \"" + classPath + "\" " + mainClassName;
//            // 打印命令
//            JulLog.info("restartCommand:{}", restartCommand);
//            // 执行重启命令
//            RuntimeUtil.exec(restartCommand);
//            // 退出当前进程
//            TaskManager.startDelay(() -> {
//                if (exitAction == null) {
//                    System.exit(0);
//                } else {
//                    exitAction.run();
//                }
//            }, timeout);
//        } else if (OSUtil.isLinux()) {
//            // 运行目录
//            File dir = new File(javaPath).getParentFile();
//            if (!FileUtil.exist(javaPath + "/bin/javaw")) {
//                javaPath = dir.getPath() + "/jre/bin/java";
//                // javaPath = dir.getPath() + "/./jre/bin/java";
//            } else {
//                javaPath = dir.getPath() + "/jre/bin/javaw";
//                // javaPath = dir.getPath() + "/./jre/bin/javaw";
//            }
//            String classPath = System.getProperty("java.class.path");
//            // 重启命令
//            String restartCommand = javaPath + " -jar " + dir.getPath() + "/" + classPath;
//            // 打印命令
//            JulLog.info("restartCommand:{} dir:{}", restartCommand, dir);
//            // 执行重启命令
//            RuntimeUtil.exec(restartCommand, null, dir);
//            // 退出当前进程
//            TaskManager.startDelay(() -> {
//                if (exitAction == null) {
//                    System.exit(0);
//                } else {
//                    exitAction.run();
//                }
//            }, timeout);
//        } else if (OSUtil.isMacOS()) {
//            // 运行目录
//            File dir = new File(javaPath).getParentFile();
//            if (!FileUtil.exist(javaPath + "/bin/javaw")) {
//                javaPath = dir.getPath() + "/./jre/bin/java";
//            } else {
//                javaPath = dir.getPath() + "/./jre/bin/javaw";
//            }
//            String classPath = System.getProperty("java.class.path");
//            // 重启命令
//            String[] restartCommand = new String[]{javaPath, "-jar", classPath};
//            // 打印命令
//            JulLog.info("restartCommand:{} dir:{}", Arrays.toString(restartCommand), dir);
//            // 执行重启命令
//            Process process = RuntimeUtil.exec(restartCommand);
//            try {
//                JulLog.info("exitCode:{}", process.waitFor());
//                // 退出当前进程
//                TaskManager.startDelay(() -> {
//                    if (exitAction == null) {
//                        System.exit(0);
//                    } else {
//                        exitAction.run();
//                    }
//                }, timeout);
//            } catch (InterruptedException e) {
//                throw new RuntimeException(e);
//            }
//        }
//    }

    /**
     * 重启应用
     * 适用于app镜像
     *
     * @param timeout    超时时间
     * @param exitAction 退出操作
     */
    public static void restartApplication(int timeout, Runnable exitAction) throws IOException {
        // 获取当前Java程序的路径和classpath
        String javaPath = System.getProperty("java.home");
        // 工作目录
        File dir = new File(javaPath).getParentFile();
        // windows平台
        if (OSUtil.isWindows()) {
            if (!FileUtil.exists(javaPath + "/bin/javaw.exe")) {
                javaPath += "/bin/java.exe";
            } else {
                javaPath += "/bin/javaw.exe";
            }
            // 类路径
            String classPath = System.getProperty("java.class.path");
            // 构建重启命令
            ProcessBuilder builder = new ProcessBuilder("cmd", "/c", "start", javaPath, "-jar", classPath);
            // 设置运行目录
            builder.directory(dir);
            // 打印命令
            JulLog.info("restartCommand:{} dir:{}", Arrays.toString(builder.command().toArray()), dir);
            // 执行重启命令
            builder.start();
        } else if (OSUtil.isLinux()) {
            if (!FileUtil.exists(javaPath + "/bin/javaw")) {
                javaPath += "/bin/java";
            } else {
                javaPath += "/bin/javaw";
            }
            // 类路径
            String classPath = System.getProperty("java.class.path");
            // 构建重启命令
            ProcessBuilder builder = new ProcessBuilder("nohup", javaPath, "-jar", classPath, "&");
            // 设置运行目录
            builder.directory(dir);
            // 打印命令
            JulLog.info("restartCommand:{} dir:{}", Arrays.toString(builder.command().toArray()), dir);
            // 执行重启命令
            builder.start();
        } else if (OSUtil.isMacOS()) {
            // 可执行程序路径
            String execPath = SysConst.projectName();
            File macOS = new File(dir.getParentFile(), "MacOS");
            File[] files = macOS.listFiles();
            if (files != null) {
                for (File file : files) {
                    if (!file.getName().contains(".")) {
                        execPath = file.getPath();
                        break;
                    }
                }
            }
            // 构建重启命令
            ProcessBuilder builder = new ProcessBuilder("nohup", execPath, "&");
            // 打印命令
            JulLog.info("restartCommand:{} dir:{}", Arrays.toString(builder.command().toArray()), dir);
            // 执行重启命令
            builder.start();
        }
        // 退出当前进程
        TaskManager.startDelay(Objects.requireNonNullElseGet(exitAction, () -> () -> System.exit(0)), timeout);
    }

    /**
     * 判断是否运行在appImage格式下
     *
     * @return 结果
     */
    public static boolean isRunningInAppImage() {
        // 检查 APPIMAGE 或 APPDIR 环境变量是否存在
        String appImagePath = System.getenv("APPIMAGE");
        String appDir = System.getenv("APPDIR");
        return StringUtil.isNotEmpty(appImagePath) || StringUtil.isNotEmpty(appDir);
    }

    /**
     * 重启应用
     * 适用于安装包
     *
     * @param timeout    超时时间
     * @param exitAction 退出操作
     */
    public static void restartApplication2(int timeout, Runnable exitAction) throws IOException {
        // 获取当前Java程序的路径和classpath
        String javaPath = System.getProperty("java.home");
        JulLog.info("javaPath:{}", javaPath);
        // 工作目录
        File dir = new File(javaPath).getParentFile();
        // windows平台
        if (OSUtil.isWindows()) {
            // 可执行程序路径
            String execPath = null;
            int index = 0;
            File pFile = dir;
            while (pFile != null && index <= 5) {
                File file = new File(pFile, SysConst.projectName() + ".exe");
                if (file.exists()) {
                    execPath = file.getPath();
                    break;
                }
                index++;
                pFile = pFile.getParentFile();
            }
            if (execPath != null) {
                // 构建重启命令
                ProcessBuilder builder = new ProcessBuilder("cmd", "/c", execPath);
                // 设置运行目录
                builder.directory(dir);
                // 打印命令
                JulLog.info("restartCommand:{} dir:{}", Arrays.toString(builder.command().toArray()), dir);
                // 执行重启命令
                builder.start();
            } else {
                JulLog.warn("Program path not found; restart failed");
            }
        } else if (OSUtil.isLinux()) {
            // 类路径
            String classPath = System.getProperty("java.class.path");
            JulLog.info("classPath:{}", classPath);
            boolean isCompact = classPath.contains("compact-jar-cache");
            // 紧凑jar
            //if (isCompact) {
            //    appDir = appImagePath;
            //    appDirBak = appDir + "_bak";
            //    JulLog.info("handle with compact.");
            //    File[] files = FileUtil.ls(appDir);
            //    if (files != null) {
            //        f1:
            //        for (File file : files) {
            //            if (!file.isDirectory()) {
            //                continue;
            //            }
            //            JulLog.info("file:{} is dir", file);
            //            Path p = Path.of(file.getPath(), "lib", "app");
            //            if (!Files.exists(p)) {
            //                JulLog.warn("path:{} is not exists", p);
            //                continue;
            //            }
            //            File[] files1 = FileUtil.ls(p);
            //            if (files1 == null) {
            //                JulLog.warn("files1 is null", p);
            //                continue;
            //            }
            //            for (File file1 : files1) {
            //                if (FileNameUtil.isJarType(FileNameUtil.extName(file1))) {
            //                    classPath = file1.getPath();
            //                    JulLog.info("classPath2:{}", classPath);
            //                    break f1;
            //                }
            //            }
            //        }
            //    }
            //}
            if (isCompact) {
                JulLog.info("handle with compact.");
                Path p = Path.of(FileUtil.parent(javaPath), "app");
                if (Files.exists(p)) {
                    JulLog.info("p={}", p);
                    File[] files = FileUtil.ls(p);
                    if (files != null) {
                        JulLog.info("files={}", Arrays.toString(files));
                        for (File file : files) {
                            JulLog.info("file={}", file);
                            if (FileNameUtil.isJarType(FileNameUtil.extName(file))) {
                                classPath = file.getPath();
                                JulLog.info("classPath2:{}", classPath);
                                break;
                            }
                        }
                    } else {
                        JulLog.warn("files is null");
                    }
                } else {
                    JulLog.warn("p:{} not exists", p);
                }
            }
            // 寻找app主目录
            String appDirBak = "";
            // 在AppImage，要把临时目录复制出来，不然直接无法正常重启
            if (ProcessUtil.isRunningInAppImage()) {
                String appDir = "";
                // 重新处理路径
                if (isCompact) {
                    // 打印appImagePath路径
                    appDir = System.getProperty("APPDIR");
                    if (appDir == null) {
                        appDir = System.getenv("APPDIR");
                    }
                    JulLog.info("appDir:{}", appDir);
                    appDirBak = appDir + "_bak";
                } else {
                    for (String s : classPath.split("/")) {
                        if (StringUtil.isNotBlank(s)) {
                            appDir = appDir + "/" + s;
                        }
                        if (s.startsWith(".mount_")) {
                            appDirBak = appDir + "_bak";
                            break;
                        }
                    }
                }
                // 复制目录
                FileUtil.copyDirectory(appDir, appDirBak);
                // 替换为新路径
                javaPath = javaPath.replace(appDir, appDirBak);
                classPath = classPath.replace(appDir, appDirBak);
                // 打印信息
                JulLog.info("appDir:{}", appDir);
                JulLog.info("javaPath:{}", javaPath);
                JulLog.info("classPath:{}", classPath);
                // 工作目录重新处理
                dir = new File(javaPath).getParentFile();
            }
            if (FileUtil.exists(javaPath + "/bin/javaw")) {
                javaPath += "/bin/javaw";
            } else {
                javaPath += "/bin/java";
            }
            List<String> commands = new ArrayList<>();
            commands.add(javaPath);
            // 是否压缩包重启
            String compactRestart = System.getProperty("compactRestart");
            if (isCompact || StringUtil.equalsIgnoreCase(compactRestart, "true")) {
                JulLog.info("restart with compact.");
                // 添加参数
                commands.addAll(ManagementFactory.getRuntimeMXBean().getInputArguments());
                commands.add("-DcompactRestart=true");
                if (StringUtil.isNotBlank(appDirBak)) {
                    commands.add("-DAPPDIR=" + appDirBak);
                }
            } else {
                JulLog.info("restart with normal.");
            }
            commands.add("-jar");
            commands.add(classPath);
            long currentPid = ProcessHandle.current().pid();
            List<String> command = new ArrayList<>();
            command.add("/bin/sh");
            command.add("-c");
            command.add("while kill -0 \"$1\" 2>/dev/null; do /bin/sleep 0.1; done; "
                    + "/bin/sleep 0.2; shift; exec \"$@\"");
            command.add(SysConst.projectName() + "-restart");
            command.add(Long.toString(currentPid));
            command.addAll(commands);

            ProcessBuilder builder = new ProcessBuilder(command);
            builder.directory(dir);
            builder.redirectInput(ProcessBuilder.Redirect.from(new File("/dev/null")));
            builder.redirectOutput(ProcessBuilder.Redirect.DISCARD);
            builder.redirectError(ProcessBuilder.Redirect.DISCARD);
            JulLog.info("restart after pid:{} exit, command:{} dir:{}", currentPid,
                    Arrays.toString(builder.command().toArray()), dir);
            builder.start();
        } else if (OSUtil.isMacOS()) {
            // 可执行程序路径
            String execPath = null;
            int index = 0;
            File pFile = dir.getParentFile();
            while (pFile != null && index <= 5) {
                File file = new File(pFile, "MacOS");
                File file1 = new File(file, SysConst.projectName());
                if (file.exists() && file1.exists()) {
                    execPath = file1.getPath();
                    break;
                }
                index++;
                pFile = pFile.getParentFile();
            }
            if (execPath != null) {
                // 构建重启命令
                long currentPid = ProcessHandle.current().pid();
                List<String> command = new ArrayList<>();
                command.add("/bin/sh");
                command.add("-c");
                command.add("while kill -0 \"$1\" 2>/dev/null; do /bin/sleep 0.1; done; "
                        + "/bin/sleep 0.2; shift; exec \"$@\"");
                command.add(SysConst.projectName() + "-restart");
                command.add(Long.toString(currentPid));
                command.add(execPath);

                ProcessBuilder builder = new ProcessBuilder(command);
                builder.directory(dir);
                builder.redirectInput(ProcessBuilder.Redirect.from(new File("/dev/null")));
                builder.redirectOutput(ProcessBuilder.Redirect.DISCARD);
                builder.redirectError(ProcessBuilder.Redirect.DISCARD);
                // 打印命令
                JulLog.info("restart after pid:{} exit, command:{} dir:{}", currentPid, Arrays.toString(builder.command().toArray()), dir);
                // 执行重启命令
                builder.start();
            } else {
                JulLog.warn("Program path not found; restart failed");
            }
        }
        // 退出当前进程
        TaskManager.startDelay(Objects.requireNonNullElseGet(exitAction, () -> () -> System.exit(0)), timeout);
    }

    /**
     * 检查指定名称的进程是否正在运行
     *
     * @param processName 要检查的进程名，可传入多个（任意一个匹配即视为运行中）
     * @return 如果进程正在运行返回 true，否则返回 false
     */
    public static boolean isProcessRunning(String... processName) {
        try {
            if (OSUtil.isWindows()) {
                // 创建 ProcessBuilder 来执行 tasklist 命令
                ProcessBuilder processBuilder = new ProcessBuilder("tasklist");
                // 启动进程
                Process process = processBuilder.start();
                try (// 获取命令执行结果的输入流
                     BufferedReader reader = new BufferedReader(new InputStreamReader(process.getInputStream()))) {
                    String line;
                    while ((line = reader.readLine()) != null) {
                        // 检查当前行是否包含指定的进程名
                        if (StringUtil.containsAny(line, processName)) {
                            return true;
                        }
                    }
                }
            } else if (OSUtil.isMacOS()) {
                // 创建 ProcessBuilder 实例，执行 ps -ef 命令
                ProcessBuilder processBuilder = new ProcessBuilder("ps", "-ef");
                // 启动进程
                Process process = processBuilder.start();
                try (// 获取进程的输入流，用于读取命令输出
                     BufferedReader reader = new BufferedReader(new InputStreamReader(process.getInputStream()))) {
                    String line;
                    // 逐行读取命令输出
                    while ((line = reader.readLine()) != null) {
                        // 检查当前行是否包含指定的进程名
                        if (StringUtil.containsAny(line, processName)) {
                            // 排除 ps -ef 命令本身和 grep 命令的输出，避免误判
                            if (!line.contains("ps -ef") && !line.contains("grep")) {
                                return true;
                            }
                        }
                    }
                }
            }
        } catch (IOException e) {
            JulLog.error("Exception caught", e);
        }
        return false;
    }

    /**
     * 关闭指定名称的进程
     *
     * @param processName 要关闭的进程名
     * @return 如果成功关闭进程返回 true，否则返回 false
     */
    public static boolean killProcess(String processName) {
        try {
            if (OSUtil.isWindows()) {
                // 创建 ProcessBuilder 来执行 taskkill 命令强制终止进程
                ProcessBuilder processBuilder = new ProcessBuilder("taskkill", "/F", "/IM", processName);
                Process process = processBuilder.start();
                // 等待命令执行完成并获取退出状态码
                int exitCode = process.waitFor();
                // 退出状态码为 0 表示命令执行成功
                return exitCode == 0;
            }
            if (OSUtil.isLinux() || OSUtil.isMacOS()) {
                // 创建 ProcessBuilder 来执行 killall 命令强制终止进程
                ProcessBuilder processBuilder = new ProcessBuilder("killall", "-9", processName);
                Process process = processBuilder.start();
                // 等待命令执行完成并获取退出状态码
                int exitCode = process.waitFor();
                // 退出状态码为 0 表示命令执行成功
                return exitCode == 0;
            }
        } catch (IOException | InterruptedException e) {
            JulLog.error("Exception caught", e);
        }
        return false;
    }

    /**
     * 关闭指定的进程
     *
     * @param pid 要关闭的进程id
     * @return 如果成功关闭进程返回 true，否则返回 false
     */
    public static boolean killProcess(long pid) {
        try {
            if (OSUtil.isWindows()) {
                // 创建 ProcessBuilder 来执行 taskkill 命令强制终止进程
                ProcessBuilder processBuilder = new ProcessBuilder("taskkill", "/F", "/PID", pid + "");
                Process process = processBuilder.start();
                // 等待命令执行完成并获取退出状态码
                int exitCode = process.waitFor();
                // 退出状态码为 0 表示命令执行成功
                return exitCode == 0;
            }
            if (OSUtil.isLinux() || OSUtil.isMacOS()) {
                // 创建 ProcessBuilder 来执行 kill 命令强制终止进程
                ProcessBuilder processBuilder = new ProcessBuilder("kill", "-9", pid + "");
                Process process = processBuilder.start();
                // 等待命令执行完成并获取退出状态码
                int exitCode = process.waitFor();
                // 退出状态码为 0 表示命令执行成功
                return exitCode == 0;
            }
        } catch (IOException | InterruptedException e) {
            JulLog.error("Exception caught", e);
        }
        return false;
    }
}
