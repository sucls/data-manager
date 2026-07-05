package com.cycads.notification.config;

import org.springframework.boot.persistence.autoconfigure.EntityScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

/**
 * 通知模块 JPA 扫描配置
 */
@Configuration
@EntityScan("com.cycads.notification.entity")
@EnableJpaRepositories("com.cycads.notification.repository")
public class NotificationJpaConfig {
}
