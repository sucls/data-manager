package com.cycads.base.auth.entity;

import com.cycads.common.domain.BaseDomain;
import jakarta.persistence.*;
import lombok.Data;

/** 用户配置 */
@Data
@Entity
@Table(name = "dm_auth_user_config")
public class UserConfig extends BaseDomain {

    private static final long serialVersionUID = 6674591900696716007L;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Long userId;

    private String name;

    private String value;

}
