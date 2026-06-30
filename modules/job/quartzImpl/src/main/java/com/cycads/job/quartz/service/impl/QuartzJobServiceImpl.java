package com.cycads.job.quartz.service.impl;

import com.cycads.job.quartz.dto.QuartzJobResult;
import com.cycads.job.quartz.job.DefaultQuartzJob;
import com.cycads.job.quartz.service.QuartzJobService;
import jakarta.annotation.Resource;
import org.quartz.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.Map;

/**
 * Quartz任务服务实现
 */
@Service
public class QuartzJobServiceImpl implements QuartzJobService {

    private static final Logger LOGGER = LoggerFactory.getLogger(QuartzJobServiceImpl.class);

    @Resource
    private Scheduler scheduler;

    /**
     * 检查任务是否已存在
     *
     * @param jobName
     * @param groupName
     * @return
     */
    private boolean isJobExists(String jobName, String groupName) {
        try {
            return scheduler.checkExists(JobKey.jobKey(jobName, groupName));
        } catch (SchedulerException e) {
            LOGGER.error("检查任务是否存在失败：{}", e.getMessage());
        }
        return false;
    }

    @Override
    public QuartzJobResult addJob(String jobName, String groupName, String cronExp, Map<String, Object> param, Map<String, Object> runParam) {
        try {
            // 启动调度器，默认初始化的时候已经启动
//            scheduler.start();
            //构建job信息
            JobDetail jobDetail = JobBuilder.newJob(DefaultQuartzJob.class)
                    .usingJobData(new JobDataMap(param))
                    .withIdentity(jobName, groupName).build();
            //表达式调度构建器(即任务执行的时间)
            CronScheduleBuilder scheduleBuilder = CronScheduleBuilder.cronSchedule(cronExp);
            //按新的cronExpression表达式构建一个新的trigger
            CronTrigger trigger = TriggerBuilder.newTrigger().withIdentity(jobName, groupName).withSchedule(scheduleBuilder).build();
            //获得JobDataMap，写入数据
            if (runParam != null) {
                trigger.getJobDataMap().putAll(runParam);
            }
            scheduler.scheduleJob(jobDetail, trigger);
        } catch (Exception e) {
            LOGGER.error("创建任务失败", e);
            return QuartzJobResult.fail(String.format("任务创建失败：%s", e.getMessage()));
        }
        return QuartzJobResult.success();
    }

    @Override
    public QuartzJobResult pauseJob(String jobName, String groupName) {
        try {
            scheduler.pauseJob(JobKey.jobKey(jobName, groupName));
        } catch (SchedulerException e) {
            LOGGER.error("暂停任务失败", e);
            return QuartzJobResult.fail(String.format("暂停任务失败:%s", e.getMessage()));
        }
        return QuartzJobResult.success();
    }

    @Override
    public QuartzJobResult resumeJob(String jobName, String groupName) {
        try {
            scheduler.resumeJob(JobKey.jobKey(jobName, groupName));
        } catch (SchedulerException e) {
            LOGGER.error("恢复任务失败", e);
            return QuartzJobResult.fail(String.format("恢复任务失败:%s", e.getMessage()));
        }
        return QuartzJobResult.success();
    }

    @Override
    public QuartzJobResult runOnce(String jobName, String groupName) {
        try {
            scheduler.triggerJob(JobKey.jobKey(jobName, groupName));
        } catch (SchedulerException e) {
            LOGGER.error("立即运行一次定时任务失败", e);
            return QuartzJobResult.fail(String.format("立即运行一次定时任务失败:%s", e.getMessage()));
        }
        return QuartzJobResult.success();
    }

    @Override
    public QuartzJobResult updateJob(String jobName, String groupName, String cronExp, Map<String, Object> param) {
        try {
            TriggerKey triggerKey = TriggerKey.triggerKey(jobName, groupName);
            CronTrigger trigger = (CronTrigger) scheduler.getTrigger(triggerKey);
            if (cronExp != null) {
                // 表达式调度构建器
                CronScheduleBuilder scheduleBuilder = CronScheduleBuilder.cronSchedule(cronExp);
                // 按新的cronExpression表达式重新构建trigger
                trigger = trigger.getTriggerBuilder().withIdentity(triggerKey).withSchedule(scheduleBuilder).build();
            }
            //修改map
            if (param != null) {
                trigger.getJobDataMap().putAll(param);
            }
            // 按新的trigger重新设置job执行
            scheduler.rescheduleJob(triggerKey, trigger);
        } catch (Exception e) {
            LOGGER.error("更新任务失败", e);
            return QuartzJobResult.fail(String.format("更新任务失败:%s", e.getMessage()));
        }
        return QuartzJobResult.success();
    }

    @Override
    public QuartzJobResult deleteJob(String jobName, String groupName) {
        try {
            //暂停、移除、删除
            scheduler.pauseTrigger(TriggerKey.triggerKey(jobName, groupName));
            scheduler.unscheduleJob(TriggerKey.triggerKey(jobName, groupName));
            scheduler.deleteJob(JobKey.jobKey(jobName, groupName));
        } catch (Exception e) {
            LOGGER.error("删除任务失败", e);
            return QuartzJobResult.fail(String.format("删除任务失败:%s", e.getMessage()));
        }
        return QuartzJobResult.success();
    }

    @Override
    public QuartzJobResult startAllJobs() {
        try {
            scheduler.start();
        } catch (Exception e) {
            LOGGER.error("开启所有的任务失败", e);
            return QuartzJobResult.fail(String.format("开启所有的任务失败:%s", e.getMessage()));
        }
        return QuartzJobResult.success();
    }

    @Override
    public QuartzJobResult pauseAllJobs() {
        try {
            scheduler.pauseAll();
        } catch (Exception e) {
            LOGGER.error("暂停所有任务失败", e);
            return QuartzJobResult.fail(String.format("暂停所有任务失败:%s", e.getMessage()));
        }
        return QuartzJobResult.success();
    }

    @Override
    public QuartzJobResult resumeAllJobs() {
        try {
            scheduler.resumeAll();
        } catch (Exception e) {
            LOGGER.error("恢复所有任务失败", e);
            return QuartzJobResult.fail(String.format("恢复所有任务失败:%s", e.getMessage()));
        }
        return QuartzJobResult.success();
    }

    @Override
    public QuartzJobResult shutdownAllJobs() {
        try {

            if (!scheduler.isShutdown()) {
                // 需谨慎操作关闭scheduler容器
                // scheduler生命周期结束，无法再 start() 启动scheduler
                scheduler.shutdown(true);
            }
        } catch (Exception e) {
            LOGGER.error("关闭所有的任务失败", e);
            return QuartzJobResult.fail(String.format("关闭所有的任务失败:%s", e.getMessage()));
        }
        return QuartzJobResult.success();
    }
}
