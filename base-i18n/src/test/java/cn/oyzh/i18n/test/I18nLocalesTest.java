package cn.oyzh.i18n.test;

import cn.oyzh.i18n.I18nLocales;
import org.junit.Test;

import java.util.Locale;

import static org.junit.Assert.assertEquals;

/**
 * I18nLocales 回退逻辑回归测试。
 *
 * @author oyzh
 * @since 2026-12-07
 */
public class I18nLocalesTest {

    @Test
    public void unknownLocaleFallsBackToUserDefault() {
        Locale previous = Locale.getDefault();
        try {
            Locale.setDefault(Locale.US);
            assertEquals(Locale.ENGLISH, I18nLocales.getLocale("unknown-locale-name"));
            assertEquals("English", I18nLocales.getLocaleDesc(Locale.of("xx")));
            assertEquals("en", I18nLocales.getLocaleName(Locale.of("xx")));
            assertEquals(Locale.ENGLISH, I18nLocales.getLocale(Locale.US.toString()));

            Locale.setDefault(Locale.JAPAN);
            assertEquals(Locale.JAPAN, I18nLocales.getLocale("unknown-locale-name"));
            assertEquals("日本語", I18nLocales.getLocaleDesc(Locale.of("xx")));

            Locale.setDefault(Locale.of("xx"));
            assertEquals(Locale.PRC, I18nLocales.getLocale("unknown-locale-name"));
        } finally {
            Locale.setDefault(previous);
        }
    }

    @Test
    public void supportedLocalesStillResolveDirectly() {
        assertEquals(Locale.TAIWAN, I18nLocales.getLocale("zh_TW"));
        assertEquals("中文（简体）", I18nLocales.getLocaleDesc(Locale.PRC));
        assertEquals("en", I18nLocales.getLocaleName(Locale.ENGLISH));
    }
}
