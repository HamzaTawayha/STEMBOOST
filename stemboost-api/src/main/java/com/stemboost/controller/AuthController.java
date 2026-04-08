package com.stemboost.controller;

import com.stemboost.dto.AuthResponse;
import com.stemboost.dto.LoginRequest;
import com.stemboost.dto.RegisterRequest;
import com.stemboost.service.AuthService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
@CrossOrigin(origins = "http://localhost:4200")
public class AuthController {

    private static final Logger logger = LoggerFactory.getLogger(AuthController.class);
    private final AuthService authService;

    @PostMapping("/register")
    public ResponseEntity<AuthResponse> register(@Valid @RequestBody RegisterRequest request) {
        try {
            AuthResponse response = authService.register(request);
            return ResponseEntity.ok(response);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().build();
        }
    }

    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(@Valid @RequestBody LoginRequest request) {
        try {
            logger.info("Attempting login for email {}.", request.getEmail());
            AuthResponse response = authService.login(request);
            logger.info("Successful Login!");
            return ResponseEntity.ok(response);
        } catch (final RuntimeException e) {
            logger.info("Login failed for email {}.", request.getEmail());
            return ResponseEntity.badRequest().build();
        }
    }
}
