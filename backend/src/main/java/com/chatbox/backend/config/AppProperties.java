package com.chatbox.backend.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "app")
public record AppProperties(Jwt jwt, Ollama ollama) {

    public record Jwt(String secret, long expirationMinutes) {
    }

    public record Ollama(String baseUrl, String model) {
    }
}
