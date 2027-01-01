package com.example.jwt_authentication.dto;
public class LoginResponse {

    private final String token;

    private final String tokenType = "Bearer";
    private final String refreshToken;

    public LoginResponse(String token, String refreshToken) {
        this.token = token;
        this.refreshToken = refreshToken;
    }

    public String getToken() {
        return token;
    }

    public String getTokenType() {
        return tokenType;
    }

    public String getRefreshToken() {
        return refreshToken;
    }
}