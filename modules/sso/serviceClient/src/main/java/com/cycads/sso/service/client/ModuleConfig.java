package com.cycads.sso.service.client;


import com.cycads.sso.service.client.config.SsoClientProperties;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Configuration;

/**
 * 模块配置
 */
@Configuration("config.service.client")
@EnableConfigurationProperties({SsoClientProperties.class})
public class ModuleConfig {


}
