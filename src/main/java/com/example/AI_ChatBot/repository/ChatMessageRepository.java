package com.example.AI_ChatBot.repository;

import com.example.AI_ChatBot.Dtos.ChatMessage;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface ChatMessageRepository extends JpaRepository<ChatMessage, Long> {

    @Query("""
    SELECT c FROM ChatMessage c
    WHERE c.userId = :userId
    AND c.role = 'SUMMARY'
    AND c.active = true
    """)
    ChatMessage findSummaryByUserId(String userId);

    List<ChatMessage> findTop8ByUserIdAndRoleNotAndActiveTrueOrderByTimestampDesc(
            String userId,
            String role
    );

    long countByUserIdAndRoleNot(String userId, String role);

    @Query("""
    SELECT c FROM ChatMessage c
    WHERE c.userId = :userId
    AND c.role != 'SUMMARY'
    AND c.active = true
    ORDER BY c.timestamp ASC
    """)
    List<ChatMessage> findOldMessagesForSummary(String userId);

    @Modifying
    @Transactional
    @Query("""
    DELETE FROM ChatMessage c
    WHERE c.userId = :userId
    AND c.role != 'SUMMARY'
    AND c.timestamp < :cutoff
    """)
    void deleteOldMessages(String userId, LocalDateTime cutoff);
}
