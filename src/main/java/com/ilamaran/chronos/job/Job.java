package com.ilamaran.chronos.job;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "jobs")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Job {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String jobName;

    // Job description or purpose
    @Column(length = 500)
    private String jobDescription;

    // The date/time when job should execute
    private LocalDateTime scheduledAt;

    // Status: SCHEDULED, RUNNING, COMPLETED, FAILED, CANCELLED
    private String status;

    // JSON payload to pass to the job executor
    @Column(columnDefinition = "TEXT")
    private String payload;

    // Who created this job?
    private String createdBy;

    private LocalDateTime createdAt;
}
