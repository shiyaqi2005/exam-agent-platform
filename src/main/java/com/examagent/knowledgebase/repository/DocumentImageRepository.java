package com.examagent.knowledgebase.repository;

import com.examagent.knowledgebase.entity.DocumentImage;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface DocumentImageRepository extends JpaRepository<DocumentImage, Long> {

    List<DocumentImage> findByFileIdOrderBySequenceNoAsc(Long fileId);

    void deleteByFileId(Long fileId);
}
