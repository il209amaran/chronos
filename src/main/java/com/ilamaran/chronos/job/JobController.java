package com.ilamaran.chronos.job;

import com.ilamaran.chronos.job.dto.CreateJobRequest;
import com.ilamaran.chronos.job.dto.JobResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/jobs")
@RequiredArgsConstructor
@Slf4j
public class JobController {

    private final JobService jobService;

    private String currentUsername() {
        Authentication auth =
                SecurityContextHolder.getContext().getAuthentication();
        return auth.getName();
    }

    @PostMapping
    public ResponseEntity<JobResponse> createJob(
            @RequestBody CreateJobRequest request) {

        String username = currentUsername();
        log.info("Create job requested by {}", username);

        return ResponseEntity.ok(
                jobService.createJob(request, username)
        );
    }

    @GetMapping
    public ResponseEntity<List<JobResponse>> listJobs() {
        return ResponseEntity.ok(
                jobService.listJobs(currentUsername())
        );
    }

    @GetMapping("/{id}")
    public ResponseEntity<JobResponse> getJob(@PathVariable Long id) {
        return ResponseEntity.ok(
                jobService.getJob(id, currentUsername())
        );
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> cancelJob(@PathVariable Long id) {
        jobService.cancelJob(id, currentUsername());
        return ResponseEntity.noContent().build();
    }

    @PutMapping("/{id}/reschedule")
    public ResponseEntity<JobResponse> rescheduleJob(
            @PathVariable Long id,
            @RequestBody Map<String, String> body) {

        String newTime = body.get("scheduledAt");
        String username = currentUsername();

        log.info("Reschedule requested by {} for job {}", username, id);

        return ResponseEntity.ok(
                jobService.rescheduleJob(id, newTime, username)
        );
    }
}
