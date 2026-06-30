package com.cycads.sso.service.client.config;


import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * 单点登录客户端属性
 */
@Getter
@Setter
@ConfigurationProperties(prefix = "sso.client")
@NoArgsConstructor
public class SsoClientProperties {

    /**
     * 请求协议
     */
    private String protocol = "http";

    /**
     * 获取token的服务名
     */
    private String ssoService; // = "server-sso";

    /**
     * sso地址
     */
    private String ssoUrl;
    ;

    /**
     * 客户端id
     */
    private String clientId = "app-client";

    /**
     * 客户端密码
     */
    private String clientSecret = "app-client";

    /**
     * 重定向地址
     */
    private String redirectUri;

}
