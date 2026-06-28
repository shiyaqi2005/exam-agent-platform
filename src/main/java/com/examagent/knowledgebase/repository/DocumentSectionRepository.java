package com.examagent.knowledgebase.repository;

import com.examagent.knowledgebase.entity.DocumentSection;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface DocumentSectionRepository extends JpaRepository<DocumentSection, Long> {

    List<DocumentSection> findByFileIdOrderBySequenceNoAsc(Long fileId);

    void deleteByFileId(Long fileId);
}
