package com.siankop.cloudstorage.security;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;
import org.springframework.security.core.userdetails.User;

class JwtServiceTest {
    @Test
    void generatedTokenCanBeRead() {
        JwtService service = new JwtService(
                "test-secret-key-that-is-longer-than-thirty-two-characters",
                60_000);

        var user = User.withUsername("test@example.com")
                .password("unused")
                .roles("USER")
                .build();

        String token = service.generateToken(user);

        assertEquals("test@example.com", service.extractUsername(token));
        assertTrue(service.isValid(token, user));
    }
}
