package com.chatbox.backend.dto;

import java.time.Instant;

public record MessageDto(String role, String content, Instant createdAt) {
}
