package com.cycads.job.quartz.job;

import org.quartz.Job;
import org.quartz.JobExecutionContext;
import org.quartz.JobExecutionException;
import org.quartz.SchedulerException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.text.SimpleDateFormat;
import java.util.Date;

/**
 * 简单Quartz任务
 */
public class SimpleQuartzJob implements Job {

    private static Logger logger = LoggerFactory.getLogger(SimpleQuartzJob.class);

    @Override
    public void execute(JobExecutionContext context) throws JobExecutionException {
        try {
            logger.info(context.getScheduler().getSchedulerInstanceId() + "--" + new SimpleDateFormat("HH:mm:ss").format(new Date()));
        } catch (SchedulerException e) {
            logger.error("任务执行失败: {}", e.getMessage());
        }
    }

}
