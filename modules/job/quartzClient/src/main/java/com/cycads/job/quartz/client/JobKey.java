package com.cycads.job.quartz.client;

import lombok.Data;

@Data
public class JobKey {

    private String serviceName;
    private String busKey;

    public static JobKey from(String jobName) {
        JobKey jobKey = new JobKey();
        String[] names = jobName.split(":");
        if (names.length > 0) {
            jobKey.serviceName = names[0];
        }
        if (names.length > 1) {
            jobKey.busKey = names[1];
        }
        return jobKey;
    }
}