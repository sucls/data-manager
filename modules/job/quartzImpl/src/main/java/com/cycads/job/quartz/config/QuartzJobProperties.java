package com.cycads.job.quartz.config;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * Quartz任务属性
 */
@Getter
@Setter
@ConfigurationProperties("job.quartz")
public class QuartzJobProperties {

    private String protocol = "http";

    private String jobExecuteUrl = "/quartzScheduler/executeJob";

}
