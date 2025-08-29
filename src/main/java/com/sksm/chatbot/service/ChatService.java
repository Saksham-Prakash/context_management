package com.sksm.chatbot.service;

import com.google.genai.Client;
import com.google.genai.types.GenerateContentResponse;
import com.sksm.chatbot.memory.ConversationMemory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import lombok.extern.slf4j.Slf4j;

import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Service
@Slf4j
public class ChatService {
    private final Client client;
    private final Map<String, ConversationMemory> memoryMap = new ConcurrentHashMap<>();
    private static final long SESSION_TIMEOUT_MS = 30 * 60 * 1000; // 30 min
    private static final String GENERAL_PROMPT = """
        You are a general assistant.
        Answer as if you are known to the user.
        """;
    public ChatService(@Value("${GEMINI_API_KEY}") String apiKey) {
        this.client = Client.builder().apiKey(apiKey).build();
    }

    private ConversationMemory getMemory(String sessionId) {
        return memoryMap.computeIfAbsent(sessionId, id -> new ConversationMemory(5));
    }
    public String generalChat(String sessionId, String userPrompt) {
        log.info("💬 [General Chat] Session: {} | User asked: {}", sessionId, userPrompt);
        ConversationMemory memory = getMemory(sessionId);
        memory.addMessage("User", userPrompt);
        String finalPrompt = GENERAL_PROMPT + "\n\n" +
                memory.buildContext() +
                "\nAssistant:";
        log.debug("📝 [General Chat] Sending prompt to AI for session {}:\n{}", sessionId, finalPrompt);
        GenerateContentResponse response = client.models.generateContent(
                "gemini-2.0-flash",
                finalPrompt,
                null
        );
        String answer = response.text();
        log.info("🤖 [General Chat] AI Response for session {}: {}", sessionId, answer);
        memory.addMessage("Assistant", answer);
        if (memory.getMessages().size() >= 5) {
            log.info("⚡ [Summarization Triggered] Session {} reached 5 messages. Summarizing last 5...", sessionId);
            summarizeConversation(memory);
        }

        return answer;
    }

    private void summarizeConversation(ConversationMemory memory) {
        List<String> recentMessages = memory.getLastMessages(5);

        String context = String.join("\n", recentMessages);
        log.debug("📄 [Summarization Input]:\n{}", context);

        GenerateContentResponse summaryResponse = client.models.generateContent(
                "gemini-2.0-flash",
                "Summarize these 5 chat exchanges briefly:\n\n" + context,
                null
        );

        String summary = summaryResponse.text();
        log.info("📝 [Summarization Completed] 5-message summary generated: {}", summary);

        memory.addSummary(summary);
    }


    public void resetSession(String sessionId) {
        log.info("♻️ [Session Reset] Clearing session {}", sessionId);
        memoryMap.remove(sessionId);
    }

    // 🧹 Cleanup task runs every 5 minutes
    @Scheduled(fixedRate = 5 * 60 * 1000)
    public void cleanupExpiredSessions() {
        long now = System.currentTimeMillis();
        int before = memoryMap.size();
        memoryMap.entrySet().removeIf(entry ->
                now - entry.getValue().getLastAccessed() > SESSION_TIMEOUT_MS
        );
        int after = memoryMap.size();
        if (before != after) {
            log.info("🧹 [Cleanup] Removed {} expired sessions. Active sessions now: {}", (before - after), after);
        }
    }
}
