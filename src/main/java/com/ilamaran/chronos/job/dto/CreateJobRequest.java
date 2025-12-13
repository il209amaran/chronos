package com.ilamaran.chronos.job.dto;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CreateJobRequest {

    private String jobName;
    private String jobDescription;
    private String payload;           // JSON string
    private String scheduledAt;       // ISO datetime string (e.g., "2025-01-20T15:30")

}
