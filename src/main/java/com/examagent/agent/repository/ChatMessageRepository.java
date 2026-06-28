package com.examagent.agent.repository;

import com.examagent.agent.entity.ChatMessage;
import java.util.List;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ChatMessageRepository extends JpaRepository<ChatMessage, Long> {

    @EntityGraph(attributePaths = {"session"})
    List<ChatMessage> findBySessionIdOrderByCreatedAtAsc(Long sessionId);

    @EntityGraph(attributePaths = {"session"})
    List<ChatMessage> findTop12BySessionIdOrderByCreatedAtDesc(Long sessionId);
}
