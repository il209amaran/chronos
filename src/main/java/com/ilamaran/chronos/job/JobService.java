package com.ilamaran.chronos.job;

import com.ilamaran.chronos.job.dto.CreateJobRequest;
import com.ilamaran.chronos.job.dto.JobResponse;
import lombok.RequiredArgsConstructor;
import org.quartz.*;
import org.springframework.stereotype.Service;

import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Date;
import java.util.List;

@Service
@RequiredArgsConstructor
public class JobService {

    private final JobRepository jobRepository;
    private final Scheduler scheduler;

    public JobResponse createJob(CreateJobRequest request, String createdBy) {
        // Convert scheduledAt (String) → LocalDateTime
        LocalDateTime scheduleTime = LocalDateTime.parse(request.getScheduledAt(),
                DateTimeFormatter.ISO_DATE_TIME);

        // Save job metadata into DB
        Job job = Job.builder()
                .jobName(request.getJobName())
                .jobDescription(request.getJobDescription())
                .payload(request.getPayload())
                .scheduledAt(scheduleTime)
                .status("SCHEDULED")
                .createdBy(createdBy)
                .createdAt(LocalDateTime.now())
                .build();

        jobRepository.save(job);

        // Convert LocalDateTime → java.util.Date
        Date date = java.sql.Timestamp.valueOf(scheduleTime);

        try {
            // Create Quartz JobDetail
            JobDetail jobDetail = JobBuilder.newJob(QuartzJobExecutor.class)
                    .withIdentity("job-" + job.getId(), "chronos-jobs")
                    .usingJobData("jobId", job.getId())
                    .build();

            // Schedule the job with a Trigger
            Trigger trigger = TriggerBuilder.newTrigger()
                    .withIdentity("trigger-" + job.getId(), "chronos-triggers")
                    .startAt(date)
                    .build();

            scheduler.scheduleJob(jobDetail, trigger);

        } catch (SchedulerException e) {
            throw new RuntimeException("Failed to schedule job", e);
        }

        // Return response DTO
        return JobResponse.builder()
                .id(job.getId())
                .jobName(job.getJobName())
                .jobDescription(job.getJobDescription())
                .status(job.getStatus())
                .scheduledAt(scheduleTime.toString())
                .createdBy(createdBy)
                .build();
    }

    //List jobs
    public List<JobResponse> listJobs(String createdBy) {
        return jobRepository.findByCreatedBy(createdBy)
                .stream()
                .map(job -> JobResponse.builder()
                        .id(job.getId())
                        .jobName(job.getJobName())
                        .jobDescription(job.getJobDescription())
                        .status(job.getStatus())
                        .scheduledAt(job.getScheduledAt().toString())
                        .createdBy(job.getCreatedBy())
                        .build()
                ).toList();
    }

    //Get job details
    public JobResponse getJob(Long id, String createdBy) {
        Job job = jobRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Job not found"));

        if (!job.getCreatedBy().equals(createdBy)) {
            throw new RuntimeException("You are not allowed to view this job");
        }

        return JobResponse.builder()
                .id(job.getId())
                .jobName(job.getJobName())
                .jobDescription(job.getJobDescription())
                .status(job.getStatus())
                .scheduledAt(job.getScheduledAt().toString())
                .createdBy(job.getCreatedBy())
                .build();
    }

    //Cancel job
    public void cancelJob(Long id, String createdBy) {
        Job job = jobRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Job not found"));

        if (!job.getCreatedBy().equals(createdBy)) {
            throw new RuntimeException("Unauthorized");
        }

        try {
            scheduler.deleteJob(new JobKey("job-" + id, "chronos-jobs"));
            job.setStatus("CANCELLED");
            jobRepository.save(job);

        } catch (SchedulerException e) {
            throw new RuntimeException("Failed to cancel job");
        }
    }

    // Reschedule job
    public JobResponse rescheduleJob(Long id, String newDateTime, String createdBy) {

        Job job = jobRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Job not found"));

        LocalDateTime newTime = LocalDateTime.parse(newDateTime);

        try {
            JobKey jobKey = JobKey.jobKey("job-" + id, "chronos-jobs");
            TriggerKey triggerKey = TriggerKey.triggerKey("trigger-" + id, "chronos-triggers");

            // ALWAYS remove old trigger (especially if COMPLETE)
            if (scheduler.checkExists(triggerKey)) {
                scheduler.unscheduleJob(triggerKey);
            }

            // Create NEW trigger and ATTACH it to the job
            Trigger newTrigger = TriggerBuilder.newTrigger()
                    .withIdentity(triggerKey)
                    .forJob(jobKey)                // 🔥 THIS WAS MISSING
                    .startAt(Timestamp.valueOf(newTime))
                    .build();

            scheduler.scheduleJob(newTrigger);

            // Update DB
            job.setScheduledAt(newTime);
            job.setStatus("SCHEDULED");
            jobRepository.save(job);

        } catch (SchedulerException e) {
            throw new RuntimeException("Failed to reschedule job", e);
        }

        return JobResponse.builder()
                .id(job.getId())
                .jobName(job.getJobName())
                .jobDescription(job.getJobDescription())
                .status(job.getStatus())
                .scheduledAt(job.getScheduledAt().toString())
                .createdBy(job.getCreatedBy())
                .build();
    }


    public List<JobResponse> listAllJobs() {
        return jobRepository.findAll()
                .stream()
                .map(job -> JobResponse.builder()
                        .id(job.getId())
                        .jobName(job.getJobName())
                        .jobDescription(job.getJobDescription())
                        .status(job.getStatus())
                        .scheduledAt(job.getScheduledAt().toString())
                        .createdBy(job.getCreatedBy())
                        .build()
                )
                .toList();
    }


}
