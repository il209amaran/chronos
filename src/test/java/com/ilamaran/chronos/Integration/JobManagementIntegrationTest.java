package com.ilamaran.chronos.Integration;

import com.ilamaran.chronos.auth.AuthResponse;
import com.ilamaran.chronos.auth.LoginRequest;
import com.ilamaran.chronos.job.dto.CreateJobRequest;
import com.ilamaran.chronos.job.dto.JobResponse;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.http.*;

import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class JobManagementIntegrationTest extends BaseIntegrationTest {

    @Autowired
    private TestRestTemplate rest;

    private String token;

    private Long createTestJob() {
        LoginRequest login = new LoginRequest();
        login.setUsername("admin");
        login.setPassword("admin123");

        token = rest.postForEntity("/auth/login", login, AuthResponse.class)
                .getBody().getToken();

        CreateJobRequest req = new CreateJobRequest();
        req.setJobName("Job1");
        req.setJobDescription("Test");
        req.setPayload("{}");
        req.setScheduledAt(LocalDateTime.now().plusMinutes(3).toString());

        HttpHeaders headers = new HttpHeaders();
        headers.setBearerAuth(token);
        headers.setContentType(MediaType.APPLICATION_JSON);

        JobResponse resp = rest.postForEntity("/api/jobs",
                new HttpEntity<>(req, headers), JobResponse.class).getBody();

        return resp.getId();
    }

    @Test
    void testListGetCancelReschedule() {
        Long jobId = createTestJob();

        HttpHeaders headers = new HttpHeaders();
        headers.setBearerAuth(token);

        // List
        ResponseEntity<JobResponse[]> listResp =
                rest.exchange("/api/jobs", HttpMethod.GET,
                        new HttpEntity<>(headers), JobResponse[].class);
        assertTrue(listResp.getBody().length > 0);

        // Get
        ResponseEntity<JobResponse> getResp =
                rest.exchange("/api/jobs/" + jobId, HttpMethod.GET,
                        new HttpEntity<>(headers), JobResponse.class);
        assertEquals(jobId, getResp.getBody().getId());

        // Reschedule
        String newTime = LocalDateTime.now().plusMinutes(10).toString();
        HttpHeaders putHeaders = new HttpHeaders();
        putHeaders.setBearerAuth(token);
        putHeaders.setContentType(MediaType.APPLICATION_JSON);

        ResponseEntity<JobResponse> rescheduleResp =
                rest.exchange("/api/jobs/" + jobId + "/reschedule",
                        HttpMethod.PUT,
                        new HttpEntity<>(("{\"scheduledAt\":\"" + newTime + "\"}"), putHeaders),
                        JobResponse.class);

        assertEquals("RESCHEDULED", rescheduleResp.getBody().getStatus());

        // Cancel
        rest.exchange("/api/jobs/" + jobId,
                HttpMethod.DELETE,
                new HttpEntity<>(headers),
                Void.class);

        // Verify cancelled
        ResponseEntity<JobResponse> afterCancel =
                rest.exchange("/api/jobs/" + jobId, HttpMethod.GET,
                        new HttpEntity<>(headers), JobResponse.class);

        assertEquals("CANCELLED", afterCancel.getBody().getStatus());
    }
}
