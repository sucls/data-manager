package com.cycads.notification.client.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * 通知客户端配置
 */
@Data
@ConfigurationProperties(prefix = "notification.client")
public class NotificationClientProperties {

    /**
     * 通知服务在注册中心的服务名，默认 server-notification
     */
    private String server = "server-notification";
}
