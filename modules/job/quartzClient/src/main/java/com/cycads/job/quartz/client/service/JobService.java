package com.cycads.job.quartz.client.service;

import com.cycads.job.quartz.client.JobKey;

import java.util.Map;

/**
 * 任务服务
 */
public interface JobService {

    void run(JobKey jobKey, Map<String, Object> param);

}
