package com.cycads.job.quartz.job;

import jakarta.annotation.Resource;
import org.quartz.JobDataMap;
import org.quartz.JobExecutionContext;
import org.quartz.JobExecutionException;
import org.quartz.SchedulerException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.ApplicationContext;
import org.springframework.scheduling.quartz.QuartzJobBean;
import org.springframework.stereotype.Component;

import java.text.SimpleDateFormat;
import java.util.Date;

/**
 * DefaultQuartz任务
 */
public class DefaultQuartzJob extends QuartzJobBean {

    private static Logger logger = LoggerFactory.getLogger(DefaultQuartzJob.class);

    @Resource
    private JobSchedulerDelegate jobSchedulerDelegate;

    @Override
    protected void executeInternal(JobExecutionContext context) {
        try {
            logger.info(context.getScheduler().getSchedulerInstanceId() + "--" + new SimpleDateFormat("HH:mm:ss").format(new Date()));

            jobSchedulerDelegate.executeJob(context.getJobDetail(), context.getTrigger());
        } catch (Exception e) {
            logger.error("任务执行失败: {}", e.getMessage());
        }
    }
}
