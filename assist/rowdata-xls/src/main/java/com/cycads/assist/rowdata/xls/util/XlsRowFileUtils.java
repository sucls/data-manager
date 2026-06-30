package com.cycads.assist.rowdata.xls.util;

import com.cycads.assist.rowdata.common.model.RowResult;
import lombok.Getter;
import lombok.Setter;
import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.apache.poi.openxml4j.exceptions.InvalidFormatException;
import org.apache.poi.openxml4j.exceptions.OpenXML4JException;
import org.apache.poi.openxml4j.opc.OPCPackage;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.util.XMLHelper;
import org.apache.poi.xssf.eventusermodel.ReadOnlySharedStringsTable;
import org.apache.poi.xssf.eventusermodel.XSSFReader;
import org.apache.poi.xssf.eventusermodel.XSSFSheetXMLHandler;
import org.apache.poi.xssf.model.StylesTable;
import org.apache.poi.xssf.usermodel.XSSFComment;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.xml.sax.ContentHandler;
import org.xml.sax.InputSource;
import org.xml.sax.SAXException;
import org.xml.sax.XMLReader;

import javax.xml.parsers.ParserConfigurationException;
import java.io.*;
import java.util.*;
import java.util.function.Function;
import java.util.stream.IntStream;

/** excel文件处理工具类 */
public class XlsRowFileUtils {
    private static final Log logger = LogFactory.getLog(XlsRowFileUtils.class);
    private XlsRowFileUtils() {
    }

    /**
     * 多sheet页处理
     * <li>index为-1时遍历全部sheet</li>
     * <li>rowReaders中存储的是相应sheet页行数据读取逻辑</li>
     * <li>index为指定值时，处理指定序号的sheet页, rowReaders.get(0)为该sheet页的行数据读取逻辑</li>
     *
     * @param inputStream 文件输入流
     * @param sheetIndex  sheet页序号
     * @param rowReaders  excel文件所有sheet页行数据读取逻辑
     */
    public static void processSheets(InputStream inputStream, int sheetIndex, List<Function<RowResult, Integer>> rowReaders) {
        processSheets(inputStream, sheetIndex, rowReaders, -1);
    }

    /**
     *
     * @param inputStream
     * @return
     */
    public static List<String> processSheetHeader(InputStream inputStream) {
        List<String> headers = new ArrayList<>();
        Function<RowResult, Integer> rowReader = row ->{
            headers.addAll(Arrays.asList(row.getRowData()) );
            return 0;
        };

        try(OPCPackage pkg = OPCPackage.open(inputStream)) {
            XSSFReader xssfReader = new XSSFReader(pkg);
            Iterator<InputStream> sheetDataIterator = xssfReader.getSheetsData();
            ReadOnlySharedStringsTable strings = new ReadOnlySharedStringsTable(pkg);
            StylesTable styles = xssfReader.getStylesTable();
            RowContentHandler rowContentHandler = new RowContentHandler(rowReader);
            rowContentHandler.setMaxRow(1);
            if( sheetDataIterator.hasNext() ){
                processSheet(styles, strings, rowContentHandler, sheetDataIterator.next());
            }
        } catch (IOException | OpenXML4JException | SAXException e){
            logger.error(e.getMessage(), e);
        }
        return headers;
    }

    /**
     *
     * @param inputStream
     * @param sheetIndex
     * @param rowReaders
     * @param maxRow 读取最大行数 -1 读取所有，不包含改行号
     */
    public static void processSheets(InputStream inputStream, int sheetIndex, List<Function<RowResult, Integer>> rowReaders, int maxRow) {
        try(OPCPackage pkg = OPCPackage.open(inputStream)) {
            XSSFReader xssfReader = new XSSFReader(pkg);
            Iterator<InputStream> sheetDataIterator = xssfReader.getSheetsData();
            int curSheetIndex = 0;
            ReadOnlySharedStringsTable strings = new ReadOnlySharedStringsTable(pkg);
            StylesTable styles = xssfReader.getStylesTable();

            while (sheetDataIterator.hasNext()){
                InputStream sheetStream = sheetDataIterator.next();
                if(sheetIndex == -1 && curSheetIndex < rowReaders.size()){
                    // 遍历每个sheet
                    processSheet(styles, strings, new RowContentHandler(rowReaders.get(curSheetIndex), maxRow), sheetStream);
                } else if (sheetIndex > -1 && sheetIndex== curSheetIndex){
                    // 处理指定的sheet
                    processSheet(styles, strings, new RowContentHandler(rowReaders.get(0), maxRow), sheetStream);
                } else if (curSheetIndex > rowReaders.size()){
                    // 没有指定rowReader，则不做任何处理，退出循环
                    break;
                }
                curSheetIndex++;
            }
        } catch (IOException | OpenXML4JException | SAXException e){
            logger.error(e.getMessage(), e);
        }
    }

    public static List<String> readSheets(InputStream inputStream) {
        List<String> sheetNames = new ArrayList<>();
        Workbook workbook = null;
        try(OPCPackage pkg = OPCPackage.open(inputStream)) {
            XSSFReader xssfReader = new XSSFReader(pkg);
            workbook = new XSSFWorkbook(pkg);
            Workbook finalWorkbook = workbook;
            IntStream.range(0,workbook.getNumberOfSheets()).forEach(index->{
                Sheet sheet = finalWorkbook.getSheetAt(index);
                sheetNames.add(sheet.getSheetName());
            });

        } catch (IOException | OpenXML4JException e){
            logger.error(e.getMessage(), e);
        } finally {
            if( workbook != null ){
                try {
                    workbook.close();
                } catch (IOException e) {
                    logger.error(e.getMessage(), e);
                }
            }
        }
        return sheetNames;
    }

    private static void processSheet(
            StylesTable styles,
            ReadOnlySharedStringsTable strings,
            XSSFSheetXMLHandler.SheetContentsHandler sheetHandler,
            InputStream sheetInputStream){
        InputSource sheetSource = new InputSource(sheetInputStream);
        try {
            XMLReader sheetParser = XMLHelper.newXMLReader();
            DataFormatter formatter = new DataFormatter();
            ContentHandler handler = new XSSFSheetXMLHandler(styles, null, strings, sheetHandler, formatter, false);
            sheetParser.setContentHandler(handler);
            sheetParser.parse(sheetSource);
        } catch (SAXException | IOException e) {
            logger.error(e.getMessage());
        } catch (ParserConfigurationException e) {
            throw new RuntimeException("SAX parser appears to be broken - " + e);
        }
    }

    /**
     * 将excel文件转化昵称csv文件
     * @param excelFile
     * @param csvFile
     */
    public static void convertExcelToCsv(File excelFile, File csvFile) {
        try (FileInputStream fis = new FileInputStream(excelFile);
             Workbook workbook = new XSSFWorkbook(fis);
             FileWriter writer = new FileWriter(csvFile)) {

            // 获取第一个工作表
            Sheet sheet = workbook.getSheetAt(0);

            // 遍历每一行
            for (Row row : sheet) {
                for (int i = 0; i < row.getLastCellNum(); i++) {
                    Cell cell = row.getCell(i);
                    if (cell != null) {
                        switch (cell.getCellType()) {
                            case STRING:
                                // 写入字符串类型的单元格数据
                                writer.write(cell.getStringCellValue());
                                break;
                            case NUMERIC:
                                if (DateUtil.isCellDateFormatted(cell)) {
                                    // 写入日期类型的单元格数据
                                    writer.write(cell.getDateCellValue().toString());
                                } else {
                                    // 写入数字类型的单元格数据
                                    writer.write(String.valueOf(cell.getNumericCellValue()));
                                }
                                break;
                            case BOOLEAN:
                                // 写入布尔类型的单元格数据
                                writer.write(String.valueOf(cell.getBooleanCellValue()));
                                break;
                            default:
                                writer.write("");
                        }
                    }
                    // 每个单元格数据后添加逗号
                    if (i < row.getLastCellNum() - 1) {
                        writer.write(",");
                    }
                }
                // 每行数据末尾添加换行符
                writer.write("\n");
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }



    /**
     * excel列字符转序号
     *
     * @param colStr 列字符
     * @return 列序号
     */
    public static int excelColStrToNum(String colStr) {
        int length = colStr.length();
        int num = 0;
        int result = 0;
        for (int i = 0; i < length; i++) {
            char ch = colStr.charAt(length - i - 1);
            num = (ch - 'A' + 1);
            num *= (int) Math.pow(26, i);
            result += num;
        }
        return result;
    }

    private static class RowContentHandler implements XSSFSheetXMLHandler.SheetContentsHandler {
        private final Function<RowResult, Integer> rowReader;
        private RowResult rowResult;
        @Getter
        @Setter
        private int maxRow = -1;

        public RowContentHandler(Function<RowResult, Integer> rowReader) {
            this(rowReader, -1);
        }

        public RowContentHandler(Function<RowResult, Integer> rowReader, int maxRow) {
            this.rowReader = rowReader;
            this.maxRow = maxRow;
        }

        @Override
        public void startRow(int rowNum) {
            if (maxRow == -1 || rowNum < maxRow) {
                this.rowResult = new RowResult();
                this.rowResult.setRowIndex(rowNum);
            }

        }

        @Override
        public void endRow(int rowNum) {
            if (maxRow == -1 || rowNum < maxRow) {
                rowReader.apply(rowResult);
                rowResult = null;
            }
        }

        @Override
        public void cell(String cellReference, String formattedValue, XSSFComment comment) {
            if (rowResult != null) {
                int colIndex = excelColStrToNum(cellReference.replaceAll("[0-9]*", "")) - 1;
                rowResult.addCell(formattedValue, colIndex);
            }
        }
    }
}
