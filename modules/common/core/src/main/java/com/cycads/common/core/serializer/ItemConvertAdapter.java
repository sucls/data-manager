package com.cycads.common.core.serializer;

/**
 * 项转换Adapter
 */
public interface ItemConvertAdapter {

    /**
     * 基于 {@link ConvertItem#dimId} 匹配
     *
     * @param convertItem
     * @return
     */
    boolean support(ConvertItem convertItem);

    /**
     *
     * @param convertItem
     * @return
     */
    String convert(ConvertItem convertItem);

}
