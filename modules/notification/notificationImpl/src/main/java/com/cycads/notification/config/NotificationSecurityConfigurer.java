package com.cycads.notification.config;

import com.cycads.security.common.HttpSecurityConfigure;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.stereotype.Component;

/**
 * 通知模块安全配置扩展
 */
@Component
public class NotificationSecurityConfigurer implements HttpSecurityConfigure {

    @Override
    public void configure(HttpSecurity http) {
        try {
            http.authorizeHttpRequests(auth -> auth
                    .requestMatchers("/internal/notification/**", "/ws/notification/**").permitAll()
            );
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

}
