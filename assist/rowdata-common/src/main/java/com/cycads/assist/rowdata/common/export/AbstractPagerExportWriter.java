//
// Source code recreated from a .class file by IntelliJ IDEA
// (powered by FernFlower decompiler)
//

package com.cycads.assist.rowdata.common.export;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.util.UUID;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.apache.commons.lang3.StringUtils;
import com.cycads.assist.rowdata.common.model.Column;
import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;


public abstract class AbstractPagerExportWriter implements IPagerExportWriter {
    protected final Log logger = LogFactory.getLog(this.getClass());

    private static final Pattern PATTERN_DATA_TYPE = Pattern.compile("DataType:([a-zA-Z]+)([\\d]*)");

    protected static final String DATA_TYPE_AUTO = "auto";

    private OutputStream outputStream;
    private File file;

    public AbstractPagerExportWriter() {
    }

    protected void initOutputStream() {
        String tempFileName = "export_file_" + UUID.randomUUID().toString();
        this.file = new File(this.getTempDirectory(), tempFileName);

        try {
            this.outputStream = new FileOutputStream(this.file);
        } catch (FileNotFoundException var3) {
            this.logger.error(var3.getMessage());
        }

    }

    protected Column parseHeaderColumn(String header) {
        Matcher dataTypeMatcher = PATTERN_DATA_TYPE.matcher(header);
        String text = header,dataType = DATA_TYPE_AUTO;
        Integer precision = null;
        if(dataTypeMatcher.find()){
            text = header.replaceAll(PATTERN_DATA_TYPE.pattern(),"");
            dataType = dataTypeMatcher.group(1);
            String scale = dataTypeMatcher.group(2);
            if(!StringUtils.isEmpty(scale)){
                precision = Integer.parseInt(scale);
            }
        }
        return new Column().setText(text).setDataType(dataType).setPrecision(precision);
    }

    protected OutputStream getOutputStream() {
        return this.outputStream;
    }

    public File getFile() {
        return this.file;
    }

    public void setFile(File file) {
        this.file = file;
    }

    protected File getTempDirectory() {
        String tempDir = System.getProperty("java.io.tmpdir");
        return new File(tempDir);
    }

    public void close() {
        if (this.outputStream != null) {
            try {
                this.outputStream.close();
            } catch (IOException var2) {
                this.logger.error("流关闭异常：" + var2.getMessage());
            }
        }
    }

}
