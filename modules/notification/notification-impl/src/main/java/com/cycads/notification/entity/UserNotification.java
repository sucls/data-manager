package com.cycads.notification.entity;

import com.cycads.common.domain.BaseDomain;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

/**
 * 用户通知关联（已读状态）
 */
@Getter
@Setter
@Entity
@Table(name = "user_notification",
        indexes = {
                @Index(name = "idx_un_user", columnList = "userId"),
                @Index(name = "idx_un_record", columnList = "notificationRecordId")
        })
public class UserNotification extends BaseDomain {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 64)
    private String userId;

    @Column(nullable = false)
    private Long notificationRecordId;

    @Column(nullable = false)
    private Integer readStatus;

    @Column(name = "read_time")
    private LocalDateTime readTime;
}
