package com.cycads.assist.rowdata.xls;


import com.cycads.assist.rowdata.common.export.AbstractPagerExportWriter;
import com.cycads.assist.rowdata.common.model.Column;
import com.cycads.assist.rowdata.common.util.RowDataUtils;
import org.apache.commons.lang3.ArrayUtils;
import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.apache.poi.ss.usermodel.CellStyle;
import org.apache.poi.ss.usermodel.CellType;
import org.apache.poi.ss.usermodel.DataFormat;
import org.apache.poi.xssf.streaming.SXSSFCell;
import org.apache.poi.xssf.streaming.SXSSFRow;
import org.apache.poi.xssf.streaming.SXSSFSheet;
import org.apache.poi.xssf.streaming.SXSSFWorkbook;
import org.springframework.util.CollectionUtils;

import java.io.IOException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.function.Consumer;
import java.util.stream.IntStream;

public class XlsExportWriter extends AbstractPagerExportWriter {
    private final Log logger = LogFactory.getLog(XlsExportWriter.class);


    private SXSSFWorkbook xssfWorkbook;
    private SXSSFSheet sheet;
    private Column[] headers;
    private CellStyle textStyle;

    @Override
    public void open() {
        try {
            this.xssfWorkbook = new SXSSFWorkbook();
            textStyle = xssfWorkbook.createCellStyle();
            DataFormat format = xssfWorkbook.createDataFormat();
            textStyle.setDataFormat(format.getFormat("@"));
            this.sheet =  xssfWorkbook.createSheet();
            this.initOutputStream();
        } catch (Exception e) {
            logger.error("xls文件打开失败。", e);
        }
    }

    @Override
    public void writeRowDatas(List<String[]> rowDataList, int startIndex) {
        if(!CollectionUtils.isEmpty(rowDataList)){
            IntStream.range(0,rowDataList.size()).forEach(i->{
                writeSheetRow(sheet,rowDataList.get(i),startIndex+i+1,null);
            });
        }
    }

    @Override
    public void writeHeader(String[] headers) {
        this.headers = new Column[headers.length];
        String[] headerTexts = new String[headers.length];
        IntStream.range(0,headers.length).forEach(i->{
            this.headers[i] = parseHeaderColumn(headers[i]);
            headerTexts[i] = this.headers[i].getText();
        });
        writeSheetRow(sheet,headerTexts,0,null);
    }



    @Override
    public void close() {
        try {
            xssfWorkbook.write(this.getOutputStream());
            xssfWorkbook.close();
        } catch (IOException e) {
            logger.error("xls文件关闭失败。", e);
        }finally {
            super.close();
        }
    }

    /**
     *
     * @param sheet
     * @param rowData
     * @param rowNum
     */
    private synchronized void writeSheetRow(SXSSFSheet sheet, String[] rowData, int rowNum, Consumer<SXSSFCell> cellRender){
        SXSSFRow row = sheet.createRow(rowNum);
        if(ArrayUtils.isNotEmpty(rowData)){
            for(int col=0;col<rowData.length;col++){
                String cellValue = rowData[col];
                if(cellValue==null){
                    cellValue = "";
                }
                SXSSFCell cell = row.createCell(col);

                String dataType = findColumnDataType(col);

                if (DATA_TYPE_AUTO.equals(dataType) && RowDataUtils.isNumeric(cellValue)){
                    cell.setCellType(CellType.NUMERIC);
                    cell.setCellValue(convert2Double(cellValue));
                }else if( (!"string".equals(dataType) && !"String".equals(dataType) ) && RowDataUtils.isNumeric(cellValue)){
                    cell.setCellValue(new BigDecimal(cellValue).doubleValue());
                    cell.setCellType(CellType.NUMERIC);
                }else{
                    cell.setCellValue(cellValue);
                    cell.setCellType(CellType.STRING);
                    cell.setCellStyle(textStyle);
                }
                if(cellRender!=null){
                    cellRender.accept(cell);
                }
            }
        }
    }

    /**
     *
     * @param col
     * @return
     */
    private String findColumnDataType(int col) {
        if(this.headers!=null && this.headers.length>col){
            return this.headers[col].getDataType();
        }
        return DATA_TYPE_AUTO;
    }

    /**
     * 将字符串类型的数值转换为double，保留两位小数
     *
     * @param strValue 原始数值字符串
     * @return double类型的数值
     */
    private Double convert2Double(String strValue){
        return new BigDecimal(strValue).setScale(2, RoundingMode.HALF_UP).doubleValue();
    }
}
