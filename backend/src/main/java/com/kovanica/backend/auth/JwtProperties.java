package com.kovanica.backend.auth;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "kovanica.jwt")
public record JwtProperties(String secret, long expirationMinutes) {
}
