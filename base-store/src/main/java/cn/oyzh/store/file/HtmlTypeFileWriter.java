package cn.oyzh.store.file;

import cn.oyzh.common.file.LineFileWriter;
import cn.oyzh.common.log.JulLog;
import cn.oyzh.common.util.IOUtil;

import java.io.FileNotFoundException;
import java.util.List;
import java.util.Map;

/**
 * html类型文件写入器
 *
 * @author oyzh
 * @since 2024-11-28
 */
public class HtmlTypeFileWriter extends TypeFileWriter<FileRecord> {

    /**
     * 字段列表
     */
    private FileColumns columns;

    /**
     * 导出配置
     */
    private FileWriteConfig config;

    /**
     * 文件写入器
     */
    private LineFileWriter writer;

    /**
     * 构造html类型文件写入器
     *
     * @param config  导出配置
     * @param columns 字段列表
     * @throws FileNotFoundException 异常
     */
    public HtmlTypeFileWriter(FileWriteConfig config, FileColumns columns) throws FileNotFoundException {
        this.columns = columns;
        this.config = config;
        this.writer = LineFileWriter.create(config.filePath(), config.charset());
    }

    @Override
    public void writeHeader() throws Exception {
        String head = """
                <!DOCTYPE html>
                <html>
                <head>
                <meta charset="UTF-8">
                <style>
                table{
                border-collapse: collapse;
                width: 100%;
                }
                th, td{
                text-align: left;
                padding: 8px;
                }
                tr:nth-child(even){
                background-color: #fafafa;
                }
                th{
                background-color: #7799AA;
                color: white;
                }
                </style>
                </head>
                <body>
                <table>
                """;
        List<FileColumn> columnList = columns.sortOfPosition();
        StringBuilder builder = new StringBuilder(head);
        builder.append("\n<tr>");
        for (FileColumn dbColumn : columnList) {
            builder.append("<th>").append(dbColumn.getName()).append("</th>");
        }
        builder.append("</tr>");
        this.writer.writeLine(builder.toString());
    }

    @Override
    public void writeTrial() throws Exception {
        String tail = """
                </table>
                </body>
                </html>
                """;
        this.writer.writeLine(tail);
    }

    @Override
    public void writeRecord(FileRecord object) throws Exception {
        StringBuilder builder = new StringBuilder("<tr>");
        Object[] values = new Object[object.size()];
        for (Map.Entry<Integer, Object> entry : object.entrySet()) {
            int index = entry.getKey();
            Object val = entry.getValue();
            values[index] = val;
        }
        for (Object val : values) {
            builder.append("<td>").append(val).append("</td>");
        }
        builder.append("</tr>");
        this.writer.writeLine(builder.toString());
    }

    @Override
    public void close() {
        try {
            IOUtil.close(this.writer);
            this.writer = null;
            this.config = null;
            this.columns.clear();
            this.columns = null;
        } catch (Exception ex) {
            JulLog.error("Exception caught", ex);
        }
    }
}
