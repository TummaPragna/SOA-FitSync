
package com.fitsync.auth.service;

import com.fitsync.auth.dto.AuthResponse;
import com.fitsync.auth.dto.LoginRequest;
import com.fitsync.auth.dto.RegisterRequest;
import com.fitsync.auth.entity.User;
import com.fitsync.auth.repository.UserRepository;
import com.fitsync.auth.security.JwtService;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.ArgumentCaptor;

import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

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
        registerRequest.setName("Pragna");
        registerRequest.setEmail("pragna@gmail.com");
        registerRequest.setPassword("password123");

        loginRequest = new LoginRequest();
        loginRequest.setEmail("pragna@gmail.com");
        loginRequest.setPassword("password123");

        user = new User(
            "Pragna",
            "pragna@gmail.com",
            "encodedPassword",
            "MEMBER"
        );
    }

    @Test
    void registerSuccess() {
        when(userRepository.existsByEmail("pragna@gmail.com"))
            .thenReturn(false);

        when(passwordEncoder.encode("password123"))
            .thenReturn("encodedPassword");

        when(userRepository.save(any(User.class)))
            .thenAnswer(invocation -> invocation.getArgument(0));

        String result = authService.register(registerRequest);

        assertEquals("User registered successfully", result);

        ArgumentCaptor<User> captor = ArgumentCaptor.forClass(User.class);
        verify(userRepository).save(captor.capture());

        assertEquals("Pragna", captor.getValue().getName());
        assertEquals("pragna@gmail.com", captor.getValue().getEmail());
        assertEquals("encodedPassword", captor.getValue().getPassword());
        assertEquals("MEMBER", captor.getValue().getRole());
    }

    @Test
    void registerDuplicateEmail() {
        when(userRepository.existsByEmail("pragna@gmail.com"))
            .thenReturn(true);

        RuntimeException exception = assertThrows(
            RuntimeException.class,
            () -> authService.register(registerRequest)
        );

        assertEquals("Email already registered", exception.getMessage());

        verify(userRepository, never()).save(any(User.class));
    }

    @Test
    void loginSuccess() {
        when(userRepository.findByEmail("pragna@gmail.com"))
            .thenReturn(Optional.of(user));

        when(passwordEncoder.matches("password123", "encodedPassword"))
            .thenReturn(true);

        when(jwtService.generateToken("pragna@gmail.com", "MEMBER"))
            .thenReturn("sample-jwt-token");

        AuthResponse result = authService.login(loginRequest);

        assertNotNull(result);
        assertEquals("sample-jwt-token", result.getToken());
        assertEquals("Login successful", result.getMessage());
        assertEquals("MEMBER", result.getRole());

        verify(jwtService).generateToken("pragna@gmail.com", "MEMBER");
    }

    @Test
    void loginInvalidEmail() {
        when(userRepository.findByEmail("pragna@gmail.com"))
            .thenReturn(Optional.empty());

        RuntimeException exception = assertThrows(
            RuntimeException.class,
            () -> authService.login(loginRequest)
        );

        assertEquals("Invalid email or password", exception.getMessage());

        verify(passwordEncoder, never()).matches(anyString(), anyString());
    }

    @Test
    void loginIncorrectPassword() {
        when(userRepository.findByEmail("pragna@gmail.com"))
            .thenReturn(Optional.of(user));

        when(passwordEncoder.matches("password123", "encodedPassword"))
            .thenReturn(false);

        RuntimeException exception = assertThrows(
            RuntimeException.class,
            () -> authService.login(loginRequest)
        );

        assertEquals("Invalid email or password", exception.getMessage());

        verify(jwtService, never()).generateToken(anyString(), anyString());
    }
}
