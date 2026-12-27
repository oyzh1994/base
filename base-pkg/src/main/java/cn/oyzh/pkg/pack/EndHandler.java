package cn.oyzh.pkg.pack;

import cn.oyzh.common.file.FileUtil;
import cn.oyzh.common.log.JulLog;
import cn.oyzh.pkg.PackOrder;
import cn.oyzh.pkg.PostHandler;
import cn.oyzh.pkg.config.PackConfig;

/**
 * 结束处理器，清理临时文件并输出打包耗时
 *
 * @author oyzh
 * @since 2026-09-18
 */
public class EndHandler implements PostHandler {

    private int order = PackOrder.ORDER_MIN;

    @Override
    public int order() {
        return order;
    }

    @Override
    public void order(int order) {
        this.order = order;
    }

    @Override
    public boolean unique() {
        return true;
    }

    @Override
    public void handle(PackConfig packConfig) throws Exception {
        //        // 删除打包目录
        //        if (packConfig.getCompressFile() != null) {
        //            FileUtil.del(packConfig.getDest());
        //        }
        //        // 删除jlink的jre目录
        //        if (packConfig.getJlinkJre() != null) {
        //            FileUtil.del(packConfig.getJlinkJre());
        //        }
        //        // 删除裁剪的jre目录
        //        if (packConfig.getMinimizeJre() != null) {
        //            FileUtil.del(packConfig.getMinimizeJre());
        //        }
        //        // 删除裁剪的主程序
        //        if (packConfig.getMinimizeManJar() != null) {
        //            FileUtil.del(packConfig.getMinimizeManJar());
        //        }
        //        // 删除解压的jar目录
        //        if (packConfig.getJarUnDir() != null) {
        //            FileUtil.del(packConfig.getJarUnDir());
        //        }
        //        // 删除临时的jPackage目录
        //        if (packConfig.getJPackageInput() != null) {
        //            FileUtil.del(packConfig.getJPackageInput());
        //        }
        // 删除临时文件
        for (String tempFile : packConfig.tempFiles()) {
            try {
                FileUtil.del(tempFile);
            } catch (Exception ex) {
                JulLog.error("Exception caught", ex);
                JulLog.error("delete temp file:{} error", tempFile, ex);
            }
        }
        long startTime = (Long) packConfig.getProperty("startTime");
        long endTime = System.currentTimeMillis();
        long cost = endTime - startTime;
        if (packConfig.getCompressFile() != null) {
            JulLog.info("Packaging finished, elapsed: {} ms, artifact: {}, size: {} MB", cost, packConfig.outPath(), packConfig.getCompressFile().length() / 1024.0 / 1024);
        } else {
            JulLog.info("Packaging finished, elapsed: {} ms, output directory: {}", cost, packConfig.outPath());
        }
    }

    @Override
    public String name() {
        return "Finalization handler";
    }
}
