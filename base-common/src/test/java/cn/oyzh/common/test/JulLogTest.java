package cn.oyzh.common.test;

import cn.oyzh.common.log.JulLog;
import org.junit.Test;

/**
 * 测试日志组件 JulLog 在不同占位符风格下的输出。
 *
 * @author oyzh
 * @since 2024-11-15
 */
public class JulLogTest {

    /**
     * 测试
     */
    @Test
    public void test() {
        JulLog.trace("trace");
        JulLog.debug("debug");
        JulLog.info("info");
        JulLog.warn("warn");
        JulLog.error("error");
        JulLog.error("error1-{}", "1");
        JulLog.error("error2-{}", 2);
        JulLog.error("error3-{}", new Object());
        JulLog.error("{}={}ms", "test1", 2L);
        JulLog.info("{}={}ms", "test1", 3L);
        try {
            System.out.println(1 / 0);
        } catch (Exception ex) {
            JulLog.error("error3", ex);
        }
    }

    /**
     * 执行test1处理
     */
    @Test
    public void test1() {
        JulLog.trace("trace");
        JulLog.debug("debug");
        JulLog.info("info");
        JulLog.warn("warn");
        JulLog.error("error");
        JulLog.error("error1-{}", "1");
        JulLog.error("error2-{}", 2);
        JulLog.error("error3-{}", new Object());
        JulLog.error("{0}={1}ms", "test1", 2L);
        JulLog.info("{0}={1}ms", "test1", 3L);
        try {
            System.out.println(1 / 0);
        } catch (Exception ex) {
            JulLog.error("error3", ex);
        }
    }

    /**
     * 执行test2处理
     */
    @Test
    public void test2() {
        JulLog.trace("trace");
        JulLog.debug("debug");
        JulLog.info("info");
        JulLog.warn("warn");
        JulLog.error("error");
        JulLog.error("error1-{}", "1");
        JulLog.error("error2-{}", 2);
        JulLog.error("error3-{}", new Object());
        JulLog.error("%s=%dms", "test1", 2L);
        JulLog.info("%s=%dms", "test1", 3L);
        try {
            System.out.println(1 / 0);
        } catch (Exception ex) {
            JulLog.error("error3", ex);
        }
    }

    /**
     * 执行test3处理
     */
    @Test
    public void test3(){
        JulLog.info("{}={}ms", "\"aa\"", 3L);
    }
}
