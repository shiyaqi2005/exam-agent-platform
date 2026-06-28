package com.examagent.course.controller;

import com.examagent.common.response.ApiResponse;
import com.examagent.common.security.AuthenticatedUser;
import com.examagent.course.dto.CreateChapterRequest;
import com.examagent.course.dto.CreateCourseRequest;
import com.examagent.course.dto.CreateKnowledgePointRequest;
import com.examagent.course.dto.UpdateChapterRequest;
import com.examagent.course.dto.UpdateCourseRequest;
import com.examagent.course.dto.UpdateKnowledgePointRequest;
import com.examagent.course.dto.UpsertExamRequest;
import com.examagent.course.service.ChapterService;
import com.examagent.course.service.CourseService;
import com.examagent.course.service.ExamService;
import com.examagent.course.service.KnowledgePointService;
import com.examagent.course.vo.ChapterResponse;
import com.examagent.course.vo.CourseResponse;
import com.examagent.course.vo.ExamResponse;
import com.examagent.course.vo.KnowledgePointResponse;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/courses")
public class CourseController {

    private final CourseService courseService;
    private final ChapterService chapterService;
    private final KnowledgePointService knowledgePointService;
    private final ExamService examService;

    public CourseController(CourseService courseService,
                            ChapterService chapterService,
                            KnowledgePointService knowledgePointService,
                            ExamService examService) {
        this.courseService = courseService;
        this.chapterService = chapterService;
        this.knowledgePointService = knowledgePointService;
        this.examService = examService;
    }

    @PostMapping
    public ApiResponse<CourseResponse> createCourse(@AuthenticationPrincipal AuthenticatedUser user,
                                                    @Valid @RequestBody CreateCourseRequest request) {
        return ApiResponse.success(courseService.createCourse(user.id(), request));
    }

    @GetMapping
    public ApiResponse<List<CourseResponse>> listCourses(@AuthenticationPrincipal AuthenticatedUser user) {
        return ApiResponse.success(courseService.listCourses(user.id()));
    }

    @GetMapping("/{courseId}")
    public ApiResponse<CourseResponse> getCourse(@AuthenticationPrincipal AuthenticatedUser user,
                                                 @PathVariable Long courseId) {
        return ApiResponse.success(courseService.getCourse(user.id(), courseId));
    }

    @PutMapping("/{courseId}")
    public ApiResponse<CourseResponse> updateCourse(@AuthenticationPrincipal AuthenticatedUser user,
                                                    @PathVariable Long courseId,
                                                    @Valid @RequestBody UpdateCourseRequest request) {
        return ApiResponse.success(courseService.updateCourse(user.id(), courseId, request));
    }

    @PostMapping("/{courseId}/join")
    public ApiResponse<CourseResponse> joinCourse(@AuthenticationPrincipal AuthenticatedUser user,
                                                  @PathVariable Long courseId) {
        return ApiResponse.success(courseService.joinCourse(user.id(), courseId));
    }

    @PostMapping("/{courseId}/chapters")
    public ApiResponse<ChapterResponse> createChapter(@AuthenticationPrincipal AuthenticatedUser user,
                                                      @PathVariable Long courseId,
                                                      @Valid @RequestBody CreateChapterRequest request) {
        return ApiResponse.success(chapterService.createChapter(user.id(), courseId, request));
    }

    @GetMapping("/{courseId}/chapters")
    public ApiResponse<List<ChapterResponse>> listChapters(@AuthenticationPrincipal AuthenticatedUser user,
                                                           @PathVariable Long courseId) {
        return ApiResponse.success(chapterService.listChapters(user.id(), courseId));
    }

    @PutMapping("/{courseId}/chapters/{chapterId}")
    public ApiResponse<ChapterResponse> updateChapter(@AuthenticationPrincipal AuthenticatedUser user,
                                                      @PathVariable Long courseId,
                                                      @PathVariable Long chapterId,
                                                      @Valid @RequestBody UpdateChapterRequest request) {
        return ApiResponse.success(chapterService.updateChapter(user.id(), courseId, chapterId, request));
    }

    @PostMapping("/{courseId}/knowledge-points")
    public ApiResponse<KnowledgePointResponse> createKnowledgePoint(@AuthenticationPrincipal AuthenticatedUser user,
                                                                    @PathVariable Long courseId,
                                                                    @Valid @RequestBody CreateKnowledgePointRequest request) {
        return ApiResponse.success(knowledgePointService.createKnowledgePoint(user.id(), courseId, request));
    }

    @GetMapping("/{courseId}/knowledge-points")
    public ApiResponse<List<KnowledgePointResponse>> listKnowledgePoints(@AuthenticationPrincipal AuthenticatedUser user,
                                                                         @PathVariable Long courseId) {
        return ApiResponse.success(knowledgePointService.listKnowledgePoints(user.id(), courseId));
    }

    @PutMapping("/{courseId}/knowledge-points/{knowledgePointId}")
    public ApiResponse<KnowledgePointResponse> updateKnowledgePoint(@AuthenticationPrincipal AuthenticatedUser user,
                                                                    @PathVariable Long courseId,
                                                                    @PathVariable Long knowledgePointId,
                                                                    @Valid @RequestBody UpdateKnowledgePointRequest request) {
        return ApiResponse.success(
                knowledgePointService.updateKnowledgePoint(user.id(), courseId, knowledgePointId, request)
        );
    }

    @PostMapping("/{courseId}/exam")
    public ApiResponse<ExamResponse> upsertExam(@AuthenticationPrincipal AuthenticatedUser user,
                                                @PathVariable Long courseId,
                                                @Valid @RequestBody UpsertExamRequest request) {
        return ApiResponse.success(examService.upsertExam(user.id(), courseId, request));
    }

    @GetMapping("/{courseId}/exam")
    public ApiResponse<ExamResponse> getExam(@AuthenticationPrincipal AuthenticatedUser user,
                                             @PathVariable Long courseId) {
        return ApiResponse.success(examService.getExam(user.id(), courseId));
    }
}
