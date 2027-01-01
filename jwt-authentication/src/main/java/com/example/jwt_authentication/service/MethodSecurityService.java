package com.example.jwt_authentication.service;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.parameters.P;
import org.springframework.stereotype.Service;

import java.util.Map;

@Service
public class MethodSecurityService {
    @PreAuthorize("hasRole('ADMIN')")
    public String adminOperation() {

        return "Administrator operation successful";
    }
    @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
    public String userOperation() {

        return "User operation successful";
    }
    @PreAuthorize(
            "#username == authentication.name or hasRole('ADMIN')"
    )
    public Map<String, String> getProfile(
            @P("username") String username) {

        return Map.of(
                "username", username,
                "message", "Profile access granted"
        );
    }
}
