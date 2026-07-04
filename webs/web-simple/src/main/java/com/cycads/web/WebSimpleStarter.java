package com.cycads.web;


import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.ComponentScan;

/**
 * Web简单示例启动类
 */
@ComponentScan("com.cycads")
@SpringBootApplication
public class WebSimpleStarter {

    public static void main(String[] args) {
        SpringApplication.run(WebSimpleStarter.class, args);
    }

}
