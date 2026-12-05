package cn.oyzh.common.test;

import cn.oyzh.common.util.NumberUtil;
import org.junit.Test;

/**
 * 测试数值范围校验工具 NumberUtil.checkBound 的边界判断。
 *
 * @author oyzh
 * @since 2024-10-18
 */
public class NumUtilTest {

    /**
     * 执行test1处理
     */
    @Test
    public void test1() {
        System.out.println(NumberUtil.checkBound(5, 10, 5, 10));
        System.out.println(NumberUtil.checkBound(5, 10, 6, 9));
        System.out.println(NumberUtil.checkBound(5, 10, 4, 9));
        System.out.println(NumberUtil.checkBound(5, 10, 4, 10));
        System.out.println(NumberUtil.checkBound(5, 10, 5, 11));
        System.out.println(NumberUtil.checkBound(5, 10, 0, 4));
    }

    /**
     * 执行test2处理
     */
    @Test
    public void test2() {
        System.out.println(NumberUtil.checkBound(168, 184, 159, 194));
    }

    /**
     * 执行test3处理
     */
    @Test
    public void test3() {
        System.out.println(NumberUtil.checkBound(5, 10, 0, 4));
    }

    /**
     * 执行test4处理
     */
    @Test
    public void test4() {
        System.out.println(NumberUtil.checkBound(5, 10, 11, 15));
    }
}
