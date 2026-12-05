package cn.oyzh.pkg.test;

import org.junit.Test;

import java.util.regex.Pattern;

/**
 * 测试正则表达式对文件扩展名（.MF）的匹配。
 *
 * @author oyzh
 * @since 2026-10-06
 */
public class PatternTest {


    /**
     * 执行test1处理
     */
    @Test
    public void test1(){
        Pattern pattern = Pattern.compile(".*.MF", Pattern.CASE_INSENSITIVE);
        System.out.println(pattern.matcher("xx/xx.MF").matches());
    }

    /**
     * 执行test2处理
     */
    @Test
    public void test2(){
        System.out.println("xx".endsWith(""));
    }
}
