package com.examagent.agent.repository;

import com.examagent.agent.entity.ChatSession;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ChatSessionRepository extends JpaRepository<ChatSession, Long> {

    @EntityGraph(attributePaths = {"course", "user"})
    List<ChatSession> findByUserIdOrderByUpdatedAtDesc(Long userId);

    @EntityGraph(attributePaths = {"course", "user"})
    Optional<ChatSession> findByIdAndUserId(Long id, Long userId);
}
