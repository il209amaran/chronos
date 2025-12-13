package com.ilamaran.chronos;

import com.ilamaran.chronos.auth.JwtUtil;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class JwtUtilTest {

    private JwtUtil jwtUtil;

    @BeforeEach
    void setup() {
        jwtUtil = new JwtUtil(
                "very_long_secret_key_for_testing_123456789012345",
                3600000
        );
    }

    @Test
    void testGenerateAndValidateToken() {
        String token = jwtUtil.generateToken("alice");

        assertNotNull(token);
        assertTrue(jwtUtil.validateToken(token));

        String username = jwtUtil.extractUsername(token);
        assertEquals("alice", username);
    }

    @Test
    void testInvalidTokenFails() {
        assertFalse(jwtUtil.validateToken("invalid.token.here"));
    }
}
