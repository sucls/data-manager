package com.cycads.job.quartz.common;

import lombok.Data;

import java.io.Serializable;
import java.util.Map;

@Data
public class QuartzJobParam implements Serializable {

    /**
     * 任务类型
     */
    private String jobTye;

    /**
     * 任务名称（服务名）
     */
    private String jobName;

    /**
     * 任务所属组（微服务名）
     */
    private String groupName;

    /**
     * 任务执行类
     */
    private String jobClass;

    /**
     * 任务调度时间表达式
     */
    private String cronExpression;

    /**
     * 附加参数
     */
    private Map<String, Object> param;

}