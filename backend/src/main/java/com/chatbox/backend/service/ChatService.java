package com.chatbox.backend.service;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import com.chatbox.backend.dto.ChatRequest;
import com.chatbox.backend.dto.ChatResponse;
import com.chatbox.backend.dto.ConversationDetail;
import com.chatbox.backend.dto.ConversationSummary;
import com.chatbox.backend.dto.MessageDto;
import com.chatbox.backend.model.AppUser;
import com.chatbox.backend.model.ChatMessage;
import com.chatbox.backend.model.ChatSession;
import com.chatbox.backend.repository.AppUserRepository;
import com.chatbox.backend.repository.ChatSessionRepository;

@Service
public class ChatService {

    private static final int MAX_CONTEXT_MESSAGES = 12;

    private final AppUserRepository appUserRepository;
    private final ChatSessionRepository chatSessionRepository;
    private final OllamaClient ollamaClient;

    public ChatService(AppUserRepository appUserRepository, ChatSessionRepository chatSessionRepository,
            OllamaClient ollamaClient) {
        this.appUserRepository = appUserRepository;
        this.chatSessionRepository = chatSessionRepository;
        this.ollamaClient = ollamaClient;
    }

    public List<ConversationSummary> listConversations(String username) {
        AppUser user = requireUser(username);
        return chatSessionRepository.findByUserIdOrderByUpdatedAtDesc(user.getId()).stream()
                .map(session -> new ConversationSummary(session.getId(), session.getTitle(), session.getUpdatedAt(),
                        session.getMessages() == null ? 0 : session.getMessages().size()))
                .toList();
    }

    public ConversationDetail getConversation(String username, String sessionId) {
        ChatSession session = requireSession(username, sessionId);
        return new ConversationDetail(session.getId(), session.getTitle(), session.getUpdatedAt(),
                toMessageDtos(session.getMessages()));
    }

    public ChatResponse chat(String username, ChatRequest request) {
        AppUser user = requireUser(username);
        Instant now = Instant.now();
        ChatSession session = resolveSession(user, request.sessionId(), request.message());

        if (session.getMessages() == null) {
            session.setMessages(new ArrayList<>());
        }

        session.getMessages().add(ChatMessage.user(request.message().trim()));
        session.setUpdatedAt(now);

        String assistantMessage = ollamaClient.generateReply(buildContext(session.getMessages()));
        session.getMessages().add(new ChatMessage("assistant", assistantMessage, Instant.now()));
        session.setUpdatedAt(Instant.now());
        chatSessionRepository.save(session);

        return new ChatResponse(session.getId(), session.getTitle(), assistantMessage, toMessageDtos(session.getMessages()),
                session.getUpdatedAt());
    }

    private ChatSession resolveSession(AppUser user, String sessionId, String userMessage) {
        if (sessionId != null && !sessionId.isBlank()) {
            return requireSession(user.getUsername(), sessionId);
        }

        ChatSession session = new ChatSession();
        session.setUserId(user.getId());
        session.setTitle(createTitle(userMessage));
        session.setCreatedAt(Instant.now());
        session.setUpdatedAt(Instant.now());
        session.setMessages(new ArrayList<>());
        return session;
    }

    private List<ChatMessage> buildContext(List<ChatMessage> messages) {
        List<ChatMessage> contextMessages = new ArrayList<>();
        contextMessages.add(new ChatMessage("system",
                "You are a helpful, concise assistant inside a personal chatbot application. Answer clearly and keep context from the conversation.",
                Instant.now()));

        int start = Math.max(0, messages.size() - MAX_CONTEXT_MESSAGES);
        for (int index = start; index < messages.size(); index++) {
            contextMessages.add(messages.get(index));
        }
        return contextMessages;
    }

    private List<MessageDto> toMessageDtos(List<ChatMessage> messages) {
        if (messages == null) {
            return List.of();
        }
        return messages.stream()
                .map(message -> new MessageDto(message.getRole(), message.getContent(), message.getCreatedAt()))
                .toList();
    }

    private AppUser requireUser(String username) {
        return appUserRepository.findByUsername(username)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found"));
    }

    private ChatSession requireSession(String username, String sessionId) {
        AppUser user = requireUser(username);
        return chatSessionRepository.findByIdAndUserId(sessionId, user.getId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Conversation not found"));
    }

    private String createTitle(String message) {
        String cleaned = message == null ? "" : message.trim();
        if (cleaned.isBlank()) {
            return "New conversation";
        }
        return cleaned.length() <= 40 ? cleaned : cleaned.substring(0, 40).trim() + "...";
    }
}
