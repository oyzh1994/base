package cn.oyzh.common.system;

import java.util.Locale;


/**
 * 环境
 *
 * @author oyzh
 * @since 2026-10-11
 */
public enum Env {
    DEV, PROD, UNKNOWN;

    private static final Env CURRENT = resolve();

    /**
     * 解析
     *
     * @return 处理结果
     */
    private static Env resolve() {
        // 优先级：系统属性 > 环境变量 > 默认
        String v = System.getProperty("app.env");
        if (v == null) {
            v = System.getenv("APP_ENV");
        }
        if (v == null) {
            return UNKNOWN;
        }
        return switch (v.toLowerCase(Locale.ROOT)) {
            case "dev", "develop", "development" -> DEV;
            case "pro", "prod", "production" -> PROD;
            default -> UNKNOWN;
        };
    }

    /**
     * 获取当前
     *
     * @return 处理结果
     */
    public static Env current() {
        return CURRENT;
    }

    /**
     * 判断是否为Dev
     *
     * @return 是否满足条件
     */
    public static boolean isDev() {
        return CURRENT == DEV;
    }

    /**
     * 判断是否为Prod
     *
     * @return 是否满足条件
     */
    public static boolean isProd() {
        return CURRENT == PROD;
    }
}