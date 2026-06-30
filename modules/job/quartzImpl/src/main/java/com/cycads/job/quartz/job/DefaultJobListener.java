package com.cycads.job.quartz.job;

import org.quartz.JobExecutionContext;
import org.quartz.JobExecutionException;
import org.quartz.listeners.JobListenerSupport;
import org.springframework.stereotype.Component;

/**
 * Default任务监听器
 */
@Component
public class DefaultJobListener extends JobListenerSupport {

    @Override
    public String getName() {
        return "DefaultJobListener";
    }

    @Override
    public void jobWasExecuted(JobExecutionContext context, JobExecutionException jobException) {

    }
}
