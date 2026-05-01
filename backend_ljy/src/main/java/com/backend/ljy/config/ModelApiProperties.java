package com.backend.ljy.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "model.api")
public record ModelApiProperties(
        String baseUrl,
        String predictPath,
        String healthPath,
        int connectTimeoutMs,
        int readTimeoutMs
) {
}
