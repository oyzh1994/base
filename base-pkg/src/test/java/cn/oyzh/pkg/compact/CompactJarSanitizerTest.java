package cn.oyzh.pkg.compact;

import cn.oyzh.pkg.compact.CompactJarSanitizer;
import org.junit.Test;

import java.nio.charset.StandardCharsets;

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/**
 * CompactJarSanitizerTest 测试类。
 *
 * @author oyzh
 * @since 2026-11-13
 */
public class CompactJarSanitizerTest {

    /**
     * 执行enabledBy默认值处理
     */
    @Test
    public void enabledByDefault() {
        String property = "compact.jar.sanitize.dependencies";
        String previous = System.getProperty(property);
        try {
            System.clearProperty(property);
            assertTrue(CompactJarSanitizer.isEnabled());
            System.setProperty(property, "true");
            assertTrue(CompactJarSanitizer.isEnabled());
            System.setProperty(property, "false");
            assertFalse(CompactJarSanitizer.isEnabled());
        } finally {
            if (previous == null) {
                System.clearProperty(property);
            } else {
                System.setProperty(property, previous);
            }
        }
    }

    /**
     * 执行detectsJarSignatureEntries处理
     */
    @Test
    public void detectsJarSignatureEntries() {
        assertTrue(CompactJarSanitizer.isSignatureEntry("META-INF/TEST.SF"));
        assertTrue(CompactJarSanitizer.isSignatureEntry("meta-inf/test.rsa"));
        assertTrue(CompactJarSanitizer.isSignatureEntry("META-INF/TEST.DSA"));
        assertTrue(CompactJarSanitizer.isSignatureEntry("META-INF/TEST.EC"));
        assertFalse(CompactJarSanitizer.isSignatureEntry("META-INF/services/foo.SF"));
        assertFalse(CompactJarSanitizer.isSignatureEntry("TEST.SF"));
    }

    /**
     * 执行removesPer条目ManifestSections处理
     */
    @Test
    public void removesPerEntryManifestSections() {
        byte[] manifest = ("Manifest-Version: 1.0\r\n"
                + "Created-By: test\r\n"
                + "\r\n"
                + "Name: dependency/DependencyMarker.class\r\n"
                + "SHA-256-Digest: abc\r\n").getBytes(StandardCharsets.UTF_8);

        String sanitized = new String(CompactJarSanitizer.sanitizeManifest(manifest),
                StandardCharsets.UTF_8);

        assertTrue(sanitized.contains("Manifest-Version: 1.0"));
        assertTrue(sanitized.contains("Created-By: test"));
        assertFalse(sanitized.contains("Name:"));
        assertFalse(sanitized.contains("SHA-256-Digest"));
    }

    /**
     * 执行keepsManifestWithoutSignature数据Unchanged处理
     */
    @Test
    public void keepsManifestWithoutSignatureDataUnchanged() {
        byte[] manifest = ("Manifest-Version: 1.0\r\n"
                + "Automatic-Module-Name: test.module\r\n").getBytes(StandardCharsets.UTF_8);

        assertArrayEquals(manifest, CompactJarSanitizer.sanitizeManifest(manifest));
    }

    /**
     * 执行removesManifestDigest属性处理
     */
    @Test
    public void removesManifestDigestAttributes() {
        byte[] manifest = ("Manifest-Version: 1.0\r\n"
                + "SHA-256-Digest-Manifest: abc\r\n"
                + "\r\n").getBytes(StandardCharsets.UTF_8);

        String sanitized = new String(CompactJarSanitizer.sanitizeManifest(manifest),
                StandardCharsets.UTF_8);

        assertFalse(sanitized.contains("Digest-Manifest"));
    }
}
