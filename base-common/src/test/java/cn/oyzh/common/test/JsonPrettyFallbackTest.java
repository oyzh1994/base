package cn.oyzh.common.test;

import cn.oyzh.common.json.JSONUtil;
import org.junit.Test;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

/**
 * JSON 美化对非法文本的降级处理测试。
 * <p>
 * 数据库 JSON 字段可能存有历史遗留的非 JSON 文本，格式化时必须静默回退原文，
 * 不能在控制台打印解析异常堆栈。
 *
 * @author oyzh
 * @since 2026-12-19
 */
public class JsonPrettyFallbackTest {

    @Test
    public void invalidJsonKeepsOriginalTextWithoutStacktrace() {
        PrintStream original = System.err;
        ByteArrayOutputStream buffer = new ByteArrayOutputStream();
        try {
            System.setErr(new PrintStream(buffer));
            assertEquals("{a,b,中文}", JSONUtil.toPretty("{a,b,中文}"));
            assertEquals("{1,2,3}", JSONUtil.toPretty("{1,2,3}"));
            assertEquals("{x}", JSONUtil.toPretty("{x}"));
            assertEquals("}", JSONUtil.toPretty("}"));
        } finally {
            System.setErr(original);
        }
        assertEquals("非法 JSON 不应输出错误堆栈", "", buffer.toString().trim());
    }

    @Test
    public void validJsonIsPrettyPrinted() {
        String pretty = JSONUtil.toPretty("{\"a\":1}");
        assertTrue("合法 JSON 应换行美化: " + pretty, pretty.contains("\n"));
        assertTrue("合法 JSON 应保留内容: " + pretty, pretty.contains("\"a\""));
    }
}
