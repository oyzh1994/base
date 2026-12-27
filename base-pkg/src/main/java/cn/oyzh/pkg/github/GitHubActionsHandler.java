package cn.oyzh.pkg.github;

import cn.oyzh.common.file.FileUtil;
import cn.oyzh.common.log.JulLog;
import cn.oyzh.pkg.PackCost;
import cn.oyzh.pkg.PackOrder;
import cn.oyzh.pkg.PostHandler;
import cn.oyzh.pkg.config.PackConfig;

import java.io.File;
import java.util.List;

/**
 * github actions处理器
 *
 * @author oyzh
 * @since 2026-09-18
 */
public class GitHubActionsHandler implements PostHandler {

    private int order = PackOrder.ORDER_M8;

    @Override
    public int order() {
        return order;
    }

    @Override
    public void order(int order) {
        this.order = order;
    }

    @Override
    public String name() {
        return "GitHub handler";
    }

    @Override
    public void handle(PackConfig packConfig) throws Exception {
        String githubDist = (String) packConfig.getProperty(PackCost.GITHUB_DIST);
        if (githubDist != null) {
            JulLog.info("githubDist {}", githubDist);
            if (!FileUtil.exists(githubDist)) {
                JulLog.warn("githubDist directory does not exist; creating it");
                FileUtil.mkdir(githubDist);
            }
            // 压缩包
            File compressFile = packConfig.getCompressFile();
            if (compressFile != null && compressFile.exists()) {
                File file1 = new File(githubDist, compressFile.getName());
                boolean success = FileUtil.renameFile(compressFile, file1, true);
                if (success) {
                    JulLog.info("Moved file {} to dist directory", compressFile.getPath());
                } else {
                    JulLog.warn("Failed to move file {} to dist directory", compressFile.getPath());
                }
            } else {// 正常构建
                List<File> files = FileUtil.getAllFiles(packConfig.getDest());
                for (File file : files) {
                    if (!file.isFile()) {
                        continue;
                    }
                    File file1 = new File(githubDist, file.getName());
                    boolean success = FileUtil.renameFile(file, file1, true);
                    if (success) {
                        JulLog.info("Moved file {} to dist directory", file.getPath());
                    } else {
                        JulLog.warn("Failed to move file {} to dist directory", file.getPath());
                    }
                }
            }
        } else {
            JulLog.warn("githubDist parameter is not configured");
        }
    }
}
