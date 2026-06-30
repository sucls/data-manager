package com.cycads.base.dataaccess.entity;

import com.cycads.common.domain.BaseDomain;
import jakarta.persistence.*;
import lombok.Data;

/**
 * 数据权限组
 */
@Data
@Entity
@Table(name = "dm_auth_data_authority_group")
public class DataAuthorityGroup extends BaseDomain {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * 分组编码
     */
    @Column(unique = true, length = 56)
    private String code;

    /**
     * 分组名称
     */
    private String caption;

}
