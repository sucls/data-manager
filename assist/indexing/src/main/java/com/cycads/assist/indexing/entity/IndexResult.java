package com.cycads.assist.indexing.entity;


import com.cycads.common.domain.BaseDomain;
import jakarta.persistence.MappedSuperclass;
import lombok.Getter;
import lombok.Setter;

import java.util.HashMap;
import java.util.Map;

@Getter
@Setter
@MappedSuperclass
public class IndexResult extends BaseDomain {

    private String id;

    private String text;

    private String fullText;

    private Float score;

    private String indexName;

    private String group;//分组

    private Map<String,Object> props = new HashMap<>(); // 其他属性
}
