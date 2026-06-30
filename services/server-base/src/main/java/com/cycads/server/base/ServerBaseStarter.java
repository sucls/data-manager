package com.cycads.server.base;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication(scanBasePackages = "com.cycads")
public class ServerBaseStarter {
    public static void main(String[] args) {
        SpringApplication.run(ServerBaseStarter.class, args);
    }
}
