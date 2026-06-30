package com.cycads.base.dataaccess.entity;

import com.cycads.common.domain.BaseDomain;
import jakarta.persistence.*;
import lombok.Data;

/**
 * 数据权限
 */
@Data
@Entity
@Table(name = "dm_auth_data_authority")
public class DataAuthority extends BaseDomain {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * 数据类型
     */
    private String dataType;

    /**
     * 数据id
     */
    private String dataId;

    /**
     * 权限类型
     */
    private String authType;

    /**
     * 权限id
     */
    private String authId;

}
