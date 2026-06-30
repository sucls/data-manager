package com.cycads.server.sso;


import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@SpringBootApplication(scanBasePackages = "com.cycads")
@EnableConfigurationProperties
@RestController
@RequestMapping("/")
@EnableScheduling
public class ServerSSOStarter {
    public static void main(String[] args) {
        SpringApplication.run(ServerSSOStarter.class, args);
    }

    @GetMapping("/test")
    public String test() {
        return "test";
    }

}
