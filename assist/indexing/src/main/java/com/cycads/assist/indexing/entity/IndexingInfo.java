package com.cycads.assist.indexing.entity;

import com.cycads.common.domain.BaseDomain;
import jakarta.persistence.MappedSuperclass;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
@MappedSuperclass
public class IndexingInfo extends BaseDomain {

    private String name;//索引名

    private String caption;//索引描述

    private String idAttr;//数据集id属性

    private String textAttr;//数据集文本属性

    private String metaObjectNameAttr;

    private String agencyCode; //机构代码
}
