package com.cycads.base.agency.entity;

import com.cycads.common.domain.BaseDomain;
import lombok.*;

import jakarta.persistence.*;

/**
 * 机构
 */
@Getter
@Setter
@Entity(name = "dm_base_agency")
@Table(indexes = {@Index(name = "idx_areaId", columnList = "area_id")})
public class Agency extends BaseDomain {
    private static final long serialVersionUID = 8209748307427211457L;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * 机构编码
     */
    @Column(length = 60)
    private String code;
    /**
     * 机构简称
     */
    @Column
    private String caption;

    /**
     * 父机构id
     */
    @Column(name = "parent_id")
    private Integer parentId;

    /**
     * 机构类型
     *
     * @see com.cycads.base.agency.AgencyTypeEnum
     */
    @Column(length = 1)
    private String type;

    /**
     * 机构序号，用于排序
     */
    @Column
    private Double num;

    /**
     * 机构所属数据处理地代码
     */
    @Column(name = "area_id", length = 12)
    private String areaId;

    /**
     * 显示类型
     */
    private Integer showType;

}
