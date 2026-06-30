package com.cycads.sso.server;


import com.cycads.sso.server.config.SsoProperties;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Configuration;

/**
 * 模块配置
 */
@Configuration("config.auth.server")
@EnableConfigurationProperties({SsoProperties.class})
public class ModuleConfig {

}
