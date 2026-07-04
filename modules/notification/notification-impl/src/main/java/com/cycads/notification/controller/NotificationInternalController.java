package com.cycads.notification.controller;

import com.cycads.notification.model.NotificationMessage;
import com.cycads.notification.service.NotificationService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.Collection;

/**
 * 通知内部接口（供 notification-client 调用）
 */
@RestController
@RequestMapping("/internal/notification")
@RequiredArgsConstructor
public class NotificationInternalController {

    private final NotificationService notificationService;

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

    @PostMapping("/send-to-users")
    public void sendToUsers(@RequestParam Collection<String> userIds, @RequestBody NotificationMessage message) {
        notificationService.sendToUsers(userIds, message);
    }

    @PostMapping("/send-to-role")
    public void sendToRole(@RequestParam String roleId, @RequestBody NotificationMessage message) {
        notificationService.sendToRole(roleId, message);
    }
}
