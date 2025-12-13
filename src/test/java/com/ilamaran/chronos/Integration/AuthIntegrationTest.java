package com.ilamaran.chronos.Integration;

import com.ilamaran.chronos.auth.RegisterRequest;
import com.ilamaran.chronos.auth.LoginRequest;
import com.ilamaran.chronos.auth.AuthResponse;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.http.*;

import static org.junit.jupiter.api.Assertions.*;

public class AuthIntegrationTest extends BaseIntegrationTest {

    @Autowired
    private TestRestTemplate rest;

    @Test
    void testRegisterAndLogin() {
        RegisterRequest register = new RegisterRequest();
        register.setUsername("testuser");
        register.setPassword("pass123");

        ResponseEntity<AuthResponse> regResp =
                rest.postForEntity("/auth/register", register, AuthResponse.class);

        assertEquals(200, regResp.getStatusCodeValue());
        assertNotNull(regResp.getBody().getToken());

        LoginRequest login = new LoginRequest();
        login.setUsername("testuser");
        login.setPassword("pass123");

        ResponseEntity<AuthResponse> loginResp =
                rest.postForEntity("/auth/login", login, AuthResponse.class);

        assertEquals(200, loginResp.getStatusCodeValue());
        assertNotNull(loginResp.getBody().getToken());
    }
}
