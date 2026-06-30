package com.cycads.base.codemap.entity;

import lombok.Data;

import jakarta.persistence.*;

import java.io.Serializable;

/**
 * 码表
 */
@Data
@Entity
@Table(name = "dm_base_codemap")
public class Codemap implements Serializable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String code;

    private String caption;

    private String type;

    public Codemap() {
    }

    public Codemap(String code, String caption) {
        this.code = code;
        this.caption = caption;
    }

}
