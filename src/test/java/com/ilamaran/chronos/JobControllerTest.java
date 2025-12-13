package com.ilamaran.chronos;

import com.ilamaran.chronos.job.JobController;
import com.ilamaran.chronos.job.JobService;
import com.ilamaran.chronos.job.dto.JobResponse;
import org.junit.jupiter.api.Test;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.userdetails.User;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class JobControllerTest {

    @Test
    void testListJobs() {
        JobService jobService = mock(JobService.class);
        JobController controller = new JobController(jobService);

        User user = new User("alice", "pass", List.of());

        when(jobService.listJobs("alice")).thenReturn(List.of());

        ResponseEntity<?> resp = controller.listJobs();

        assertEquals(200, resp.getStatusCodeValue());
    }

    @Test
    void testGetJobDetails() {
        JobService service = mock(JobService.class);
        JobController controller = new JobController(service);

        User user = new User("alice", "pass", List.of());

        JobResponse jobResp = JobResponse.builder()
                .id(1L)
                .jobName("Test")
                .build();

        when(service.getJob(1L, "alice")).thenReturn(jobResp);

        ResponseEntity<JobResponse> resp = controller.getJob(1L);

        assertEquals(1L, resp.getBody().getId());
    }
}
