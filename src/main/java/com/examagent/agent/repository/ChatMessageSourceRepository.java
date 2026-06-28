package com.examagent.agent.repository;

import com.examagent.agent.entity.ChatMessageSource;
import java.util.List;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ChatMessageSourceRepository extends JpaRepository<ChatMessageSource, Long> {

    @EntityGraph(attributePaths = {"chunk", "chunk.file", "chunk.course", "message"})
    List<ChatMessageSource> findByMessageIdOrderByRankNoAsc(Long messageId);
}
