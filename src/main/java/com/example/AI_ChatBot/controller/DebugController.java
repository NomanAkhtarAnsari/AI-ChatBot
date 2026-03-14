package com.example.AI_ChatBot.controller;

import com.example.AI_ChatBot.Dtos.ChatMessage;
import com.example.AI_ChatBot.repository.ChatMessageRepository;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/debug")
@CrossOrigin(origins = "*")
public class DebugController {

    private final ChatMessageRepository repository;

    public DebugController(ChatMessageRepository repository) {
        this.repository = repository;
    }

    @GetMapping("/messages")
    public List<ChatMessage> getMessages() {
        return repository.findAll();
    }
}
