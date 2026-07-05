package com.cycads.notification.client;

import com.cycads.notification.model.NotificationMessage;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.Collection;

/**
 * 通知服务内部接口 Feign 客户端
 */
@FeignClient(name = "${notification.client.server:server-notification}", path = "/internal/notification", contextId = "notificationClient")
public interface NotificationClient {

    @PostMapping("/send")
    void send(@RequestBody NotificationMessage message);

    @PostMapping("/broadcast")
    void broadcast(@RequestBody NotificationMessage message);

    @PostMapping("/send-to-user")
    void sendToUser(@RequestParam("userId") String userId, @RequestBody NotificationMessage message);

    @PostMapping("/send-to-users")
    void sendToUsers(@RequestParam("userIds") Collection<String> userIds, @RequestBody NotificationMessage message);

    @PostMapping("/send-to-role")
    void sendToRole(@RequestParam("roleId") String roleId, @RequestBody NotificationMessage message);
}
