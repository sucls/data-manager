package com.cycads.assist.excel;

import com.alibaba.excel.context.AnalysisContext;
import com.alibaba.excel.event.SyncReadListener;
import com.alibaba.excel.metadata.data.ReadCellData;

import java.util.Map;

public class ExcelDataReadListener extends SyncReadListener {

    @Override
    public void invokeHead(Map<Integer, ReadCellData<?>> headMap, AnalysisContext context) {
        super.invokeHead(headMap, context);
    }

}
