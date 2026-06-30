package com.cycads.job.quartz.client.service;

import com.cycads.job.quartz.client.JobKey;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.BeansException;
import org.springframework.beans.factory.BeanFactoryUtils;
import org.springframework.context.ApplicationContext;
import org.springframework.context.ApplicationContextAware;
import org.springframework.stereotype.Service;

import java.util.Map;

/**
 * QuartzTaskInvoker
 */
@Service
public class QuartzTaskInvoker implements ApplicationContextAware {

    private static final Logger LOGGER = LoggerFactory.getLogger(QuartzTaskInvoker.class);

    private static final String TASK_BEAN_PREFIX = "job-";

    private Map<String, JobService> jobServiceMap;

    public void invoke(String jobName, Map<String, Object> dataMap) {
        JobKey jobKey = JobKey.from(jobName);

        String beanName = TASK_BEAN_PREFIX + jobKey.getServiceName();
        if (jobServiceMap == null) {
            LOGGER.warn("没有找到：{}相关的Bean", JobService.class);
            return;
        }

        if (!jobServiceMap.containsKey(beanName)) {
            LOGGER.warn("根据Bean名称：{}查找JobService失败", beanName);
            return;
        }

        JobService jobService = jobServiceMap.get(beanName);
        jobService.run(jobKey, dataMap);
    }

    @Override
    public void setApplicationContext(ApplicationContext applicationContext) throws BeansException {
        initJobServices(applicationContext);
    }

    private void initJobServices(ApplicationContext applicationContext) {
        this.jobServiceMap
                = BeanFactoryUtils.beansOfTypeIncludingAncestors(applicationContext, JobService.class, true, false);
    }
}
