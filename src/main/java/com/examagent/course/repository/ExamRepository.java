package com.examagent.course.repository;

import com.examagent.course.entity.Exam;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ExamRepository extends JpaRepository<Exam, Long> {

    Optional<Exam> findByCourseId(Long courseId);
}
