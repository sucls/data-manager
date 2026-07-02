package com.cycads.assist.indexing.entity;

import com.cycads.common.domain.BaseDomain;
import com.cycads.common.core.domain.Domain;
import jakarta.persistence.MappedSuperclass;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.Map;

@Getter
@Setter
@MappedSuperclass
@NoArgsConstructor
public class Item implements Domain {

    private String id;

    private String text;

    private String mappedId;

    private Map<String,Object> data;

    public Item(String id, String text) {
        this.id = id;
        this.text = text;
    }
}