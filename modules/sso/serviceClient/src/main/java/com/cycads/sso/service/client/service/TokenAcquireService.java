package com.cycads.sso.service.client.service;


import com.cycads.sso.service.client.config.SsoClientProperties;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.oauth2.core.AuthorizationGrantType;
import org.springframework.security.oauth2.core.endpoint.OAuth2ParameterNames;
import org.springframework.stereotype.Component;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestTemplate;

import java.util.Map;

/**
 * TokenAcquire服务
 */
@Component
public class TokenAcquireService {

    private static final Logger LOGGER = LoggerFactory.getLogger(TokenAcquireService.class);

    private RestTemplate restTemplate;

    private SsoClientProperties properties;

    public TokenAcquireService(SsoClientProperties properties, ObjectProvider<RestTemplate> objectProvider) {
        this.properties = properties;
        this.restTemplate = objectProvider.getIfAvailable(()->new RestTemplate());
    }

    /**
     * 基于client_credentials获取令牌
     *
     * @return { access_token }
     */
    public Map<String, Object> getOauth2Token() {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_FORM_URLENCODED);
        MultiValueMap<String, String> params = new LinkedMultiValueMap<>();
        params.add(OAuth2ParameterNames.GRANT_TYPE, AuthorizationGrantType.CLIENT_CREDENTIALS.getValue());
        params.add(OAuth2ParameterNames.CLIENT_ID, properties.getClientId());
        params.add(OAuth2ParameterNames.CLIENT_SECRET, properties.getClientSecret());

        String error;
        ResponseEntity<Map> response = null;
        try {
            response = restTemplate.postForEntity(buildBaseUrl("/oauth2/token"), new HttpEntity(params, headers), Map.class);
        } catch (Exception e) {
            error = String.format("获取Token失败：%s", e.getMessage());
            LOGGER.error(error, e);
        }

        if (response != null) {
            if (response.getStatusCode().is2xxSuccessful()) {
                return response.getBody();
            }
            error = String.format("获取Token失败， 响应码：%s，原因：%s", response.getStatusCode(), response.getBody());
            LOGGER.warn(error);
        }
        return null;
    }

    private String buildBaseUrl(String path) {
        if (StringUtils.isNoneBlank(path)) {
            if (!path.startsWith("/")) {
                path = "/" + path;
            }
        }
        return String.format("%s%s", properties.getSsoUrl(), path);
    }

}
