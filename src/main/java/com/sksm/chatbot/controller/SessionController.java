package com.sksm.chatbot.controller;

import org.springframework.web.bind.annotation.*;
import java.util.UUID;
import java.util.Map;
import java.util.HashMap;

@RestController
@RequestMapping("/session")
public class SessionController {

    @PostMapping("/start")
    public Map<String, String> startSession() {
        String sessionId = UUID.randomUUID().toString();
        Map<String, String> response = new HashMap<>();
        response.put("sessionId", sessionId);
        return response;
    }

    @PostMapping("/reset/{sessionId}")
    public Map<String, String> resetSession(@PathVariable String sessionId) {
        // Later we'll connect this to ChatService to clear memory
        Map<String, String> response = new HashMap<>();
        response.put("status", "Session " + sessionId + " reset successfully");
        return response;
    }

}
