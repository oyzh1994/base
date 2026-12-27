package cn.oyzh.i18n.test;

import cn.oyzh.common.file.FileUtil;
import cn.oyzh.common.log.JulLog;
import cn.oyzh.common.thread.ThreadUtil;
import cn.oyzh.i18n.I18nGenerator;
import cn.oyzh.i18n.I18nLocales;
import org.junit.Ignore;
import org.junit.Test;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * 调用百度翻译为各项目生成并校正多语言资源文件。
 *
 * <p>这是手工维护工具而非单元测试：运行会调用外部接口并直接改写
 * src/main/resources 下的 properties（含头部时间戳），因此默认忽略，
 * 需要生成文案时请手动执行。</p>
 *
 * @author oyzh
 * @since 2025-01-23
 */
@Ignore("手工 i18n 生成器：会调用百度翻译并改写源码资源，默认不随测试执行")
public class I18nGeneratorTest {

     private final String skFile = "/Users/oyzh/Desktop/baidu_trans.sk";
//    private final String skFile = "C:\\Users\\Administrator\\Desktop\\baidu_trans.sk";
       //private final String skFile = "C:\\Users\\oyzh\\OneDrive\\桌面\\baidu_trans.sk";

     private final String baseDir1 = "/Users/oyzh/IdeaProjects/oyzh/base/base-i18n/src/main/resources";
//    private final String baseDir1 = "C:\\Users\\Administrator\\IdeaProjects\\base\\base-i18n\\src\\main\\resources";
    //private final String baseDir1 = "C:\\Users\\oyzh\\Projects\\base\\base-i18n\\src\\main\\resources";

    private final String baseDir2 = "/Users/oyzh/IdeaProjects/oyzh/easyredis/src/main/resources";
    //    private final String baseDir2 = "C:\\Users\\Administrator\\IdeaProjects\\easyredis\\src\\main\\resources";
    //    private final String baseDir2 = "C:\\Users\\oyzh\\Projects\\easyredis\\src\\main\\resources";

    private final String baseDir3 = "/Users/oyzh/IdeaProjects/oyzh/easyzk/src/main/resources";
    //    private final String baseDir3 = "C:\\Users\\Administrator\\IdeaProjects\\easyzk\\src\\main\\resources";
    //private final String baseDir3 = "C:\\Users\\oyzh\\Projects\\easyzk\\src\\main\\resources";

     private final String baseDir4 = "/Users/oyzh/IdeaProjects/oyzh/easyshell/src/main/resources";
//     private final String baseDir4 = "C:\\Users\\Administrator\\IdeaProjects\\easyshell\\src\\main\\resources";
//       private final String baseDir4 = "C:\\Users\\oyzh\\Projects\\easyshell\\src\\main\\resources";

    /**
     * 测试base
     */
    @Test
    public void test_base() {
        transLocales(baseDir1, "base_i18n");
        transLocales(baseDir1, "base_compound");
    }

    /**
     * 测试redis
     */
    @Test
    public void test_redis() {
        transLocales(baseDir2, "i18n");
    }

    /**
     * 测试zk
     */
    @Test
    public void test_zk() {
        transLocales(baseDir3, "i18n");
    }

    /**
     * 测试Shell
     */
    @Test
    public void test_shell() {
        transLocales(baseDir4, "i18n");
    }

    /**
     * 执行transLocales处理
     *
     * @param path 路径
     * @param filePrefix 文件前缀
     */
    private void transLocales(String path, String filePrefix) {
        List<Runnable> tasks = new ArrayList<>();
        for (Locale locale : I18nLocales.locales()) {
            // 中英无需翻译，默认支持
            if (locale == Locale.PRC || locale == Locale.ENGLISH) {
                continue;
            }
            tasks.add(() -> trans(path, locale, filePrefix));
        }
        ThreadUtil.submit(tasks);
    }

    /**
     * 执行trans处理
     *
     * @param path 路径
     * @param locale 区域设置
     * @param filePrefix 文件前缀
     */
    private void trans(String path, Locale locale, String filePrefix) {
        try {
            String name = locale.toString();
            String cnI18nFile = path + "/" + filePrefix + "_zh_CN.properties";
            String targetI18nFile = path + "/" + filePrefix + "_" + name + ".properties";
            I18nGenerator.i18nTranslate(skFile, cnI18nFile, targetI18nFile, locale);
//            I18nGenerator.i18nCorrection(cnI18nFile, targetI18nFile, locale);
            if (!locale.getCountry().isEmpty()) {
                name = locale.getLanguage();
                targetI18nFile = path + "/" + filePrefix + "_" + name + ".properties";
                if (FileUtil.exists(targetI18nFile)) {
                    I18nGenerator.i18nTranslate(skFile, cnI18nFile, targetI18nFile, locale);
//                    I18nGenerator.i18nCorrection(cnI18nFile, targetI18nFile, locale);
                }
            }
        } catch (IOException ex) {
            JulLog.error("Exception caught", ex);
        }
    }
}
