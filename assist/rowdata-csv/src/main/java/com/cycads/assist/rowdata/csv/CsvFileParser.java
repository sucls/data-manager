package com.cycads.assist.rowdata.csv;

import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVParser;
import org.apache.commons.csv.CSVRecord;
import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;

import java.io.*;
import java.nio.charset.Charset;
import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.IntStream;
import java.util.stream.Stream;

public class CsvFileParser {

    private static final Log LOG = LogFactory.getLog(CsvFileParser.class);

    /**
     * 获取头信息
     * @param csvIn
     * @return
     */
    public static List<CsvHeader> readHeader(InputStream csvIn){
        List<CsvHeader> headers = new ArrayList<>();
        try {
            // 1. 处理输入流，跳过BOM标记
            InputStream processedStream = skipBom(csvIn);
            CSVParser parse = CSVParser.parse(processedStream, Charset.defaultCharset(),  CSVFormat.DEFAULT);
            parse.getHeaderNames().forEach(header->{
                headers.add( new CsvHeader(header, "string") );// fixme
            });
        } catch (IOException e) {
            LOG.error(String.format("解析csv文件出错 %s",e.getMessage()), e);
        }
        return headers;
    }

    /**
     * 处理InputStream，移除UTF-8 BOM标记（如果存在）
     * @param inputStream 原始输入流
     * @return 处理后的输入流（已跳过BOM）
     */
    public static InputStream skipBom(InputStream inputStream) throws IOException {
        // 使用 PushbackInputStream 包装原始流，并设置回推缓冲区大小为3
        PushbackInputStream pushbackInputStream = new PushbackInputStream(inputStream, 3);
        // 读取前3个字节判断是否为UTF-8 BOM（EF BB BF）
        byte[] bom = new byte[3];
        int read = pushbackInputStream.read(bom);

        // 检查是否为UTF-8 BOM
        if (read >= 3 && bom[0] == (byte) 0xEF && bom[1] == (byte) 0xBB && bom[2] == (byte) 0xBF) {
            // 存在BOM，已跳过，直接返回当前流
            return pushbackInputStream;
        } else {
            // 不是BOM，或者文件不足3个字节
            // 将读取到的字节推回流的开头
            if (read > 0) {
                pushbackInputStream.unread(bom, 0, read);
            }
            return pushbackInputStream;
        }
    }

    public static List<Map<String,Object>> readData(InputStream csvIn){
        return readData(csvIn, null, -1);
    }

    public static List<Map<String,Object>> readData(InputStream csvIn, String[] headers){
        return readData(csvIn, headers, -1);
    }

    public static List<Map<String,Object>> readData(InputStream csvFile, int limit){
        return readData(csvFile, null, limit);
    }

    /**
     * 获取数据
     * @param csvIn
     * @param reHeaders 新的头
     * @param limit
     * @return
     */
    public static List<Map<String,Object>> readData(InputStream csvIn, String[] reHeaders, int limit){
        try {
            CSVFormat csvFormat = CSVFormat.Builder.create().setHeader(Objects.requireNonNullElse(reHeaders, new String[]{})).get();
            CSVParser parse = CSVParser.parse(csvIn, Charset.defaultCharset(), csvFormat);
            List<String> headers = parse.getHeaderNames();

            List<CSVRecord> records = parse.getRecords();
            if( limit > -1 ){
                return records.stream().limit(limit).map(record->parseData(headers,record)).collect(Collectors.toList());
            }else{
                return records.stream().map(record->parseData(headers,record)).collect(Collectors.toList());
            }
        } catch (IOException e) {
            LOG.error(String.format("解析csv文件出错 %s",e.getMessage()), e);
        }
        return Collections.emptyList();
    }

    private static Map<String, Object> parseData(List<String> headers,CSVRecord record) {
        int size = record.size();
        Map<String, Object> data = new LinkedHashMap<>();
        IntStream.range(0,headers.size()).forEach(i->{
            data.put(headers.get(i), i<size?record.get(i):"");
        });
        return data;
    }

}

