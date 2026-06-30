package com.cycads.base.auth.entity;

import com.cycads.common.domain.BaseDomain;
import jakarta.persistence.*;
import lombok.Data;

/** ABAC权限关联 */
@Data
@Entity
@Table(name = "dm_auth_abac_perm")
public class AbacPerm extends BaseDomain {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Long abacId;

    private Long permId;

}
