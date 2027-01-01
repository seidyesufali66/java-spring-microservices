package com.example.jwt_authentication.controller;

import com.example.jwt_authentication.InvalidRefreshTokenException;
import com.example.jwt_authentication.dto.RefreshTokenRequest;
import com.example.jwt_authentication.dto.RegisterRequest;
import com.example.jwt_authentication.service.AuthService;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import com.example.jwt_authentication.dto.LoginRequest;
import com.example.jwt_authentication.dto.LoginResponse;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.http.HttpStatus;
import org.springframework.http.CacheControl;
import org.springframework.security.authentication.BadCredentialsException;

import java.util.Map;

@RestController
@RequestMapping("/api/auth")
public class AuthController {
    private final AuthService authService;
    public AuthController(AuthService authService) {
        this.authService = authService;
    }
    @PostMapping("/login")
    public ResponseEntity<LoginResponse> login(@Valid @RequestBody LoginRequest loginRequest) {
        try {
            LoginResponse response= authService.login(loginRequest);
            return ResponseEntity.ok()
                    .cacheControl(CacheControl.noStore())
                    .body(response);

        } catch (BadCredentialsException  ex) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }
    }
    @PostMapping("/register")
    public ResponseEntity<String> register(
            @Valid @RequestBody RegisterRequest request) {

        authService.registerUser(request);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body("User registered successfully");
    }
    @GetMapping("/protected")
    public Map<String, String> protectedEndpoint(
            Authentication authentication) {

        return Map.of(
                "message", "You accessed a protected endpoint",
                "username", authentication.getName()
        );
    }

    @GetMapping("/user/dashboard")
    public String userDashboard() {

        return "Welcome to the User Dashboard";
    }

    @GetMapping("/admin/dashboard")
    public String adminDashboard() {

        return "Welcome to the Admin Dashboard";
    }
    @PostMapping("/refresh")
    public ResponseEntity<LoginResponse> refresh(
            @Valid @RequestBody RefreshTokenRequest request) {

        try {

            LoginResponse response = authService.refresh(request);

            return ResponseEntity.ok()
                    .cacheControl(CacheControl.noStore())
                    .body(response);

        } catch (InvalidRefreshTokenException ex) {

            return ResponseEntity
                    .status(HttpStatus.UNAUTHORIZED)
                    .build();
        }
    }


}
