package com.incubyte.eventbooking.security;

import com.incubyte.eventbooking.entity.User;

public class JwtService {

    public JwtService(String secret, long expiration) {
    }

    public String generateToken(User user) {
        throw new UnsupportedOperationException("Not implemented yet");
    }

    public String extractEmail(String token) {
        throw new UnsupportedOperationException("Not implemented yet");
    }

    public boolean isTokenValid(String token, User user) {
        throw new UnsupportedOperationException("Not implemented yet");
    }
}