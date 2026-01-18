package com.company.eems.controller;

import com.company.eems.dto.LoginRequest;
import com.company.eems.dto.LoginResponse;
import com.company.eems.dto.SignupRequest;
import com.company.eems.dto.UserResponse;
import com.company.eems.service.AuthService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    @Autowired
    private AuthService authService;

    /**
     * Signup endpoint - Only for users added by admin
     * POST /api/auth/signup
     */
    @PostMapping("/signup")
    public ResponseEntity<Map<String, Object>> signup(@Valid @RequestBody SignupRequest request) {
        UserResponse user = authService.signup(request);
        
        Map<String, Object> response = new HashMap<>();
        response.put("message", "Signup successful. You can now login.");
        response.put("user", user);
        
        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    /**
     * Login endpoint - Returns JWT token
     * POST /api/auth/login
     */
    @PostMapping("/login")
    public ResponseEntity<LoginResponse> login(@Valid @RequestBody LoginRequest request) {
        LoginResponse response = authService.login(request);
        return ResponseEntity.ok(response);
    }

    /**
     * Get current logged-in user details
     * GET /api/auth/me
     * Requires: Valid JWT token
     */
    @GetMapping("/me")
    public ResponseEntity<UserResponse> getCurrentUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String employeeId = authentication.getName();
        
        UserResponse user = authService.getCurrentUser(employeeId);
        return ResponseEntity.ok(user);
    }

    /**
     * Health check endpoint
     * GET /api/auth/health
     */
    @GetMapping("/health")
    public ResponseEntity<Map<String, String>> health() {
        Map<String, String> response = new HashMap<>();
        response.put("status", "UP");
        response.put("message", "Auth service is running");
        return ResponseEntity.ok(response);
    }
}