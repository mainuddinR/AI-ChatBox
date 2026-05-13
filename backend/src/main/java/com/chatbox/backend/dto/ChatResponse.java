package com.chatbox.backend.dto;

import java.time.Instant;
import java.util.List;

public record ChatResponse(String sessionId, String title, String assistantMessage, List<MessageDto> messages,
        Instant updatedAt) {
}
