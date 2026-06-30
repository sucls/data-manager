package com.cycads.base.auth.entity;

import com.cycads.common.domain.BaseDomain;
import jakarta.persistence.*;
import lombok.Data;
import lombok.Getter;
import lombok.Setter;

/** 权限 */
@Data
@Entity
@Table(name = "dm_auth_perm")
public class Perm extends BaseDomain {

    private static final long serialVersionUID = -7078387372448679643L;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String caption;

    /**
     * 权限表达式
     */
    private String expression;

}
