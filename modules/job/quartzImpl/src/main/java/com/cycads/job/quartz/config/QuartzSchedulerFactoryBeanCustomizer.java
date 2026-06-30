package com.cycads.job.quartz.config;

import org.quartz.JobListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.quartz.autoconfigure.SchedulerFactoryBeanCustomizer;
import org.springframework.scheduling.quartz.SchedulerFactoryBean;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;

import java.util.List;

/**
 * Quartz调度器工厂BeanCustomizer
 */
@Component
public class QuartzSchedulerFactoryBeanCustomizer implements SchedulerFactoryBeanCustomizer {

    private List<JobListener> jobListeners;

    @Autowired(required = false)
    public void setJobListeners(List<JobListener> jobListeners) {
        this.jobListeners = jobListeners;
    }

    @Override
    public void customize(SchedulerFactoryBean schedulerFactoryBean) {
        if (!CollectionUtils.isEmpty(jobListeners)) {
            schedulerFactoryBean.setGlobalJobListeners(jobListeners.toArray(new JobListener[0]));
        }
    }

}
