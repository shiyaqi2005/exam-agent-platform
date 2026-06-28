package com.examagent.course.repository;

import com.examagent.course.entity.Chapter;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ChapterRepository extends JpaRepository<Chapter, Long> {

    List<Chapter> findByCourseIdOrderBySortOrderAscIdAsc(Long courseId);

    Optional<Chapter> findByIdAndCourseId(Long id, Long courseId);
}
