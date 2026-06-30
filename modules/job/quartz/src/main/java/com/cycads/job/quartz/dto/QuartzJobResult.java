package com.cycads.job.quartz.dto;

import lombok.Data;

import java.io.Serializable;
import java.util.Map;

@Data
public class QuartzJobResult implements Serializable {

    private boolean result;

    private String message;

    private QuartzJobResult(boolean result) {
        this.result = result;
    }

    public static QuartzJobResult success() {
        return new QuartzJobResult(true);
    }

    public static QuartzJobResult fail(String message) {
        QuartzJobResult quartzJobResult = new QuartzJobResult(true);
        quartzJobResult.setMessage(message);
        return quartzJobResult;
    }

}