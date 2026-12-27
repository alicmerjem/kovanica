package com.kovanica.backend.exchange;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.time.Duration;

@ConfigurationProperties(prefix = "kovanica.exchange")
public record ExchangeProperties(String baseUrl, Duration maxAge) {
}
