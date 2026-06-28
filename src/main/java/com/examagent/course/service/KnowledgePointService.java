package com.examagent.course.service;

import com.examagent.common.exception.ConflictException;
import com.examagent.common.exception.ResourceNotFoundException;
import com.examagent.course.dto.CreateKnowledgePointRequest;
import com.examagent.course.dto.UpdateKnowledgePointRequest;
import com.examagent.course.entity.Chapter;
import com.examagent.course.entity.Course;
import com.examagent.course.entity.KnowledgePoint;
import com.examagent.course.entity.KnowledgePointStatus;
import com.examagent.course.repository.ChapterRepository;
import com.examagent.course.repository.KnowledgePointRepository;
import com.examagent.course.vo.KnowledgePointResponse;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

@Service
public class KnowledgePointService {

    private final KnowledgePointRepository knowledgePointRepository;
    private final ChapterRepository chapterRepository;
    private final CourseAuthorizationService courseAuthorizationService;

    public KnowledgePointService(KnowledgePointRepository knowledgePointRepository,
                                 ChapterRepository chapterRepository,
                                 CourseAuthorizationService courseAuthorizationService) {
        this.knowledgePointRepository = knowledgePointRepository;
        this.chapterRepository = chapterRepository;
        this.courseAuthorizationService = courseAuthorizationService;
    }

    @Transactional
    public KnowledgePointResponse createKnowledgePoint(Long userId, Long courseId, CreateKnowledgePointRequest request) {
        Course course = courseAuthorizationService.requireOwnerCourse(userId, courseId);

        Chapter chapter = null;
        if (request.chapterId() != null) {
            chapter = chapterRepository.findByIdAndCourseId(request.chapterId(), courseId)
                    .orElseThrow(() -> new ResourceNotFoundException(
                            "course",
                            "Chapter not found in course: " + request.chapterId()
                    ));
        }

        KnowledgePoint parentKnowledgePoint = null;
        if (request.parentKnowledgePointId() != null) {
            parentKnowledgePoint = knowledgePointRepository.findByIdAndCourseId(request.parentKnowledgePointId(), courseId)
                    .orElseThrow(() -> new ResourceNotFoundException(
                            "course",
                            "Parent knowledge point not found in course: " + request.parentKnowledgePointId()
                    ));
        }

        KnowledgePoint knowledgePoint = new KnowledgePoint();
        knowledgePoint.setCourse(course);
        knowledgePoint.setChapter(chapter);
        knowledgePoint.setParentKnowledgePoint(parentKnowledgePoint);
        knowledgePoint.setName(request.name().trim());
        knowledgePoint.setDescription(StringUtils.hasText(request.description()) ? request.description().trim() : null);
        knowledgePoint.setImportance(request.importance() != null ? request.importance() : 3);
        knowledgePoint.setSortOrder(request.sortOrder() != null ? request.sortOrder() : 0);
        knowledgePoint.setStatus(KnowledgePointStatus.ACTIVE);
        knowledgePointRepository.save(knowledgePoint);
        return toResponse(knowledgePoint);
    }

    public List<KnowledgePointResponse> listKnowledgePoints(Long userId, Long courseId) {
        courseAuthorizationService.requireMemberCourse(userId, courseId);
        return knowledgePointRepository.findByCourseIdOrderBySortOrderAscIdAsc(courseId)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional
    public KnowledgePointResponse updateKnowledgePoint(Long userId,
                                                       Long courseId,
                                                       Long knowledgePointId,
                                                       UpdateKnowledgePointRequest request) {
        courseAuthorizationService.requireOwnerCourse(userId, courseId);
        KnowledgePoint knowledgePoint = knowledgePointRepository.findByIdAndCourseId(knowledgePointId, courseId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "course",
                        "Knowledge point not found in course: " + knowledgePointId
                ));

        Chapter chapter = null;
        if (request.chapterId() != null) {
            chapter = chapterRepository.findByIdAndCourseId(request.chapterId(), courseId)
                    .orElseThrow(() -> new ResourceNotFoundException(
                            "course",
                            "Chapter not found in course: " + request.chapterId()
                    ));
        }

        KnowledgePoint parentKnowledgePoint = null;
        if (request.parentKnowledgePointId() != null) {
            if (request.parentKnowledgePointId().equals(knowledgePointId)) {
                throw new ConflictException(
                        "course",
                        "Knowledge point cannot reference itself as parent: " + knowledgePointId
                );
            }
            parentKnowledgePoint = knowledgePointRepository.findByIdAndCourseId(request.parentKnowledgePointId(), courseId)
                    .orElseThrow(() -> new ResourceNotFoundException(
                            "course",
                            "Parent knowledge point not found in course: " + request.parentKnowledgePointId()
                    ));
        }

        knowledgePoint.setChapter(chapter);
        knowledgePoint.setParentKnowledgePoint(parentKnowledgePoint);
        knowledgePoint.setName(request.name().trim());
        knowledgePoint.setDescription(StringUtils.hasText(request.description()) ? request.description().trim() : null);
        knowledgePoint.setImportance(request.importance());
        knowledgePoint.setSortOrder(request.sortOrder() != null ? request.sortOrder() : 0);
        knowledgePoint.setStatus(request.status());
        knowledgePointRepository.save(knowledgePoint);
        return toResponse(knowledgePoint);
    }

    private KnowledgePointResponse toResponse(KnowledgePoint knowledgePoint) {
        return new KnowledgePointResponse(
                knowledgePoint.getId(),
                knowledgePoint.getCourse().getId(),
                knowledgePoint.getChapter() != null ? knowledgePoint.getChapter().getId() : null,
                knowledgePoint.getParentKnowledgePoint() != null ? knowledgePoint.getParentKnowledgePoint().getId() : null,
                knowledgePoint.getName(),
                knowledgePoint.getDescription(),
                knowledgePoint.getImportance(),
                knowledgePoint.getSortOrder(),
                knowledgePoint.getStatus(),
                knowledgePoint.getCreatedAt(),
                knowledgePoint.getUpdatedAt()
        );
    }
}
