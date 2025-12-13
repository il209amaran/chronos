package com.ilamaran.chronos.test;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class ProtectedTestController {

    @GetMapping("/api/protected")
    public String protectedEndpoint() {
        return "You are authenticated!";
    }
}

