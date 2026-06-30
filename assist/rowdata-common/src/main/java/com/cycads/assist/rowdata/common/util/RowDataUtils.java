package com.cycads.assist.rowdata.common.util;

import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.BeanWrapper;
import org.springframework.beans.BeanWrapperImpl;

import java.util.HashMap;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** 行数据处理工具类 */
public class RowDataUtils {
    private static final Pattern NUMBER_PATTERN = Pattern.compile("-?[0-9]+(\\.[0-9]+)?");

    private RowDataUtils() {
    }

    /**
     * 将rowData映射为对象
     *
     * @param props   有序的对象属性数组，属性的顺序为rowData中值的顺序一致
     * @param rowData 行数据
     * @param clazz   对象类型
     * @param <T>     对象类型
     * @return 指定类型的对象示例
     */
    public static <T> T mapObject(String[] props, String[] rowData, Class<T> clazz) {
        T obj = BeanUtils.instantiateClass(clazz);
        BeanWrapper beanWrapper = new BeanWrapperImpl(obj);
        for (int index = 0; index < props.length; index++) {
            String prop = props[index];
            if (beanWrapper.isWritableProperty(prop) && index < rowData.length) {
                String value = fixValue(rowData, index);
                beanWrapper.setPropertyValue(prop, value);
            }
        }
        return obj;
    }

    /**
     * 将rowData映射为对象
     *
     * @param props   有序的对象属性数组，属性的顺序为rowData中值的顺序一致
     * @param rowData 行数据
     * @param clazz   对象类型
     * @param <T>     对象类型
     * @return 指定类型的对象示例
     */
    public static <T> T mapObjectAndMap(String[] props, String[] rowData, List<String> rowHead, String valuesMapName, int valueStartIndex, Class<T> clazz) {
        try {
            T obj = BeanUtils.instantiateClass(clazz);
            BeanWrapper beanWrapper = new BeanWrapperImpl(obj);
            for (int index = 0; index < props.length; index++) {
                String prop = props[index];
                if (beanWrapper.isWritableProperty(prop) && index < rowData.length) {
                    String value = fixValue(rowData, index);
                    beanWrapper.setPropertyValue(prop, value);
                }
            }
            HashMap<String, String> valueMap = new HashMap<>();
            //解析valueMap
            for (int index = valueStartIndex; index < rowData.length; index++) {
                String key = rowHead.get(index);
                String value = fixValue(rowData, index);
                valueMap.put(key, value);
            }
            beanWrapper.setPropertyValue(valuesMapName, valueMap);
            return obj;
        } catch (Exception e) {
            return null;
        }
    }


    /**
     * 取值，索引对应的值为空时返回空字符串
     *
     * @param rowData 行数据
     * @param index   数据列序号
     * @return 列序号对应的值，不存在或者为null时返回空字符串
     */
    public static String fixValue(String[] rowData, int index) {
        if (rowData.length > index && rowData[index] != null) {
            return rowData[index];
        }
        return "";
    }

    /**
     * 指定的字符串是否为数值类型
     *
     * @param value 数值字符串
     * @return 指定的字符串为数值类型，返回true，否则返回false
     */
    public static boolean isNumeric(String value) {
        Matcher isNum = NUMBER_PATTERN.matcher(value);
        if (!isNum.matches()) {
            return false;
        }
        // 以0开头的非小数
        if (value.startsWith("0") && value.length() > 1 && !value.startsWith("0.")) {
            return false;
        }
        return true;

    }


}
