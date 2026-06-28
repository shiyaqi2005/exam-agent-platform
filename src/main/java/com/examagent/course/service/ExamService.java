package com.examagent.course.service;

import com.examagent.common.exception.ResourceNotFoundException;
import com.examagent.course.dto.UpsertExamRequest;
import com.examagent.course.entity.Course;
import com.examagent.course.entity.Exam;
import com.examagent.course.repository.ExamRepository;
import com.examagent.course.vo.ExamResponse;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

@Service
public class ExamService {

    private final ExamRepository examRepository;
    private final CourseAuthorizationService courseAuthorizationService;

    public ExamService(ExamRepository examRepository,
                       CourseAuthorizationService courseAuthorizationService) {
        this.examRepository = examRepository;
        this.courseAuthorizationService = courseAuthorizationService;
    }

    @Transactional
    public ExamResponse upsertExam(Long userId, Long courseId, UpsertExamRequest request) {
        Course course = courseAuthorizationService.requireOwnerCourse(userId, courseId);
        Exam exam = examRepository.findByCourseId(courseId).orElseGet(Exam::new);
        exam.setCourse(course);
        exam.setTitle(request.title().trim());
        exam.setExamDate(request.examDate());
        exam.setScopeDescription(request.scopeDescription().trim());
        exam.setKeyChapters(normalizeNullableText(request.keyChapters()));
        exam.setQuestionTypeRequirements(normalizeNullableText(request.questionTypeRequirements()));
        exam.setNotes(normalizeNullableText(request.notes()));
        exam.setStatus(request.status());
        examRepository.save(exam);
        return toResponse(exam);
    }

    public ExamResponse getExam(Long userId, Long courseId) {
        courseAuthorizationService.requireMemberCourse(userId, courseId);
        Exam exam = examRepository.findByCourseId(courseId)
                .orElseThrow(() -> new ResourceNotFoundException("course", "Exam not found for course: " + courseId));
        return toResponse(exam);
    }

    private ExamResponse toResponse(Exam exam) {
        return new ExamResponse(
                exam.getId(),
                exam.getCourse().getId(),
                exam.getTitle(),
                exam.getExamDate(),
                exam.getScopeDescription(),
                exam.getKeyChapters(),
                exam.getQuestionTypeRequirements(),
                exam.getNotes(),
                exam.getStatus(),
                exam.getCreatedAt(),
                exam.getUpdatedAt()
        );
    }

    private String normalizeNullableText(String value) {
        return StringUtils.hasText(value) ? value.trim() : null;
    }
}
