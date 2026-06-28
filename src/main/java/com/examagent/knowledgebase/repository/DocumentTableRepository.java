package com.examagent.knowledgebase.repository;

import com.examagent.knowledgebase.entity.DocumentTable;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface DocumentTableRepository extends JpaRepository<DocumentTable, Long> {

    List<DocumentTable> findByFileIdOrderBySequenceNoAsc(Long fileId);

    void deleteByFileId(Long fileId);
}
