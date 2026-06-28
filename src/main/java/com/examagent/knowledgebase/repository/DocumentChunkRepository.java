package com.examagent.knowledgebase.repository;

import com.examagent.knowledgebase.entity.DocumentChunk;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

public interface DocumentChunkRepository extends JpaRepository<DocumentChunk, Long> {

    @EntityGraph(attributePaths = {"file", "course", "user"})
    Optional<DocumentChunk> findByChunkId(String chunkId);

    @EntityGraph(attributePaths = {"file", "course", "user"})
    List<DocumentChunk> findByFileIdOrderBySequenceNoAsc(Long fileId);

    @EntityGraph(attributePaths = {"file", "course", "user"})
    List<DocumentChunk> findByCourseIdOrderBySequenceNoAsc(Long courseId);

    @EntityGraph(attributePaths = {"file", "course", "user"})
    List<DocumentChunk> findByChunkIdIn(List<String> chunkIds);

    void deleteByFileId(Long fileId);
}
