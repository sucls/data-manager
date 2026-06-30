package com.cycads.sso.server.config;

import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.util.StringUtils;

@Data
@NoArgsConstructor
public class AppConfig {
    /**
     * 登录页面
     */
    private String loginPage;
    /**
     * 系统名称
     */
    private String appTitle;

    /**
     * 登录成功跳转
     */
    private String successUrl;

    public AppConfig(String loginPage, String appTitle, String successUrl) {
        this.loginPage = loginPage;
        this.appTitle = appTitle;
        this.successUrl = successUrl;
    }

    public String getSuccessUrl(String defUrl) {
        if (StringUtils.isEmpty(successUrl)) {
            return defUrl;
        }
        return successUrl;
    }
}