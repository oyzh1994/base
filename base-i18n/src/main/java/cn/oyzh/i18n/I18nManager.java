package cn.oyzh.i18n;

import cn.oyzh.common.log.JulLog;
import cn.oyzh.common.util.StringUtil;

import java.util.Locale;

/**
 * 国际化管理器
 *
 * @author oyzh
 * @since 2024-11-01
 */
public class I18nManager {

    /**
     * 默认区域
     */
    public final static Locale defaultLocale = Locale.getDefault();

    /**
     * 当前区域
     */
    private volatile static Locale currentLocale;

    /**
     * 获取当前区域
     *
     * @return 当前区域
     */
    public static Locale currentLocale() {
        if (currentLocale == null) {
            return defaultLocale;
        }
        return currentLocale;
    }

    /**
     * 获取当前区域名称
     *
     * @return 当前区域名称
     */
    public static String currentLocaleName() {
        return I18nLocales.getLocaleName(currentLocale());
    }

    /**
     * 设置区域
     *
     * @param localeName 区域名称
     */
    public static void apply(String localeName) {
        if (StringUtil.isBlank(localeName)) {
            apply(Locale.getDefault());
        } else {
            apply(I18nLocales.getLocale(localeName));
        }
    }

    /**
     * 设置区域
     *
     * @param locale 区域
     */
    public synchronized static void apply(Locale locale) {
        if (locale == null) {
            locale = defaultLocale;
        }
        try {
            // 设置当前区域
            currentLocale = locale;
            // 清除缓存
            I18nResourceBundle.clearResource();
            // 设置系统区域
            if (locale != Locale.getDefault()) {
                Locale.setDefault(currentLocale);
            }
        } catch (Exception ex) {
            JulLog.error("Exception caught", ex);
        }
    }
}
