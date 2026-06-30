package com.cycads.assist.rowdata.common.model;

import lombok.Getter;
import lombok.Setter;

import java.util.List;

/** 行式数据表格信息 */
@Getter
@Setter
public class TableInfo {
    /**
     * 列信息
     */
    private List<Column> columns;
    /**
     * 记录总数
     */
    private Long totalCount;
}
