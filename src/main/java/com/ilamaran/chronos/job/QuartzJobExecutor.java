package com.ilamaran.chronos.job;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.quartz.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class QuartzJobExecutor implements org.quartz.Job {

    @Autowired
    private JobRepository jobRepository;
    @Autowired
    private AdditionService additionService;


    @Override
    public void execute(JobExecutionContext context) throws JobExecutionException {

        Long jobId = context.getMergedJobDataMap().getLong("jobId");

        Job job = jobRepository.findById(jobId).orElse(null);
        if (job == null) return;

        try {
            job.setStatus("RUNNING");
            jobRepository.save(job);

            if ("addition".equalsIgnoreCase(job.getJobName())) {
                ObjectMapper mapper = new ObjectMapper();
                JsonNode payload = mapper.readTree(job.getPayload());

                int a = payload.get("a").asInt();
                int b = payload.get("b").asInt();

                additionService.add(a, b, jobId);
            }

            job.setStatus("COMPLETED");
            jobRepository.save(job);

        } catch (Exception e) {
            job.setStatus("FAILED");
            jobRepository.save(job);
            throw new JobExecutionException(e);
        }
    }

}
