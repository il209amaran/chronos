package com.ilamaran.chronos;

import com.ilamaran.chronos.auth.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class AuthServiceTest {

    private UserRepository userRepository;
    private PasswordEncoder passwordEncoder;
    private JwtUtil jwtUtil;
    private AuthenticationManager authManager;
    private AuthService authService;

    @BeforeEach
    void setup() {
        userRepository = mock(UserRepository.class);
        passwordEncoder = mock(PasswordEncoder.class);
        jwtUtil = mock(JwtUtil.class);
        authManager = mock(AuthenticationManager.class);

        authService = new AuthService(userRepository, passwordEncoder, jwtUtil, authManager);
    }

    @Test
    void testRegisterCreatesUser() {
        RegisterRequest req = new RegisterRequest();
        req.setUsername("alice");
        req.setPassword("123");

        when(userRepository.existsByUsername("alice")).thenReturn(false);
        when(passwordEncoder.encode("123")).thenReturn("encoded123");
        when(jwtUtil.generateToken("alice")).thenReturn("token123");

        AuthResponse resp = authService.register(req);

        assertEquals("token123", resp.getToken());
        verify(userRepository).save(Mockito.any(User.class));
    }

    @Test
    void testLoginReturnsToken() {
        LoginRequest req = new LoginRequest();
        req.setUsername("alice");
        req.setPassword("123");

        User user = User.builder()
                .username("alice")
                .password("encoded")
                .active(true)
                .build();

        when(userRepository.findByUsername("alice")).thenReturn(Optional.of(user));
        when(jwtUtil.generateToken("alice")).thenReturn("tokenXYZ");

        AuthResponse resp = authService.login(req);

        assertEquals("tokenXYZ", resp.getToken());
    }
}
