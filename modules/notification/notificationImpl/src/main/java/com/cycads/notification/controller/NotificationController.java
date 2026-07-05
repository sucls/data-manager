package com.cycads.notification.controller;

import com.cycads.notification.model.NotificationMessage;
import com.cycads.notification.service.NotificationQueryService;
import com.cycads.notification.service.NotificationService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/**
 * 通知 REST 接口
 */
@RestController
@RequestMapping("/api/notification")
@RequiredArgsConstructor
public class NotificationController {

    private final NotificationService notificationService;
    private final NotificationQueryService notificationQueryService;

    @PostMapping("/send")
    public void send(@RequestBody NotificationMessage message) {
        notificationService.send(message);
    }

    @PostMapping("/broadcast")
    public void broadcast(@RequestBody NotificationMessage message) {
        notificationService.broadcast(message);
    }

    @PostMapping("/send-to-user")
    public void sendToUser(@RequestParam String userId, @RequestBody NotificationMessage message) {
        notificationService.sendToUser(userId, message);
    }

    @PostMapping("/send-to-role")
    public void sendToRole(@RequestParam String roleId, @RequestBody NotificationMessage message) {
        notificationService.sendToRole(roleId, message);
    }

    @GetMapping("/unread")
    public List<NotificationMessage> unread(Authentication authentication,
                                            @RequestParam(required = false) String roles) {
        String userId = authentication == null ? null : authentication.getName();
        return notificationQueryService.listUnread(userId, parseRoles(roles));
    }

    @GetMapping("/unread-count")
    public long unreadCount(Authentication authentication,
                            @RequestParam(required = false) String roles) {
        String userId = authentication == null ? null : authentication.getName();
        return notificationQueryService.countUnread(userId, parseRoles(roles));
    }

    @PostMapping("/{id}/read")
    public void markRead(Authentication authentication, @PathVariable Long id) {
        String userId = authentication == null ? null : authentication.getName();
        notificationQueryService.markRead(id, userId);
    }

    @PostMapping("/read-all")
    public void markAllRead(Authentication authentication) {
        String userId = authentication == null ? null : authentication.getName();
        notificationQueryService.markAllRead(userId);
    }

    private List<String> parseRoles(String roles) {
        if (roles == null || roles.isBlank()) {
            return Collections.emptyList();
        }
        return Arrays.asList(roles.split(","));
    }
}
