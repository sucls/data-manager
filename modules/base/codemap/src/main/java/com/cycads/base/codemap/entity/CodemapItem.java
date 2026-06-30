package com.cycads.base.codemap.entity;

import lombok.Data;

import jakarta.persistence.*;
import org.springframework.transaction.annotation.Transactional;

import java.io.Serializable;

/**
 * 码表项
 */
@Data
@Entity
@Table(name = "dm_base_codemap_item")
public class CodemapItem implements Serializable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String code;

    private String text;

    private Long pid;

    private String description;

    private Double num;

    private Integer inputting;

    private String codemapCode;

    @Transient
    private String codemapCaption;

    @Transient
    private String codemapType;

}
