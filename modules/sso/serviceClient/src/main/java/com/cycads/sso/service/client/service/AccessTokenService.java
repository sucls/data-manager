package com.cycads.sso.service.client.service;


import com.cycads.sso.service.client.config.SsoClientProperties;
import com.cycads.sso.service.client.model.LoginParam;
import com.cycads.sso.service.client.model.LoginResult;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.security.oauth2.core.AuthorizationGrantType;
import org.springframework.security.oauth2.core.endpoint.OAuth2ParameterNames;
import org.springframework.stereotype.Component;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.util.UriComponents;
import org.springframework.web.util.UriComponentsBuilder;

import java.util.Map;

/**
 * 访问Token服务
 */
@Component
public class AccessTokenService {

    private static final Logger LOGGER = LoggerFactory.getLogger(AccessTokenService.class);

    private static final String OAUTH2_CODE_URL = "/oauth2/authorize";
    private static final String OAUTH2_TOKEN_URL = "/oauth2/token";

    @Value("${server.port}")
    private String serverPort;

    private String defaultClientId = "data-manager";
    private String defaultClientSecret = "123456";
    private String defaultRedirectUri = "/oauth/code"; // 重定向地址

    private SsoClientProperties properties;

    private RestTemplate restTemplate;

    public AccessTokenService(SsoClientProperties properties) {
        this.properties = properties;
    }

    public RestTemplate getRestTemplate() {
        if (this.restTemplate == null) {
            this.restTemplate = new RestTemplate();
        }
        return restTemplate;
    }

    public void setRestTemplate(RestTemplate restTemplate) {
        this.restTemplate = restTemplate;
    }

    /**
     *
     * @param loginParam
     * @return
     */
    public LoginResult<Map<String, Object>> getAccessToken(LoginParam loginParam) {
        // 获取授权码
        LoginResult<String> codeResult = getAuthorizeCode(loginParam);

        if (!codeResult.successful()) {
            LOGGER.warn("获取授权码失败：{}", codeResult.getMessage());
            return LoginResult.fail(codeResult.getMessage());
        }
        return getOauth2Token(codeResult.getData());
    }

    /**
     * 刷新token
     *
     * @param loginParam
     * @return
     */
    public LoginResult<Map<String, Object>> refreshAccessToken(LoginParam loginParam) {
        // todo
        return null;
    }

    private String buildBaseUrl(String path) {
        if (StringUtils.isNoneBlank(path)) {
            if (!path.startsWith("/")) {
                path = "/" + path;
            }
        }
        String serviceName = properties.getSsoService();
        String protocol = properties.getProtocol();
        String ssoUrl = properties.getSsoUrl();
        if (serviceName != null) {
            return String.format("%s://%s%s", protocol, serviceName, path);
        } else if (StringUtils.isNotEmpty(ssoUrl)) {
            return String.format("%s%s", ssoUrl, path);
        } else {
            return String.format("%s://%s:%s%s", protocol, "127.0.0.1", serverPort, path); // todo restTemplate不能通过ip访问，去掉@LoadBalanced
        }
    }

    private String getClientId() {
        String clientId = properties.getClientId();
        if (StringUtils.isNotEmpty(clientId)) {
            return clientId;
        }
        return defaultClientId;
    }

    private String getClientSecret() {
        String clientSecret = properties.getClientSecret();
        if (StringUtils.isNotEmpty(clientSecret)) {
            return clientSecret;
        }
        return defaultClientSecret;
    }

    private String getRedirectUri() {
        String redirectUri = properties.getRedirectUri();
        if (StringUtils.isNotEmpty(redirectUri)) {
            return redirectUri;
        }
        return defaultRedirectUri;
    }

    /**
     * 处理参数
     *
     * @param loginParam
     */
    private void convertLoginParam(LoginParam loginParam) {
        if (loginParam.getLoginType() != null) {
            if ("app".equals(loginParam.getLoginType())) {
                //todo 密码加密处理
            }
        }
    }

    private LoginResult<String> getAuthorizeCode(LoginParam loginParam) {
        UriComponents uriComponents = UriComponentsBuilder
                .fromUriString(buildBaseUrl(OAUTH2_CODE_URL))
                .queryParam(OAuth2ParameterNames.RESPONSE_TYPE, OAuth2ParameterNames.CODE)
                .queryParam(OAuth2ParameterNames.CLIENT_ID, getClientId()) //
                .queryParam(OAuth2ParameterNames.REDIRECT_URI, getRedirectUri()) //
                .queryParam("loginType", loginParam.getLoginType()) // 登录类型
                .build();

        String error = null;
        ResponseEntity response = null;
        try {
            HttpHeaders headers = new HttpHeaders();
            headers.setBasicAuth(loginParam.getUsername(), loginParam.getPassword()); // 加密处理

            response = getRestTemplate().exchange(uriComponents.toUri(), HttpMethod.GET, new HttpEntity<>(headers), String.class);
        } catch (Exception e) {
            error = String.format("获取授权码失败：%s", e.getMessage());
            LOGGER.error(error, e);
        }

        if (response != null) {
            if (response.getStatusCode().is2xxSuccessful()) {
                String body = response.getBody().toString();
                if (body.startsWith("<!DOCTYPE html>")) {// fixme 简单处理
                    return LoginResult.fail("获取授权码失败");
                } else {
                    return LoginResult.success(body);
                }
            } else {
                error = String.format("获取授权码失败，响应码：%s，原因：%s", response.getStatusCode(), response.getBody());
                LOGGER.warn(error);
            }
        }
        return LoginResult.fail(error);
    }

    /**
     *
     * @param code
     * @return
     */
    private LoginResult<Map<String, Object>> getOauth2Token(String code) {
        HttpHeaders headers = new HttpHeaders();
        headers.setBasicAuth(getClientId(), getClientSecret()); // 客户端信息
        headers.setContentType(MediaType.APPLICATION_FORM_URLENCODED);
        MultiValueMap<String, String> params = new LinkedMultiValueMap<>();
        params.add(OAuth2ParameterNames.GRANT_TYPE, AuthorizationGrantType.AUTHORIZATION_CODE.getValue());
        params.add(OAuth2ParameterNames.REDIRECT_URI, getRedirectUri()); //
        params.add(OAuth2ParameterNames.CODE, code);

        String error = null;
        ResponseEntity<Map> response = null;
        try {
            response = getRestTemplate().postForEntity(buildBaseUrl(OAUTH2_TOKEN_URL), new HttpEntity(params, headers), Map.class);
        } catch (Exception e) {
            error = String.format("获取Token失败：%s", e.getMessage());
            LOGGER.error(error, e);
        }

        if (response != null) {
            if (response.getStatusCode().is2xxSuccessful()) {
                return LoginResult.success(response.getBody());
            } else {
                error = String.format("获取Token失败， 响应码：%s，原因：%s", response.getStatusCode().toString(), response.getBody());
                LOGGER.warn(error);
            }
        }
        return LoginResult.fail(error);
    }
}
