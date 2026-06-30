package com.cycads.base.config.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * 配置
 */
@Entity
@Table(name = "dm_base_config")
@Data
@NoArgsConstructor
public class Config implements Serializable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;

    private String value;

    private String scope;

    public Config(String name, String value, String scope) {
        this.name = name;
        this.value = value;
        this.scope = scope;
    }

}
