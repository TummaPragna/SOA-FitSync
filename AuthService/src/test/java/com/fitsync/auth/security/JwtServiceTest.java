
package com.fitsync.auth.security;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import static org.junit.jupiter.api.Assertions.*;

class JwtServiceTest {

    private JwtService jwtService;

    @BeforeEach
    void setUp() {
        jwtService = new JwtService();

        ReflectionTestUtils.setField(
            jwtService,
            "secret",
            "FitSyncSuperSecretKeyForJWTAuthentication2026FitSync"
        );

        ReflectionTestUtils.setField(
            jwtService,
            "expiration",
            3600000L
        );
    }

    @Test
    void generateTokenSuccess() {
        String token = jwtService.generateToken(
            "pragna@gmail.com",
            "MEMBER"
        );

        assertNotNull(token);
        assertFalse(token.isEmpty());
    }

    @Test
    void extractEmailSuccess() {
        String token = jwtService.generateToken(
            "pragna@gmail.com",
            "MEMBER"
        );

        String email = jwtService.extractEmail(token);

        assertEquals("pragna@gmail.com", email);
    }

    @Test
    void extractRoleSuccess() {
        String token = jwtService.generateToken(
            "pragna@gmail.com",
            "MEMBER"
        );

        String role = jwtService.extractRole(token);

        assertEquals("MEMBER", role);
    }

    @Test
    void invalidTokenThrowsException() {
        assertThrows(
            Exception.class,
            () -> jwtService.extractEmail("invalid-token")
        );
    }
}
