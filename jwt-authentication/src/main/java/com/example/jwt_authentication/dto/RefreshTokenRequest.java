package com.example.jwt_authentication.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

public class RefreshTokenRequest {

    @NotBlank
    @Pattern(regexp = "[A-Za-z0-9_-]{43}")
    private String refreshToken;

    public String getRefreshToken() {
        return refreshToken;
    }

    public void setRefreshToken(String refreshToken) {
        this.refreshToken = refreshToken;
    }
}