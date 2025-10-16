package com.example.auth.dto;

public record TokenResponse(
        String accessToken,
        String refreshToken,
        String tokenType
) {
    public TokenResponse(String access, String refresh) {
        this(access, refresh, "Bearer");
    }
}
