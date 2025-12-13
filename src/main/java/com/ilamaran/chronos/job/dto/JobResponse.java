package com.ilamaran.chronos.job.dto;

import lombok.*;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class JobResponse {

    private Long id;
    private String jobName;
    private String jobDescription;
    private String status;
    private String scheduledAt;
    private String createdBy;
}
