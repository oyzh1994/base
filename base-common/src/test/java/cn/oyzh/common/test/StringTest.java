package cn.oyzh.common.test;

import org.junit.Test;

/**
 * 验证字符串对嵌套 jar 路径中特殊分隔符的匹配判断。
 *
 * @author oyzh
 * @since 2026-09-17
 */
public class StringTest {

    /**
     * 执行test1处理
     */
    @Test
    public void test1(){
        String str="/Users/oyzh/Desktop/Package/EasyShell/1.2.2/EasyShell.app/Contents/runtime/Contents/Home/bin/nested:/Users/oyzh/Desktop/Package/EasyShell/1.2.2/EasyShell.app/Contents/app/easyshell-1.2.2_clip.jar/!BOOT-INF/lib/base-common-1.0.5.jar!";

        System.out.println(str.contains(":/")&&str.contains("/!"));
    }
}
