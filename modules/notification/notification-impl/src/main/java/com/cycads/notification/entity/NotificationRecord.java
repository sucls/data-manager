package com.cycads.notification.entity;

import com.cycads.common.domain.BaseDomain;
import com.cycads.notification.model.NotificationScope;
import com.cycads.notification.model.NotificationType;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

/**
 * 通知记录
 */
@Getter
@Setter
@Entity
@Table(name = "notification_record")
public class NotificationRecord extends BaseDomain {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 200)
    private String title;

    @Column(nullable = false, length = 2000)
    private String content;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private NotificationType type;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private NotificationScope scope;

    @Column(length = 64)
    private String target;

    @Column(length = 64)
    private String sender;

    private Integer priority;

    @Column(name = "expire_time")
    private LocalDateTime expireTime;
}
