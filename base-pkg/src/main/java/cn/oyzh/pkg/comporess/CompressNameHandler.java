package cn.oyzh.pkg.comporess;

import cn.oyzh.common.system.OSUtil;
import cn.oyzh.pkg.PackOrder;
import cn.oyzh.pkg.PostHandler;
import cn.oyzh.pkg.config.PackConfig;

/**
 * 压缩名称处理器
 *
 * @author oyzh
 * @since 2026-09-18
 */
public class CompressNameHandler implements PostHandler {

    private int order = PackOrder.ORDER_M5;

    /**
     * 获取排序
     *
     * @return 排序
     */
    public int order() {
        return order;
    }

    /**
     * 设置排序
     *
     * @param order 排序
     */
    public void order(int order) {
        this.order = order;
    }

    @Override
    public void handle(PackConfig packConfig) throws Exception {
        CompressConfig compressConfig = packConfig.getCompressConfig();
        if (compressConfig == null) {
            return;
        }
        if (compressConfig.getName() != null) {
            return;
        }
        String compressName = "";
        if (packConfig.getAppName() != null) {
            compressName += packConfig.getAppName();
        }
        if (packConfig.appVersion() != null) {
            compressName = compressName + "_v" + packConfig.appVersion();
        }
        if (packConfig.getPlatform() != null) {
            compressName = compressName + "_" + packConfig.getPlatform();
        }
        compressName = compressName + "_" + OSUtil.getArchName();
        // compressName += "_" + new SimpleDateFormat("yyyyMMdd").format(new Date());
        if (packConfig.getBuildType() != null) {
            compressName = compressName + "_" + packConfig.getBuildType();
            // } else {
            //     compressName = compressName + "_release";
        }
        compressConfig.setName(compressName);
    }

    @Override
    public String name() {
        return "Archive name handler";
    }
}
