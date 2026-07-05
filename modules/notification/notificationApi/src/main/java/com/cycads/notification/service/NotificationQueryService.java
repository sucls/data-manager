package com.cycads.notification.service;

import com.cycads.notification.model.NotificationMessage;

import java.util.Collection;
import java.util.List;

/**
 * 通知查询服务接口（离线补偿）
 */
public interface NotificationQueryService {

    /**
     * 查询用户的未读消息列表
     *
     * @param userId 用户ID
     * @param roles  用户所属角色列表（用于 ROLE 范围离线补偿）
     */
    List<NotificationMessage> listUnread(String userId, Collection<String> roles);

    /**
     * 未读消息数量
     */
    long countUnread(String userId, Collection<String> roles);

    /**
     * 标记单条消息已读
     */
    void markRead(Long messageId, String userId);

    /**
     * 标记用户所有消息已读
     */
    void markAllRead(String userId);
}
