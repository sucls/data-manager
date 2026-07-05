package com.cycads.notification.client.config;

import com.cycads.notification.client.service.RemoteNotificationService;
import com.cycads.notification.service.NotificationService;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.web.client.RestTemplate;

/**
 * 通知客户端自动配置
 */
@AutoConfiguration
@EnableConfigurationProperties(NotificationClientProperties.class)
public class NotificationClientAutoConfiguration {

    @Bean
    @ConditionalOnMissingBean
    public RemoteNotificationService remoteNotificationService(NotificationClientProperties properties,
                                                               ObjectProvider<RestTemplate> restTemplateProvider) {
        return new RemoteNotificationService(properties, restTemplateProvider);
    }

    @Bean
    @ConditionalOnMissingBean(NotificationService.class)
    public NotificationService notificationService(RemoteNotificationService remoteNotificationService) {
        return remoteNotificationService;
    }
}
