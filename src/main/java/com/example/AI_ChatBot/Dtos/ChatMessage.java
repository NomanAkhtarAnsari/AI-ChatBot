package com.example.AI_ChatBot.Dtos;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Data
public class ChatMessage {

    @Id
    @GeneratedValue
    private Long id;

    @Column(length = 5000)
    private String message;

    private String userId;
    private String role;
    private boolean active;
    private LocalDateTime timestamp;

    @PrePersist
    public void prePersist() {
        this.timestamp = LocalDateTime.now();
        this.active = true;
    }
}
