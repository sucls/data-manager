package com.cycads.job.quartz.controller;

import com.cycads.job.quartz.common.QuartzJobParam;
import com.cycads.job.quartz.dto.QuartzJobResult;
import com.cycads.job.quartz.service.QuartzJobService;
import io.swagger.v3.oas.annotations.Operation;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/**
 * Quartz调度器控制器
 */
@RestController
@RequestMapping("/quartzScheduler")
public class QuartzSchedulerController {

    private QuartzJobService quartzJobService;

    public QuartzSchedulerController(QuartzJobService quartzJobService) {
        this.quartzJobService = quartzJobService;
    }

    /**
     * 添加新任务
     *
     * @param quartzJobParam
     * @return
     */
    @Operation(summary = "添加任务")
    @RequestMapping("/addJob")
    public QuartzJobResult addJob(@RequestBody QuartzJobParam quartzJobParam) {
        return quartzJobService.addJob(quartzJobParam.getJobName(),
                quartzJobParam.getGroupName(),
                quartzJobParam.getCronExpression(),
                quartzJobParam.getParam(),
                Map.of()
        );
    }

    /**
     * 暂停任务
     *
     * @param quartzJobParam
     * @return
     */
    @Operation(summary = "暂停任务")
    @RequestMapping("/pauseJob")
    public QuartzJobResult pauseJob(@RequestBody QuartzJobParam quartzJobParam) {
        return quartzJobService.pauseJob(quartzJobParam.getJobName(), quartzJobParam.getGroupName());
    }

    /**
     * 恢复任务
     *
     * @param quartzJobParam
     * @return
     */
    @Operation(summary = "恢复任务")
    @RequestMapping("/resumeJob")
    public QuartzJobResult resumeJob(@RequestBody QuartzJobParam quartzJobParam) {
        return quartzJobService.resumeJob(quartzJobParam.getJobName(), quartzJobParam.getGroupName());
    }

    /**
     * 立即运行一次定时任务
     *
     * @param quartzJobParam
     * @return
     */
    @Operation(summary = "立即执行任务")
    @RequestMapping("/runOnce")
    public QuartzJobResult runOnce(@RequestBody QuartzJobParam quartzJobParam) {
        return quartzJobService.runOnce(quartzJobParam.getJobName(), quartzJobParam.getGroupName());
    }

    /**
     * 更新任务
     *
     * @param quartzJobParam
     * @return
     */
    @Operation(summary = "更新任务")
    @RequestMapping("/updateJob")
    public QuartzJobResult updateJob(@RequestBody QuartzJobParam quartzJobParam) {
        return quartzJobService.updateJob(quartzJobParam.getJobName(), quartzJobParam.getGroupName(), quartzJobParam.getCronExpression(), quartzJobParam.getParam());
    }

    /**
     * 删除任务
     *
     * @param quartzJobParam
     * @return
     */
    @Operation(summary = "删除任务")
    @RequestMapping("/deleteJob")
    public QuartzJobResult deleteJob(@RequestBody QuartzJobParam quartzJobParam) {
        return quartzJobService.deleteJob(quartzJobParam.getJobName(), quartzJobParam.getGroupName());
    }

    /**
     * 启动所有任务
     *
     * @return
     */
    @Operation(summary = "启动所有任务")
    @RequestMapping("/startAllJobs")
    public QuartzJobResult startAllJobs() {
        return quartzJobService.startAllJobs();
    }

    /**
     * 暂停所有任务
     *
     * @return
     */
    @Operation(summary = "暂停所有任务")
    @RequestMapping("/pauseAllJobs")
    public QuartzJobResult pauseAllJobs() {
        return quartzJobService.pauseAllJobs();
    }

    /**
     * 恢复所有任务
     *
     * @return
     */
    @Operation(summary = "恢复所有任务")
    @RequestMapping("/resumeAllJobs")
    public QuartzJobResult resumeAllJobs() {
        return quartzJobService.resumeAllJobs();
    }

    /**
     * 关闭所有任务
     *
     * @return
     */
    @Operation(summary = "关闭所有任务")
    @RequestMapping("/shutdownAllJobs")
    public QuartzJobResult shutdownAllJobs() {
        return quartzJobService.shutdownAllJobs();
    }

}
