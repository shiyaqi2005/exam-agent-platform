package com.examagent.course.service;

import com.examagent.common.exception.ConflictException;
import com.examagent.common.exception.ResourceNotFoundException;
import com.examagent.course.dto.CreateChapterRequest;
import com.examagent.course.dto.UpdateChapterRequest;
import com.examagent.course.entity.Chapter;
import com.examagent.course.entity.ChapterStatus;
import com.examagent.course.entity.Course;
import com.examagent.course.repository.ChapterRepository;
import com.examagent.course.vo.ChapterResponse;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

@Service
public class ChapterService {

    private final ChapterRepository chapterRepository;
    private final CourseAuthorizationService courseAuthorizationService;

    public ChapterService(ChapterRepository chapterRepository,
                          CourseAuthorizationService courseAuthorizationService) {
        this.chapterRepository = chapterRepository;
        this.courseAuthorizationService = courseAuthorizationService;
    }

    @Transactional
    public ChapterResponse createChapter(Long userId, Long courseId, CreateChapterRequest request) {
        Course course = courseAuthorizationService.requireOwnerCourse(userId, courseId);
        Chapter parentChapter = null;
        if (request.parentChapterId() != null) {
            parentChapter = chapterRepository.findByIdAndCourseId(request.parentChapterId(), courseId)
                    .orElseThrow(() -> new ResourceNotFoundException(
                            "course",
                            "Parent chapter not found in course: " + request.parentChapterId()
                    ));
        }

        Chapter chapter = new Chapter();
        chapter.setCourse(course);
        chapter.setParentChapter(parentChapter);
        chapter.setTitle(request.title().trim());
        chapter.setDescription(StringUtils.hasText(request.description()) ? request.description().trim() : null);
        chapter.setSortOrder(request.sortOrder() != null ? request.sortOrder() : 0);
        chapter.setStatus(ChapterStatus.ACTIVE);
        chapterRepository.save(chapter);
        return toResponse(chapter);
    }

    public List<ChapterResponse> listChapters(Long userId, Long courseId) {
        courseAuthorizationService.requireMemberCourse(userId, courseId);
        return chapterRepository.findByCourseIdOrderBySortOrderAscIdAsc(courseId)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional
    public ChapterResponse updateChapter(Long userId, Long courseId, Long chapterId, UpdateChapterRequest request) {
        courseAuthorizationService.requireOwnerCourse(userId, courseId);
        Chapter chapter = chapterRepository.findByIdAndCourseId(chapterId, courseId)
                .orElseThrow(() -> new ResourceNotFoundException("course", "Chapter not found in course: " + chapterId));

        Chapter parentChapter = null;
        if (request.parentChapterId() != null) {
            if (request.parentChapterId().equals(chapterId)) {
                throw new ConflictException("course", "Chapter cannot reference itself as parent: " + chapterId);
            }
            parentChapter = chapterRepository.findByIdAndCourseId(request.parentChapterId(), courseId)
                    .orElseThrow(() -> new ResourceNotFoundException(
                            "course",
                            "Parent chapter not found in course: " + request.parentChapterId()
                    ));
        }

        chapter.setParentChapter(parentChapter);
        chapter.setTitle(request.title().trim());
        chapter.setDescription(StringUtils.hasText(request.description()) ? request.description().trim() : null);
        chapter.setSortOrder(request.sortOrder() != null ? request.sortOrder() : 0);
        chapter.setStatus(request.status());
        chapterRepository.save(chapter);
        return toResponse(chapter);
    }

    private ChapterResponse toResponse(Chapter chapter) {
        return new ChapterResponse(
                chapter.getId(),
                chapter.getCourse().getId(),
                chapter.getParentChapter() != null ? chapter.getParentChapter().getId() : null,
                chapter.getTitle(),
                chapter.getDescription(),
                chapter.getSortOrder(),
                chapter.getStatus(),
                chapter.getCreatedAt(),
                chapter.getUpdatedAt()
        );
    }
}
