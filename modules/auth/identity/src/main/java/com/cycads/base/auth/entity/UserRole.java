package com.cycads.base.auth.entity;

import com.cycads.common.domain.BaseDomain;
import jakarta.persistence.*;
import lombok.Data;

@Data
@Entity
@Table(
        name = "dm_auth_user_role",
        indexes = {
                @Index(name = "idx_user_role_user_id", columnList = "user_id"),
        }
)

/** 用户角色关联 */
public class UserRole extends BaseDomain {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Long roleId;

    private Long userId;

}
