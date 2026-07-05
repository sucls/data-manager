package com.cycads.message.client;

import com.cycads.message.client.service.RemoteMessageSendingService;
import com.cycads.message.service.MessageSendingService;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.cloud.openfeign.EnableFeignClients;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * 消息客户端模块统一配置：负责启用 Feign 客户端、绑定配置属性并暴露 MessageService 远程实现
 */
@Configuration("message.client.config")
@EnableFeignClients(basePackages = "com.cycads.message.client")
@EnableConfigurationProperties(com.cycads.message.client.config.MessageClientProperties.class)
public class ModuleConfig {

    @Bean
    @ConditionalOnMissingBean(MessageSendingService.class)
    public MessageSendingService messageService(MessageClient messageClient) {
        return new RemoteMessageSendingService(messageClient);
    }
}
