package com.cycads.sso.server.config;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.NestedConfigurationProperty;

import java.util.Map;

/**
 * App单点登录属性
 */
@Getter
@Setter
@ConfigurationProperties(prefix = "sso")
@NoArgsConstructor
public class SsoProperties extends AppConfig {

    @NestedConfigurationProperty
    private Map<String, AppConfig> appConfigs;

    /**
     * 提交密码加密
     */
    private Boolean encryptPassword;
    /**
     * 针对登录类型忽略密码加密检查
     */
    private String excludeCheckByLoginType;

    public AppConfig getClientApp(String clientId) {
        if (appConfigs == null) {
            return null;
        }
        return appConfigs.get(clientId);
    }

}
