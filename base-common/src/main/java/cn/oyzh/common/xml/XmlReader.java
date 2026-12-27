package cn.oyzh.common.xml;

import cn.oyzh.common.log.JulLog;
import javax.xml.stream.XMLEventReader;
import javax.xml.stream.XMLInputFactory;
import javax.xml.stream.XMLStreamException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;

/**
 * xml读取器
 *
 * @author oyzh
 * @since 2024-11-14
 */
public class XmlReader implements AutoCloseable {

    /**
     * xml读取器
     */
    private XMLEventReader reader;

    /**
     * 读取流
     *
     * @param stream 流
     * @return XmlDocument
     */
    public XmlDocument read(InputStream stream) {
        return this.read(stream, StandardCharsets.UTF_8.name());
    }

    /**
     * 读取流
     *
     * @param stream   流
     * @param encoding 字符编码
     * @return XmlDocument
     */
    public XmlDocument read(InputStream stream, String encoding) {
        if (stream != null) {
            try {
                XMLInputFactory factory = XmlHelper.newFactory();
                this.reader = factory.createXMLEventReader(stream, encoding);
                return new XmlDocument(this.reader);
            } catch (XMLStreamException ex) {
                throw new RuntimeException(ex);
            }
        }
        return null;
    }

    @Override
    public void close() {
        if (this.reader != null) {
            try {
                this.reader.close();
            } catch (XMLStreamException ex) {
                JulLog.error("Exception caught", ex);
            }
        }
    }
}
