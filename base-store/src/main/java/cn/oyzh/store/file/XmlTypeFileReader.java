package cn.oyzh.store.file;

import cn.oyzh.common.log.JulLog;
import cn.oyzh.common.util.CollectionUtil;
import cn.oyzh.common.xml.XmlHelper;

import javax.xml.stream.XMLEventReader;
import javax.xml.stream.XMLInputFactory;
import javax.xml.stream.events.XMLEvent;
import java.io.FileInputStream;
import java.util.Map;

/**
 * xml类型文件读取器
 *
 * @author oyzh
 * @since 2024-11-28
 */
public class XmlTypeFileReader extends TypeFileReader<FileRecord> {

    /**
     * xml读取器
     */
    private XMLEventReader reader;

    /**
     * 导入配置
     */
    private FileReadConfig config;

    /**
     * 字段列表
     */
    private FileColumns columns;

    /**
     * 构造xml类型文件读取器
     *
     * @param config  导入配置
     * @param columns 字段列表
     * @throws Exception 异常
     */
    public XmlTypeFileReader(FileReadConfig config, FileColumns columns) throws Exception {
        this.config = config;
        this.columns = columns;
        XMLInputFactory factory = XmlHelper.newFactory();
        this.reader = factory.createXMLEventReader(new FileInputStream(config.filePath()), config.charset());
        this.init();
    }

    @Override
    protected void init() throws Exception {
        while (this.reader.hasNext()) {
            XMLEvent event = this.reader.nextEvent();
            if (event.isStartElement()) {
                break;
            }
        }
    }

    @Override
    public FileRecord readRecord() throws Exception {
        Map<String, Object> map = FileXmlUtil.readRecord(this.reader);
        if (CollectionUtil.isEmpty(map)) {
            return null;
        }
        FileRecord record = new FileRecord();
        for (Map.Entry<String, Object> entry : map.entrySet()) {
            FileColumn column = this.columns.column(entry.getKey());
            if (column != null) {
                record.put(column.getPosition(), entry.getValue());
            }
        }
        return record;
//        String value = null;
//        FileRecord record = null;
//        boolean rootStart = false;
//        boolean childStart = false;
//        while (this.reader.hasNext()) {
//            XMLEvent event = this.reader.nextEvent();
//            // 根节点结束
//            if (event.isEndElement() && rootStart && !childStart) {
//                break;
//            }
//            // 根节点开始
//            if (event.isStartElement() && !rootStart) {
//                rootStart = true;
//                continue;
//            }
//            // 子节点开始
//            if (event.isStartElement() && !childStart) {
//                childStart = true;
//                StartElement element = event.asStartElement();
//                name = element.getName().getLocalPart();
//                continue;
//            }
//            // 子节点结束
//            if (event.isEndElement() && childStart) {
//                childStart = false;
//                if (record == null) {
//                    record = new FileRecord();
//                }
//                FileColumn column = this.columns.column(name);
//                record.put(column.getPosition(), value);
//                name = null;
//                value = null;
//                continue;
//            }
//            // 子节点数据
//            if (event.isCharacters() && name != null) {
//                value = event.asCharacters().getData();
//            }
//        }
//        return record;
    }

    @Override
    public void close() {
        try {
            if (this.reader != null) {
                this.reader.close();
            }
            this.reader = null;
            this.config = null;
            this.columns.clear();
            this.columns = null;
        } catch (Exception ex) {
            JulLog.error("Exception caught", ex);
        }
    }
}
