package com.cycads.base.auth.entity;

import com.cycads.common.domain.BaseDomain;
import jakarta.persistence.*;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;

/**
 * 菜单
 */
@Data
@EqualsAndHashCode
@Entity
@Table(name = "dm_auth_menu")
public class Menu extends BaseDomain {

    private static final long serialVersionUID = -4205720278929228639L;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(length = 8)
    private String code;

    @Column(length = 100)
    private String name;

    @Column(length = 255)
    private String caption;

    @Column(length = 100)
    private String icon;

    @Column
    private Long pid;

    @Column
    private String url;

    @Column
    private Double num;

    @Column
    private String type;

}
