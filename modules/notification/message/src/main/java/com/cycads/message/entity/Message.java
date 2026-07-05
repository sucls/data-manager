package com.cycads.message.entity;

import com.cycads.common.domain.BaseDomain;
import com.cycads.message.constant.MessageChannel;
import com.cycads.message.constant.MessageLevel;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 消息记录
 */
@Getter
@Setter
@Entity
@Table(name = "dm_message")
public class Message extends BaseDomain {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 200)
    private String title;

    @Column(nullable = false, length = 2000)
    private String content;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private MessageLevel level;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private MessageChannel channel;

    @Column(length = 64)
    private String sender;

    private Integer priority;

    @Column
    private LocalDateTime expireTime;

    @Transient
    private List<MessageReceiver> messageTargets;
}
