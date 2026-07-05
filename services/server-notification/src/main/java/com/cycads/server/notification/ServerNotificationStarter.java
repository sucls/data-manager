package com.cycads.server.notification;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * 通知服务启动类
 */
@SpringBootApplication(scanBasePackages = "com.cycads")
public class ServerNotificationStarter {

    public static void main(String[] args) {
        SpringApplication.run(ServerNotificationStarter.class, args);
    }
}
