package com.cycads.common.core.serializer;

import com.cycads.common.core.dataobj.Item;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.io.Serializable;

/**
 * 转换项
 */
@Getter
@Setter
@NoArgsConstructor
public class ConvertItem extends Item implements Serializable {

    /**
     * CacheName
     */
    private String dimId;

    public ConvertItem(String id, String dimId) {
        setId(id);
        this.dimId = dimId;
    }

}
