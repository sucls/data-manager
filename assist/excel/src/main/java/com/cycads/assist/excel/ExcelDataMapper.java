package com.cycads.assist.excel;

import com.cycads.assist.excel.model.ExcelData;

public interface ExcelDataMapper<FROM, TO extends ExcelData> {

    default void prepare(){

    }

    /**
     * 业务数据转换成excel数据
     * @param excelData
     * @return
     */
    FROM fromExcel(TO excelData);

    /**
     * excel数据转换成业务数据
     * @param excelAble
     * @return
     */
    TO toExcel(FROM excelAble);

}
