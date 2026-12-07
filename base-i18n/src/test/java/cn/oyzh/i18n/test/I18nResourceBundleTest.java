package cn.oyzh.i18n.test;

import cn.oyzh.i18n.I18nResourceBundle;
import org.junit.Test;

import java.util.Enumeration;
import java.util.HashSet;
import java.util.Set;

import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

/**
 * I18nResourceBundle#getKeys 枚举契约回归测试。
 *
 * @author oyzh
 * @since 2026-12-07
 */
public class I18nResourceBundleTest {

    @Test
    public void getKeysReturnsNonNullKeys() {
        Enumeration<String> keys = I18nResourceBundle.INSTANCE.getKeys();
        Set<String> values = new HashSet<>();
        while (keys.hasMoreElements()) {
            String key = keys.nextElement();
            assertNotNull(key);
            values.add(key);
        }
        assertTrue(values.contains("base.submit"));
        assertTrue(values.contains("base.compound.add.acl"));
    }
}
