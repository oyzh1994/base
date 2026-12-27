package cn.oyzh.common.xml;

import org.xml.sax.Attributes;
import org.xml.sax.SAXParseException;
import org.xml.sax.helpers.DefaultHandler;

import javax.xml.parsers.SAXParser;
import javax.xml.parsers.SAXParserFactory;
import java.io.File;
import java.nio.file.Path;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * XmlValidator 类。
 *
 * @author oyzh
 * @since 2026-12-03
 */
public class XmlValidator {

    /**
     * 判断 FXML 是否"无效"：空文件 / 仅注释+PI+空白 / 无根元素 / XML格式不合法(多根等)
     *
     * @param path 路径
     */
    public static boolean isEffectivelyEmpty(Path path) {
        File file = path.toFile();
        if (!file.exists() || file.length() == 0) {
            return true;
        }

        SAXParserFactory factory = SAXParserFactory.newInstance();
        factory.setNamespaceAware(false);
        factory.setValidating(false);
        try {
            // 关闭外部实体，防 XXE（安全实践）
            factory.setFeature("http://apache.org/xml/features/disallow-doctype-decl", true);
        } catch (Exception ignore) {
            // 解析器不支持该特性时忽略即可
        }

        AtomicInteger elementCount = new AtomicInteger(0);

        try {
            SAXParser parser = factory.newSAXParser();
            parser.parse(file, new DefaultHandler() {
                @Override
                public void startElement(String uri, String localName, String qName, Attributes attrs) {
                    // 注释、PI、XML声明都不会触发这里，只有真正的元素节点才计数
                    elementCount.incrementAndGet();
                }
            });
        } catch (SAXParseException e) {
            // 无根节点 / 多个平级根 / 标签不闭合 / prolog 错误 → 一律视为无效
            return true;
        } catch (Exception e) {
            return true;
        }

        // 解析成功，但整篇没有任何元素（只有 import 等 PI、注释、空白）→ 无根，视为无效
        return elementCount.get() == 0;
    }
}