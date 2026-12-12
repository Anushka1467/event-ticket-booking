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

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;
import static org.mockito.ArgumentMatchers.*;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private JwtService jwtService;

    @InjectMocks
    private AuthService authService;

    private RegisterRequest registerRequest;
    private LoginRequest loginRequest;
    private User user;

    @BeforeEach
    void setUp() {

        registerRequest = new RegisterRequest();
        registerRequest.setName("Test User");
        registerRequest.setEmail("user@example.com");
        registerRequest.setPassword("Password123");

        loginRequest = new LoginRequest();
        loginRequest.setEmail("user@example.com");
        loginRequest.setPassword("Password123");

        user = User.builder()
                .id("user123")
                .name("Test User")
                .email("user@example.com")
                .password("encodedPassword")
                .role(Role.USER)
                .build();
    }

    @Test
    void shouldRegisterUserSuccessfully() {

        when(userRepository.existsByEmail(registerRequest.getEmail()))
                .thenReturn(false);

        when(passwordEncoder.encode(registerRequest.getPassword()))
                .thenReturn("encodedPassword");

        when(userRepository.save(any(User.class)))
                .thenReturn(user);

        when(jwtService.generateToken(user))
                .thenReturn("sample-jwt-token");

        AuthResponse response = authService.register(registerRequest);

        assertThat(response.getUserId()).isEqualTo("user123");
        assertThat(response.getName()).isEqualTo("Test User");
        assertThat(response.getEmail()).isEqualTo("user@example.com");
        assertThat(response.getToken()).isEqualTo("sample-jwt-token");

        verify(userRepository).save(any(User.class));
    }

    @Test
    void shouldRejectDuplicateEmail() {

        when(userRepository.existsByEmail(registerRequest.getEmail()))
                .thenReturn(true);

        assertThatThrownBy(() -> authService.register(registerRequest))
                .isInstanceOf(DuplicateResourceException.class);

        verify(userRepository, never()).save(any(User.class));
    }

    @Test
    void shouldAssignDefaultUserRole() {

        when(userRepository.existsByEmail(registerRequest.getEmail()))
                .thenReturn(false);

        when(passwordEncoder.encode(registerRequest.getPassword()))
                .thenReturn("encodedPassword");

        when(userRepository.save(any(User.class)))
                .thenReturn(user);

        when(jwtService.generateToken(user))
                .thenReturn("sample-jwt-token");

        AuthResponse response = authService.register(registerRequest);

        assertThat(response.getRole()).isEqualTo(Role.USER);

        verify(userRepository).save(argThat(savedUser ->
                savedUser.getRole() == Role.USER
        ));
    }

    @Test
    void shouldEncodePasswordBeforeSavingUser() {

        when(userRepository.existsByEmail(registerRequest.getEmail()))
                .thenReturn(false);

        when(passwordEncoder.encode(registerRequest.getPassword()))
                .thenReturn("encodedPassword");

        when(userRepository.save(any(User.class)))
                .thenReturn(user);

        when(jwtService.generateToken(user))
                .thenReturn("sample-jwt-token");

        authService.register(registerRequest);

        verify(passwordEncoder).encode("Password123");

        verify(userRepository).save(argThat(savedUser ->
                "encodedPassword".equals(savedUser.getPassword())
        ));
    }

    @Test
    void shouldLoginSuccessfully() {

        when(userRepository.findByEmail(loginRequest.getEmail()))
                .thenReturn(Optional.of(user));

        when(passwordEncoder.matches(
                loginRequest.getPassword(), user.getPassword()))
                .thenReturn(true);

        when(jwtService.generateToken(user))
                .thenReturn("sample-jwt-token");

        AuthResponse response = authService.login(loginRequest);

        assertThat(response.getToken()).isEqualTo("sample-jwt-token");
        assertThat(response.getEmail()).isEqualTo("user@example.com");
        assertThat(response.getRole()).isEqualTo(Role.USER);
    }

    @Test
    void shouldRejectIncorrectPassword() {

        when(userRepository.findByEmail(loginRequest.getEmail()))
                .thenReturn(Optional.of(user));

        when(passwordEncoder.matches(
                loginRequest.getPassword(), user.getPassword()))
                .thenReturn(false);

        assertThatThrownBy(() -> authService.login(loginRequest))
                .isInstanceOf(UnauthorizedException.class);

        verifyNoInteractions(jwtService);
    }

    @Test
    void shouldRejectUnregisteredEmail() {

        when(userRepository.findByEmail(loginRequest.getEmail()))
                .thenReturn(Optional.empty());

        assertThatThrownBy(() -> authService.login(loginRequest))
                .isInstanceOf(UnauthorizedException.class);

        verifyNoInteractions(jwtService);
    }
}