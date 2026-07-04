package com.cycads.notification.service;

import com.cycads.notification.model.NotificationMessage;

import java.util.Collection;

/**
 * 通知服务接口
 */
public interface NotificationService {

    /**
     * 根据 message.scope 自动路由到广播/用户/角色推送
     */
    void send(NotificationMessage message);

    /**
     * 广播给所有在线客户端
     */
    void broadcast(NotificationMessage message);

    /**
     * 发送给指定用户
     */
    void sendToUser(String userId, NotificationMessage message);

    /**
     * 发送给多个用户
     */
    void sendToUsers(Collection<String> userIds, NotificationMessage message);

    /**
     * 发送给指定角色（订阅了该角色主题的在线客户端）
     */
    void sendToRole(String roleId, NotificationMessage message);
}
