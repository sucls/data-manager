package com.cycads.message.entity;

import com.cycads.common.domain.BaseDomain;
import com.cycads.message.constant.MessageTargetType;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

/**
 * 消息记录与接收对象的关联
 */
@Getter
@Setter
@Entity
@Table(name = "dm_message_receiver",
        indexes = {
                @Index(name = "idx_message_receiver", columnList = "messageId"),
                @Index(name = "idx_message_receiver_type_value", columnList = "targetType,targetValue")
        })
public class MessageReceiver extends BaseDomain {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Long messageId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private MessageTargetType targetType;

    @Column(nullable = false, length = 512)
    private String targetValue;
}
