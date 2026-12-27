package cn.oyzh.i18n;

import cn.oyzh.common.log.JulLog;
import cn.oyzh.common.util.StringUtil;

import java.util.Collections;
import java.util.Enumeration;
import java.util.LinkedHashSet;
import java.util.Locale;
import java.util.Map;
import java.util.MissingResourceException;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.ResourceBundle;

/**
 * i18n资源绑定器
 *
 * @author oyzh
 * @since 2024-11-01
 */
public class I18nResourceBundle extends ResourceBundle {

    /**
     * 当前实例
     */
    public static final I18nResourceBundle INSTANCE = new I18nResourceBundle();

    /**
     * 基础资源列表
     * key 地区
     * value 资源
     */
    private final Map<Locale, ResourceBundle> base_resources = new ConcurrentHashMap<>();

    /**
     * 项目资源列表
     * key 地区
     * value 资源
     */
    private final Map<Locale, ResourceBundle> i18n_resources = new ConcurrentHashMap<>();

    /**
     * 复合资源列表
     * key 地区
     * value 资源
     */
    private final Map<Locale, ResourceBundle> compound_resources = new ConcurrentHashMap<>();

    /**
     * 构造I18n资源资源包对象。
     */
    private I18nResourceBundle() {

    }

    @Override
    protected Object handleGetObject(String key) {
        try {
            ResourceBundle resource = this.initResource(key);
            if (resource != null) {
                return resource.getObject(key);
            }
        } catch (MissingResourceException ex) {
            JulLog.error("Exception caught", ex);
        }
        return null;
    }

    @Override
    public Enumeration<String> getKeys() {
        Set<String> keys = new LinkedHashSet<>();
        for (String baseName : new String[]{"base_i18n", "base_compound", "i18n"}) {
            try {
                ResourceBundle bundle = ResourceBundle.getBundle(baseName, I18nManager.currentLocale());
                Enumeration<String> enumeration = bundle.getKeys();
                while (enumeration.hasMoreElements()) {
                    keys.add(enumeration.nextElement());
                }
            } catch (MissingResourceException ignored) {
                // i18n 资源由上层应用提供，当前类路径下可能不存在
            }
        }
        return Collections.enumeration(keys);
    }

    /**
     * 初始化资源
     *
     * @param key 键
     * @return 资源
     */
    private ResourceBundle initResource(String key) {
        ResourceBundle resource;
        if (key.startsWith("base.compound.")) {
            resource = this.compound_resources.get(I18nManager.currentLocale());
            if (resource == null) {
                resource = ResourceBundle.getBundle("base_compound", I18nManager.currentLocale());
                this.compound_resources.put(I18nManager.currentLocale(), resource);
            }
        } else if (key.startsWith("base.")) {
            resource = this.base_resources.get(I18nManager.currentLocale());
            if (resource == null) {
                resource = ResourceBundle.getBundle("base_i18n", I18nManager.currentLocale());
                this.base_resources.put(I18nManager.currentLocale(), resource);
            }
        } else {
            resource = this.i18n_resources.get(I18nManager.currentLocale());
            if (resource == null) {
                resource = ResourceBundle.getBundle("i18n", I18nManager.currentLocale());
                this.i18n_resources.put(I18nManager.currentLocale(), resource);
            }
        }
        return resource;
    }

    @Override
    public boolean containsKey(String key) {
        ResourceBundle resource = this.initResource(key);
        return resource.containsKey(key);
    }

    /**
     * 清除资源缓存
     */
    public void clear() {
        this.base_resources.clear();
        this.i18n_resources.clear();
        this.compound_resources.clear();
    }

    /**
     * 获取基础的国际化资源，字符串
     *
     * @param key 键
     * @return 值
     */
    public static String i18nString(String key) {
        try {
            return INSTANCE.getString(key);
        } catch (MissingResourceException ex) {
            JulLog.error("Exception caught", ex);
        }
        return "";
    }

    /**
     * 获取基础的国际化资源，字符串
     *
     * @param key 键
     * @param defaultText 默认值
     * @return 值
     */
    public static String i18nStringWithDefault(String key, String defaultText) {
        String text = i18nString(key);
        return StringUtil.isNotBlank(text) ? text : defaultText;
    }

    /**
     * 获取基础的国际化资源，字符串
     *
     * @param keys 键
     * @return 拼接后的值
     */
    public static String i18nString(String... keys) {
        try {
            if (keys.length > 1) {
                String compoundKey = compoundKey(keys);
                try {
                    if (INSTANCE.containsKey(compoundKey)) {
                        String compoundText = INSTANCE.getString(compoundKey);
                        if (StringUtil.isNotBlank(compoundText)) {
                            return compoundText;
                        }
                    }
                } catch (MissingResourceException ignored) {
                    // 当前区域没有复合资源时回退到旧的分词拼接逻辑
                }
            }
            StringBuilder builder = new StringBuilder();
            boolean isFirst = true;
            for (String key : keys) {
                String val = INSTANCE.getString(key);
                if (I18nManager.currentLocale().equals(Locale.ENGLISH)) {
                    builder.append(" ");
                    if (isFirst) {
                        isFirst = false;
//                        builder.append(val);
                        builder.append(StringUtil.upperFirst(val));
                    } else {
                        builder.append(StringUtil.lowerFirst(val));
                    }
                } else {
                    builder.append(val);
                }
            }
            if (I18nManager.currentLocale().equals(Locale.ENGLISH)) {
                return builder.substring(1, builder.length());
            }
            return builder.toString();
        } catch (MissingResourceException ex) {
            JulLog.error("Exception caught", ex);
        }
        return "";
    }

    /**
     * 构建复合资源的键
     *
     * @param keys 基础键
     * @return 复合键
     */
    public static String compoundKey(String... keys) {
        StringBuilder builder = new StringBuilder("base.compound");
        for (String key : keys) {
            builder.append('.');
            if (key.startsWith("base.")) {
                builder.append(key, 5, key.length());
            } else {
                builder.append(key);
            }
        }
        return builder.toString();
    }

    /**
     * 获取国际化资源对象
     *
     * @param key 键
     * @return 值
     */
    public static Object i18nObject(String key) {
        try {
            return INSTANCE.getObject(key);
        } catch (MissingResourceException ex) {
            JulLog.error("Exception caught", ex);
        }
        return null;
    }

    /**
     * 是否存在指定键的国际化资源
     *
     * @param key 键
     * @return 是否存在
     */
    public static boolean containsI18nKey(String key) {
        return INSTANCE.containsKey(key);
    }

    /**
     * 清除资源
     */
    public static void clearResource() {
        ResourceBundle.clearCache();
        INSTANCE.clear();
    }
}
