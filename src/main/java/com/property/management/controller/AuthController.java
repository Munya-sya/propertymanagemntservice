package com.property.management.controller;

import com.property.management.dto.AuthResponse;
import com.property.management.dto.LoginRequest;
import com.property.management.dto.RegisterRequest;
import com.property.management.service.AuthenticationService;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * REST Controller for Authentication operations
 * Handles user registration and login
 * These endpoints are public (no authentication required)
 */
@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private static final Logger logger = LoggerFactory.getLogger(AuthController.class);

    @Autowired
    private AuthenticationService authenticationService;

    /**
     * Register a new user
     * Password is automatically encrypted with BCrypt
     *
     * @param registerRequest registration details
     * @return JWT token and user info with HTTP 201 status
     */
    @PostMapping("/register")
    public ResponseEntity<AuthResponse> register(@Valid @RequestBody RegisterRequest registerRequest) {
        logger.info("Registration request for username: {}", registerRequest.getUsername());
        AuthResponse response = authenticationService.register(registerRequest);
        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    /**
     * Authenticate user and get JWT token
     *
     * @param loginRequest login credentials
     * @return JWT token and user info with HTTP 200 status
     */
    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(@Valid @RequestBody LoginRequest loginRequest) {
        logger.info("Login request for username: {}", loginRequest.getUsername());
        AuthResponse response = authenticationService.login(loginRequest);
        return ResponseEntity.ok(response);
    }
}
