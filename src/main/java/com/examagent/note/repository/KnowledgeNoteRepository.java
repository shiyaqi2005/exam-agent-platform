package com.examagent.note.repository;

import com.examagent.note.entity.KnowledgeNote;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

public interface KnowledgeNoteRepository extends JpaRepository<KnowledgeNote, Long> {

    @EntityGraph(attributePaths = {"course", "chapter", "knowledgePoint"})
    List<KnowledgeNote> findByCourseIdOrderByUpdatedAtDesc(Long courseId);

    @EntityGraph(attributePaths = {"course", "chapter", "knowledgePoint"})
    Optional<KnowledgeNote> findById(Long id);
}
