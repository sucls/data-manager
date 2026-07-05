package com.cycads.message.model;

import com.cycads.message.constant.MessageChannel;
import com.cycads.message.constant.MessageLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 消息
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class NoticeMessage implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 消息ID（持久化后回写） */
    private Long id;

    /** 标题 */
    private String title;

    /** 内容 */
    private String content;

    /** 消息级别 */
    private MessageLevel level;

    /** 发送通道，为空时默认 SYSTEM */
    private MessageChannel channel;

    /** 接收对象列表，为空时表示广播 */
    private List<NoticeMessageTarget> targets;

    /** 发送者 */
    private String sender;

    /** 优先级，默认 5 */
    private Integer priority;

    /** 过期时间，为空表示不过期 */
    private LocalDateTime expireTime;

    /** 创建时间 */
    private LocalDateTime createTime;
}
