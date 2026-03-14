package com.example.AI_ChatBot.service;

import com.example.AI_ChatBot.Dtos.ChatMessage;
import com.example.AI_ChatBot.Dtos.ChatRequest;
import com.example.AI_ChatBot.repository.ChatMessageRepository;
import dev.langchain4j.model.ollama.OllamaChatModel;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;

@Service
@Slf4j
public class AiService {
    private final OllamaChatModel model;
    private final ChatMessageRepository chatMessageRepository;

    @Autowired
    public AiService(ChatMessageRepository chatMessageRepository) {
        this.chatMessageRepository = chatMessageRepository;
        this.model = OllamaChatModel.builder()
                .baseUrl("http://localhost:11434")
                .modelName("deepseek-coder:1.3b")
                .build();
    }

    public String askAi(String question) {
        String result = model.generate(question);
        log.info(result);
        return result;
    }

    public String chatAi(ChatRequest request) {

        String userId = request.getUserId();

        // 1️⃣ Fetch summary
        ChatMessage summaryMessage =
                chatMessageRepository.findSummaryByUserId(userId);

        // 2️⃣ Fetch recent conversation
        List<ChatMessage> recentMessages =
                chatMessageRepository
                        .findTop8ByUserIdAndRoleNotAndActiveTrueOrderByTimestampDesc(userId, "SUMMARY");

        Collections.reverse(recentMessages);

        StringBuilder recentConversation = new StringBuilder();

        for (ChatMessage chat : recentMessages) {
            recentConversation.append(chat.getRole())
                    .append(": ")
                    .append(chat.getMessage())
                    .append("\n");
        }

        // 3️⃣ Check if summarization needed
        long totalMessages =
                chatMessageRepository.countByUserIdAndRoleNot(userId, "SUMMARY");

        if (totalMessages > 12) {

            List<ChatMessage> oldMessages =
                    chatMessageRepository.findOldMessagesForSummary(userId);

            StringBuilder oldConversation = new StringBuilder();

            for (ChatMessage chat : oldMessages) {
                oldConversation.append(chat.getRole())
                        .append(": ")
                        .append(chat.getMessage())
                        .append("\n");
            }

            String summaryPrompt = """
            Summarize the following conversation so future questions remain understandable.

            Focus on:
            - main topics
            - important technical explanations
            - key programming concepts discussed

            Keep the summary under 120 words.

            Conversation:
            """ + oldConversation;

            String summaryResult = model.generate(summaryPrompt);

            log.info("Generated summary: {}", summaryResult);

            // Update or insert summary
            if (summaryMessage != null) {
                summaryMessage.setMessage(summaryResult);
                chatMessageRepository.save(summaryMessage);
            } else {
                saveChatMessage(userId, summaryResult, "SUMMARY");
            }

            // Delete old messages
            LocalDateTime cutoff = LocalDateTime.now().minusMinutes(5);
            chatMessageRepository.deleteOldMessages(userId, cutoff);

            log.info("Old messages summarized and deleted");
        }

        // 4️⃣ Build final prompt
        StringBuilder prompt = new StringBuilder();

        prompt.append("""
        You are a helpful Java expert.
        Answer the user's latest question clearly and technically.
        Do not generate USER or ASSISTANT labels in your response.
        """);

        if (summaryMessage != null) {
            prompt.append("\nConversation summary:\n")
                    .append(summaryMessage.getMessage())
                    .append("\n\n")
                    .append("Recent conversation:\n");
        }

        prompt.append(recentConversation);

        prompt.append("USER: ")
                .append(request.getMessage())
                .append("\nASSISTANT:");

        log.info("Final prompt: {}", prompt);

        // 5️⃣ Call model
        String result = model.generate(prompt.toString());

        result = result.replaceFirst("(?i)ASSISTANT:", "").trim();

        // 6️⃣ Save conversation
        saveChatMessage(userId, request.getMessage(), "USER");
        saveChatMessage(userId, result, "ASSISTANT");

        log.info("Model result: {}", result);

        return result;
    }

    public void saveChatMessage(String userId, String message, String role) {
        ChatMessage chatMessage = ChatMessage.builder()
                .userId(userId)
                .message(message)
                .role(role)
                .active(true)
                .build();
        chatMessageRepository.save(chatMessage);
    }
}
