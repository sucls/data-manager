package com.cycads.job.quartz.service;

import com.cycads.job.quartz.dto.QuartzJobResult;

import java.util.Map;

/**
 * Quartz任务服务
 */
public interface QuartzJobService {

    /**
     * 添加任务可以传参数
     *
     * @param clazzName
     * @param jobName
     * @param groupName
     * @param cronExp
     * @param param
     */
    QuartzJobResult addJob(String jobName, String groupName, String cronExp, Map<String, Object> param, Map<String, Object> runMap);

    /**
     * 暂停任务
     *
     * @param jobName
     * @param groupName
     */
    QuartzJobResult pauseJob(String jobName, String groupName);

    /**
     * 恢复任务
     *
     * @param jobName
     * @param groupName
     */
    QuartzJobResult resumeJob(String jobName, String groupName);

    /**
     * 立即运行一次定时任务
     *
     * @param jobName
     * @param groupName
     */
    QuartzJobResult runOnce(String jobName, String groupName);

    /**
     * 更新任务
     *
     * @param jobName
     * @param groupName
     * @param cronExp
     * @param param
     */
    QuartzJobResult updateJob(String jobName, String groupName, String cronExp, Map<String, Object> param);

    /**
     * 删除任务
     *
     * @param jobName
     * @param groupName
     */
    QuartzJobResult deleteJob(String jobName, String groupName);

    /**
     * 启动所有任务
     */
    QuartzJobResult startAllJobs();

    /**
     * 暂停所有任务
     */
    QuartzJobResult pauseAllJobs();

    /**
     * 恢复所有任务
     */
    QuartzJobResult resumeAllJobs();

    /**
     * 关闭所有任务
     */
    QuartzJobResult shutdownAllJobs();

}
