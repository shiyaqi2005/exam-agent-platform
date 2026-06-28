package com.examagent.course.repository;

import com.examagent.course.entity.KnowledgePointEdge;
import java.util.List;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

public interface KnowledgePointEdgeRepository extends JpaRepository<KnowledgePointEdge, Long> {

    @EntityGraph(attributePaths = {"course", "sourceKnowledgePoint", "targetKnowledgePoint"})
    List<KnowledgePointEdge> findByCourseIdOrderByIdAsc(Long courseId);
}
