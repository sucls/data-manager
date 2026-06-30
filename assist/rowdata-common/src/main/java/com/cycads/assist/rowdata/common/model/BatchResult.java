package com.cycads.assist.rowdata.common.model;

import lombok.Getter;
import lombok.Setter;

import java.util.List;

/** 文件分块执行结果 */
@Getter
@Setter
public class BatchResult<R> {
    /**
     * 块号
     */
    private int batchIndex;
    /**
     * 块大小
     */
    private int batchCount;

    /**
     * 成功记录数
     */
    private int successCount;

    /**
     * 块执行结果消息
     */
    private String message;

    /**
     * 错误数据集合
     */
    private List<R> errorRowDataList;

}
