package com.ilamaran.chronos;

import com.ilamaran.chronos.job.Job;
import com.ilamaran.chronos.job.JobRepository;
import com.ilamaran.chronos.job.JobService;
import com.ilamaran.chronos.job.dto.CreateJobRequest;
import com.ilamaran.chronos.job.dto.JobResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentMatchers;
import org.quartz.Scheduler;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class JobServiceTest {

    private JobRepository jobRepository;
    private Scheduler scheduler;
    private JobService jobService;

    @BeforeEach
    void setup() {
        jobRepository = mock(JobRepository.class);
        scheduler = mock(Scheduler.class);
        jobService = new JobService(jobRepository, scheduler);
    }

    @Test
    void testCreateJob() throws Exception {
        CreateJobRequest req = new CreateJobRequest();
        req.setJobName("Test Job");
        req.setJobDescription("desc");
        req.setPayload("{\"email\":\"test@example.com\"}");
        req.setScheduledAt("2025-01-20T10:30");

        Job savedJob = Job.builder()
                .id(1L)
                .jobName("Test Job")
                .jobDescription("desc")
                .scheduledAt(LocalDateTime.parse("2025-01-20T10:30"))
                .status("SCHEDULED")
                .createdBy("alice")
                .build();

        when(jobRepository.save(ArgumentMatchers.any(Job.class))).thenReturn(savedJob);

        JobResponse resp = jobService.createJob(req, "alice");

        assertEquals(1L, resp.getId());
        assertEquals("Test Job", resp.getJobName());
        assertEquals("alice", resp.getCreatedBy());
        verify(scheduler).scheduleJob(any(), any());
    }
}
