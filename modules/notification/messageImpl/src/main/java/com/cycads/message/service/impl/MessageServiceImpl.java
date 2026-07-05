package com.cycads.message.service.impl;

import com.cycads.common.base.service.BaseServiceImpl;
import com.cycads.message.entity.Message;
import com.cycads.message.entity.MessageReceiver;
import com.cycads.message.entity.MessageUser;
import com.cycads.message.model.NoticeMessage;
import com.cycads.message.model.NoticeMessageTarget;
import com.cycads.message.repository.MessageReceiverRepository;
import com.cycads.message.repository.MessageRepository;
import com.cycads.message.repository.MessageUserRepository;
import com.cycads.message.service.MessageQueryService;
import com.cycads.message.service.MessageService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;

/**
 *
 */
@Service
public class MessageServiceImpl extends BaseServiceImpl<Message, Long>
        implements MessageService, MessageQueryService {

    private final MessageRepository messageRepository;
    private final MessageReceiverRepository targetRepository;
    private final MessageUserRepository messageUserRepository;

    public MessageServiceImpl(MessageRepository messageRepository,
                              MessageReceiverRepository targetRepository,
                              MessageUserRepository messageUserRepository) {
        super(messageRepository);
        this.messageRepository = messageRepository;
        this.targetRepository = targetRepository;
        this.messageUserRepository = messageUserRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public List<NoticeMessage> listUnread(String userId, Collection<String> roles) {
        List<String> roleList = roles == null ? List.of() : List.copyOf(roles);
        return messageRepository.findUnreadByUser(userId, roleList, LocalDateTime.now())
                .stream()
                .map(this::asNoticeMessage)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public long countUnread(String userId, Collection<String> roles) {
        List<String> roleList = roles == null ? List.of() : List.copyOf(roles);
        return messageRepository.countUnreadByUser(userId, roleList, LocalDateTime.now());
    }

    @Override
    @Transactional
    public void markRead(Long messageId, String userId) {
        MessageUser un = messageUserRepository
                .findByUserIdAndMessageId(userId, messageId)
                .orElseGet(() -> {
                    MessageUser n = new MessageUser();
                    n.setUserId(userId);
                    n.setMessageId(messageId);
                    return n;
                });
        un.setReadStatus(1);
        un.setReadTime(LocalDateTime.now());
        messageUserRepository.save(un);
    }

    @Override
    @Transactional
    public void markAllRead(String userId) {
        List<NoticeMessage> unread = listUnread(userId, List.of());
        unread.forEach(m -> markRead(m.getId(), userId));
    }

    @Transactional
    @Override
    public List<MessageReceiver> saveMessageRecordTargets(List<MessageReceiver> recordTargets) {
        return targetRepository.saveAll(recordTargets);
    }

    @Override
    public NoticeMessage asNoticeMessage(Message record) {
        List<MessageReceiver> recordTargets = record.getMessageTargets();
        if( recordTargets == null ){
            recordTargets = targetRepository.findByMessageId(record.getId());
        }
        List<NoticeMessageTarget> targets = recordTargets.stream()
                .map(t -> NoticeMessageTarget.builder()
                        .type(t.getTargetType())
                        .value(t.getTargetValue())
                        .build())
                .toList();
        return asNoticeMessage(record, targets);
    }

    private NoticeMessage asNoticeMessage(Message record, List<NoticeMessageTarget> targets) {
        return NoticeMessage.builder()
                .id(record.getId())
                .title(record.getTitle())
                .content(record.getContent())
                .level(record.getLevel())
                .channel(record.getChannel())
                .targets(targets)
                .sender(record.getSender())
                .priority(record.getPriority())
                .expireTime(record.getExpireTime())
                .createTime(record.getCreateTime())
                .build();
    }
}
