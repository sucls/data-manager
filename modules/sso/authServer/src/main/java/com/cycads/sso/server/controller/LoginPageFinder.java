package com.cycads.sso.server.controller;

import com.cycads.sso.server.config.AppConfig;
import com.cycads.sso.server.config.SsoProperties;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;

import java.util.Map;

/**
 * 登录页面查找器
 */
public class LoginPageFinder {

    private SsoProperties ssoProperties;

    public LoginPageFinder(SsoProperties ssoProperties) {
        this.ssoProperties = ssoProperties;
    }

    /**
     *
     * @param clientId
     * @return
     */
    public AppConfig findLoginApp(String clientId) {
        Map<String, AppConfig> appConfigs = ssoProperties.getAppConfigs();
        if (!CollectionUtils.isEmpty(appConfigs) && StringUtils.hasLength(clientId) && appConfigs.containsKey(clientId)) {
            return appConfigs.get(clientId);
        }
        String loginPage = null, title = null, successUrl = null;
        if (ssoProperties.getLoginPage() != null) {
            loginPage = ssoProperties.getLoginPage();
        }
        if (ssoProperties.getAppTitle() != null) {
            title = ssoProperties.getAppTitle();
        }
        if (ssoProperties.getSuccessUrl() != null) {
            successUrl = ssoProperties.getSuccessUrl();
        }
        return new AppConfig(loginPage, title, successUrl);
    }

}
