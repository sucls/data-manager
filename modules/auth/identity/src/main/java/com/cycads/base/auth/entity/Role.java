package com.cycads.base.auth.entity;

import com.cycads.common.domain.BaseDomain;
import jakarta.persistence.*;
import lombok.Data;

/** 角色 */
@Data
@Entity
@Table(name = "dm_auth_role")
public class Role extends BaseDomain {

    private static final long serialVersionUID = -7679471925100828137L;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, length = 100)
    private String roleName;

    @Column
    private String roleCaption;

    @Column(length = 16)
    private String roleType;

}

