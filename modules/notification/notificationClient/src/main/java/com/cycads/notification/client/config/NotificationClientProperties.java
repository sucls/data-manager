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
     * 通知服务基础地址
     */
    private String serverUrl = "http://127.0.0.1:9003";
}
