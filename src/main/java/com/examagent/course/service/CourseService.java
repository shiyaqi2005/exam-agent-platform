package com.examagent.course.service;

import com.examagent.common.exception.ConflictException;
import com.examagent.common.exception.ResourceNotFoundException;
import com.examagent.course.dto.CreateCourseRequest;
import com.examagent.course.dto.UpdateCourseRequest;
import com.examagent.course.entity.Course;
import com.examagent.course.entity.CourseStatus;
import com.examagent.course.repository.CourseRepository;
import com.examagent.course.vo.CourseResponse;
import com.examagent.user.entity.StudyProfile;
import com.examagent.user.entity.StudyProfileStage;
import com.examagent.user.entity.StudyProfileStatus;
import com.examagent.user.entity.UserAccount;
import com.examagent.user.entity.UserCourse;
import com.examagent.user.entity.UserCourseRole;
import com.examagent.user.entity.UserCourseStatus;
import com.examagent.user.repository.StudyProfileRepository;
import com.examagent.user.repository.UserAccountRepository;
import com.examagent.user.repository.UserCourseRepository;
import java.math.BigDecimal;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

@Service
public class CourseService {

    private final CourseRepository courseRepository;
    private final UserAccountRepository userAccountRepository;
    private final UserCourseRepository userCourseRepository;
    private final StudyProfileRepository studyProfileRepository;
    private final CourseAuthorizationService courseAuthorizationService;

    public CourseService(CourseRepository courseRepository,
                         UserAccountRepository userAccountRepository,
                         UserCourseRepository userCourseRepository,
                         StudyProfileRepository studyProfileRepository,
                         CourseAuthorizationService courseAuthorizationService) {
        this.courseRepository = courseRepository;
        this.userAccountRepository = userAccountRepository;
        this.userCourseRepository = userCourseRepository;
        this.studyProfileRepository = studyProfileRepository;
        this.courseAuthorizationService = courseAuthorizationService;
    }

    @Transactional
    public CourseResponse createCourse(Long userId, CreateCourseRequest request) {
        UserAccount owner = userAccountRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("user", "User not found: " + userId));

        String normalizedCourseCode = normalizeCourseCode(request.courseCode());
        if (StringUtils.hasText(normalizedCourseCode) && courseRepository.existsByCourseCode(normalizedCourseCode)) {
            throw new ConflictException("course", "Course code already exists: " + normalizedCourseCode);
        }

        Course course = new Course();
        course.setCourseCode(normalizedCourseCode);
        course.setTitle(request.title().trim());
        course.setDescription(normalizeText(request.description()));
        course.setStatus(CourseStatus.ACTIVE);
        course.setOwnerUser(owner);
        courseRepository.save(course);

        bindUserToCourse(owner, course, UserCourseRole.OWNER);
        initializeStudyProfile(owner, course);
        return toCourseResponse(course, UserCourseRole.OWNER.name());
    }

    public List<CourseResponse> listCourses(Long userId) {
        return courseRepository.findAllAccessibleCoursesByUserId(userId)
                .stream()
                .map(course -> {
                    UserCourse membership = courseAuthorizationService.requireActiveMembership(userId, course.getId());
                    return toCourseResponse(course, membership.getRole().name());
                })
                .toList();
    }

    public CourseResponse getCourse(Long userId, Long courseId) {
        Course course = courseAuthorizationService.requireMemberCourse(userId, courseId);
        UserCourse membership = courseAuthorizationService.requireActiveMembership(userId, courseId);
        return toCourseResponse(course, membership.getRole().name());
    }

    @Transactional
    public CourseResponse updateCourse(Long userId, Long courseId, UpdateCourseRequest request) {
        Course course = courseAuthorizationService.requireOwnerCourse(userId, courseId);
        String normalizedCourseCode = normalizeCourseCode(request.courseCode());
        if (StringUtils.hasText(normalizedCourseCode)
                && !normalizedCourseCode.equals(course.getCourseCode())
                && courseRepository.existsByCourseCode(normalizedCourseCode)) {
            throw new ConflictException("course", "Course code already exists: " + normalizedCourseCode);
        }

        course.setCourseCode(normalizedCourseCode);
        course.setTitle(request.title().trim());
        course.setDescription(normalizeText(request.description()));
        course.setStatus(request.status());
        courseRepository.save(course);
        return toCourseResponse(course, UserCourseRole.OWNER.name());
    }

    @Transactional
    public CourseResponse joinCourse(Long userId, Long courseId) {
        UserAccount user = userAccountRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("user", "User not found: " + userId));
        Course course = courseRepository.findById(courseId)
                .orElseThrow(() -> new ResourceNotFoundException("course", "Course not found: " + courseId));

        if (userCourseRepository.existsByUserIdAndCourseIdAndStatus(userId, courseId, UserCourseStatus.ACTIVE)) {
            throw new ConflictException("course", "User has already joined course: " + courseId);
        }

        bindUserToCourse(user, course, UserCourseRole.STUDENT);
        initializeStudyProfile(user, course);
        return toCourseResponse(course, UserCourseRole.STUDENT.name());
    }

    private void bindUserToCourse(UserAccount user, Course course, UserCourseRole role) {
        UserCourse membership = userCourseRepository.findByUserIdAndCourseId(user.getId(), course.getId())
                .orElseGet(UserCourse::new);
        membership.setUser(user);
        membership.setCourse(course);
        membership.setRole(role);
        membership.setStatus(UserCourseStatus.ACTIVE);
        userCourseRepository.save(membership);
    }

    private void initializeStudyProfile(UserAccount user, Course course) {
        StudyProfile studyProfile = studyProfileRepository.findByUserIdAndCourseId(user.getId(), course.getId())
                .orElseGet(StudyProfile::new);
        studyProfile.setUser(user);
        studyProfile.setCourse(course);
        studyProfile.setCurrentStage(StudyProfileStage.NOT_STARTED);
        studyProfile.setStatus(StudyProfileStatus.ACTIVE);
        studyProfile.setOverallProgress(BigDecimal.ZERO.setScale(2));
        studyProfileRepository.save(studyProfile);
    }

    private CourseResponse toCourseResponse(Course course, String membershipRole) {
        return new CourseResponse(
                course.getId(),
                course.getCourseCode(),
                course.getTitle(),
                course.getDescription(),
                course.getStatus(),
                course.getOwnerUser().getId(),
                course.getOwnerUser().getDisplayName(),
                membershipRole,
                course.getCreatedAt(),
                course.getUpdatedAt()
        );
    }

    private String normalizeCourseCode(String courseCode) {
        if (!StringUtils.hasText(courseCode)) {
            return null;
        }
        return courseCode.trim().toUpperCase();
    }

    private String normalizeText(String text) {
        return StringUtils.hasText(text) ? text.trim() : null;
    }
}
