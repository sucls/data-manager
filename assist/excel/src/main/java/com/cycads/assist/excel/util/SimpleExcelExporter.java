package com.cycads.assist.excel.util;

import com.alibaba.excel.EasyExcel;
import com.alibaba.excel.write.handler.CellWriteHandler;
import com.cycads.common.core.exception.BusException;
import com.cycads.assist.excel.ExcelDataMapper;
import com.cycads.assist.excel.model.ExcelData;
import com.cycads.assist.excel.style.CustomColumnStyleStrategy;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.io.OutputStream;
import java.net.URLEncoder;
import java.nio.charset.Charset;
import java.util.Collection;
import java.util.stream.Collectors;

public class SimpleExcelExporter {

    /**
     * 列样式处理
     */
    static CellWriteHandler customColumnStyleStrategy = new CustomColumnStyleStrategy();

    /**
     *
     * @param response
     * @param data
     * @param exportName
     */
    public static <FROM> void exportFile(HttpServletResponse response,
                                         Collection<FROM> data,
                                         Class<? extends ExcelData> dataType,
                                         String exportName,
                                         ExcelDataMapper excelDataMapper){
        Collection outData = convertCollection(data, excelDataMapper);

        try(OutputStream os = response.getOutputStream()){
            // 设置响应头
            setResponse(response, exportName);

            EasyExcel.write(response.getOutputStream(), dataType)
                    .registerWriteHandler(customColumnStyleStrategy)
                    .sheet(exportName)
                    .doWrite(outData);
        } catch (IOException e) {
            throw new BusException(String.format("导出数据文件出错：%s", e.getMessage()), e);
        }
    }

    private static <FROM> Collection convertCollection(Collection<FROM> data, ExcelDataMapper excelDataMapper){
        Collection outData;
        // 转换
        if( excelDataMapper != null ){
            excelDataMapper.prepare();
            outData = data.stream()
                    .map(d->excelDataMapper.toExcel(d))
                    .collect(Collectors.toList());
        }else{
            outData = data;
        }
        return outData;
    }

    public static <FROM> void exportFile(OutputStream out,
                                         Collection<FROM> data,
                                         Class<? extends ExcelData> dataType,
                                         String exportName,
                                         ExcelDataMapper excelDataMapper){
        Collection outData = convertCollection(data, excelDataMapper);

        EasyExcel.write(out, dataType)
                .registerWriteHandler(customColumnStyleStrategy)
                .sheet(exportName)
                .doWrite(outData);
    }

    public static <FROM> void exportFile(HttpServletResponse response,
                                         Collection<? extends ExcelData> data,
                                         Class<? extends ExcelData> dataType,
                                         String exportName){
        exportFile(response, data, dataType, exportName, null);
    }

    private static void setResponse(HttpServletResponse response, String exportName) {
        response.setContentType("application/octet-stream");
        response.setCharacterEncoding("utf-8");
        response.setHeader("Content-disposition", "attachment;filename*=utf-8''" + URLEncoder.encode(exportName, Charset.defaultCharset()) + ".xlsx");
    }

}
