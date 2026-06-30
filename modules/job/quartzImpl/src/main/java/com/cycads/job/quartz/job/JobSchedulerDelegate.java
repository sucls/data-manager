package com.cycads.job.quartz.job;

import com.cycads.job.quartz.config.QuartzJobProperties;
import com.cycads.sso.service.client.service.TokenAcquireService;
import org.quartz.JobDataMap;
import org.quartz.JobDetail;
import org.quartz.JobKey;
import org.quartz.Trigger;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.util.UriComponents;
import org.springframework.web.util.UriComponentsBuilder;

import java.util.Map;
import java.util.Objects;


//@Component
public class JobSchedulerDelegate {

    private static final Logger LOGGER = LoggerFactory.getLogger(JobSchedulerDelegate.class);

    private final QuartzJobProperties properties;

    private TokenAcquireService tokenAcquireService;

    public JobSchedulerDelegate(QuartzJobProperties properties) {
        this.properties = properties;
    }

    public void setTokenAcquireService(TokenAcquireService tokenAcquireService) {
        this.tokenAcquireService = tokenAcquireService;
    }

    private RestTemplate restTemplate;

    public void setRestTemplate(RestTemplate restTemplate) {
        this.restTemplate = restTemplate;
    }

    /**
     * @param jobDetail
     * @param trigger
     * @return
     */
    public Object executeJob(JobDetail jobDetail, Trigger trigger) {
        JobKey key = jobDetail.getKey();
        String url = String.format("%s://%s/%s", properties.getProtocol(), key.getGroup(), properties.getJobExecuteUrl());

        UriComponents uriComponents = UriComponentsBuilder.fromUriString(url)
                .queryParam("jobName", key.getName())
                .build();

        ResponseEntity response = null;
        try {
            response = restTemplate.postForEntity(uriComponents.toUri(), buildRequest(jobDetail.getJobDataMap(), trigger.getJobDataMap()), Object.class);
        } catch (Exception e) {
            LOGGER.error("调用任务服务失败：{}", e.getMessage(), e);
        }
        if (response != null) {
            if (response.getStatusCode().value() == 401) {
                LOGGER.error("调用任务服务失败401，准备重试...");
                // token过期
                trigger.getJobDataMap().remove("token");
                return executeJob(jobDetail, trigger);
            }
            return response.getBody();
        }
        return null;
    }

    private Object buildRequest(Object requestBody, JobDataMap jobDataMap) {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        String token = jobDataMap.getString("token");
        if (token == null) {
            token = getToken();
            if (token == null) {
                LOGGER.warn("尝试获取token失败...");
            }
        }
        jobDataMap.put("token", token); // 替换token
        headers.setBearerAuth(token);
        return new HttpEntity(requestBody, headers);
    }

    private String getToken() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication != null && authentication.getPrincipal() instanceof Jwt jwt) {
            return jwt.getTokenValue();
        }
        // 通过sso获取token
        if (tokenAcquireService != null) {
            Map<String, Object> result = tokenAcquireService.getOauth2Token();
            if (result != null) {
                return Objects.toString(result.get("access_token"), null);
            }
        }
        return null;
    }

}
