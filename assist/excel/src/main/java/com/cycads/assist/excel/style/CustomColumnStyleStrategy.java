package com.cycads.assist.excel.style;

import com.alibaba.excel.write.handler.context.CellWriteHandlerContext;
import com.alibaba.excel.write.metadata.style.WriteCellStyle;
import com.alibaba.excel.write.metadata.style.WriteFont;
import com.alibaba.excel.write.style.column.AbstractColumnWidthStyleStrategy;
import org.apache.poi.ss.usermodel.Cell;

import java.util.HashSet;
import java.util.Set;

/** 单元格样式处理 */
public class CustomColumnStyleStrategy extends AbstractColumnWidthStyleStrategy {

    private Set<Integer> columnWidthIsSet = new HashSet<>();


    @Override
    public void afterCellDispose(CellWriteHandlerContext context) {
        Cell cell = context.getCell();

        if( context.getHead() ){
            if( !columnWidthIsSet.contains(cell.getColumnIndex()) ){
                context.getWriteSheetHolder().getSheet().setColumnWidth(cell.getColumnIndex(), 25*256);
            }

            WriteCellStyle writeCellStyle = context.getFirstCellData().getOrCreateStyle();
            WriteFont writeFont = writeCellStyle.getWriteFont();
            writeFont.setBold(true);
            writeFont.setFontName("宋体");
            writeFont.setFontHeightInPoints((short) 12);
        }
    }

}