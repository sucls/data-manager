package com.cycads.message.entity;

import com.cycads.common.domain.BaseDomain;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

/**
 * 用户消息关联（已读状态）
 */
@Getter
@Setter
@Entity
@Table(name = "dm_message_user",
        indexes = {
                @Index(name = "idx_mu_user", columnList = "userId"),
                @Index(name = "idx_mu_message", columnList = "messageId")
        })
public class MessageUser extends BaseDomain {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 64)
    private String userId;

    @Column(nullable = false)
    private Long messageId;

    @Column(nullable = false)
    private Integer readStatus;

    @Column
    private LocalDateTime readTime;
}
