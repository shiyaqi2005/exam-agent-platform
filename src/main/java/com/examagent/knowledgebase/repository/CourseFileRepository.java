package com.examagent.knowledgebase.repository;

import com.examagent.knowledgebase.entity.CourseFile;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CourseFileRepository extends JpaRepository<CourseFile, Long> {

    @EntityGraph(attributePaths = {"course", "uploadedByUser"})
    Optional<CourseFile> findById(Long id);

    @EntityGraph(attributePaths = {"course", "uploadedByUser"})
    List<CourseFile> findByCourseIdOrderByCreatedAtDesc(Long courseId);
}
