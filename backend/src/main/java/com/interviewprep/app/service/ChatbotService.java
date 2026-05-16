package com.interviewprep.app.service;

import com.interviewprep.app.ai.AiClient;
import org.springframework.stereotype.Service;

@Service
public class ChatbotService {
    private final AiClient aiClient;

    public ChatbotService(AiClient aiClient) {
        this.aiClient = aiClient;
    }

    public String reply(String message) {
        return aiClient.chat(message);
    }
}
