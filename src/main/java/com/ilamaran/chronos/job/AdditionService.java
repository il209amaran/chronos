package com.ilamaran.chronos.job;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Slf4j
@Service
public class AdditionService {

    public void add(int a, int b, Long jobId) {
        int result = a + b;
        log.info("ADDITION JOB [{}]: {} + {} = {}", jobId, a, b, result);
    }
}
