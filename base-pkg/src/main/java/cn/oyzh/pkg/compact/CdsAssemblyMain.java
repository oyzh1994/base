package cn.oyzh.pkg.compact;

import java.nio.file.Path;

/**
 * 独立的后台 AppCDS 归档入口。
 * <p>
 * 应用退出后由启动器拉起，使用训练运行得到的类列表执行 {@code -Xshare:dump}，
 * 避免将归档创建时间计入应用退出流程。dump 进程只加载类列表中的类，
 * 不运行任何应用逻辑，通常数秒内完成。
 */
public final class CdsAssemblyMain {

    private CdsAssemblyMain() {
    }

    public static void main(String[] args) {
        if (args.length != 2) {
            System.exit(2);
        }
        try {
            System.exit(CdsCacheManager.assembleDetachedArchive(Path.of(args[0]), args[1]));
        } catch (Exception ex) {
            System.exit(1);
        }
    }
}
