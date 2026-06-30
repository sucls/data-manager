package com.cycads.assist.rowdata.common;

import org.apache.commons.lang3.StringUtils;
import com.cycads.assist.rowdata.common.model.BatchResult;
import com.cycads.assist.rowdata.common.model.RowResult;
import lombok.Getter;
import lombok.Setter;
import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.util.*;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.Future;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Function;

/** 行式数据文件读取执行器 */
public abstract class RowFileExecutor<R> extends ThreadPoolTaskExecutor {
    private static final long serialVersionUID = -3169896612129011326L;

    /**
     * 块大小
     * <p>将文件分块，多线程执行</p>
     */
    @Getter
    @Setter
    private int batchSize = 1000;

    private final Object batchMonitor = new Object();

    private final Map<String, BatchData<R>> batchDataMap = Collections.synchronizedMap(new HashMap<>());

    @Override
    public void initialize() {
        super.initialize();
        this.setCorePoolSize(10);
    }

    /**
     * 每个文件会生成一个批处理任务，共享线程池
     * <p>主线程按行读取数据，当读取的行数达到batchSize时，将行数据提交到子线程中进行处理</p>
     *
     * @param file          文件
     * @param rowMapper     行数据解析
     * @param batchExecutor 数据批量处理逻辑
     * @return 各个块处理结果
     */
    public List<BatchResult<R>> processFile(
            File file,
            Function<RowResult, R> rowMapper,
            Function<List<R>, BatchResult<R>> batchExecutor) {
        List<BatchResult<R>> batchResults = new ArrayList<>();
        long startTime = System.currentTimeMillis();
        logger.info("开始执行文件导入，文件路径：" + file.getAbsolutePath());
        try (InputStream inputStream = Files.newInputStream(file.toPath())) {
            String taskId = startTask();
            readRow(inputStream, generateRowReader(taskId, rowMapper, batchExecutor));
            batchResults = this.close(taskId, batchExecutor);
            logger.info("文件" + file.getAbsolutePath() + "导入成功，共耗时：" + (System.currentTimeMillis() - startTime) + "毫秒");
        } catch (IOException ex) {
            logger.warn(ex.getMessage(), ex);
        }
        return batchResults;
    }

    /**
     * 每个文件会生成一个批处理任务，共享线程池
     * <p>主线程按行读取数据，当读取的行数达到batchSize时，将行数据提交到子线程中进行处理</p>
     *
     * @param inputStream   输入流
     * @param rowMapper     行数据解析
     * @param batchExecutor 数据批量处理逻辑
     * @return 各个块处理结果
     */
    public List<BatchResult<R>> processFile(
            InputStream inputStream,
            Function<RowResult, R> rowMapper,
            Function<List<R>, BatchResult<R>> batchExecutor) {
        List<BatchResult<R>> batchResults = new ArrayList<>();
        long startTime = System.currentTimeMillis();
        logger.info("开始执行文件导入");
        String taskId = startTask();
        readRow(inputStream, generateRowReader(taskId, rowMapper, batchExecutor));
        batchResults = this.close(taskId, batchExecutor);
        logger.info("文件导入成功，共耗时：" + (System.currentTimeMillis() - startTime) + "毫秒");
        return batchResults;
    }

    public List<BatchResult<R>> processFile(
            InputStream inputStream,
            Function<RowResult, R> rowMapper,
            Function<List<R>, BatchResult<R>> batchExecutor,
            int sheetIndex) {
        List<BatchResult<R>> batchResults = new ArrayList<>();
        long startTime = System.currentTimeMillis();
        logger.info("开始执行文件导入");
        String taskId = startTask();
        readRow(inputStream, sheetIndex, generateRowReader(taskId, rowMapper, batchExecutor));
        batchResults = this.close(taskId, batchExecutor);
        logger.info("文件导入成功，共耗时：" + (System.currentTimeMillis() - startTime) + "毫秒");
        return batchResults;
    }

    /**
     * 构建rowReader
     *
     * @param taskId        任务id
     * @param rowMapper     行数据解析逻辑，生成对象
     * @param batchExecutor 数据批量处理逻辑
     * @return rowReader 函数
     */
    protected Function<RowResult, Integer> generateRowReader(String taskId, Function<RowResult, R> rowMapper, Function<List<R>, BatchResult<R>> batchExecutor) {
        return (rowResult) -> {
            this.processRow(taskId, rowResult, rowMapper, batchExecutor);
            return rowResult.getRowIndex();
        };
    }

    /**
     * 读取一行
     *
     * @param inputStream 数据输入流
     * @param rowReader   读取逻辑
     */
    protected void readRow(InputStream inputStream, Function<RowResult, Integer> rowReader){
        readRow(inputStream, 0, rowReader);
    }

    protected abstract void readRow(InputStream inputStream, int sheetIndex, Function<RowResult, Integer> rowReader);

    /**
     * 启动一个文件处理任务
     *
     * @return 任务id
     */
    protected String startTask() {
        String taskId = UUID.randomUUID().toString();
        batchDataMap.put(taskId, new BatchData<>());
        return taskId;
    }

    /**
     * 处理数据行
     *
     * @param taskId        任务id
     * @param rowResult     行数据
     * @param rowMapper     行数据转换
     * @param batchExecutor 数据批量处理逻辑
     */
    protected void processRow(
            String taskId,
            RowResult rowResult,
            Function<RowResult, R> rowMapper,
            Function<List<R>, BatchResult<R>> batchExecutor) {
        if (rowResult == null) {
            return;
        }
        BatchData<R> batchData = batchDataMap.get(taskId);
        batchData.addRow(rowMapper.apply(rowResult));

        synchronized (this.batchMonitor) {
            if (batchData.canSubmit(batchSize)) {
                submitTask(batchData, batchExecutor);
            }
        }

    }

    /**
     * 等待文件导入任务执行结束
     *
     * @param taskId        任务id
     * @param batchExecutor 数据批处理逻辑，用于处理最后一批由于没有达到batchSize未提交的数据
     * @return 各个批次数据处理结果
     */
    protected List<BatchResult<R>> close(String taskId, Function<List<R>, BatchResult<R>> batchExecutor) {
        BatchData<R> batchData = batchDataMap.get(taskId);
        // 处理最后一批数据
        if (batchData.hasRowData()) {
            submitTask(batchData, batchExecutor);
        }
        List<BatchResult<R>> batchResults = new ArrayList<>();

        for (Future<BatchResult<R>> future : batchData.getFutures()) {
            try {
                BatchResult<R> batchResult = future.get();
                if (batchResult != null) {
                    batchResults.add(batchResult);
                }
            } catch (InterruptedException | ExecutionException e) {
                logger.warn(e.getMessage(), e);
                Thread.currentThread().interrupt();  // 恢复中断状态
                // 中断后退出循环
                break;
            }
        }
        batchDataMap.remove(taskId);
        return batchResults;
    }

    /**
     * 将数据提交到线程池中进行处理
     *
     * @param batchData     文件对应的批量数据处理对象
     * @param batchExecutor 数据批处理逻辑
     */
    private void submitTask(BatchData<R> batchData, Function<List<R>, BatchResult<R>> batchExecutor) {
        Future<BatchResult<R>> future = this.submit(new BatchExecutor<>(batchExecutor,
                new ArrayList<>(batchData.getBatchRowDataList()),
                batchData.getCurrentIndex().addAndGet(1)));
        batchData.addFuture(future);
        logger.info("加入第" + batchData.getCurrentIndex() + "批次任务");
        batchData.clearData();
    }


    @Getter
    @Setter
    private static class BatchData<R> {
        private List<R> batchRowDataList = Collections.synchronizedList(new ArrayList<>());
        private AtomicInteger currentIndex = new AtomicInteger();
        List<Future<BatchResult<R>>> futures = new ArrayList<>();

        public void addRow(R rowData) {
            batchRowDataList.add(rowData);
        }

        public boolean canSubmit(int batchSize) {
            return this.batchRowDataList.size() == batchSize;
        }

        public void addFuture(Future<BatchResult<R>> future) {
            this.futures.add(future);
        }

        public void clearData() {
            this.batchRowDataList.clear();
        }

        public boolean hasRowData() {
            return !this.batchRowDataList.isEmpty();
        }


    }

    /** 任务执行器 */
    @Getter
    @Setter
    private static class BatchExecutor<R> implements Callable<BatchResult<R>> {
        private static final Log logger = LogFactory.getLog(BatchExecutor.class);
        /**
         * 任务执行逻辑
         */
        private Function<List<R>, BatchResult<R>> batchExecutor;

        /**
         * 该文件块对应的行数据
         */
        private List<R> rowDataList;

        /**
         * 块索引
         */
        private int batchIndex;

        public BatchExecutor(Function<List<R>, BatchResult<R>> batchExecutor, List<R> rowDataList, int batchIndex) {
            this.batchExecutor = batchExecutor;
            this.rowDataList = rowDataList;
            this.batchIndex = batchIndex;
        }

        @Override
        public BatchResult<R> call() {
            int count = rowDataList != null ? rowDataList.size() : 0;
            BatchResult<R> batchResult = batchExecutor.apply(rowDataList);

            if (batchResult != null) {
                batchResult.setBatchCount(count);
                batchResult.setBatchIndex(batchIndex);
                logger.info("执行第" + batchResult.getBatchCount() + "批次任务，执行情况：共" + batchResult.getBatchCount() + "行数据。"
                        + (StringUtils.isNotEmpty(batchResult.getMessage()) ? batchResult.getMessage() : "") + "。");
                return batchResult;
            }
            return null;
        }
    }
}
