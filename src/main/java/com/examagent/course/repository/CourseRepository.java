package com.examagent.course.repository;

import com.examagent.course.entity.Course;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface CourseRepository extends JpaRepository<Course, Long> {

    boolean existsByCourseCode(String courseCode);

    @EntityGraph(attributePaths = "ownerUser")
    Optional<Course> findById(Long id);

    @Query("""
            select c
            from UserCourse uc
            join uc.course c
            join fetch c.ownerUser
            where uc.user.id = :userId and uc.status = com.examagent.user.entity.UserCourseStatus.ACTIVE
            order by c.createdAt desc
            """)
    List<Course> findAllAccessibleCoursesByUserId(@Param("userId") Long userId);
}
