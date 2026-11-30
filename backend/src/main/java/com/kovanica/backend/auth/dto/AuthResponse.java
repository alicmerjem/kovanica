package com.kovanica.backend.auth.dto;

public record AuthResponse(String accessToken, String tokenType, long expiresInSeconds) {
}
