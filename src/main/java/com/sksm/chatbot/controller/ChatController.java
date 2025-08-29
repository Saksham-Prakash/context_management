package com.sksm.chatbot.controller;

import com.sksm.chatbot.service.ChatService;
import com.sksm.chatbot.dto.ChatRequest;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/chat")
public class ChatController {

    private final ChatService chatService;

    public ChatController(ChatService chatService) {
        this.chatService = chatService;
    }

    @PostMapping("/general")
    public String generalChat(@RequestBody ChatRequest request) {
        return chatService.generalChat(request.getSessionId(), request.getPrompt());
    }
}
