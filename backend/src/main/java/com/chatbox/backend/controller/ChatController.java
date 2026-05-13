package com.chatbox.backend.controller;

import java.security.Principal;
import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import jakarta.validation.Valid;

import com.chatbox.backend.dto.ChatRequest;
import com.chatbox.backend.dto.ChatResponse;
import com.chatbox.backend.dto.ConversationDetail;
import com.chatbox.backend.dto.ConversationSummary;
import com.chatbox.backend.service.ChatService;

@RestController
@RequestMapping("/api")
public class ChatController {

    private final ChatService chatService;

    public ChatController(ChatService chatService) {
        this.chatService = chatService;
    }

    @GetMapping("/history")
    public List<ConversationSummary> history(Principal principal) {
        return chatService.listConversations(principal.getName());
    }

    @GetMapping("/history/{sessionId}")
    public ConversationDetail conversation(@PathVariable String sessionId, Principal principal) {
        return chatService.getConversation(principal.getName(), sessionId);
    }

    @PostMapping("/chat")
    public ChatResponse chat(@Valid @RequestBody ChatRequest request, Principal principal) {
        return chatService.chat(principal.getName(), request);
    }
}
