package com.cycads.base.auth.entity;

import com.cycads.base.auth.constant.UserStatus;
import com.cycads.base.auth.constant.UserType;
import com.cycads.common.base.orm.StringArrayUserType;
import com.cycads.common.domain.BaseDomain;
import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.persistence.*;
import lombok.Data;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.Type;

import java.time.LocalDateTime;

/**
 * 机构用户
 */
@Data
@Entity
@Table(name = "dm_auth_user",
        indexes = {
                @Index(name = "idx_user_username", columnList = "username"),
                @Index(name = "idx_user_login_names", columnList = "login_names")
        })
public class User extends BaseDomain {

    private static final long serialVersionUID = 8603503628028197972L;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(length = 32, unique = true)
    private String username;

    @Column(length = 56)
    private String caption;

    @Column(length = 512)
    private String password;

    @Column(length = 64)
    private String initPassword;

    @Column(length = 20)
    private String phone;

    @Column(length = 16)
    @Enumerated(EnumType.STRING)
    private UserStatus status;

    @Column(length = 16)
    @Enumerated(EnumType.STRING)
    private UserType userType;

    @Column
    private Long agencyId;

    @Type(StringArrayUserType.class)
    @Column(columnDefinition = "varchar[]")
    private String[] loginNames;

}
