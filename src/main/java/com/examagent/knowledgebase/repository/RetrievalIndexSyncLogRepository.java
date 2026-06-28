package com.examagent.knowledgebase.repository;

import com.examagent.knowledgebase.entity.RetrievalIndexSyncLog;
import java.util.Optional;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RetrievalIndexSyncLogRepository extends JpaRepository<RetrievalIndexSyncLog, Long> {

    @EntityGraph(attributePaths = {"file", "file.course"})
    Optional<RetrievalIndexSyncLog> findTopByFileIdOrderByCreatedAtDesc(Long fileId);
}
