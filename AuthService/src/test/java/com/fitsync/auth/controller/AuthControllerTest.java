package com.fitsync.auth.controller;

import com.fitsync.auth.dto.AuthResponse;
import com.fitsync.auth.dto.LoginRequest;
import com.fitsync.auth.dto.RegisterRequest;
import com.fitsync.auth.service.AuthService;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthControllerTest {

    @Mock
    private AuthService authService;

    @InjectMocks
    private AuthController controller;

    @Test
    void registerSuccess() {
        RegisterRequest request = mock(RegisterRequest.class);

        when(authService.register(request))
                .thenReturn("User registered successfully");

        ResponseEntity<String> response = controller.register(request);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals("User registered successfully", response.getBody());

        verify(authService).register(request);
    }

    @Test
    void loginSuccess() {
        LoginRequest request = mock(LoginRequest.class);
        AuthResponse authResponse = mock(AuthResponse.class);

        when(authService.login(request))
                .thenReturn(authResponse);

        ResponseEntity<AuthResponse> response = controller.login(request);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertSame(authResponse, response.getBody());

        verify(authService).login(request);
    }
}