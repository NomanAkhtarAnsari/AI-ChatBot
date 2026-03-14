package com.example.AI_ChatBot.Dtos;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class ChatRequest {
    private String message;
    private String userId;
}
