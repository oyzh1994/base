package cn.oyzh.common.test;

import cn.oyzh.common.xml.XmlDocument;
import cn.oyzh.common.xml.XmlElement;
import cn.oyzh.common.xml.XmlReader;
import org.junit.Test;

/**
 * 测试 XML 读取工具解析 SVG 文档的性能与结果。
 *
 * @author oyzh
 * @since 2024-11-14
 */
public class XMLTest {

    /**
     * 执行test1处理
     */
    @Test
    public void test1() {
        XmlReader reader = new XmlReader();
        for (int i = 0; i < 1000; i++) {
            long start = System.currentTimeMillis();
           XmlDocument document= reader.read(getClass().getResourceAsStream("/audit.svg"));

            XmlElement element = document.getRootElement();
            System.out.println(element);
            long end = System.currentTimeMillis();
            System.out.println("cost:" + (end - start));
        }
    }
}
