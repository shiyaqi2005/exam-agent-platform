package com.examagent.graph.repository;

import com.examagent.graph.entity.KnowledgeGraphVersion;
import java.util.Optional;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

public interface KnowledgeGraphVersionRepository extends JpaRepository<KnowledgeGraphVersion, Long> {

    @EntityGraph(attributePaths = {"course", "chapter"})
    Optional<KnowledgeGraphVersion> findFirstByCourseIdAndChapterIdOrderByVersionNoDesc(Long courseId, Long chapterId);

    @EntityGraph(attributePaths = {"course", "chapter"})
    Optional<KnowledgeGraphVersion> findFirstByCourseIdAndChapterIdIsNullOrderByVersionNoDesc(Long courseId);

    long countByCourseIdAndChapterId(Long courseId, Long chapterId);

    long countByCourseIdAndChapterIdIsNull(Long courseId);
}
