package com.cycads.message.service.impl;

import com.cycads.message.constant.MessageChannel;
import com.cycads.message.constant.MessageLevel;
import com.cycads.message.entity.Message;
import com.cycads.message.entity.MessageReceiver;
import com.cycads.message.model.NoticeMessage;
import com.cycads.message.model.NoticeMessageTarget;
import com.cycads.message.service.MessageSender;
import com.cycads.message.service.MessageService;
import jakarta.annotation.Resource;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 基于 WebSocket/STOMP 的消息服务实现
 */
@Component
public class WebSocketSystemMessageSender implements MessageSender {

    private final SimpMessagingTemplate messagingTemplate;

    private final MessageService messageService;

    @Resource
    private ThreadPoolTaskExecutor messageThreadPoolTaskExecutor;

    public WebSocketSystemMessageSender(SimpMessagingTemplate messagingTemplate, MessageService messageService) {
        this.messagingTemplate = messagingTemplate;
        this.messageService = messageService;
    }

    @Override
    public boolean support(NoticeMessage noticeMessage) {
        return noticeMessage.getChannel() == null || noticeMessage.getChannel() == MessageChannel.SYSTEM;
    }

    private void prepareMessage(NoticeMessage noticeMessage) {
        if (noticeMessage.getCreateTime() == null) {
            noticeMessage.setCreateTime(LocalDateTime.now());
        }
        if (noticeMessage.getLevel() == null) {
            noticeMessage.setLevel(MessageLevel.INFO);
        }
        if (noticeMessage.getChannel() == null) {
            noticeMessage.setChannel(MessageChannel.SYSTEM);
        }
    }

    @Override
    public void send(NoticeMessage noticeMessage) {
        Message message = persistentMessage(noticeMessage);

        dispatch(message);
    }

    private Message persistentMessage(NoticeMessage noticeMessage) {
        prepareMessage(noticeMessage);

        Message record = saveMessageRecord(noticeMessage);
        noticeMessage.setId(record.getId());
        noticeMessage.setCreateTime(record.getCreateTime());

        List<NoticeMessageTarget> targets = noticeMessage.getTargets();
        if (!CollectionUtils.isEmpty(targets)) {
            record.setMessageTargets(saveMessageRecordTargets(record, targets));
        }
        return record;
    }

    private void dispatch(Message record) {
        NoticeMessage noticeMessage = messageService.asNoticeMessage(record);

        if (CollectionUtils.isEmpty(record.getMessageTargets())) {
            messagingTemplate.convertAndSend("/topic/notifications", noticeMessage);
            return;
        }

        List<NoticeMessageTarget> targets = record.getMessageTargets().stream()
                .map(t -> NoticeMessageTarget.builder()
                        .type(t.getTargetType())
                        .value(t.getTargetValue())
                        .build())
                .toList();
        for (NoticeMessageTarget target : targets) {
            if (target == null || target.getType() == null) {
                continue;
            }
            switch (target.getType()) {
                case USER -> messagingTemplate.convertAndSendToUser(
                        target.getValue(), "/queue/notifications", noticeMessage);
                case ROLE -> messagingTemplate.convertAndSend(
                        "/topic/role/" + target.getValue(), noticeMessage);
                case USER_GROUP, ROLE_GROUP -> {
                    // 用户组 / 角色组需通过对应解析器展开后再发送，当前仅持久化待离线补偿
                }
            }
        }
    }

    private Message saveMessageRecord(NoticeMessage noticeMessage) {
        Message record = new Message();
        record.setTitle(noticeMessage.getTitle());
        record.setContent(noticeMessage.getContent());
        record.setLevel(noticeMessage.getLevel());
        record.setChannel(noticeMessage.getChannel());
        record.setSender(noticeMessage.getSender());
        record.setPriority(noticeMessage.getPriority() == null ? 1 : noticeMessage.getPriority());
        record.setExpireTime(noticeMessage.getExpireTime());
        return messageService.save(record);
    }

    private List<MessageReceiver> saveMessageRecordTargets(Message record, List<NoticeMessageTarget> targets) {
        List<MessageReceiver> recordTargets = targets.stream()
                .filter(t -> t != null && t.getType() != null)
                .map(t -> {
                    MessageReceiver rt = new MessageReceiver();
                    rt.setMessageId(record.getId());
                    rt.setTargetType(t.getType());
                    rt.setTargetValue(t.getValue());
                    return rt;
                })
                .toList();
        return messageService.saveMessageRecordTargets(recordTargets);
    }

}
