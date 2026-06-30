package com.cycads.job.quartz.client.web;

import com.cycads.job.quartz.client.service.QuartzTaskInvoker;
import jakarta.annotation.Resource;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/**
 * Quartz调度器控制器
 */
@RestController
@RequestMapping("/quartzScheduler")
public class QuartzSchedulerController {

    @Resource
    private QuartzTaskInvoker quartzTaskInvoker;

    /**
     * 添加新任务
     *
     * @param configDTO
     * @return
     */
    @RequestMapping("/executeJob")
    public Object executeJob(@RequestParam("jobName") String jobName, @RequestBody Map<String, Object> dataMap) {
        quartzTaskInvoker.invoke(jobName, dataMap);
        return HttpStatus.OK;
    }

}
