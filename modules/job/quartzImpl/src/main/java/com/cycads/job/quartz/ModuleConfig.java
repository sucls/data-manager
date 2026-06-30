package com.cycads.job.quartz;

import com.cycads.job.quartz.config.QuartzJobProperties;
import com.cycads.job.quartz.job.JobSchedulerDelegate;
import com.cycads.sso.service.client.service.TokenAcquireService;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.cloud.client.loadbalancer.LoadBalanced;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestTemplate;

@Configuration("job.quartz.config")
@EnableConfigurationProperties({QuartzJobProperties.class})
public class ModuleConfig {

    private final QuartzJobProperties properties;

    public ModuleConfig(QuartzJobProperties properties) {
        this.properties = properties;
    }

    @LoadBalanced
    @Bean
    public RestTemplate schedulerRestTemplate() {
        return new RestTemplate();
    }

    @Bean
    public JobSchedulerDelegate jobSchedulerDelegate(TokenAcquireService tokenAcquireService) {
        JobSchedulerDelegate jobSchedulerDelegate = new JobSchedulerDelegate(properties);
        jobSchedulerDelegate.setRestTemplate(schedulerRestTemplate());
        jobSchedulerDelegate.setTokenAcquireService(tokenAcquireService);
        return jobSchedulerDelegate;
    }
}
