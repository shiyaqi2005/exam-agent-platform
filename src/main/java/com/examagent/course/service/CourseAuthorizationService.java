package com.examagent.course.service;

import com.examagent.common.exception.ForbiddenException;
import com.examagent.common.exception.ResourceNotFoundException;
import com.examagent.course.entity.Course;
import com.examagent.course.repository.CourseRepository;
import com.examagent.user.entity.UserCourse;
import com.examagent.user.entity.UserCourseRole;
import com.examagent.user.entity.UserCourseStatus;
import com.examagent.user.repository.UserCourseRepository;
import org.springframework.stereotype.Service;

@Service
public class CourseAuthorizationService {

    private final CourseRepository courseRepository;
    private final UserCourseRepository userCourseRepository;

    public CourseAuthorizationService(CourseRepository courseRepository,
                                      UserCourseRepository userCourseRepository) {
        this.courseRepository = courseRepository;
        this.userCourseRepository = userCourseRepository;
    }

    public Course requireMemberCourse(Long userId, Long courseId) {
        Course course = courseRepository.findById(courseId)
                .orElseThrow(() -> new ResourceNotFoundException("course", "Course not found: " + courseId));
        UserCourse membership = userCourseRepository.findByUserIdAndCourseId(userId, courseId)
                .orElseThrow(() -> new ForbiddenException("course", "User is not bound to course: " + courseId));
        if (membership.getStatus() != UserCourseStatus.ACTIVE) {
            throw new ForbiddenException("course", "User course membership is not active: " + courseId);
        }
        return course;
    }

    public Course requireOwnerCourse(Long userId, Long courseId) {
        Course course = requireMemberCourse(userId, courseId);
        UserCourse membership = userCourseRepository.findByUserIdAndCourseId(userId, courseId)
                .orElseThrow(() -> new ForbiddenException("course", "User is not bound to course: " + courseId));
        if (membership.getRole() != UserCourseRole.OWNER) {
            throw new ForbiddenException("course", "Only course owner can modify course: " + courseId);
        }
        return course;
    }

    public UserCourse requireActiveMembership(Long userId, Long courseId) {
        UserCourse membership = userCourseRepository.findByUserIdAndCourseId(userId, courseId)
                .orElseThrow(() -> new ForbiddenException("course", "User is not bound to course: " + courseId));
        if (membership.getStatus() != UserCourseStatus.ACTIVE) {
            throw new ForbiddenException("course", "User course membership is not active: " + courseId);
        }
        return membership;
    }
}
