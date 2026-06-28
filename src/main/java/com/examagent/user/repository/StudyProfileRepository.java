package com.examagent.user.repository;

import com.examagent.user.entity.StudyProfile;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

public interface StudyProfileRepository extends JpaRepository<StudyProfile, Long> {

    @EntityGraph(attributePaths = {"course", "course.ownerUser"})
    List<StudyProfile> findByUserIdOrderByCreatedAtDesc(Long userId);

    Optional<StudyProfile> findByUserIdAndCourseId(Long userId, Long courseId);
}
