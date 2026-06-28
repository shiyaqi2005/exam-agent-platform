package com.examagent.course.repository;

import com.examagent.course.entity.KnowledgePoint;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface KnowledgePointRepository extends JpaRepository<KnowledgePoint, Long> {

    List<KnowledgePoint> findByCourseIdOrderBySortOrderAscIdAsc(Long courseId);

    Optional<KnowledgePoint> findByIdAndCourseId(Long id, Long courseId);
}
