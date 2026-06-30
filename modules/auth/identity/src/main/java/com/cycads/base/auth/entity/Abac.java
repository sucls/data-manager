package com.cycads.base.auth.entity;

import com.cycads.common.domain.BaseDomain;
import jakarta.persistence.*;
import lombok.Data;
import lombok.Getter;
import lombok.Setter;

/** ABAC属性 */
@Data
@Entity
@Table(name = "dm_auth_abac")
public class Abac extends BaseDomain {

    private static final long serialVersionUID = -3308263911673615554L;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String caption;

    /**
     * 属性表达式
     */
    private String expression;

}
