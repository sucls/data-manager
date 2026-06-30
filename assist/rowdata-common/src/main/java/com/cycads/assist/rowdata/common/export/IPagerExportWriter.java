//
// Source code recreated from a .class file by IntelliJ IDEA
// (powered by FernFlower decompiler)
//

package com.cycads.assist.rowdata.common.export;

import java.io.Closeable;
import java.io.File;
import java.util.List;

public interface IPagerExportWriter extends Closeable {
    void open();

    void writeRowDatas(List<String[]> rowDataList, int startIndex);

    File getFile();

    void close();

    void writeHeader(String[] headers);
}
