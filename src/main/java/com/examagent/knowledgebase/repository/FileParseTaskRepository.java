package com.examagent.knowledgebase.repository;

import com.examagent.knowledgebase.entity.FileParseTask;
import java.util.Optional;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

public interface FileParseTaskRepository extends JpaRepository<FileParseTask, Long> {

    @EntityGraph(attributePaths = {"file", "file.course", "file.uploadedByUser"})
    Optional<FileParseTask> findById(Long id);

    Optional<FileParseTask> findTopByFileIdOrderByCreatedAtDesc(Long fileId);
}
