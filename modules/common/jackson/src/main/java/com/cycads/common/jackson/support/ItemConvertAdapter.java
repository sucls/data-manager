package com.cycads.common.jackson.support;

import com.cycads.common.core.serializer.ConvertItem;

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
