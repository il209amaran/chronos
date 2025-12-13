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

import static org.junit.jupiter.api.Assertions.*;

public class JobCreationIntegrationTest extends BaseIntegrationTest {

    @Autowired
    private TestRestTemplate rest;

    private String loginAndGetToken() {
        LoginRequest req = new LoginRequest();
        req.setUsername("admin");
        req.setPassword("admin123");

        ResponseEntity<AuthResponse> resp =
                rest.postForEntity("/auth/login", req, AuthResponse.class);

        return resp.getBody().getToken();
    }

    @Test
    void testCreateJob() {
        String token = loginAndGetToken();

        CreateJobRequest req = new CreateJobRequest();
        req.setJobName("Test Job");
        req.setJobDescription("Desc");
        req.setPayload("{\"message\":\"Hello\"}");
        req.setScheduledAt(LocalDateTime.now().plusMinutes(2).toString());

        HttpHeaders headers = new HttpHeaders();
        headers.setBearerAuth(token);
        headers.setContentType(MediaType.APPLICATION_JSON);

        HttpEntity<CreateJobRequest> entity = new HttpEntity<>(req, headers);

        ResponseEntity<JobResponse> response =
                rest.postForEntity("/api/jobs", entity, JobResponse.class);

        assertEquals(200, response.getStatusCodeValue());
        assertNotNull(response.getBody().getId());
        assertEquals("SCHEDULED", response.getBody().getStatus());
    }
}
