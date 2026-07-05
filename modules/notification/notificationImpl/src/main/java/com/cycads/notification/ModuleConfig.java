package com.cycads.notification;

import org.springframework.boot.persistence.autoconfigure.EntityScan;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

/**
 * 通知模块统一配置：负责 JPA 扫描、Repository 扫描、组件扫描以及加载其他模块相关 Bean
 */
@Configuration("notification.config")
@EnableJpaRepositories(basePackages = "com.cycads.notification.repository")
@EntityScan(basePackages = "com.cycads.notification.entity")
@ComponentScan(basePackages = "com.cycads.notification")
public class ModuleConfig {
}
