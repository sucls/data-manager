package com.cycads.notification.client;

import com.cycads.notification.client.service.RemoteNotificationService;
import com.cycads.notification.service.NotificationService;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.cloud.openfeign.EnableFeignClients;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * 通知客户端模块统一配置：负责启用 Feign 客户端、绑定配置属性并暴露 NotificationService 远程实现
 */
@Configuration("notification.client.config")
@EnableFeignClients(basePackages = "com.cycads.notification.client")
@EnableConfigurationProperties(com.cycads.notification.client.config.NotificationClientProperties.class)
public class ModuleConfig {

    @Bean
    @ConditionalOnMissingBean(NotificationService.class)
    public NotificationService notificationService(NotificationClient notificationClient) {
        return new RemoteNotificationService(notificationClient);
    }
}
