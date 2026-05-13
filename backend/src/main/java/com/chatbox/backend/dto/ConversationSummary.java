package com.chatbox.backend.dto;

import java.time.Instant;

public record ConversationSummary(String sessionId, String title, Instant updatedAt, long messageCount) {
}
