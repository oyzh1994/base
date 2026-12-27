package cn.oyzh.store.file;

import cn.oyzh.common.log.JulLog;
import cn.oyzh.common.util.IOUtil;
import cn.oyzh.common.util.StringUtil;
import cn.oyzh.common.xls.WorkbookHelper;
import org.apache.poi.openxml4j.exceptions.InvalidFormatException;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;

import java.io.IOException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Map;

/**
 * excel类型文件写入器
 *
 * @author oyzh
 * @since 2024-11-28
 */
public class ExcelTypeFileWriter extends TypeFileWriter<FileRecord> {

    /**
     * 字段列表
     */
    private FileColumns columns;

    /**
     * 导出配置
     */
    private FileWriteConfig config;

    /**
     * excel工作簿
     */
    private Workbook workbook;

    /**
     * excel行索引
     */
    private int xlsRowIndex = 1;

    /**
     * 构造excel类型文件写入器
     *
     * @param config  导出配置
     * @param columns 字段列表
     * @throws IOException            异常
     * @throws InvalidFormatException 异常
     */
    public ExcelTypeFileWriter(FileWriteConfig config, FileColumns columns) throws IOException, InvalidFormatException {
        this.columns = columns;
        this.config = config;
        boolean isXlsx = StringUtil.endWithIgnoreCase(config.filePath(), ".xlsx");
        this.workbook = WorkbookHelper.create(isXlsx);
    }

    @Override
    public void writeHeader() throws Exception {
        if (this.config.includeTitle()) {
            // 重置行索引
            this.xlsRowIndex = 1;
            // 创建一个新的工作表sheet
            Sheet sheet = this.workbook.createSheet(this.config.sheetName());
            // 创建列名行
            Row headerRow = sheet.createRow(0);
            // 写入列名
            List<FileColumn> columnList = this.columns.sortOfPosition();
            for (int i = 0; i < columnList.size(); i++) {
                Cell cell = headerRow.createCell(i);
                cell.setCellValue(columnList.get(i).getDesc());
            }
            // 写入数据
            WorkbookHelper.write(this.workbook, this.config.filePath());
        }
    }

    /**
     * 刷新工作薄
     *
     * @throws IOException 异常
     */
    private void flush() throws IOException {
        WorkbookHelper.write(this.workbook, this.config.filePath());
    }

    /**
     * 写入记录
     *
     * @param record 记录
     * @param flush  是否刷新
     * @throws Exception 异常
     */
    protected void writeRecord(FileRecord record, boolean flush) throws Exception {
        // 获取当前页
        Sheet sheet;
        if (this.xlsRowIndex < 1) {
            sheet = this.workbook.createSheet(this.config.sheetName());
        } else {
            sheet = WorkbookHelper.getActiveSheet(this.workbook);
        }
        // 处理数据
        Object[] values = new Object[record.size()];
        for (Map.Entry<Integer, Object> entry : record.entrySet()) {
            int index = entry.getKey();
            Object val = entry.getValue();
            values[index] = val;
        }
        // 创建数据行
        Row row = sheet.createRow(this.xlsRowIndex++);
        // 填充数据列
        for (int i = 0; i < values.length; i++) {
//            Cell cell = row.createCell(i);
//            Object val = values[i];
//            switch (val) {
//                case null -> {
//                }
//                case Date v -> cell.setCellValue(v);
//                case Double v -> cell.setCellValue(v);
//                case String v -> cell.setCellValue(v);
//                case Boolean v -> cell.setCellValue(v);
//                case Calendar v -> cell.setCellValue(v);
//                case LocalDate v -> cell.setCellValue(v);
//                case LocalDateTime v -> cell.setCellValue(v);
//                case Number v -> cell.setCellValue(v.doubleValue());
//                default -> cell.setCellValue(val.toString());
//            }
            FileExcelUtil.setCellValue(row.createCell(i), values[i]);
        }
        if (flush) {
            this.flush();
        }
    }

    @Override
    public void writeRecord(FileRecord record) throws Exception {
        this.writeRecord(record, true);
    }

    @Override
    public void writeRecords(List<FileRecord> records) throws Exception {
        for (FileRecord record : records) {
            this.writeRecord(record, false);
        }
        this.flush();
    }

    @Override
    public void close() {
        try {
            IOUtil.close(this.workbook);
            this.workbook = null;
            this.config = null;
            this.columns.clear();
            this.columns = null;
        } catch (Exception ex) {
            JulLog.error("Exception caught", ex);
        }
    }
}
