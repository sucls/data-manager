package com.cycads.message.client.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * 通知客户端配置
 */
@Data
@ConfigurationProperties(prefix = "message.client")
public class MessageClientProperties {

    /**
     * 消息服务在注册中心的服务名，默认 server-notification
     */
    private String server = "server-notification";
}
