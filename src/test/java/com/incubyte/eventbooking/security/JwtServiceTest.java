package com.incubyte.eventbooking.security;

import com.incubyte.eventbooking.entity.User;
import com.incubyte.eventbooking.enums.Role;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Base64;

import static org.junit.jupiter.api.Assertions.*;

class JwtServiceTest {

    private JwtService jwtService;
    private User user;

    private static final String SECRET = Base64.getEncoder()
            .encodeToString(new byte[32]);

    @BeforeEach
    void setUp() {

        jwtService = new JwtService(SECRET, 3600000);

        user = User.builder()
                .id("user123")
                .name("Test User")
                .email("user@example.com")
                .password("encodedPassword")
                .role(Role.USER)
                .build();
    }

    @Test
    void shouldGenerateTokenSuccessfully() {

        String token = jwtService.generateToken(user);

        assertNotNull(token);
        assertFalse(token.isBlank());
        assertEquals(3, token.split("\\.").length);
    }

    @Test
    void shouldExtractCorrectEmailFromToken() {

        String token = jwtService.generateToken(user);

        assertEquals(
                user.getEmail(),
                jwtService.extractEmail(token)
        );
    }

    @Test
    void shouldValidateCorrectToken() {

        String token = jwtService.generateToken(user);

        assertTrue(jwtService.isTokenValid(token, user));
    }

    @Test
    void shouldRejectInvalidToken() {

        assertFalse(
                jwtService.isTokenValid("invalid-token", user)
        );
    }

    @Test
    void shouldRejectExpiredToken() {

        JwtService expiredJwtService =
                new JwtService(SECRET, -1000);

        String token = expiredJwtService.generateToken(user);

        assertFalse(jwtService.isTokenValid(token, user));
    }

    @Test
    void shouldRejectTokenForDifferentUser() {

        String token = jwtService.generateToken(user);

        User anotherUser = User.builder()
                .id("user456")
                .email("another@example.com")
                .role(Role.USER)
                .build();

        assertFalse(
                jwtService.isTokenValid(token, anotherUser)
        );
    }

    @Test
    void shouldRejectTokenSignedWithDifferentSecret() {

        byte[] differentKey = new byte[32];
        differentKey[0] = 1;

        String differentSecret = Base64.getEncoder()
                .encodeToString(differentKey);

        JwtService anotherJwtService =
                new JwtService(differentSecret, 3600000);

        String token = anotherJwtService.generateToken(user);

        assertFalse(jwtService.isTokenValid(token, user));
    }
}