package com.cycads.server.job;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
/** 服务任务启动类 */
@SpringBootApplication(scanBasePackages = "com.cycads")
public class ServerJobStarter {
    public static void main(String[] args) {
        SpringApplication.run(ServerJobStarter.class, args);
    }
}
