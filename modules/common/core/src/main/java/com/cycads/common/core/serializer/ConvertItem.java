package com.cycads.common.core.serializer;

import lombok.Getter;
import lombok.Setter;

import java.io.Serializable;

/**
 * 转换项
 */
@Getter
@Setter
public class ConvertItem implements Serializable {

    private String id;

    private String text;

    private String dimId;

    public ConvertItem() {
    }

    public ConvertItem(String id, String dimId) {
        this.id = id;
        this.dimId = dimId;
    }

    public ConvertItem(String id, String dimId, String text) {
        this.id = id;
        this.dimId = dimId;
        this.text = text;
    }
}
