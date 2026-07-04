package com.cycads.server.notification;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;

/**
 * 通知服务启动类
 */
@SpringBootApplication
@EnableJpaAuditing
public class ServerNotificationStarter {

    public static void main(String[] args) {
        SpringApplication.run(ServerNotificationStarter.class, args);
    }
}
