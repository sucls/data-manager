package com.cycads.assist.rowdata.xls;

import com.cycads.assist.rowdata.common.RowFileExecutor;
import com.cycads.assist.rowdata.common.model.BatchResult;
import com.cycads.assist.rowdata.common.model.RowResult;
import com.cycads.assist.rowdata.xls.util.XlsRowFileUtils;
import org.springframework.util.StringUtils;

import java.io.InputStream;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.function.Function;
import java.util.stream.Collectors;

/** excel文件读取执行器 */
public class XlsRowFileExecutor<R> extends RowFileExecutor<R> {

    private static final long serialVersionUID = -2162480848713690L;

    /**
     * 数据开始行（1开始）
     */
    private int rowIndex;

    public XlsRowFileExecutor() {
        this(1);
    }

    public XlsRowFileExecutor(int rowIndex) {
        this.rowIndex = rowIndex;
    }

    @Override
    protected void readRow(InputStream inputStream, int sheetIndex, Function<RowResult, Integer> rowReader) {
        // 读取第一个sheet的数据
        XlsRowFileUtils.processSheets(inputStream, sheetIndex, Collections.singletonList(rowReader));
    }

    @Override
    protected Function<RowResult, Integer> generateRowReader(
            String taskId,
            Function<RowResult, R> rowMapper,
            Function<List<R>, BatchResult<R>> batchExecutor) {

        List<String> rowHeaders = new ArrayList<>();
        return (rowResult) -> {
            // excel 表头处理
            if (rowResult.getRowIndex() < rowIndex) {
                List<String> headers = rowResult.rowDataList()
                        .stream()
                        .map(String::strip)
                        .toList();
                rowHeaders.addAll(headers);
                return null;
            } else {
                rowResult.setHeaders(rowHeaders);
                this.processRow(taskId, rowResult, rowMapper, batchExecutor);
            }
            return rowResult.getRowIndex();
        };
    }
}
