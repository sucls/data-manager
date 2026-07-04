package com.cycads.notification.service.impl;

import com.cycads.notification.entity.NotificationRecord;
import com.cycads.notification.entity.UserNotification;
import com.cycads.notification.model.NotificationMessage;
import com.cycads.notification.model.NotificationScope;
import com.cycads.notification.repository.NotificationRecordRepository;
import com.cycads.notification.repository.UserNotificationRepository;
import com.cycads.notification.service.NotificationQueryService;
import com.cycads.notification.service.NotificationService;
import lombok.RequiredArgsConstructor;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;

/**
 * 基于 WebSocket/STOMP 的通知服务实现
 */
@Service
@RequiredArgsConstructor
public class WebSocketNotificationService implements NotificationService, NotificationQueryService {

    private final NotificationRecordRepository recordRepository;
    private final UserNotificationRepository userNotificationRepository;
    private final SimpMessagingTemplate messagingTemplate;

    @Override
    @Transactional
    public void send(NotificationMessage message) {
        if (message.getScope() == null) {
            message.setScope(NotificationScope.ALL);
        }
        switch (message.getScope()) {
            case ALL -> broadcast(message);
            case USER -> sendToUser(message.getTarget(), message);
            case ROLE -> sendToRole(message.getTarget(), message);
        }
    }

    @Override
    @Transactional
    public void broadcast(NotificationMessage message) {
        NotificationRecord record = saveRecord(message, NotificationScope.ALL, null);
        message.setId(record.getId());
        message.setCreateTime(record.getCreateTime());
        messagingTemplate.convertAndSend("/topic/notifications", message);
    }

    @Override
    @Transactional
    public void sendToUser(String userId, NotificationMessage message) {
        NotificationRecord record = saveRecord(message, NotificationScope.USER, userId);
        message.setId(record.getId());
        message.setCreateTime(record.getCreateTime());
        messagingTemplate.convertAndSendToUser(userId, "/queue/notifications", message);
    }

    @Override
    @Transactional
    public void sendToUsers(Collection<String> userIds, NotificationMessage message) {
        for (String userId : userIds) {
            sendToUser(userId, cloneMessage(message, userId));
        }
    }

    @Override
    @Transactional
    public void sendToRole(String roleId, NotificationMessage message) {
        NotificationRecord record = saveRecord(message, NotificationScope.ROLE, roleId);
        message.setId(record.getId());
        message.setCreateTime(record.getCreateTime());
        messagingTemplate.convertAndSend("/topic/role/" + roleId, message);
    }

    @Override
    @Transactional(readOnly = true)
    public List<NotificationMessage> listUnread(String userId, Collection<String> roles) {
        List<String> roleList = roles == null ? List.of() : List.copyOf(roles);
        return recordRepository.findUnreadByUser(userId, roleList, LocalDateTime.now())
                .stream()
                .map(this::toMessage)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public long countUnread(String userId, Collection<String> roles) {
        List<String> roleList = roles == null ? List.of() : List.copyOf(roles);
        return recordRepository.countUnreadByUser(userId, roleList, LocalDateTime.now());
    }

    @Override
    @Transactional
    public void markRead(Long messageId, String userId) {
        UserNotification un = userNotificationRepository
                .findByUserIdAndNotificationRecordId(userId, messageId)
                .orElseGet(() -> {
                    UserNotification n = new UserNotification();
                    n.setUserId(userId);
                    n.setNotificationRecordId(messageId);
                    return n;
                });
        un.setReadStatus(1);
        un.setReadTime(LocalDateTime.now());
        userNotificationRepository.save(un);
    }

    @Override
    @Transactional
    public void markAllRead(String userId) {
        List<NotificationMessage> unread = listUnread(userId, List.of());
        unread.forEach(m -> markRead(m.getId(), userId));
    }

    private NotificationRecord saveRecord(NotificationMessage message, NotificationScope scope, String target) {
        NotificationRecord record = new NotificationRecord();
        record.setTitle(message.getTitle());
        record.setContent(message.getContent());
        record.setType(message.getType());
        record.setScope(scope);
        record.setTarget(target);
        record.setSender(message.getSender());
        record.setPriority(message.getPriority() == null ? 5 : message.getPriority());
        record.setExpireTime(message.getExpireTime());
        return recordRepository.save(record);
    }

    private NotificationMessage cloneMessage(NotificationMessage source, String targetUserId) {
        return NotificationMessage.builder()
                .title(source.getTitle())
                .content(source.getContent())
                .type(source.getType())
                .scope(NotificationScope.USER)
                .target(targetUserId)
                .sender(source.getSender())
                .priority(source.getPriority())
                .expireTime(source.getExpireTime())
                .build();
    }

    private NotificationMessage toMessage(NotificationRecord record) {
        return NotificationMessage.builder()
                .id(record.getId())
                .title(record.getTitle())
                .content(record.getContent())
                .type(record.getType())
                .scope(record.getScope())
                .target(record.getTarget())
                .sender(record.getSender())
                .priority(record.getPriority())
                .expireTime(record.getExpireTime())
                .createTime(record.getCreateTime())
                .build();
    }
}
