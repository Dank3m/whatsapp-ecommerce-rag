package com.ecommerce.whatsapp.repository;

import com.ecommerce.whatsapp.model.Conversation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface ConversationRepository extends JpaRepository<Conversation, Long> {

    // Find conversations by phone number
    List<Conversation> findByPhoneNumberOrderByCreatedAtDesc(String phoneNumber);

    // Find recent conversations by phone number
    List<Conversation> findTop10ByPhoneNumberOrderByCreatedAtDesc(String phoneNumber);

    // Find conversations by session ID
    List<Conversation> findBySessionIdOrderByCreatedAtAsc(String sessionId);

    // Find conversations within a time range
    List<Conversation> findByCreatedAtBetween(LocalDateTime start, LocalDateTime end);

    // Count conversations by phone number
    Long countByPhoneNumber(String phoneNumber);
}
