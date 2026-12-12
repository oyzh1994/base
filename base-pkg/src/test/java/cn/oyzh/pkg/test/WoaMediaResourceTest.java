package cn.oyzh.pkg.test;

import cn.oyzh.common.util.ResourceUtil;
import org.junit.Assert;
import org.junit.Test;

import java.io.InputStream;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;

/**
 * 验证 base-pkg 内置的 WinARM64 JavaFX native 库。
 *
 * @author oyzh
 * @since 2026-12-12
 */
public class WoaMediaResourceTest {

    private static final String GRAPHICS_LIB_DIR = "/jfx/libs/windows_arm64/javafx-graphics";

    private static final String MEDIA_LIB_DIR = "/jfx/libs/windows_arm64/javafx-media";

    private static final List<String> REQUIRED_DLLS = Arrays.asList(
            "jfxmedia.dll",
            "fxplugins.dll",
            "gstreamer-lite.dll",
            "glib-lite.dll",
            "ffi-7.dll"
    );

    /**
     * media 内置 native 库必须齐全，并与 javafx.graphics 一样放在平台资源目录中。
     */
    @Test
    public void bundledResourcesExist() throws Exception {
        List<String> files = ResourceUtil.listFiles(MEDIA_LIB_DIR);
        for (String dll : REQUIRED_DLLS) {
            Assert.assertTrue("bundled dll missing: " + dll, files.contains(dll));
        }
    }

    /**
     * media 内置 DLL 必须是 ARM64 PE 文件，避免混入 x64 空壳库。
     */
    @Test
    public void bundledDllsAreArm64() throws Exception {
        for (String dll : REQUIRED_DLLS) {
            assertArm64(MEDIA_LIB_DIR + "/" + dll);
        }
    }

    /**
     * 所有 WinARM 内置 DLL（graphics + media）都必须是 ARM64。
     * Windows ARM64 不需要 vcruntime140_1.dll，该 DLL 只有 x64 版本，
     * 任何 ARM64 JavaFX DLL 都不导入它，因此不能放进内置资源目录。
     */
    @Test
    public void allBundledDllsAreArm64() throws Exception {
        for (String dir : Arrays.asList(GRAPHICS_LIB_DIR, MEDIA_LIB_DIR)) {
            for (String file : ResourceUtil.listFiles(dir)) {
                if (file.toLowerCase(Locale.ROOT).endsWith(".dll")) {
                    assertArm64(dir + "/" + file);
                }
            }
        }
    }

    private static void assertArm64(String resource) throws Exception {
        try (InputStream in = ResourceUtil.getResourceAsStream(resource)) {
            Assert.assertNotNull("bundled dll missing: " + resource, in);
            byte[] head = new byte[4096];
            int len = in.read(head);
            Assert.assertTrue("dll too small: " + resource, len > 0x40);
            int pe = readInt(head, 0x3c);
            Assert.assertTrue("invalid PE header: " + resource, pe + 6 < len);
            int machine = readShort(head, pe + 4);
            Assert.assertEquals(resource + " is not ARM64", 0xaa64, machine);
        }
    }

    private static int readShort(byte[] data, int offset) {
        return (data[offset] & 0xff) | ((data[offset + 1] & 0xff) << 8);
    }

    private static int readInt(byte[] data, int offset) {
        return readShort(data, offset) | (readShort(data, offset + 2) << 16);
    }
}
