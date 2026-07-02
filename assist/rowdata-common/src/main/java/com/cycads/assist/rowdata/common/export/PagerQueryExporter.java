//
// Source code recreated from a .class file by IntelliJ IDEA
// (powered by FernFlower decompiler)
//

package com.cycads.assist.rowdata.common.export;

import java.io.File;
import java.text.MessageFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.Future;
import java.util.function.Consumer;
import java.util.function.Function;

import com.cycads.common.core.orm.Pager;
import com.cycads.common.core.orm.PagerRecords;
import com.cycads.common.core.domain.Domain;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.util.CollectionUtils;


public class PagerQueryExporter extends ThreadPoolTaskExecutor {
    private final int DEFAULT_CORE_POOL_SIZE = 10;

    public PagerQueryExporter() {
    }

    public void initialize() {
        super.initialize();
        this.setCorePoolSize(10);
    }

    public int export(IPagerExportWriter pagerExportWriter, int pageSize, int maxPageIndex, String[] headers, Function<Pager, PagerRecords> pagerQueryFunc, Function<Domain, String[]> rowDataConverter, Consumer<File> afterComplete) {
        int pageIndex = 1;
        List<Future<List<String[]>>> futures = new ArrayList<>();
        int count = 0;

        while(pageIndex > 0 && pageIndex < maxPageIndex) {
            Pager curPager = new Pager(pageIndex, pageSize, 1);
            PagerRecords<?> pagerRecords = pagerQueryFunc.apply(curPager);
            List<?> records = pagerRecords.getRecords();
            count += records.size();
            futures.add(this.submit(() -> this.executeRowDataConverter((List<? extends Domain>) records, rowDataConverter)));
            ++pageIndex;
            if (CollectionUtils.isEmpty(records) || records.size() < maxPageIndex) {
                pageIndex = -1;
            }
        }

        int finalCount = count;
        this.submit(() -> {
            this.completeWriter(pagerExportWriter, headers, futures, finalCount, afterComplete);
        });
        return count;
    }

    private void completeWriter(IPagerExportWriter pagerExportWriter, String[] headers, List<Future<List<String[]>>> futures, int rowCount, Consumer<File> afterComplete) {
        int writeCount = 0;
        pagerExportWriter.open();
        pagerExportWriter.writeHeader(headers);
        try {
            for (Future<List<String[]>> listFuture : futures) {
                try {
                    List<String[]> rowDataList = listFuture.get();
                    if (!CollectionUtils.isEmpty(rowDataList)) {
                        pagerExportWriter.writeRowDatas(rowDataList, writeCount);
                        writeCount += rowDataList.size();
                    }
                } catch (InterruptedException | ExecutionException var15) {
                    this.logger.info(var15.getMessage());
                    Thread.currentThread().interrupt();  // 恢复中断状态
                    // 中断后退出循环
                    break;
                }
            }

            this.logger.info(MessageFormat.format("总共{0}条数据，成功写入{1}条到文件.", rowCount, writeCount));
        } catch (Exception var17) {
            this.logger.error(var17.getMessage());
            Thread.currentThread().interrupt();  // 恢复中断状态
        } finally {
            pagerExportWriter.close();
            afterComplete.accept(pagerExportWriter.getFile());
            if (!pagerExportWriter.getFile().delete()) {
                this.logger.error("文件删除失败:" + pagerExportWriter.getFile().getAbsolutePath());
            }

        }

    }

    private List<String[]> executeRowDataConverter(List<? extends Domain> records, Function<Domain, String[]> rowDataConverter) {
        List<String[]> rowDataList = new ArrayList<>();
        if (!CollectionUtils.isEmpty(records)) {
            records.forEach((record) -> {
                String[] rowData = rowDataConverter.apply(record);
                if (rowData != null) {
                    rowDataList.add(rowData);
                }

            });
        }

        return rowDataList;
    }
}
