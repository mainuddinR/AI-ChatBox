package com.chatbox.backend.dto;

import java.time.Instant;
import java.util.List;

public record ConversationDetail(String sessionId, String title, Instant updatedAt, List<MessageDto> messages) {
}
