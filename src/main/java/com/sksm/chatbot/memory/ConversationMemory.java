package com.sksm.chatbot.memory;

import java.util.LinkedList;
import java.util.List;

public class ConversationMemory {
    private final int windowSize;
    private final List<String> messages = new LinkedList<>();
    private String summary = "";
    private long lastAccessed; // track activity

    public ConversationMemory(int windowSize) {
        this.windowSize = windowSize;
        touch();
    }

    public void addMessage(String role, String content) {
        messages.add(role + ": " + content);
        if (messages.size() > windowSize) {
            messages.remove(0); // sliding window
        }
        touch();
    }

    public List<String> getMessages() {
        return messages;
    }

    public String getSummary() {
        return summary;
    }

    public void setSummary(String summary) {
        this.summary = summary;
        messages.clear();
        touch();
    }

    public String buildContext() {
        StringBuilder sb = new StringBuilder();
        if (!summary.isEmpty()) {
            sb.append("Conversation so far (summary):\n").append(summary).append("\n\n");
        }
        sb.append("Recent messages:\n");
        for (String msg : messages) {
            sb.append(msg).append("\n");
        }
        return sb.toString();
    }
    public void addSummary(String newSummary) {
        if (this.summary.isEmpty()) {
            this.summary = newSummary;
        } else {
            this.summary += "\n" + newSummary; // chain summaries
        }
        messages.clear(); // clear old raw msgs
        touch();
    }

    public List<String> getLastMessages(int n) {
        int start = Math.max(0, messages.size() - n);
        return messages.subList(start, messages.size());
    }



    public long getLastAccessed() {
        return lastAccessed;
    }

    private void touch() {
        this.lastAccessed = System.currentTimeMillis();
    }
}
