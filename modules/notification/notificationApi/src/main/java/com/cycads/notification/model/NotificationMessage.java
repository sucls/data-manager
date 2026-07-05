package com.cycads.notification.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 通知消息
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class NotificationMessage implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 消息ID（持久化后回写） */
    private Long id;

    /** 标题 */
    private String title;

    /** 内容 */
    private String content;

    /** 消息类型 */
    private NotificationType type;

    /** 推送范围 */
    private NotificationScope scope;

    /** 目标值：USER 范围为用户ID，ROLE 范围为角色ID */
    private String target;

    /** 发送者 */
    private String sender;

    /** 优先级，默认 5 */
    private Integer priority;

    /** 过期时间，为空表示不过期 */
    private LocalDateTime expireTime;

    /** 创建时间 */
    private LocalDateTime createTime;
}
