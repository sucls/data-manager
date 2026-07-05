package com.cycads.notification.client.service;

import com.cycads.notification.client.NotificationClient;
import com.cycads.notification.model.NotificationMessage;
import com.cycads.notification.service.NotificationService;
import lombok.RequiredArgsConstructor;

import java.util.Collection;

/**
 * 远程通知服务实现（通过 OpenFeign 调用 server-notification）
 */
@RequiredArgsConstructor
public class RemoteNotificationService implements NotificationService {

    private final NotificationClient notificationClient;

    @Override
    public void send(NotificationMessage message) {
        notificationClient.send(message);
    }

    @Override
    public void broadcast(NotificationMessage message) {
        notificationClient.broadcast(message);
    }

    @Override
    public void sendToUser(String userId, NotificationMessage message) {
        notificationClient.sendToUser(userId, message);
    }

    @Override
    public void sendToUsers(Collection<String> userIds, NotificationMessage message) {
        notificationClient.sendToUsers(userIds, message);
    }

    @Override
    public void sendToRole(String roleId, NotificationMessage message) {
        notificationClient.sendToRole(roleId, message);
    }
}
