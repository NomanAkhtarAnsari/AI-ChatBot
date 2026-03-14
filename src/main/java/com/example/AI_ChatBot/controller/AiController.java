package com.example.AI_ChatBot.controller;

import com.example.AI_ChatBot.Dtos.ChatRequest;
import com.example.AI_ChatBot.Dtos.ChatResponse;
import com.example.AI_ChatBot.service.AiService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/ai")
@CrossOrigin(origins = "*")
public class AiController {

    private final AiService aiService;

    @Autowired
    public AiController(AiService aiService) {
        this.aiService = aiService;
    }

    @GetMapping("/ask")
    public String ask(@RequestParam String message) {
        return aiService.askAi(message);
    }

    @PostMapping("/chat")
    public ChatResponse chat(@RequestBody ChatRequest request) {
        return ChatResponse.builder()
                .response(aiService.chatAi(request))
                .build();
    }
}
