package com.cycads.message.config;

import com.cycads.security.common.HttpSecurityConfigure;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.stereotype.Component;

/**
 * 消息模块安全配置扩展
 */
@Component
public class MessageSecurityConfigurer implements HttpSecurityConfigure {

    @Override
    public void configure(HttpSecurity http) {
        try {
            http.authorizeHttpRequests(auth -> auth
                    .requestMatchers("/api/internal/message/**", "/ws/notification/**").permitAll()
            );
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

}
