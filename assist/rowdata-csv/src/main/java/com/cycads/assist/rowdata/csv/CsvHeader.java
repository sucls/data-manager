package com.cycads.assist.rowdata.csv;

import lombok.NoArgsConstructor;

@NoArgsConstructor
public class CsvHeader {

    private String name;

    private String dataType;

    public String getName() {
        return name;
    }

    public CsvHeader(String name, String dataType) {
        this.name = name;
        this.dataType = dataType;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDataType() {
        return dataType;
    }

    public void setDataType(String dataType) {
        this.dataType = dataType;
    }
}
