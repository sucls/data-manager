package com.cycads.assist.excel;

public interface ExcelMapper<FROM, TO> {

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
