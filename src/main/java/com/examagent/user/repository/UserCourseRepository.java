package com.examagent.user.repository;

import com.examagent.user.entity.UserCourse;
import com.examagent.user.entity.UserCourseStatus;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UserCourseRepository extends JpaRepository<UserCourse, Long> {

    Optional<UserCourse> findByUserIdAndCourseId(Long userId, Long courseId);

    boolean existsByUserIdAndCourseIdAndStatus(Long userId, Long courseId, UserCourseStatus status);
}
