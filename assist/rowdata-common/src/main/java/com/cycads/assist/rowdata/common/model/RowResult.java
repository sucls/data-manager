package com.cycads.assist.rowdata.common.model;

import lombok.Getter;
import lombok.Setter;
import org.springframework.util.StringUtils;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/** 从文件中读取到的行数据 */
@Getter
@Setter
public class RowResult {
    private int rowIndex;
    private String[] rowData;
    private List<String> headers;

    /**
     * 添加数据
     *
     * @param cellValue 数据
     * @param colIndex  数据列序号
     */
    public synchronized void addCell(String cellValue, int colIndex) {
        if(rowData==null){
            rowData = new String[]{};
        }

        if(colIndex>rowData.length){
            //补充空单元格
            int currentLen = rowData.length;
            for(int i=0;i<colIndex-currentLen;i++){
                rowData = StringUtils.addStringToArray(rowData,"");
            }
        }

        rowData = StringUtils.addStringToArray(rowData,cellValue);
    }

    public List<String>rowDataList() {
        return Arrays.asList(rowData);
    }
}
