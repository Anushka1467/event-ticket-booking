package com.incubyte.eventbooking.service;

import com.incubyte.eventbooking.dto.auth.AuthResponse;
import com.incubyte.eventbooking.dto.auth.LoginRequest;
import com.incubyte.eventbooking.dto.auth.RegisterRequest;
import com.incubyte.eventbooking.entity.User;
import com.incubyte.eventbooking.enums.Role;
import com.incubyte.eventbooking.exception.DuplicateResourceException;
import com.incubyte.eventbooking.exception.UnauthorizedException;
import com.incubyte.eventbooking.repository.UserRepository;
import com.incubyte.eventbooking.security.JwtService;

import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Locale;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public AuthResponse register(RegisterRequest request) {

        String email = normalizeEmail(request.getEmail());

        if (userRepository.existsByEmail(email)) {
            throw new DuplicateResourceException(
                    "Email is already registered"
            );
        }

        User user = User.builder()
                .name(request.getName().trim())
                .email(email)
                .password(passwordEncoder.encode(request.getPassword()))
                .role(Role.USER)
                .build();

        User savedUser = userRepository.save(user);

        return buildAuthResponse(savedUser);
    }

    public AuthResponse login(LoginRequest request) {

        String email = normalizeEmail(request.getEmail());

        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new UnauthorizedException(
                        "Invalid email or password"
                ));

        if (!passwordEncoder.matches(
                request.getPassword(), user.getPassword())) {

            throw new UnauthorizedException(
                    "Invalid email or password"
            );
        }

        return buildAuthResponse(user);
    }

    private String normalizeEmail(String email) {
        return email.trim().toLowerCase(Locale.ROOT);
    }

    private AuthResponse buildAuthResponse(User user) {

        String token = jwtService.generateToken(user);

        return AuthResponse.builder()
                .token(token)
                .userId(user.getId())
                .name(user.getName())
                .email(user.getEmail())
                .role(user.getRole())
                .build();
    }
}