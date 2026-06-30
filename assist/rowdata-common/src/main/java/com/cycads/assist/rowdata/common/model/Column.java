package com.cycads.assist.rowdata.common.model;

import lombok.Getter;
import lombok.Setter;

/** 数据列 */
@Getter
@Setter
public class Column {

    /**
     * 文本
     */
    private String text;
    /**
     * 数据类型
     */
    private String dataType;

    /**
     * 精度
     */
    private Integer precision;

    private String comment; //列描述

    public String getText() {
        return text;
    }

    public Column setText(String text) {
        this.text = text;
        return this;
    }

    public String getDataType() {
        return dataType;
    }

    public Column setDataType(String dataType) {
        this.dataType = dataType;
        return this;
    }

    public Integer getPrecision() {
        return precision;
    }

    public Column setPrecision(Integer precision) {
        this.precision = precision;
        return this;
    }
}
