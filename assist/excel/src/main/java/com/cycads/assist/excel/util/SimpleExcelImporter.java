package com.cycads.assist.excel.util;

import com.alibaba.excel.EasyExcel;
import com.alibaba.excel.cache.MapCache;
import com.alibaba.excel.cache.selector.EternalReadCacheSelector;
import com.alibaba.excel.cache.selector.ReadCacheSelector;
import com.alibaba.excel.read.listener.ReadListener;
import com.cycads.assist.excel.ExcelDataMapper;
import com.cycads.assist.excel.ExcelDataReadListener;
import com.cycads.assist.excel.ExcelMapper;
import com.cycads.assist.excel.model.ExcelData;
import org.apache.commons.collections4.CollectionUtils;

import java.io.InputStream;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

public class SimpleExcelImporter {

    private static ReadListener newReadListener(){
        return new ExcelDataReadListener();
    }

    /**
     *
     * @param in
     * @param dataType
     * @return
     * @param <T>
     */
    public static <FROM, TO extends ExcelData> List<FROM> importData(InputStream in, Class<TO> dataType, ExcelDataMapper<FROM,TO> excelDataMapper){
        List<TO> data = EasyExcel.read(in, dataType, newReadListener()).readCache(new MapCache()).sheet().doReadSync();
        if(CollectionUtils.isEmpty( data )){
            return Collections.emptyList();
        }
        excelDataMapper.prepare();
        return data.stream().map(d->excelDataMapper.fromExcel(d)).collect(Collectors.toList());
    }

    /**
     *
     * @param in
     * @param dataType
     * @return
     * @param <TO>
     */
    public static <TO extends ExcelData> List<TO> importData(InputStream in, Class<TO> dataType){
        List<TO> data = EasyExcel.read(in, dataType, newReadListener()).readCache(new MapCache()).sheet().doReadSync();
        if(CollectionUtils.isEmpty( data )){
            return Collections.emptyList();
        }
        return data;
    }

    /**
     * 任意类型转换
     * @param in
     * @param dataType
     * @param excelMapper
     * @return
     * @param <FROM>
     * @param <TO>
     */
    public static <FROM, TO> List<FROM> doImport(InputStream in, Class<TO> dataType, ExcelMapper<FROM,TO> excelMapper){
        List<TO> data = EasyExcel.read(in, dataType, newReadListener())
                .readCache(new MapCache())
                .sheet().doReadSync();
        if(CollectionUtils.isEmpty( data )){
            return Collections.emptyList();
        }
        excelMapper.prepare();
        return data.stream().map(excelMapper::fromExcel).collect(Collectors.toList());
    }

    public static <FROM, TO> List<FROM> doImport(InputStream in, Class<TO> dataType, ReadListener<TO> readListener, ExcelMapper<FROM,TO> excelMapper){
        List<TO> data = EasyExcel.read(in, dataType, readListener)
                .readCache(new MapCache())
                .sheet().doReadSync();
        if(CollectionUtils.isEmpty( data )){
            return Collections.emptyList();
        }
        excelMapper.prepare();
        return data.stream().map(excelMapper::fromExcel).collect(Collectors.toList());
    }

}
