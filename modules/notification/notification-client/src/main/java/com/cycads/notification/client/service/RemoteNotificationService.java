package com.cycads.notification.client.service;

import com.cycads.notification.client.config.NotificationClientProperties;
import com.cycads.notification.model.NotificationMessage;
import com.cycads.notification.service.NotificationService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.util.UriComponentsBuilder;

import java.util.Collection;

/**
 * 远程通知服务实现（调用 server-notification）
 */
@RequiredArgsConstructor
public class RemoteNotificationService implements NotificationService {

    private final NotificationClientProperties properties;
    private final ObjectProvider<RestTemplate> restTemplateProvider;

    private RestTemplate restTemplate() {
        return restTemplateProvider.getIfAvailable(RestTemplate::new);
    }

    private String baseUrl() {
        return properties.getServerUrl();
    }

    @Override
    public void send(NotificationMessage message) {
        restTemplate().postForEntity(baseUrl() + "/internal/notification/send", message, Void.class);
    }

    @Override
    public void broadcast(NotificationMessage message) {
        restTemplate().postForEntity(baseUrl() + "/internal/notification/broadcast", message, Void.class);
    }

    @Override
    public void sendToUser(String userId, NotificationMessage message) {
        String url = UriComponentsBuilder.fromHttpUrl(baseUrl())
                .path("/internal/notification/send-to-user")
                .queryParam("userId", userId)
                .toUriString();
        restTemplate().postForEntity(url, message, Void.class);
    }

    @Override
    public void sendToUsers(Collection<String> userIds, NotificationMessage message) {
        for (String userId : userIds) {
            sendToUser(userId, message);
        }
    }

    @Override
    public void sendToRole(String roleId, NotificationMessage message) {
        String url = UriComponentsBuilder.fromHttpUrl(baseUrl())
                .path("/internal/notification/send-to-role")
                .queryParam("roleId", roleId)
                .toUriString();
        restTemplate().postForEntity(url, message, Void.class);
    }
}
