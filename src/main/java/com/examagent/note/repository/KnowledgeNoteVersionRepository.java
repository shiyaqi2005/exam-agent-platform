package com.examagent.note.repository;

import com.examagent.note.entity.KnowledgeNoteVersion;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

public interface KnowledgeNoteVersionRepository extends JpaRepository<KnowledgeNoteVersion, Long> {

    @EntityGraph(attributePaths = {"note", "note.course", "note.chapter", "note.knowledgePoint"})
    Optional<KnowledgeNoteVersion> findFirstByNoteIdOrderByVersionNoDesc(Long noteId);

    @EntityGraph(attributePaths = {"note", "note.course", "note.chapter", "note.knowledgePoint"})
    List<KnowledgeNoteVersion> findByNoteIdOrderByVersionNoDesc(Long noteId);
}
