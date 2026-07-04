package com.cycads.base.auth.entity;

import com.cycads.common.domain.BaseDomain;
import jakarta.persistence.*;
import lombok.Data;

@Data
@Entity
@Table(
        name = "dm_auth_user_perm",
        indexes = {
                @Index(name = "idx_user_perm_user_id", columnList = "user_id"),
        }
)

/** 用户权限关联 */
public class UserPerm extends BaseDomain {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Long userId;

    private Long permId;

}
