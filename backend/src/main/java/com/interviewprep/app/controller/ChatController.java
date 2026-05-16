package com.interviewprep.app.controller;

import com.interviewprep.app.dto.AppDtos.ChatRequest;
import com.interviewprep.app.dto.AppDtos.ChatResponse;
import com.interviewprep.app.service.ChatbotService;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/chat")
public class ChatController {
    private final ChatbotService chatbotService;

    public ChatController(ChatbotService chatbotService) {
        this.chatbotService = chatbotService;
    }

    @PostMapping
    public ChatResponse chat(@RequestBody ChatRequest request) {
        return new ChatResponse(chatbotService.reply(request.message()));
    }
}
