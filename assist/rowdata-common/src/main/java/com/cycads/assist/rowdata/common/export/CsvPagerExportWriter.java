//
// Source code recreated from a .class file by IntelliJ IDEA
// (powered by FernFlower decompiler)
//

package com.cycads.assist.rowdata.common.export;

import org.apache.commons.lang3.ArrayUtils;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;

import java.io.BufferedWriter;
import java.io.IOException;
import java.io.OutputStreamWriter;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

public class CsvPagerExportWriter extends AbstractPagerExportWriter implements IPagerExportWriter {
    private BufferedWriter csvWriter;

    public CsvPagerExportWriter() {
    }

    public void open() {
        this.initOutputStream();
        if (this.getOutputStream() != null) {
            this.csvWriter = new BufferedWriter(new OutputStreamWriter(this.getOutputStream(), StandardCharsets.UTF_8), 1024);
        }

    }

    public void writeRowDatas(List<String[]> rowDataList, int startIndex) {
        if (this.csvWriter != null && !CollectionUtils.isEmpty(rowDataList)) {
            rowDataList.forEach(this::writeRowData);

            try {
                this.csvWriter.flush();
            } catch (IOException var4) {
                this.logger.error(var4.getMessage());
            }
        }

    }

    private void writeRowData(String[] rowData) {
        if (!ArrayUtils.isEmpty(rowData)) {
            List<String> texts = new ArrayList<>();

            for (String rowDatum : rowData) {
                String text = rowDatum;
                if (text == null) {
                    text = "";
                }

                texts.add(text.replace("\"", "“"));
            }

            try {
                this.csvWriter.write("\"");
                this.csvWriter.write(StringUtils.arrayToDelimitedString(texts.toArray(), "\",\""));
                this.csvWriter.write("\"");
                this.csvWriter.newLine();
            } catch (IOException var7) {
                this.logger.warn(var7.getMessage());
            }
        }

    }

    public void close() {
        try {
            this.csvWriter.flush();
            this.csvWriter.close();
        } catch (IOException var2) {
            this.logger.error("流关闭异常：" + var2.getMessage());
        }

        super.close();
    }

    public void writeHeader(String[] headers) {
        List<String[]> rowData = new ArrayList<>();
        rowData.add(headers);
        this.writeRowDatas(rowData, 0);
    }
}
