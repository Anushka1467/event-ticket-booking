package com.incubyte.eventbooking.service;

import com.incubyte.eventbooking.dto.auth.AuthResponse;
import com.incubyte.eventbooking.dto.auth.LoginRequest;
import com.incubyte.eventbooking.dto.auth.RegisterRequest;
import com.incubyte.eventbooking.repository.UserRepository;
import com.incubyte.eventbooking.security.JwtService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;

@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public AuthResponse register(RegisterRequest request) {
        throw new UnsupportedOperationException("Not implemented yet");
    }

    public AuthResponse login(LoginRequest request) {
        throw new UnsupportedOperationException("Not implemented yet");
    }
}