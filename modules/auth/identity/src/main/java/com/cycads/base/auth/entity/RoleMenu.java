package com.cycads.base.auth.entity;

import com.cycads.common.domain.BaseDomain;
import jakarta.persistence.*;
import lombok.Data;

/**
 * 角色菜单关联
 */
@Data
@Entity
@Table(name = "dm_base_role_menu", indexes = {@Index(name = "idx_role_id", columnList = "role_id")})
public class RoleMenu extends BaseDomain {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column
    private Long roleId;

    @Column
    private String roleName;

    @Column
    private Long menuId;

}
